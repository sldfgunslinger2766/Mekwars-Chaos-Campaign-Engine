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
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;

import mekwars.server.campaign.util.mmdata.MMDataUniverse.Faction;
import mekwars.server.campaign.util.mmdata.MMDataUniverse.StarSystem;
import mekwars.server.campaign.util.mmdata.XmlOut.ListedFaction;

/**
 * Builds data/planets.xml from the mm-data canon systems for one year.
 *
 * <p>Each canon system held by a faction of factions.xml becomes a planet at its canon map position,
 * with its holders' influence (split evenly when the system is disputed), the canon holder as its
 * original owner, and faction capitals marked as homeworlds. The terrain follows the primary
 * planet's climate. Systems nobody in factions.xml holds are left out.</p>
 *
 * <p>mm-data factions are matched to factions.xml by abbreviation (what the faction import writes),
 * by name, by the classic MekWars names (Davion, Steiner, Liao, Marik, Kurita, Comstar), and
 * periphery powers fall back to a faction called "Periphery" if there is one. That way the import
 * also works with a hand-made factions.xml.</p>
 */
public final class MMDataPlanetImporter {

    /** The classic MekWars faction names of the canon great houses. */
    static final Map<String, String> CLASSIC_NAMES = Map.of("FS", "Davion", "LA", "Steiner", "CC", "Liao",
          "FWL", "Marik", "DC", "Kurita", "CS", "Comstar");

    /** Accepts every terrain pair; for tests and tools without the server terrain lists. */
    public static final BiPredicate<String, String> ANY_TERRAIN = (terrain, advanced) -> true;

    private static final String[] STOCK_TERRAIN = { "Plains", "temperate" };

    /** Planet MekWars adds itself for the training faction. */
    private static final String NEWBIE_PLANET = "Solaris VII";

    private static final String PERIPHERY = "Periphery";
    private static final int FULL_INFLUENCE = 100;

    private MMDataPlanetImporter() {
    }

    /** One planet as written to planets.xml; influence maps MekWars faction name to amount. */
    public record Row(String name, double x, double y, Map<String, Integer> influence, String originalOwner,
          boolean homeWorld, String terrain, String advancedTerrain) {
    }

    /** Which MekWars faction (by name) each mm-data faction key belongs to. */
    public static Map<String, String> ownerNames(List<ListedFaction> listed, Map<String, Faction> factions,
          int year) {
        Map<String, String> byAbbreviation = new HashMap<>();
        Map<String, String> byName = new HashMap<>();
        for (ListedFaction faction : listed) {
            if (!faction.abbreviation().isEmpty()) {
                byAbbreviation.putIfAbsent(faction.abbreviation().toLowerCase(Locale.ROOT), faction.name());
            }
            byName.putIfAbsent(faction.name().toLowerCase(Locale.ROOT), faction.name());
        }

        Map<String, String> owners = new HashMap<>();
        for (Faction faction : factions.values()) {
            String key = faction.key();
            String match = byAbbreviation.get(key.toLowerCase(Locale.ROOT));
            if (match == null) {
                match = byName.get(MMDataUniverse.cleanName(faction.nameIn(year)).toLowerCase(Locale.ROOT));
            }
            if (match == null) {
                match = byName.get(MMDataUniverse.cleanName(faction.name()).toLowerCase(Locale.ROOT));
            }
            if (match == null && CLASSIC_NAMES.containsKey(key)) {
                match = byName.get(CLASSIC_NAMES.get(key).toLowerCase(Locale.ROOT));
            }
            if (match == null && (faction.hasTag("PERIPHERY") || faction.hasTag("DEEP_PERIPHERY"))) {
                match = byName.get(PERIPHERY.toLowerCase(Locale.ROOT));
            }
            if (match != null) {
                owners.put(key, match);
            }
        }
        return owners;
    }

