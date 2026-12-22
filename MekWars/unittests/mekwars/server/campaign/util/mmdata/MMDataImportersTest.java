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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import mekwars.server.campaign.util.mmdata.MMDataUniverse.Faction;
import mekwars.server.campaign.util.mmdata.MMDataUniverse.StarSystem;
import mekwars.server.campaign.util.mmdata.XmlOut.ListedFaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MMDataImportersTest {

    private static final Map<String, String> FACTIONS = Map.of(
          "FS", """
                key: FS
                name: Federated Suns
                capital: New Avalon
                yearsActive:
                  - start: 2317
                tags: [PLAYABLE, MAJOR, IS]
                color: {red: 255, green: 221, blue: 0}
                """,
          "LA", """
                key: LA
                name: Lyran Commonwealth
                nameChanges:
                  3057: Lyran Alliance
                capital: Tharkad
                tags: [MAJOR, IS]
                color: {red: 0, green: 0, blue: 255}
                """,
          "TC", """
                key: TC
                name: Taurian Concordat
                capital: Taurus
                tags: [PERIPHERY, MINOR]
                """,
          "UND", """
                key: UND
                name: Undiscovered
                tags: [SPECIAL, ABANDONED, INACTIVE]
                """,
          "SL", """
                key: SL
                name: Star League
                yearsActive:
                  - start: 2571
                    end: 2781
                tags: [MAJOR]
                """);

    private static final Map<String, String> SYSTEMS = Map.of(
          "New Avalon", """
                id: New Avalon
                xcood: 269.123
                ycood: -112.456
                primarySlot: 2
                planet:
                  - name: Inner
                    sysPos: 1
                    temperature: 400
                  - name: New Avalon
                    sysPos: {source: canon, value: 2}
                    temperature: {source: canon, value: 28}
                    water: 70
                    event:
                      - date: '2317-01-01'
                        faction: {source: canon, value: [FS]}
                """,
          "Tharkad", """
                id: Tharkad
                xcood: -212.999
                ycood: 151.773
                planet:
                  - name: Tharkad
                    sysPos: 1
                    temperature: -20
                    event:
                      - date: '2341-04-30'
                        faction: [LA]
                """,
          "Border", """
                id: Border
                xcood: 10
                ycood: 20
                event:
                  - date: '2800-01-01'
                    faction: SL
                  - date: '3000-06-01'
                    faction: FS,LA
                  - date: '3040-01-01'
                    faction: [FS]
                """,
          "Taurus", """
                id: Taurus
                xcood: 300
                ycood: -400
                planet:
                  - name: Taurus
                    pressure: VACUUM
                    event:
                      - date: '2335-01-01'
                        faction: [TC]
                """,
          "Nowhere", """
                id: Nowhere
                xcood: 1
                ycood: 1
                event:
                  - date: '2271-12-31'
                    faction: [UND]
                """,
          "Solaris VII", """
                id: Solaris VII
                xcood: -3
                ycood: -2
                event:
                  - date: '2500-01-01'
                    faction: [LA]
                """);

    @TempDir
    Path universe;

    @BeforeEach
    void writeUniverse() throws IOException {
        Path factions = Files.createDirectories(universe.resolve("factions"));
        for (Map.Entry<String, String> entry : FACTIONS.entrySet()) {
            Files.writeString(factions.resolve(entry.getKey() + ".yml"), entry.getValue());
        }
        Path systems = Files.createDirectories(universe.resolve("planetary_systems/canon_systems"));
        for (Map.Entry<String, String> entry : SYSTEMS.entrySet()) {
            Files.writeString(systems.resolve(entry.getKey() + ".yml"), entry.getValue());
        }
    }

    @Test
    void systemsResolveOwnersAndClimateForTheYear() throws IOException {
        Map<String, StarSystem> systems = byName(MMDataUniverse.loadSystems(universe, 3025));

        StarSystem avalon = systems.get("New Avalon");
        assertEquals(List.of("FS"), avalon.owners());
        assertEquals(28, avalon.temperature());
        assertEquals(70, avalon.water());
        assertEquals(269.123, avalon.x());

        assertEquals(List.of("FS", "LA"), systems.get("Border").owners());
        assertEquals(List.of("SL"), byName(MMDataUniverse.loadSystems(universe, 2900)).get("Border").owners());
        assertEquals(List.of("FS"), byName(MMDataUniverse.loadSystems(universe, 3050)).get("Border").owners());
        assertTrue(systems.get("Taurus").vacuum());
    }

    @Test
    void systemsLoadFromTheShippedZip() throws IOException {
        Path folder = universe.resolve("planetary_systems/canon_systems");
        try (OutputStream out = Files.newOutputStream(universe.resolve("planetary_systems/canon_systems.zip"));
              ZipOutputStream zip = new ZipOutputStream(out)) {
            for (Map.Entry<String, String> entry : SYSTEMS.entrySet()) {
                zip.putNextEntry(new ZipEntry("canon_systems/" + entry.getKey() + ".yml"));
                zip.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        List<StarSystem> loose = MMDataUniverse.loadSystems(universe, 3025);
        try (var files = Files.list(folder)) {
            for (Path file : files.toList()) {
                Files.delete(file);
            }
        }
        Files.delete(folder);
        assertEquals(loose, MMDataUniverse.loadSystems(universe, 3025));
    }

    @Test
    void factionsAreTheCanonHoldersOfTheYear() throws IOException {
        Map<String, Faction> factions = MMDataUniverse.loadFactions(universe);
        List<StarSystem> systems = MMDataUniverse.loadSystems(universe, 3060);

        List<MMDataFactionImporter.Row> rows = MMDataFactionImporter.selectFactions(factions, systems, 3060);

        // majors first; UND (special), SL (gone by 3060) left out; LA renamed in 3057
        assertEquals(List.of("FS", "LA", "TC"), rows.stream().map(MMDataFactionImporter.Row::key).toList());
        assertEquals("Lyran Alliance", rows.get(1).name());
        assertEquals("#ffdd00", rows.get(0).color());
        assertEquals("#808080", rows.get(2).color());
    }

    @Test
    void generatedFactionsXmlFeedsThePlanetImport() throws IOException {
        Map<String, Faction> factions = MMDataUniverse.loadFactions(universe);
        List<StarSystem> systems = MMDataUniverse.loadSystems(universe, 3025);
        Path factionsXml = universe.resolve("factions.xml");
        MMDataFactionImporter.writeFactionsXml(factions, systems, 3025, factionsXml);

        List<ListedFaction> listed = XmlOut.readFactions(factionsXml);
        assertEquals("Federated Suns", listed.get(0).name());
        assertEquals("FS", listed.get(0).abbreviation());

        Map<String, String> owners = MMDataPlanetImporter.ownerNames(listed, factions, 3025);
        Map<String, MMDataPlanetImporter.Row> planets = MMDataPlanetImporter
              .selectPlanets(systems, factions, owners, 3025, MMDataPlanetImporter.ANY_TERRAIN).stream()
              .collect(Collectors.toMap(MMDataPlanetImporter.Row::name, row -> row));

        // Nowhere has no real holder; Solaris VII is MekWars' own training world
        assertEquals(List.of("Border", "New Avalon", "Taurus", "Tharkad"),
              planets.keySet().stream().sorted().toList());

        MMDataPlanetImporter.Row avalon = planets.get("New Avalon");
        assertEquals(Map.of("Federated Suns", 100), avalon.influence());
        assertTrue(avalon.homeWorld());
        assertEquals(269.12, avalon.x());
        assertEquals("Tropical", avalon.advancedTerrain());
        assertEquals("Jungle", avalon.terrain());

        MMDataPlanetImporter.Row border = planets.get("Border");
        assertEquals(Map.of("Federated Suns", 50, "Lyran Commonwealth", 50), border.influence());
        assertEquals("Federated Suns", border.originalOwner());
        assertFalse(border.homeWorld());

        assertEquals("Snowy Cold", planets.get("Tharkad").advancedTerrain());
        assertEquals("Arctic", planets.get("Tharkad").terrain());
        assertEquals("Moon void", planets.get("Taurus").advancedTerrain());
    }

    @Test
    void handMadeFactionsMatchByClassicNamesAndPeriphery() throws IOException {
        Map<String, Faction> factions = MMDataUniverse.loadFactions(universe);
        List<ListedFaction> listed = List.of(new ListedFaction("Davion", "D"), new ListedFaction("Steiner", "S"),
              new ListedFaction("Periphery", "P"));

        Map<String, String> owners = MMDataPlanetImporter.ownerNames(listed, factions, 3025);

        assertEquals(Map.of("FS", "Davion", "LA", "Steiner", "TC", "Periphery"), owners);
    }

    @Test
    void unknownTerrainFallsBackToStock() throws IOException {
        Map<String, Faction> factions = MMDataUniverse.loadFactions(universe);
        List<StarSystem> systems = MMDataUniverse.loadSystems(universe, 3025);
        Map<String, String> owners = Map.of("LA", "Steiner");

        MMDataPlanetImporter.Row tharkad = MMDataPlanetImporter
              .selectPlanets(systems, factions, owners, 3025, (terrain, advanced) -> !advanced.startsWith("Snowy"))
              .stream().filter(row -> row.name().equals("Tharkad")).findFirst().orElseThrow();

        assertEquals("Plains", tharkad.terrain());
        assertEquals("temperate", tharkad.advancedTerrain());
    }

    @Test
    void writingKeepsTheHandMadeFileOnce() throws IOException {
        Path out = universe.resolve("planets.xml");
        Files.writeString(out, "hand made");

        XmlOut.replace(out, "first import");
        XmlOut.replace(out, "second import");

        assertEquals("second import", Files.readString(out));
        assertEquals("hand made", Files.readString(universe.resolve("planets.xml.orig")));
    }

    @Test
    void namesAreSafeForMekWars() {
        assertEquals("Al Nair", MMDataUniverse.cleanName("Al Na'ir"));
        assertEquals("Gotterdammerung", MMDataUniverse.cleanName("Götterdämmerung"));
        assertEquals("Wolf and Co. (CWF)", MMDataUniverse.cleanName("Wolf & Co. #$ (CWF)"));
    }

    private static Map<String, StarSystem> byName(List<StarSystem> systems) {
        return systems.stream().collect(Collectors.toMap(StarSystem::name, system -> system));
    }
}
