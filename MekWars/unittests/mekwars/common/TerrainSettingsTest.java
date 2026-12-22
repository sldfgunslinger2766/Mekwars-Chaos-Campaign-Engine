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

package mekwars.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.StringTokenizer;

import megamek.common.loaders.MapSettings;
import mekwars.common.util.BinReader;
import mekwars.common.util.BinWriter;
import mekwars.common.util.MapGeneratorMapper;
import mekwars.common.util.PlanetaryConditionsMapper;
import org.junit.jupiter.api.Test;

/** The newer MegaMek map generator and weather settings survive every MekWars format, old ones still load. */
class TerrainSettingsTest {

    private static PlanetEnvironment jungleEnvironment() {
        PlanetEnvironment env = new PlanetEnvironment();
        env.setName("Test Jungle");
        env.setPlantedFieldMaxHexes(4);
        env.setForestUltraProb(5);
        env.setJungleMinSpots(3);
        env.setJungleMaxSpots(9);
        env.setJungleMinHexes(2);
        env.setJungleMaxHexes(7);
        env.setJungleHeavyProb(40);
        env.setJungleUltraProb(10);
        env.setFoliageMinSpots(1);
        env.setFoliageHeavyProb(20);
        env.setRoughUltraProb(15);
        env.setRubbleUltraProb(25);
        env.setSnowMaxHexes(6);
        env.setTundraMinSpots(2);
        env.setTundraMaxHexes(8);
        return env;
    }

    private static void assertSameMapGenerator(PlanetEnvironment expected, PlanetEnvironment actual) {
        assertEquals(expected.getPlantedFieldMaxHexes(), actual.getPlantedFieldMaxHexes());
        assertEquals(expected.getForestUltraProb(), actual.getForestUltraProb());
        assertEquals(expected.getJungleMinSpots(), actual.getJungleMinSpots());
        assertEquals(expected.getJungleMaxSpots(), actual.getJungleMaxSpots());
        assertEquals(expected.getJungleMinHexes(), actual.getJungleMinHexes());
        assertEquals(expected.getJungleMaxHexes(), actual.getJungleMaxHexes());
        assertEquals(expected.getJungleHeavyProb(), actual.getJungleHeavyProb());
        assertEquals(expected.getJungleUltraProb(), actual.getJungleUltraProb());
        assertEquals(expected.getFoliageMinSpots(), actual.getFoliageMinSpots());
        assertEquals(expected.getFoliageHeavyProb(), actual.getFoliageHeavyProb());
        assertEquals(expected.getRoughUltraProb(), actual.getRoughUltraProb());
        assertEquals(expected.getRubbleUltraProb(), actual.getRubbleUltraProb());
        assertEquals(expected.getSnowMaxHexes(), actual.getSnowMaxHexes());
        assertEquals(expected.getTundraMinSpots(), actual.getTundraMinSpots());
        assertEquals(expected.getTundraMaxHexes(), actual.getTundraMaxHexes());
    }

    @Test
    void environmentStringRoundTrip() {
        PlanetEnvironment env = jungleEnvironment();
        assertSameMapGenerator(env, new PlanetEnvironment(env.toString()));
    }

    @Test
    void environmentsShareOneTokenizer() {
        // Terrain strings carry several environments back to back on one tokenizer
        PlanetEnvironment first = jungleEnvironment();
        PlanetEnvironment second = new PlanetEnvironment();
        second.setName("Second");
        second.setSnowMinSpots(7);
        StringTokenizer tokens = new StringTokenizer(first.toString() + second.toString(), "$");

        assertSameMapGenerator(first, new PlanetEnvironment(tokens));
        PlanetEnvironment read = new PlanetEnvironment(tokens);
        assertEquals("Second", read.getName());
        assertEquals(7, read.getSnowMinSpots());
        assertFalse(tokens.hasMoreTokens());
    }

    @Test
    void olderEnvironmentStringsLoadWithTheNewSettingsOff() {
        String full = jungleEnvironment().toString();
        String older = full;
        for (int i = 0; i < 22; i++) {
            older = older.substring(0, older.lastIndexOf('$', older.length() - 2) + 1);
        }

        PlanetEnvironment read = new PlanetEnvironment(older);

        assertEquals(4, read.getPlantedFieldMaxHexes());
        assertEquals(0, read.getJungleMinSpots());
        assertEquals(0, read.getTundraMaxHexes());
    }

