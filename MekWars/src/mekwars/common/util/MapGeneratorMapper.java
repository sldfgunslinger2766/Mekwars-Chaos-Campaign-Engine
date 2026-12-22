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

import megamek.common.loaders.MapSettings;
import mekwars.common.PlanetEnvironment;

/**
 * Converts a MekWars terrain.xml environment ({@link PlanetEnvironment}) into MegaMek's random map
 * generator settings ({@link MapSettings}).
 */
public final class MapGeneratorMapper {

    private MapGeneratorMapper() {
    }

    /**
     * Copies a terrain.xml environment into MegaMek's random map generator settings, including
     * MegaMek's newer terrain types (jungle, foliage, snow, tundra) and ultra-dense forest, jungle,
     * rough and rubble. Settings left at 0 in terrain.xml stay off.
     */
    public static void apply(MapSettings settings, PlanetEnvironment env) {
        settings.setElevationParams(env.getHillyness(), env.getHillElevationRange(), env.getHillInvertProb());
        settings.setWaterParams(env.getWaterMinSpots(), env.getWaterMaxSpots(), env.getWaterMinHexes(),
              env.getWaterMaxHexes(), env.getWaterDeepProb());
        settings.setForestParams(env.getForestMinSpots(), env.getForestMaxSpots(), env.getForestMinHexes(),
              env.getForestMaxHexes(), env.getForestHeavyProb(), env.getForestUltraProb());
        settings.setJungleParams(env.getJungleMinSpots(), env.getJungleMaxSpots(), env.getJungleMinHexes(),
              env.getJungleMaxHexes(), env.getJungleHeavyProb(), env.getJungleUltraProb());
        settings.setFoliageParams(env.getFoliageMinSpots(), env.getFoliageMaxSpots(), env.getFoliageMinHexes(),
              env.getFoliageMaxHexes(), env.getFoliageHeavyProb());
        settings.setRoughParams(env.getRoughMinSpots(), env.getRoughMaxSpots(), env.getRoughMinHexes(),
              env.getRoughMaxHexes(), env.getRoughUltraProb());
        settings.setSwampParams(env.getSwampMinSpots(), env.getSwampMaxSpots(), env.getSwampMinHexes(),
              env.getSwampMaxHexes());
        settings.setPavementParams(env.getPavementMinSpots(), env.getPavementMaxSpots(), env.getPavementMinHexes(),
              env.getPavementMaxHexes());
        settings.setIceParams(env.getIceMinSpots(), env.getIceMaxSpots(), env.getIceMinHexes(), env.getIceMaxHexes());
        settings.setSnowParams(env.getSnowMinSpots(), env.getSnowMaxSpots(), env.getSnowMinHexes(),
              env.getSnowMaxHexes());
        settings.setTundraParams(env.getTundraMinSpots(), env.getTundraMaxSpots(), env.getTundraMinHexes(),
              env.getTundraMaxHexes());
        settings.setRubbleParams(env.getRubbleMinSpots(), env.getRubbleMaxSpots(), env.getRubbleMinHexes(),
              env.getRubbleMaxHexes(), env.getRubbleUltraProb());
        settings.setFortifiedParams(env.getFortifiedMinSpots(), env.getFortifiedMaxSpots(),
              env.getFortifiedMinHexes(), env.getFortifiedMaxHexes());
        settings.setSandParams(env.getSandMinSpots(), env.getSandMaxSpots(), env.getSandMinHexes(),
              env.getSandMaxHexes());
        settings.setPlantedFieldParams(env.getPlantedFieldMinSpots(), env.getPlantedFieldMaxSpots(),
              env.getPlantedFieldMinHexes(), env.getPlantedFieldMaxHexes());
        settings.setSpecialFX(env.getFxMod(), env.getProbForestFire(), env.getProbFreeze(), env.getProbFlood(),
              env.getProbDrought());
        settings.setRiverParam(env.getRiverProb());
        settings.setCliffParam(env.getCliffProb());
        settings.setRoadParam(env.getRoadProb());
        settings.setCraterParam(env.getCraterProb(), env.getCraterMinNum(), env.getCraterMaxNum(),
              env.getCraterMinRadius(), env.getCraterMaxRadius());
        settings.setAlgorithmToUse(env.getAlgorithm());
        settings.setInvertNegativeTerrain(env.getInvertNegativeTerrain());
        settings.setMountainParams(env.getMountPeaks(), env.getMountWidthMin(), env.getMountWidthMax(),
              env.getMountHeightMin(), env.getMountHeightMax(), env.getMountStyle());
    }
}
