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

package mekwars.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import megamek.common.planetaryConditions.Atmosphere;
import megamek.common.planetaryConditions.AtmosphericTaint;
import megamek.common.planetaryConditions.PlanetaryConditions;
import megamek.common.planetaryConditions.Fog;
import megamek.common.planetaryConditions.Light;
import megamek.common.planetaryConditions.Weather;
import megamek.common.planetaryConditions.Wind;
import mekwars.common.AdvancedTerrain;
import org.junit.jupiter.api.Test;

class PlanetaryConditionsMapperTest {

    @Test
    void lightMapsByNameNotOrdinal() {
        // MegaMek inserted GLARE and SOLAR_FLARE, so old code 1 (dusk) is no longer ordinal 1.
        assertEquals(Light.DAY, PlanetaryConditionsMapper.toLight(PlanetaryConditionsMapper.L_DAY));
        assertEquals(Light.DUSK, PlanetaryConditionsMapper.toLight(PlanetaryConditionsMapper.L_DUSK));
        assertEquals(Light.PITCH_BLACK, PlanetaryConditionsMapper.toLight(PlanetaryConditionsMapper.L_PITCH_BLACK));
    }

    @Test
    void allCodesRoundTrip() {
        for (int code = 0; code < PlanetaryConditionsMapper.L_SIZE; code++) {
            assertEquals(code, PlanetaryConditionsMapper.fromLight(PlanetaryConditionsMapper.toLight(code)));
        }
        for (int code = 0; code < PlanetaryConditionsMapper.WE_SIZE; code++) {
            assertEquals(code, PlanetaryConditionsMapper.fromWeather(PlanetaryConditionsMapper.toWeather(code)));
        }
        for (int code = 0; code < PlanetaryConditionsMapper.WI_SIZE; code++) {
            assertEquals(code, PlanetaryConditionsMapper.fromWind(PlanetaryConditionsMapper.toWind(code)));
        }
        for (int code = 0; code < PlanetaryConditionsMapper.ATMO_SIZE; code++) {
            assertEquals(code, PlanetaryConditionsMapper.fromAtmosphere(PlanetaryConditionsMapper.toAtmosphere(code)));
        }
        for (int code = 0; code < PlanetaryConditionsMapper.FOG_SIZE; code++) {
            assertEquals(code, PlanetaryConditionsMapper.fromFog(PlanetaryConditionsMapper.toFog(code)));
        }
    }

    @Test
    void sampleValues() {
        assertEquals(Weather.SLEET, PlanetaryConditionsMapper.toWeather(PlanetaryConditionsMapper.WE_SLEET));
        assertEquals(Wind.CALM, PlanetaryConditionsMapper.toWind(0));
        assertEquals(Atmosphere.STANDARD, PlanetaryConditionsMapper.toAtmosphere(PlanetaryConditionsMapper.ATMO_STANDARD));
        assertEquals(Fog.FOG_NONE, PlanetaryConditionsMapper.toFog(PlanetaryConditionsMapper.FOG_NONE));
    }

    @Test
    void glareAndSolarFlareAreDaylight() {
        assertEquals(Light.GLARE, PlanetaryConditionsMapper.toLight(PlanetaryConditionsMapper.L_GLARE));
        assertEquals(Light.SOLAR_FLARE, PlanetaryConditionsMapper.toLight(PlanetaryConditionsMapper.L_SOLAR_FLARE));
        assertFalse(PlanetaryConditionsMapper.isNight(PlanetaryConditionsMapper.L_GLARE));
        assertFalse(PlanetaryConditionsMapper.isNight(PlanetaryConditionsMapper.L_SOLAR_FLARE));
        assertFalse(PlanetaryConditionsMapper.isNight(PlanetaryConditionsMapper.L_DUSK));
        assertTrue(PlanetaryConditionsMapper.isNight(PlanetaryConditionsMapper.L_MOONLESS));
    }

