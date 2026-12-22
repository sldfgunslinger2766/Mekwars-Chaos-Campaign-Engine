/*
 * MekWars - Copyright (C) 2026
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

import megamek.common.planetaryConditions.Atmosphere;
import megamek.common.planetaryConditions.AtmosphericTaint;
import megamek.common.planetaryConditions.BlowingSand;
import megamek.common.planetaryConditions.EMI;
import megamek.common.planetaryConditions.Fog;
import megamek.common.planetaryConditions.Light;
import megamek.common.planetaryConditions.PlanetaryConditions;
import megamek.common.planetaryConditions.Weather;
import megamek.common.planetaryConditions.Wind;
import megamek.common.planetaryConditions.WindDirection;
import mekwars.common.AdvancedTerrain;

/**
 * MekWars stores planetary conditions as the integer codes MegaMek used up to 0.49 (in planet and
 * terrain data, server configuration and the client/server protocol). MegaMek 0.50+ uses enums.
 * This class keeps the integer codes (same names and values as the former
 * {@code megamek.common.PlanetaryConditions} constants) and converts them to MegaMek's enums where
 * MekWars hands conditions to MegaMek.
 *
 * <p>The mappings are by name, not by enum ordinal: MegaMek added {@link Light#GLARE} and
 * {@link Light#SOLAR_FLARE} in the middle of {@link Light}, so ordinals no longer match the old codes.
 * Wind directions are the exception: they keep the old hex-facing order and are converted by
 * ordinal, exactly as MegaMek converts legacy scenarios ({@link WindDirection#getWindDirection(int)}).
 */
public final class PlanetaryConditionsMapper {

    // Light (former PlanetaryConditions.L_*)
    public static final int L_DAY = 0;
    public static final int L_DUSK = 1;
    public static final int L_FULL_MOON = 2;
    public static final int L_MOONLESS = 3;
    public static final int L_PITCH_BLACK = 4;
    // Newer MegaMek daylight conditions, appended so the older codes keep their meaning
    public static final int L_GLARE = 5;
    public static final int L_SOLAR_FLARE = 6;
    public static final int L_SIZE = 7;

    // Weather (former PlanetaryConditions.WE_*)
    public static final int WE_NONE = 0;
    public static final int WE_LIGHT_RAIN = 1;
    public static final int WE_MOD_RAIN = 2;
    public static final int WE_HEAVY_RAIN = 3;
    public static final int WE_GUSTING_RAIN = 4;
    public static final int WE_DOWNPOUR = 5;
    public static final int WE_LIGHT_SNOW = 6;
    public static final int WE_MOD_SNOW = 7;
    public static final int WE_SNOW_FLURRIES = 8;
    public static final int WE_HEAVY_SNOW = 9;
    public static final int WE_SLEET = 10;
    public static final int WE_ICE_STORM = 11;
    public static final int WE_LIGHT_HAIL = 12;
    public static final int WE_HEAVY_HAIL = 13;
    public static final int WE_LIGHTNING_STORM = 14;
    public static final int WE_SIZE = 15;

    // Wind strength (former PlanetaryConditions.WI_*)
    public static final int WI_NONE = 0;
    public static final int WI_LIGHT_GALE = 1;
    public static final int WI_MOD_GALE = 2;
    public static final int WI_STRONG_GALE = 3;
    public static final int WI_STORM = 4;
    public static final int WI_TORNADO_F13 = 5;
    public static final int WI_TORNADO_F4 = 6;
    public static final int WI_SIZE = 7;

    // Wind direction (former PlanetaryConditions.DIR_*): hex facings 0-5, or random
    public static final int DIR_SIZE = 6;
    public static final int DIR_RANDOM = 6;

    // Atmosphere (former PlanetaryConditions.ATMO_*)
    public static final int ATMO_VACUUM = 0;
    public static final int ATMO_TRACE = 1;
    public static final int ATMO_THIN = 2;
    public static final int ATMO_STANDARD = 3;
    public static final int ATMO_HIGH = 4;
    public static final int ATMO_VHIGH = 5;
    public static final int ATMO_SIZE = 6;

    // Atmospheric taint (advterr.xml atmosphericTaint)
    public static final int TAINT_BREATHABLE = 0;
    public static final int TAINT_TAINTED_CAUSTIC = 1;
    public static final int TAINT_TAINTED_POISON = 2;
    public static final int TAINT_TAINTED_FLAME = 3;
    public static final int TAINT_TOXIC_CAUSTIC = 4;
    public static final int TAINT_TOXIC_POISON = 5;
    public static final int TAINT_TOXIC_FLAME = 6;