    /**
     * Picks the planets for the given year. Terrain pairs that knownTerrain rejects (names missing from
     * the server terrain.xml / advterr.xml) become the stock Plains / temperate.
     */
    public static List<Row> selectPlanets(List<StarSystem> systems, Map<String, Faction> factions,
          Map<String, String> ownerNames, int year, BiPredicate<String, String> knownTerrain) {
        Set<String> capitals = new HashSet<>();
        for (Faction faction : factions.values()) {
            String capital = faction.capitalIn(year);
            if (capital != null && ownerNames.containsKey(faction.key())) {
                capitals.add(capital.toLowerCase(Locale.ROOT) + '\n' + faction.key());
            }
        }

        List<Row> rows = new ArrayList<>();
        Set<String> usedNames = new HashSet<>();
        usedNames.add(NEWBIE_PLANET.toLowerCase(Locale.ROOT));
        for (StarSystem system : systems) {
            String name = MMDataUniverse.cleanName(system.name());
            if (name.isEmpty() || usedNames.contains(name.toLowerCase(Locale.ROOT))) {
                continue;
            }

            Set<String> holders = new LinkedHashSet<>();
            boolean homeWorld = false;
            for (String key : system.owners()) {
                String owner = ownerNames.get(key);
                if (owner != null) {
                    holders.add(owner);
                    homeWorld |= capitals.contains(system.name().toLowerCase(Locale.ROOT) + '\n' + key);
                }
            }
            if (holders.isEmpty()) {
                continue;
            }
            usedNames.add(name.toLowerCase(Locale.ROOT));

            Map<String, Integer> influence = new LinkedHashMap<>();
            int share = FULL_INFLUENCE / holders.size();
            int remainder = FULL_INFLUENCE - (share * holders.size());
            for (String holder : holders) {
                influence.put(holder, share + remainder);
                remainder = 0;
            }

            String[] terrain = terrainFor(system);
            if (!knownTerrain.test(terrain[0], terrain[1])) {
                terrain = STOCK_TERRAIN;
            }
            rows.add(new Row(name, round(system.x()), round(system.y()), influence, holders.iterator().next(),
                  homeWorld, terrain[0], terrain[1]));
        }
        return rows;
    }

    /** Writes planets.xml for the given year and returns the planets written. */
    public static List<Row> writePlanetsXml(List<StarSystem> systems, Map<String, Faction> factions,
          Map<String, String> ownerNames, int year, Path out, BiPredicate<String, String> knownTerrain)
          throws IOException {
        List<Row> rows = selectPlanets(systems, factions, ownerNames, year, knownTerrain);
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<!DOCTYPE DOCUMENT SYSTEM \"planets.dtd\">\n");
        xml.append("<!-- Generated from mm-data (data/universe/planetary_systems) for the year ").append(year)
              .append(". Turn off MM-Data Integration, Planets to edit this file by hand. -->\n");
        xml.append("<DOCUMENT>\n\t<MEGAMEKNETPLANETDATA>\n");
        for (Row row : rows) {
            xml.append("\t\t<PLANET>\n");
            XmlOut.element(xml, 3, "NAME", row.name());
            XmlOut.element(xml, 3, "COMPPRODUCTION", "100");
            XmlOut.element(xml, 3, "XCOOD", number(row.x()));
            XmlOut.element(xml, 3, "YCOOD", number(row.y()));
            xml.append("\t\t\t<INFLUENCE>\n");
            for (Map.Entry<String, Integer> inf : row.influence().entrySet()) {
                xml.append("\t\t\t\t<INF>\n");
                XmlOut.element(xml, 5, "FACTION", inf.getKey());
                XmlOut.element(xml, 5, "AMOUNT", inf.getValue().toString());
                xml.append("\t\t\t\t</INF>\n");
            }
            xml.append("\t\t\t</INFLUENCE>\n");
            xml.append("\t\t\t<CONTINENT>\n");
            XmlOut.element(xml, 4, "TERRAIN", row.terrain());
            XmlOut.element(xml, 4, "ADVTERRAIN", row.advancedTerrain());
            XmlOut.element(xml, 4, "SIZE", "100");
            xml.append("\t\t\t</CONTINENT>\n");
            XmlOut.element(xml, 3, "ORIGINALOWNER", row.originalOwner());
            if (row.homeWorld()) {
                XmlOut.element(xml, 3, "HOMEWORLD", "true");
            }
            xml.append("\t\t</PLANET>\n");
        }
        xml.append("\t</MEGAMEKNETPLANETDATA>\n</DOCUMENT>\n");
        XmlOut.replace(out, xml.toString());
        return rows;
    }

    /**
     * Terrain (terrain.xml) and advanced terrain (advterr.xml) for the primary planet's climate.
     * Unknown climate gives the stock Plains / temperate.
     */
    static String[] terrainFor(StarSystem system) {
        Integer temperature = system.temperature();
        Integer water = system.water();
        if (system.vacuum()) {
            return new String[] { "Plains", "Moon void" };
        }
        if (temperature != null && temperature <= -10) {
            return new String[] { "Plains", "Snowy Cold" };
        }
        if (temperature != null && temperature < 5) {
            return new String[] { "Plains", "temperate winter" };
        }
        boolean dry = water != null && water < 20;
        if (temperature != null && temperature >= 35) {
            return (water != null && water < 30) ? new String[] { "Plains", "Arid Hot" }
                  : new String[] { "Jungle", "Tropical Hot" };
        }
        if (dry) {
            return new String[] { "Plains", "Arid" };
        }
        if (temperature != null && temperature >= 25 && water != null && water >= 60) {
            return new String[] { "Jungle", "Tropical" };
        }
        return new String[] { "Plains", "temperate" };
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String number(double value) {
        return (value == Math.rint(value)) ? Long.toString((long) value) : Double.toString(value);
    }
}