    @Test
    void stormsBringTheirOwnWind() {
        AdvancedTerrain terrain = new AdvancedTerrain();
        terrain.setWeatherConditions(PlanetaryConditionsMapper.WE_GUSTING_RAIN);
        terrain.setMaxWindStrength(PlanetaryConditionsMapper.WI_LIGHT_GALE);
        terrain.setShiftingWindStrength(true);

        PlanetaryConditionsMapper.applyWeatherRules(terrain);

        assertEquals(PlanetaryConditionsMapper.WI_STRONG_GALE, terrain.getWindStrength());
        assertEquals(PlanetaryConditionsMapper.WI_STRONG_GALE, terrain.getMaxWindStrength());
        assertFalse(terrain.hasShifitingWindStrength());

        terrain.setWeatherConditions(PlanetaryConditionsMapper.WE_LIGHTNING_STORM);
        PlanetaryConditionsMapper.applyWeatherRules(terrain);
        assertEquals(PlanetaryConditionsMapper.WI_MOD_GALE, terrain.getWindStrength());
    }

    @Test
    void windStaysWithinTheTerrainLimits() {
        AdvancedTerrain terrain = new AdvancedTerrain();
        terrain.setMinWindStrength(PlanetaryConditionsMapper.WI_LIGHT_GALE);
        terrain.setMaxWindStrength(PlanetaryConditionsMapper.WI_STRONG_GALE);

        terrain.setWindStrength(PlanetaryConditionsMapper.WI_NONE);
        PlanetaryConditionsMapper.applyWeatherRules(terrain);
        assertEquals(PlanetaryConditionsMapper.WI_LIGHT_GALE, terrain.getWindStrength());

        terrain.setWindStrength(PlanetaryConditionsMapper.WI_TORNADO_F4);
        PlanetaryConditionsMapper.applyWeatherRules(terrain);
        assertEquals(PlanetaryConditionsMapper.WI_STRONG_GALE, terrain.getWindStrength());
    }

    @Test
    void nothingBlowsInAVacuum() {
        AdvancedTerrain terrain = new AdvancedTerrain();
        terrain.setAtmosphere(PlanetaryConditionsMapper.ATMO_VACUUM);
        terrain.setWeatherConditions(PlanetaryConditionsMapper.WE_SNOW_FLURRIES);
        terrain.setWindStrength(PlanetaryConditionsMapper.WI_STORM);
        terrain.setBlowingSand(true);
        terrain.setAtmosphericTaint(PlanetaryConditionsMapper.TAINT_TOXIC_FLAME);
        terrain.setShiftingWindDirection(true);

        PlanetaryConditionsMapper.applyWeatherRules(terrain);

        assertEquals(PlanetaryConditionsMapper.WE_NONE, terrain.getWeatherConditions());
        assertEquals(PlanetaryConditionsMapper.WI_NONE, terrain.getWindStrength());
        assertFalse(terrain.hasBlowingSand());
        assertEquals(PlanetaryConditionsMapper.TAINT_BREATHABLE, terrain.getAtmosphericTaint());
        assertFalse(terrain.hasShifitingWindDirection());
    }

    @Test
    void newConditionsReachMegaMek() {
        AdvancedTerrain terrain = new AdvancedTerrain();
        terrain.setLightConditions(PlanetaryConditionsMapper.L_SOLAR_FLARE);
        terrain.setWeatherConditions(PlanetaryConditionsMapper.WE_SNOW_FLURRIES);
        terrain.setBlowingSand(true);
        terrain.setAtmosphericTaint(PlanetaryConditionsMapper.TAINT_TAINTED_CAUSTIC);
        terrain.setMinWindStrength(PlanetaryConditionsMapper.WI_LIGHT_GALE);

        PlanetaryConditions conditions = PlanetaryConditionsMapper.toPlanetaryConditions(terrain);

        assertEquals(Light.SOLAR_FLARE, conditions.getLight());
        assertEquals(Weather.SNOW_FLURRIES, conditions.getWeather());
        assertTrue(conditions.isBlowingSand());
        assertEquals(AtmosphericTaint.TAINTED_CAUSTIC, conditions.getAtmosphericTaint());
        assertEquals(Wind.LIGHT_GALE, conditions.getWindMin());
        assertTrue(conditions.getWindDirection().isRandomWindDirection());
    }
}