    // Fog (former PlanetaryConditions.FOG_*)
    public static final int FOG_NONE = 0;
    public static final int FOG_LIGHT = 1;
    public static final int FOG_HEAVY = 2;
    public static final int FOG_SIZE = 3;

    private static final Light[] LIGHT = {
            Light.DAY, Light.DUSK, Light.FULL_MOON, Light.MOONLESS, Light.PITCH_BLACK, Light.GLARE, Light.SOLAR_FLARE
    };
    private static final Weather[] WEATHER = {
            Weather.CLEAR, Weather.LIGHT_RAIN, Weather.MOD_RAIN, Weather.HEAVY_RAIN, Weather.GUSTING_RAIN,
            Weather.DOWNPOUR, Weather.LIGHT_SNOW, Weather.MOD_SNOW, Weather.SNOW_FLURRIES, Weather.HEAVY_SNOW,
            Weather.SLEET, Weather.ICE_STORM, Weather.LIGHT_HAIL, Weather.HEAVY_HAIL, Weather.LIGHTNING_STORM
    };
    private static final Wind[] WIND = {
            Wind.CALM, Wind.LIGHT_GALE, Wind.MOD_GALE, Wind.STRONG_GALE, Wind.STORM,
            Wind.TORNADO_F1_TO_F3, Wind.TORNADO_F4
    };
    private static final Atmosphere[] ATMOSPHERE = {
            Atmosphere.VACUUM, Atmosphere.TRACE, Atmosphere.THIN, Atmosphere.STANDARD, Atmosphere.HIGH,
            Atmosphere.VERY_HIGH
    };
    private static final AtmosphericTaint[] TAINT = {
            AtmosphericTaint.BREATHABLE, AtmosphericTaint.TAINTED_CAUSTIC, AtmosphericTaint.TAINTED_POISON,
            AtmosphericTaint.TAINTED_FLAME, AtmosphericTaint.TOXIC_CAUSTIC, AtmosphericTaint.TOXIC_POISON,
            AtmosphericTaint.TOXIC_FLAME
    };

    private static final Fog[] FOG = {
            Fog.FOG_NONE, Fog.FOG_LIGHT, Fog.FOG_HEAVY
    };

    private PlanetaryConditionsMapper() {
    }

    private static <T> T lookup(T[] table, int code, T fallback) {
        return (code >= 0 && code < table.length) ? table[code] : fallback;
    }

    private static <T> int indexOf(T[] table, T value, int fallback) {
        for (int i = 0; i < table.length; i++) {
            if (table[i] == value) {
                return i;
            }
        }
        return fallback;
    }

    public static Light toLight(int code) {
        return lookup(LIGHT, code, Light.DAY);
    }

    public static Weather toWeather(int code) {
        return lookup(WEATHER, code, Weather.CLEAR);
    }

    public static Wind toWind(int code) {
        return lookup(WIND, code, Wind.CALM);
    }

    public static Atmosphere toAtmosphere(int code) {
        return lookup(ATMOSPHERE, code, Atmosphere.STANDARD);
    }

    public static Fog toFog(int code) {
        return lookup(FOG, code, Fog.FOG_NONE);
    }

    public static WindDirection toWindDirection(int code) {
        if (code < 0 || code >= DIR_SIZE) {
            return WindDirection.RANDOM;
        }
        return WindDirection.getWindDirection(code);
    }

    public static EMI toEMI(boolean emi) {
        return emi ? EMI.EMI : EMI.EMI_NONE;
    }

    /** MegaMek 0.51 lights that have no MekWars code (glare, solar flare) are reported as daylight. */
    public static int fromLight(Light light) {
        return indexOf(LIGHT, light, L_DAY);
    }

    public static int fromWeather(Weather weather) {
        return indexOf(WEATHER, weather, WE_NONE);
    }

    public static int fromWind(Wind wind) {
        return indexOf(WIND, wind, WI_NONE);
    }

    public static int fromAtmosphere(Atmosphere atmosphere) {
        return indexOf(ATMOSPHERE, atmosphere, ATMO_STANDARD);
    }

    public static int fromFog(Fog fog) {
        return indexOf(FOG, fog, FOG_NONE);
    }

    public static String getLightDisplayableName(int code) {
        return toLight(code).toString();
    }

    public static String getWeatherDisplayableName(int code) {
        return toWeather(code).toString();
    }

    public static String getWindDisplayableName(int code) {
        return toWind(code).toString();
    }