    @Test
    void environmentBinaryRoundTrip() throws IOException {
        PlanetEnvironment env = jungleEnvironment();
        StringWriter text = new StringWriter();
        BinWriter out = new BinWriter(new PrintWriter(text));
        env.binOut(out);
        out.close();

        PlanetEnvironment read = new PlanetEnvironment();
        read.binIn(new BinReader(new StringReader(text.toString())), null);

        assertSameMapGenerator(env, read);
    }

    @Test
    void mapGeneratorGetsTheNewTerrainTypes() {
        MapSettings settings = MapSettings.getInstance();
        MapGeneratorMapper.apply(settings, jungleEnvironment());

        assertEquals(3, settings.getMinJungleSpots());
        assertEquals(10, settings.getProbUltraJungle());
        assertEquals(1, settings.getMinFoliageSpots());
        assertEquals(20, settings.getProbFoliageHeavy());
        assertEquals(5, settings.getProbUltra());
        assertEquals(15, settings.getProbUltraRough());
        assertEquals(25, settings.getProbUltraRubble());
        assertEquals(2, settings.getMinTundraSpots());
        assertEquals(8, settings.getMaxTundraSize());
    }

    private static AdvancedTerrain stormyTerrain() {
        AdvancedTerrain terrain = new AdvancedTerrain();
        terrain.setDisplayName("Stormy");
        terrain.setGustingRainChance(40);
        terrain.setSnowFlurriesChance(30);
        terrain.setLightningStormChance(20);
        terrain.setBlizzardChance(10);
        terrain.setBlowingSandChance(55);
        terrain.setGlareChance(60);
        terrain.setSolarFlareChance(2);
        terrain.setMinWindStrength(PlanetaryConditionsMapper.WI_LIGHT_GALE);
        terrain.setAtmosphericTaint(PlanetaryConditionsMapper.TAINT_TOXIC_POISON);
        terrain.setBlowingSand(true);
        terrain.setShiftingWindStrength(true);
        return terrain;
    }

    @Test
    void conditionsStringRoundTrip() {
        AdvancedTerrain read = new AdvancedTerrain(stormyTerrain().toStringPlanetaryConditions());

        assertEquals(40, read.getGustingRainChance());
        assertEquals(30, read.getSnowFlurriesChance());
        assertEquals(20, read.getLightningStormChance());
        assertEquals(10, read.getBlizzardChance());
        assertEquals(55, read.getBlowingSandChance());
        assertEquals(60, read.getGlareChance());
        assertEquals(2, read.getSolarFlareChance());
        assertEquals(PlanetaryConditionsMapper.WI_LIGHT_GALE, read.getMinWindStrength());
        assertEquals(PlanetaryConditionsMapper.TAINT_TOXIC_POISON, read.getAtmosphericTaint());
        assertTrue(read.hasBlowingSand());
        assertTrue(read.hasShifitingWindStrength());
    }

    @Test
    void olderConditionsStringsLoadWithDefaults() {
        String full = stormyTerrain().toStringPlanetaryConditions();
        String older = full;
        for (int i = 0; i < 10; i++) {
            older = older.substring(0, older.lastIndexOf('$'));
        }

        AdvancedTerrain read = new AdvancedTerrain(older);

        assertEquals(0, read.getGustingRainChance());
        assertEquals(PlanetaryConditionsMapper.WI_NONE, read.getMinWindStrength());
        assertEquals(PlanetaryConditionsMapper.TAINT_BREATHABLE, read.getAtmosphericTaint());
        assertFalse(read.hasBlowingSand());
        assertTrue(read.hasShifitingWindStrength());
    }

    @Test
    void conditionsBinaryRoundTripAndClone() throws IOException {
        AdvancedTerrain terrain = stormyTerrain();
        StringWriter text = new StringWriter();
        BinWriter out = new BinWriter(new PrintWriter(text));
        terrain.binOut(out);
        out.close();
        AdvancedTerrain read = new AdvancedTerrain();
        read.binIn(new BinReader(new StringReader(text.toString())));

        for (AdvancedTerrain copy : new AdvancedTerrain[] { read, terrain.clone() }) {
            assertEquals(40, copy.getGustingRainChance());
            assertEquals(10, copy.getBlizzardChance());
            assertEquals(2, copy.getSolarFlareChance());
            assertEquals(PlanetaryConditionsMapper.WI_LIGHT_GALE, copy.getMinWindStrength());
            assertEquals(PlanetaryConditionsMapper.TAINT_TOXIC_POISON, copy.getAtmosphericTaint());
        }
    }
}
