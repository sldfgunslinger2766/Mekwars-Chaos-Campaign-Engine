/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This file is part of MekWars.
 *
 * MekWars is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License (GPL),
 * version 3 or (at your option) any later version,
 * as published by the Free Software Foundation.
 *
 * MekWars is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty
 * of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * A copy of the GPL should have been included with this project;
 * if not, see <https://www.gnu.org/licenses/>.
 *
 * MechWarrior, BattleMech, `Mech and AeroTech are registered trademarks
 * of The Topps Company, Inc. All Rights Reserved.
 *
 * Catalyst Game Labs and the Catalyst Game Labs logo are trademarks of
 * InMediaRes Productions, LLC.
 *
 * MechWarrior Copyright Microsoft Corporation. MekWars is not endorsed by
 * or affiliated with Microsoft.
 */

package mekwars.server.campaign.util.mmdata;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

/**
 * Reads the canon universe data shipped from the mm-data repository (data/universe): the faction
 * files (factions/*.yml) and the canon planetary systems (planetary_systems/canon_systems, either
 * as loose files or as the canon_systems.zip the build ships).
 *
 * <p>Only what MekWars uses is kept: a faction's key, names, color, tags and active years, and for
 * each system its name, map position, owners in a given year and the primary planet's climate.</p>
 */
public final class MMDataUniverse {

    /** The universe folder of an installed server, relative to its working directory. */
    public static final String DEFAULT_FOLDER = "./data/universe";

    private static final String FACTIONS = "factions";
    private static final String SYSTEMS = "planetary_systems";
    private static final String CANON = "canon_systems";

    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory());

    private MMDataUniverse() {
    }

    /** A faction from factions/*.yml. */
    public record Faction(String key, String name, TreeMap<Integer, String> nameChanges, int[] rgb,
          Set<String> tags, List<int[]> yearsActive, String capital, TreeMap<Integer, String> capitalChanges) {

        /** The faction's name in the given year, following nameChanges. */
        public String nameIn(int year) {
            Map.Entry<Integer, String> change = nameChanges.floorEntry(year);
            return (change == null) ? name : change.getValue();
        }

        /** The faction capital in the given year, following capitalChanges; null when unknown. */
        public String capitalIn(int year) {
            Map.Entry<Integer, String> change = capitalChanges.floorEntry(year);
            return (change == null) ? capital : change.getValue();
        }

        /** Whether the faction exists in the given year; factions without yearsActive always do. */
        public boolean activeIn(int year) {
            if (yearsActive.isEmpty()) {
                return true;
            }
            for (int[] range : yearsActive) {
                if (range[0] <= year && year <= range[1]) {
                    return true;
                }
            }
            return false;
        }

        public boolean hasTag(String tag) {
            return tags.contains(tag);
        }

        /** The faction color as a #rrggbb string, or the given fallback when there is none. */
        public String hexColor(String fallback) {
            if (rgb == null) {
                return fallback;
            }
            return String.format(Locale.ROOT, "#%02x%02x%02x", rgb[0], rgb[1], rgb[2]);
        }
    }

    /**
     * A canon system as it stands in one year. Climate values are those of the primary planet and
     * are null when mm-data does not give them.
     */
    public record StarSystem(String name, double x, double y, List<String> owners, Integer temperature,
          Integer water, Double gravity, boolean vacuum) {
    }

    /** Reads every faction file, keyed by faction key. */
    public static Map<String, Faction> loadFactions(Path universe) throws IOException {
        Map<String, Faction> factions = new LinkedHashMap<>();
        Path folder = universe.resolve(FACTIONS);
        if (!Files.isDirectory(folder)) {
            throw new IOException("mm-data faction folder not found: " + folder.toAbsolutePath());
        }
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.yml")) {
            stream.forEach(files::add);
        }
        Collections.sort(files);
        for (Path file : files) {
            JsonNode node = YAML.readTree(file.toFile());
            if (node == null || text(node.get("key")) == null) {
                continue;
            }
            Faction faction = toFaction(node);
            factions.put(faction.key(), faction);
        }
        return factions;
    }

    /** Reads every canon system, resolving owners and climate for the given year. */
    public static List<StarSystem> loadSystems(Path universe, int year) throws IOException {
        List<StarSystem> systems = new ArrayList<>();
        Path folder = universe.resolve(SYSTEMS).resolve(CANON);
        Path zip = universe.resolve(SYSTEMS).resolve(CANON + ".zip");
        if (Files.isDirectory(folder)) {
            List<Path> files = new ArrayList<>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.yml")) {
                stream.forEach(files::add);
            }
            Collections.sort(files);
            for (Path file : files) {
                addSystem(systems, YAML.readTree(file.toFile()), year);
            }
        } else if (Files.isRegularFile(zip)) {
            try (InputStream in = Files.newInputStream(zip); ZipInputStream entries = new ZipInputStream(in)) {
                ZipEntry entry;
                while ((entry = entries.getNextEntry()) != null) {
                    if (!entry.isDirectory() && entry.getName().endsWith(".yml")) {
                        addSystem(systems, YAML.readTree(entries.readAllBytes()), year);
                    }
                }
            }
            systems.sort((a, b) -> a.name().compareToIgnoreCase(b.name()));
        } else {
            throw new IOException("mm-data canon systems not found: " + folder.toAbsolutePath() + " or "
                  + zip.toAbsolutePath());
        }
        return systems;
    }

    /**
     * Makes a name safe for MekWars: plain ASCII letters, digits, spaces and . - ( ). MekWars uses
     * characters such as # $ | * ~ as protocol separators, and its old XML parser does not decode
     * entities, so anything else is dropped (accents are removed, & becomes "and").
     */
    public static String cleanName(String name) {
        if (name == null) {
            return "";
        }
        String plain = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        plain = plain.replace("&", " and ").replaceAll("[^A-Za-z0-9 .()\\-]", "");
        return plain.replaceAll(" +", " ").trim();
    }

    // ---------------------------------------------------------------------------------------------

    private static Faction toFaction(JsonNode node) {
        TreeMap<Integer, String> nameChanges = yearMap(node.get("nameChanges"));
        TreeMap<Integer, String> capitalChanges = yearMap(node.get("capitalChanges"));

        int[] rgb = null;
        JsonNode color = node.get("color");
        if (color != null && color.isObject()) {
            rgb = new int[] { channel(color, "red"), channel(color, "green"), channel(color, "blue") };
        }

        Set<String> tags = new LinkedHashSet<>();
        for (JsonNode tag : list(node.get("tags"))) {
            String value = text(tag);
            if (value != null) {
                tags.add(value.toUpperCase(Locale.ROOT));
            }
        }

        List<int[]> years = new ArrayList<>();
        for (JsonNode range : list(node.get("yearsActive"))) {
            Integer start = parseInt(text(range.get("start")));
            Integer end = parseInt(text(range.get("end")));
            years.add(new int[] { (start == null) ? Integer.MIN_VALUE : start,
                  (end == null) ? Integer.MAX_VALUE : end });
        }

        return new Faction(text(node.get("key")), text(node.get("name")), nameChanges, rgb, tags, years,
              text(node.get("capital")), capitalChanges);
    }

    /** Reads a {year: value} map such as nameChanges or capitalChanges. */
    private static TreeMap<Integer, String> yearMap(JsonNode changes) {
        TreeMap<Integer, String> map = new TreeMap<>();
        if (changes != null && changes.isObject()) {
            changes.properties().forEach(change -> {
                Integer year = parseInt(change.getKey());
                String value = text(change.getValue());
                if (year != null && value != null) {
                    map.put(year, value);
                }
            });
        }
        return map;
    }

    private static int channel(JsonNode color, String name) {
        Integer value = parseInt(text(color.get(name)));
        return (value == null) ? 0 : Math.max(0, Math.min(255, value));
    }

    private static void addSystem(List<StarSystem> systems, JsonNode node, int year) {
        if (node == null) {
            return;
        }
        String name = text(node.get("name"));
        if (name == null) {
            name = text(node.get("id"));
        }
        Double x = parseDouble(text(node.get("xcood")));
        Double y = parseDouble(text(node.get("ycood")));
        if (name == null || x == null || y == null) {
            return;
        }

        List<JsonNode> planets = list(node.get("planet"));
        JsonNode primary = primaryPlanet(planets, parseInt(text(node.get("primarySlot"))));

        // The latest faction event on or before the end of the year; system events first, then
        // planet events, so a planet event on the same date wins.
        String yearEnd = String.format(Locale.ROOT, "%04d-12-31", year);
        String ownedSince = null;
        List<String> owners = List.of();
        List<JsonNode> eventLists = new ArrayList<>();
        eventLists.add(node.get("event"));
        for (JsonNode planet : planets) {
            eventLists.add(planet.get("event"));
        }
        for (JsonNode events : eventLists) {
            for (JsonNode event : list(events)) {
                String date = text(event.get("date"));
                JsonNode faction = event.get("faction");
                if (date == null || faction == null || date.compareTo(yearEnd) > 0) {
                    continue;
                }
                if (ownedSince == null || date.compareTo(ownedSince) >= 0) {
                    ownedSince = date;
                    owners = factionKeys(faction);
                }
            }
        }

        Integer temperature = null;
        Integer water = null;
        Double gravity = null;
        boolean vacuum = false;
        if (primary != null) {
            Double temp = parseDouble(text(primary.get("temperature")));
            temperature = (temp == null) ? null : (int) Math.round(temp);
            Double wet = parseDouble(text(primary.get("water")));
            water = (wet == null) ? null : (int) Math.round(wet);
            gravity = parseDouble(text(primary.get("gravity")));
            vacuum = "VACUUM".equalsIgnoreCase(text(primary.get("pressure")))
                  || "NONE".equalsIgnoreCase(text(primary.get("atmosphere")));
        }

        systems.add(new StarSystem(name, x, y, owners, temperature, water, gravity, vacuum));
    }

    private static JsonNode primaryPlanet(List<JsonNode> planets, Integer primarySlot) {
        if (planets.isEmpty()) {
            return null;
        }
        if (primarySlot != null) {
            for (JsonNode planet : planets) {
                if (primarySlot.equals(parseInt(text(planet.get("sysPos"))))) {
                    return planet;
                }
            }
        }
        return planets.get(0);
    }

    /** Faction keys of an event: a list, a single key, or a comma separated string. */
    private static List<String> factionKeys(JsonNode faction) {
        List<String> keys = new ArrayList<>();
        JsonNode value = unwrap(faction);
        if (value != null && value.isArray()) {
            for (JsonNode key : value) {
                String text = text(key);
                if (text != null && !text.isBlank()) {
                    keys.add(text.trim());
                }
            }
        } else {
            String text = text(value);
            if (text != null) {
                for (String key : text.split(",")) {
                    if (!key.isBlank()) {
                        keys.add(key.trim());
                    }
                }
            }
        }
        return keys;
    }

    /** mm-data wraps sourced values as {source: ..., value: ...}; this returns the value. */
    private static JsonNode unwrap(JsonNode node) {
        if (node != null && node.isObject() && node.has("value")) {
            return node.get("value");
        }
        return node;
    }

    private static List<JsonNode> list(JsonNode node) {
        JsonNode value = unwrap(node);
        List<JsonNode> items = new ArrayList<>();
        if (value != null && value.isArray()) {
            value.forEach(items::add);
        }
        return items;
    }

    private static String text(JsonNode node) {
        JsonNode value = unwrap(node);
        if (value == null || value.isNull() || value.isContainerNode()) {
            return null;
        }
        return value.asText();
    }

    private static Integer parseInt(String text) {
        Double value = parseDouble(text);
        return (value == null) ? null : (int) Math.round(value);
    }

    private static Double parseDouble(String text) {
        if (text == null) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
