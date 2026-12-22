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
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

import megamek.logging.MMLogger;
import mekwars.common.AdvancedTerrain;
import mekwars.common.CampaignData;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.util.mmdata.MMDataUniverse.Faction;
import mekwars.server.campaign.util.mmdata.MMDataUniverse.StarSystem;

/**
 * MM-Data Integration (Server Configuration, MM-Data Integration tab): fills data/factions.xml and
 * data/planets.xml from the canon universe data in data/universe.
 *
 * <p>With a box ticked, the server rewrites that file at every start, before it reads it, so the file
 * follows the shipped mm-data. With it cleared the file is left alone and stays the admin's to edit
 * by hand; the import can still be run on demand with the ADMINIMPORTMMDATA command. The server only
 * reads these files to build a new world (no factions or planets saved yet), so neither way touches a
 * running campaign.</p>
 */
public final class MMDataIntegration {

    private static final MMLogger LOGGER = MMLogger.create(MMDataIntegration.class);

    /** Server setting: rewrite data/factions.xml from mm-data at start. */
    public static final String FACTIONS_SETTING = "MMData_IntegrateFactions";
    /** Server setting: rewrite data/planets.xml from mm-data at start. */
    public static final String PLANETS_SETTING = "MMData_IntegratePlanets";
    /** Server setting: the year whose factions, owners and capitals are used. */
    public static final String YEAR_SETTING = "MMData_Year";
    /** The classic Succession Wars map. */
    public static final int DEFAULT_YEAR = 3025;

    public static final Path FACTIONS_XML = Path.of("./data/factions.xml");
    public static final Path PLANETS_XML = Path.of("./data/planets.xml");

    private MMDataIntegration() {
    }

    /** Runs the imports enabled in the server settings. Failures are logged; the old files stay. */
    public static void runEnabled(CampaignMain campaign) {
        boolean factions = campaign.getBooleanConfig(FACTIONS_SETTING);
        boolean planets = campaign.getBooleanConfig(PLANETS_SETTING);
        if (!factions && !planets) {
            return;
        }
        try {
            for (String line : run(factions, planets, year(campaign), knownTerrain(campaign.getData()))) {
                LOGGER.info("MM-Data Integration: " + line);
            }
        } catch (IOException | RuntimeException ex) {
            LOGGER.error("MM-Data Integration failed; the existing factions.xml / planets.xml are used", ex);
        }
    }

    /**
     * Imports factions and/or planets from ./data/universe for the given year and returns a short
     * report. The planet import matches owners against factions.xml as it is after the faction
     * import (or as the admin left it).
     */
    public static List<String> run(boolean factions, boolean planets, int year,
          BiPredicate<String, String> knownTerrain) throws IOException {
        long start = System.nanoTime();
        Path universe = Path.of(MMDataUniverse.DEFAULT_FOLDER);
        Map<String, Faction> mmFactions = MMDataUniverse.loadFactions(universe);
        List<StarSystem> systems = MMDataUniverse.loadSystems(universe, year);

        List<String> report = new ArrayList<>();
        if (factions) {
            int written = MMDataFactionImporter.writeFactionsXml(mmFactions, systems, year, FACTIONS_XML).size();
            report.add("wrote " + written + " factions for " + year + " to " + FACTIONS_XML);
        }
        if (planets) {
            Map<String, String> owners = MMDataPlanetImporter.ownerNames(XmlOut.readFactions(FACTIONS_XML),
                  mmFactions, year);
            int written = MMDataPlanetImporter.writePlanetsXml(systems, mmFactions, owners, year, PLANETS_XML,
                  knownTerrain).size();
            report.add("wrote " + written + " planets for " + year + " to " + PLANETS_XML + " ("
                  + (systems.size() - written) + " canon systems had no holder in factions.xml)");
        }
        report.add("done in " + ((System.nanoTime() - start) / 1_000_000) + " ms");
        return report;
    }

    /** The configured year, or 3025 when it is missing or not a number. */
    public static int year(CampaignMain campaign) {
        int year = campaign.getIntegerConfig(YEAR_SETTING);
        return (year > 0) ? year : DEFAULT_YEAR;
    }

    /** Terrain pairs the server's terrain.xml and advterr.xml define. */
    public static BiPredicate<String, String> knownTerrain(CampaignData data) {
        return (terrain, advanced) -> {
            if (data.getTerrainByName(terrain) == null) {
                return false;
            }
            AdvancedTerrain found = data.getAdvancedTerrainByName(advanced);
            return found != null && advanced.equalsIgnoreCase(found.getName());
        };
    }
}