    public static String getAtmosphereDisplayableName(int code) {
        return toAtmosphere(code).toString();
    }

    public static String getFogDisplayableName(int code) {
        return toFog(code).toString();
    }

    public static String getWindDirDisplayableName(int code) {
        return toWindDirection(code).toString();
    }

    /**
     * Builds MegaMek planetary conditions from a MekWars terrain definition (what a host sends to
     * MegaMek before a game).
     */
    public static PlanetaryConditions toPlanetaryConditions(AdvancedTerrain terrain) {
        PlanetaryConditions conditions = new PlanetaryConditions();
        conditions.setGravity((float) terrain.getGravity());
        conditions.setTemperature(terrain.getTemperature());
        conditions.setAtmosphere(toAtmosphere(terrain.getAtmosphere()));
        conditions.setEMI(toEMI(terrain.hasEMI()));
        conditions.setFog(toFog(terrain.getFog()));
        conditions.setLight(toLight(terrain.getLightConditions()));
        conditions.setShiftingWindDirection(terrain.hasShifitingWindDirection());
        conditions.setShiftingWindStrength(terrain.hasShifitingWindStrength());
        conditions.setTerrainAffected(terrain.isTerrainAffected());
        conditions.setWeather(toWeather(terrain.getWeatherConditions()));
        conditions.setWindDirection(toWindDirection(terrain.getWindDirection()));
        conditions.setWind(toWind(terrain.getWindStrength()));
        conditions.setWindMin(toWind(terrain.getMinWindStrength()));
        conditions.setWindMax(toWind(terrain.getMaxWindStrength()));
        conditions.setBlowingSand(terrain.hasBlowingSand() ? BlowingSand.BLOWING_SAND : BlowingSand.BLOWING_SAND_NONE);
        conditions.setAtmosphericTaint(toAtmosphericTaint(terrain.getAtmosphericTaint()));
        return conditions;
    }

    public static AtmosphericTaint toAtmosphericTaint(int code) {
        return lookup(TAINT, code, AtmosphericTaint.BREATHABLE);
    }

    /** Whether a light code is a night (full moon, moonless or pitch black); glare and solar flare are day. */
    public static boolean isNight(int light) {
        return light == L_FULL_MOON || light == L_MOONLESS || light == L_PITCH_BLACK;
    }

    /**
     * Makes rolled battle conditions consistent the way MegaMek's own conditions dialog does: storms
     * that bring their own wind (gusting rain: strong gale; snow flurries, ice storm, lightning storm:
     * moderate gale) fix the wind and stop it shifting in strength; a blizzard is heavy snow in at least
     * a strong gale; the wind stays within the terrain's minimum and maximum; and without enough air
     * (vacuum or trace atmosphere) there is no weather, wind, fog, blowing sand or taint.
     */
    public static void applyWeatherRules(AdvancedTerrain terrain) {
        if (terrain.getAtmosphere() <= ATMO_TRACE) {
            terrain.setWeatherConditions(WE_NONE);
            terrain.setWindStrength(WI_NONE);
            terrain.setFog(FOG_NONE);
            terrain.setBlowingSand(false);
            terrain.setAtmosphericTaint(TAINT_BREATHABLE);
            terrain.setShiftingWindDirection(false);
            terrain.setShiftingWindStrength(false);
            return;
        }

        int min = Math.max(WI_NONE, Math.min(terrain.getMinWindStrength(), WI_SIZE - 1));
        int max = Math.max(min, Math.min(terrain.getMaxWindStrength(), WI_SIZE - 1));
        terrain.setWindStrength(Math.max(min, Math.min(terrain.getWindStrength(), max)));

        int stormWind = switch (terrain.getWeatherConditions()) {
            case WE_GUSTING_RAIN -> WI_STRONG_GALE;
            case WE_SNOW_FLURRIES, WE_ICE_STORM, WE_LIGHTNING_STORM -> WI_MOD_GALE;
            default -> -1;
        };
        if (stormWind >= 0) {
            terrain.setWindStrength(stormWind);
            terrain.setShiftingWindStrength(false);
            terrain.setMaxWindStrength(Math.max(terrain.getMaxWindStrength(), stormWind));
        }
    }

    /** Display names of all atmosphere codes, in code order (former PlanetaryConditions.atmoNames). */
    public static String[] atmosphereNames() {
        String[] names = new String[ATMOSPHERE.length];
        for (int i = 0; i < ATMOSPHERE.length; i++) {
            names[i] = ATMOSPHERE[i].toString();
        }
        return names;
    }
}
