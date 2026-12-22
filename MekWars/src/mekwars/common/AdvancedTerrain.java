/*
 * MekWars - Copyright (C) 2004 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
 * Original author Helge Richter (McWizard)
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

import mekwars.common.util.PlanetaryConditionsMapper;
import java.io.IOException;
import java.util.StringTokenizer;

import mekwars.common.util.BinReader;
import mekwars.common.util.BinWriter;
import mekwars.common.util.TokenReader;

/**
 * Advanced Environment for planets.
 * 
 * @@author Torren (Jason Tighe) allows So's to set up each individual terrain on a planet.
 */

final public class AdvancedTerrain {

    private String displayName = "none";
    private int id = 0;
    private String Name = "none";
    
    private int lowTemp = 25;
    private int highTemp = 25;
    private double gravity = 1.0;
    private boolean vacuum = false;
    private int duskChance = 0;
    private int fullMoonChance = 0;
    private int moonlessChance = 0;
    private int pitchBlackChance = 0;
    private int nightTempMod = 0;
    private int minVisibility = 100;
    private int maxVisibility = 100;
    private int atmosphere = PlanetaryConditionsMapper.ATMO_STANDARD;

    private int lightRainfallChance = 0;
    private int moderateRainfallChance = 0;
    private int heavyRainfallChance = 0;
    private int downPourChance = 0;

    private int lightSnowfallChance = 0;
    private int moderateSnowfallChance = 0;
    private int heavySnowfallChance = 0;
    private int sleetChance = 0;
    private int iceStormChance = 0;
    private int lightHailChance = 0;
    private int heavyHailChance = 0;

    private int lightWindsChance = 0;
    private int moderateWindsChance = 0;
    private int strongWindsChance = 0;
    private int stormWindsChance = 0;
    private int tornadoF13WindsChance = 0;
    private int tornadoF4WindsChance = 0;

    private int lightFogChance = 0;
    private int heavyFogChance = 0;

    private int emiChance = 0;

    // Newer MegaMek conditions (chances in tenths of a percent, like the ones above)
    private int gustingRainChance = 0;
    private int snowFlurriesChance = 0;
    private int lightningStormChance = 0;
    private int blizzardChance = 0;
    private int blowingSandChance = 0;
    private int glareChance = 0;
    private int solarFlareChance = 0;
    /** Weakest wind a battle may have; shifting wind strength never drops below it. */
    private int minWindStrength = PlanetaryConditionsMapper.WI_NONE;
    /** AtmosphericTaint code, see PlanetaryConditionsMapper.TAINT_*. */
    private int atmosphericTaint = PlanetaryConditionsMapper.TAINT_BREATHABLE;
    /** Rolled for a battle: blowing sand. */
    private boolean blowingSand = false;

    // MegaMek Planetary Conditions
    // set up the specific conditions
    private int lightConditions = PlanetaryConditionsMapper.L_DAY;
    private int weatherConditions = PlanetaryConditionsMapper.WE_NONE;
    private int windStrength = PlanetaryConditionsMapper.WI_NONE;
    private int windDirection = PlanetaryConditionsMapper.DIR_RANDOM; // advterr.xml windDir 0-5 fixes it
    private int maxWindStrength = PlanetaryConditionsMapper.WI_TORNADO_F4;
    private boolean shiftWindDirection = false;
    private boolean shiftWindStrength = false;
    private int fog = PlanetaryConditionsMapper.FOG_NONE;
    private int temperature = 25;
    private boolean emi = false;
    private boolean terrainAffected = true;

    @Override
    public String toString() {
        String result = "";
        result = "$";

        if (displayName.trim().length() < 1) {
            result += "Terrain";
        } else {
            result += displayName;
        }

        result += "$";
        result += lowTemp;
        result += "$";
        result += highTemp;
        result += "$";
        result += gravity;
        result += "$";
        result += vacuum;
        result += "$";
        result += fullMoonChance;
        result += "$";
        result += nightTempMod;
        result += "$";
        result += minVisibility;
        result += "$";
        result += maxVisibility;
        result += "$";
        result += moderateRainfallChance;
        result += "$";
        result += moderateSnowfallChance;
        result += "$";
        result += heavySnowfallChance;
        result += "$";
        result += lightRainfallChance;
        result += "$";
        result += heavyRainfallChance;
        result += "$";
        result += moderateWindsChance;
        result += "$";
        result += strongWindsChance;
        result += "$";
        result += downPourChance;
        result += "$";
        result += lightSnowfallChance;
        result += "$";
        result += sleetChance;
        result += "$";
        result += iceStormChance;
        result += "$";
        result += lightHailChance;
        result += "$";
        result += heavyHailChance;
        result += "$";
        result += stormWindsChance;
        result += "$";
        result += tornadoF13WindsChance;
        result += "$";
        result += tornadoF4WindsChance;
        result += "$";
        result += atmosphere;
        result += "$";
        result += lightFogChance;
        result += "$";
        result += heavyFogChance;
        result += "$";
        result += duskChance;
        result += "$";
        result += moonlessChance;
        result += "$";
        result += pitchBlackChance;
        result += "$";
        result += emiChance;
        result += "$";
        result += lightWindsChance;

        return result;
    }

    public void binIn(BinReader in) throws IOException {
        displayName = in.readLine("displayName");
        Name = displayName;
        lowTemp = in.readInt("lowTemp");
        highTemp = in.readInt("highTemp");
        gravity = in.readDouble("gravity");
        vacuum = in.readBoolean("vacuum");
        fullMoonChance = in.readInt("nightChance");
        nightTempMod = in.readInt("nightTempMod");
        minVisibility = in.readInt("minvisibility");
        maxVisibility = in.readInt("maxvisibility");
        moderateRainfallChance = in.readInt("moderateRainfallChance");
        moderateSnowfallChance = in.readInt("moderateSnowfallChance");
        heavySnowfallChance = in.readInt("heavySnowfallChance");
        lightRainfallChance = in.readInt("lightRainfallChance");
        heavyRainfallChance = in.readInt("heavyRainfallChance");
        lightWindsChance = in.readInt("lightWindsChance");
        moderateWindsChance = in.readInt("moderateWindsChance");
        strongWindsChance = in.readInt("strongWindsChance");
        downPourChance = in.readInt("downPourChance");
        lightSnowfallChance = in.readInt("lightSnowfallChance");
        sleetChance = in.readInt("sleetChance");
        iceStormChance = in.readInt("iceStormChance");
        lightHailChance = in.readInt("lightHailChance");
        heavyHailChance = in.readInt("heavyHailChance");
        stormWindsChance = in.readInt("stormWindsChance");
        tornadoF13WindsChance = in.readInt("tornadoF13WindsChance");
        tornadoF4WindsChance = in.readInt("tornadoF4WindsChance");
        atmosphere = in.readInt("atmosphere");
        lightFogChance = in.readInt("lightFogChance");
        heavyFogChance = in.readInt("heavyFogChance");
        duskChance = in.readInt("duskChance");
        moonlessChance = in.readInt("moonlessChance");
        pitchBlackChance = in.readInt("pitchBlackChance");
        emiChance = in.readInt("emiChance");
        gustingRainChance = in.readInt("gustingRainChance");
        snowFlurriesChance = in.readInt("snowFlurriesChance");
        lightningStormChance = in.readInt("lightningStormChance");
        blizzardChance = in.readInt("blizzardChance");
        blowingSandChance = in.readInt("blowingSandChance");
        glareChance = in.readInt("glareChance");
        solarFlareChance = in.readInt("solarFlareChance");
        minWindStrength = in.readInt("minWindStrength");
        atmosphericTaint = in.readInt("atmosphericTaint");
    }

    public void binOut(BinWriter out) throws IOException {

        out.println(displayName, "displayName");
        out.println(lowTemp, "lowTemp");
        out.println(highTemp, "highTemp");
        out.println(gravity, "gravity");
        out.println(vacuum, "vacuum");
        out.println(fullMoonChance, "nightChance");
        out.println(nightTempMod, "nightTempMod");
        out.println(minVisibility, "minvisibility");
        out.println(maxVisibility, "maxvisibility");
        out.println(moderateRainfallChance, "moderateRainfallChance");
        out.println(moderateSnowfallChance, "moderateSnowfallChance");
        out.println(heavySnowfallChance, "heavySnowfallChance");
        out.println(lightRainfallChance, "lightRainfallChance");
        out.println(heavyRainfallChance, "heavyRainfallChance");
        out.println(lightWindsChance, "lightWindsChance");
        out.println(moderateWindsChance, "moderateWindsChance");
        out.println(strongWindsChance, "strongWindsChance");
        out.println(downPourChance, "downPourChance");
        out.println(lightSnowfallChance, "lightSnowfallChance");
        out.println(sleetChance, "sleetChance");
        out.println(iceStormChance, "iceStormChance");
        out.println(lightHailChance, "lightHailChance");
        out.println(heavyHailChance, "heavyHailChance");
        out.println(stormWindsChance, "stormWindsChance");
        out.println(tornadoF13WindsChance, "tornadoF13WindsChance");
        out.println(tornadoF4WindsChance, "tornadoF4WindsChance");
        out.println(atmosphere, "atmosphere");
        out.println(lightFogChance, "lightFogChance");
        out.println(heavyFogChance, "heavyFogChance");
        out.println(duskChance, "duskChance");
        out.println(moonlessChance, "moonlessChance");
        out.println(pitchBlackChance, "pitchBlackChance");
        out.println(emiChance, "emiChance");
        out.println(gustingRainChance, "gustingRainChance");
        out.println(snowFlurriesChance, "snowFlurriesChance");
        out.println(lightningStormChance, "lightningStormChance");
        out.println(blizzardChance, "blizzardChance");
        out.println(blowingSandChance, "blowingSandChance");
        out.println(glareChance, "glareChance");
        out.println(solarFlareChance, "solarFlareChance");
        out.println(minWindStrength, "minWindStrength");
        out.println(atmosphericTaint, "atmosphericTaint");
    }

    public AdvancedTerrain(String s) {
        StringTokenizer command = new StringTokenizer(s, "$");

        setDisplayName(TokenReader.readString(command));
        setLowTemp(TokenReader.readInt(command));
        setHighTemp(TokenReader.readInt(command));
        setGravity(TokenReader.readDouble(command));
        setVacuum(TokenReader.readBoolean(command));
        setNightChance(TokenReader.readInt(command));
        setNightTempMod(TokenReader.readInt(command));
        setMinVisibility(TokenReader.readInt(command));
        setMaxVisibility(TokenReader.readInt(command));
        setModerateRainFallChance(TokenReader.readInt(command));
        setModerateSnowFallChance(TokenReader.readInt(command));
        setHeavySnowfallChance(TokenReader.readInt(command));
        setLightRainfallChance(TokenReader.readInt(command));
        setHeavyRainfallChance(TokenReader.readInt(command));
        setModerateWindsChance(TokenReader.readInt(command));
        setStrongWindsChance(TokenReader.readInt(command));
        setDownPourChance(TokenReader.readInt(command));
        setLightSnowfallChance(TokenReader.readInt(command));
        setSleetChance(TokenReader.readInt(command));
        setIceStormChance(TokenReader.readInt(command));
        setLightHailChance(TokenReader.readInt(command));
        setHeavyHailChance(TokenReader.readInt(command));
        setStormWindsChance(TokenReader.readInt(command));
        setTornadoF13WindChance(TokenReader.readInt(command));
        setTornadoF4WindsChance(TokenReader.readInt(command));
        setAtmosphere(TokenReader.readInt(command));
        setLightFogChance(TokenReader.readInt(command));
        setHeavyfogChance(TokenReader.readInt(command));
        setDuskChance(TokenReader.readInt(command));
        setMoonLessNightChance(TokenReader.readInt(command));
        setPitchBlackNightChance(TokenReader.readInt(command));
        setEMIChance(TokenReader.readInt(command));
        setLightWindChance(TokenReader.readInt(command));

        // MegaMek Planetary Conditions this should always be last
        setLightConditions(TokenReader.readInt(command));
        setWeatherConditions(TokenReader.readInt(command));
        setWindStrength(TokenReader.readInt(command));
        setWindDirection(TokenReader.readInt(command));
        setShiftingWindDirection(TokenReader.readBoolean(command));
        setShiftingWindStrength(TokenReader.readBoolean(command));
        setFog(TokenReader.readInt(command));
        setTemperature(TokenReader.readInt(command));
        setEMI(TokenReader.readBoolean(command));
        setTerrainAffected(TokenReader.readBoolean(command));
        setMaxWindStrength(TokenReader.readInt(command));

        // Newer MegaMek conditions; strings from older versions end before them (readInt gives -1)
        setGustingRainChance(Math.max(0, TokenReader.readInt(command)));
        setSnowFlurriesChance(Math.max(0, TokenReader.readInt(command)));
        setLightningStormChance(Math.max(0, TokenReader.readInt(command)));
        setBlizzardChance(Math.max(0, TokenReader.readInt(command)));
        setBlowingSandChance(Math.max(0, TokenReader.readInt(command)));
        setGlareChance(Math.max(0, TokenReader.readInt(command)));
        setSolarFlareChance(Math.max(0, TokenReader.readInt(command)));
        setMinWindStrength(Math.max(0, TokenReader.readInt(command)));
        setAtmosphericTaint(Math.max(0, TokenReader.readInt(command)));
        setBlowingSand(TokenReader.readBoolean(command));

    }

    public AdvancedTerrain() {
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String name) {
        displayName = name;
        Name = name; 
    }


    @Deprecated
    public boolean isVacuum() {
        return vacuum;
    }

    @Deprecated
    public void setVacuum(boolean vacuum) {
        this.vacuum = vacuum;        	
    }


    public int getLowTemp() {
        return lowTemp;
    }

    public void setLowTemp(int temp) {
        lowTemp = temp;
    }

    public int getHighTemp() {
        return highTemp;
    }

    public void setHighTemp(int temp) {
        highTemp = temp;
    }

    public double getGravity() {
        return gravity;
    }

    public void setGravity(double grav) {
        gravity = grav;
    }

    public int getDuskChance() {
        return duskChance;
    }

    public void setDuskChance(int chance) {
        duskChance = chance;
    }

    public int getNightChance() {
        return fullMoonChance;
    }

    public void setNightChance(int chance) {
        fullMoonChance = chance;
    }

    public int getMoonLessNightChance() {
        return moonlessChance;
    }

    public void setMoonLessNightChance(int chance) {
        moonlessChance = chance;
    }

    public int getPitchBlackNightChance() {
        return pitchBlackChance;
    }

    public void setPitchBlackNightChance(int chance) {
        pitchBlackChance = chance;
    }

    public int getNightTempMod() {
        return nightTempMod;
    }

    public void setNightTempMod(int mod) {
        nightTempMod = mod;
    }

    @Deprecated
    public int getMinVisibility() {
        return minVisibility;
    }

    @Deprecated
    public int getMaxVisibility() {
        return maxVisibility;
    }

    @Deprecated
    public void setMinVisibility(int minVisibility) {
        this.minVisibility = minVisibility;
    }

    @Deprecated
    public void setMaxVisibility(int maxVisibility) {
        this.maxVisibility = maxVisibility;
    }

    public void setModerateSnowFallChance(int chance) {
        moderateSnowfallChance = chance;
    }

    public int getModerateSnowFallChance() {
        return moderateSnowfallChance;
    }

    public void setModerateRainFallChance(int chance) {
        moderateRainfallChance = chance;
    }

    public int getModerateRainFallChance() {
        return moderateRainfallChance;
    }

    public void setHeavySnowfallChance(int chance) {
        heavySnowfallChance = chance;
    }

    public int getHeavySnowfallChance() {
        return heavySnowfallChance;
    }

    public void setLightRainfallChance(int chance) {
        lightRainfallChance = chance;
    }

    public int getLightRainfallChance() {
        return lightRainfallChance;
    }

    public void setHeavyRainfallChance(int chance) {
        heavyRainfallChance = chance;
    }

    public int getHeavyRainfallChance() {
        return heavyRainfallChance;
    }

    public void setModerateWindsChance(int chance) {
        moderateWindsChance = chance;
    }

    public int getModerateWindsChance() {
        return moderateWindsChance;
    }

    public void setStrongWindsChance(int chance) {
        strongWindsChance = chance;
    }

    public int getStrongWindsChance() {
        return strongWindsChance;
    }

    public void setStormWindsChance(int chance) {
        stormWindsChance = chance;
    }

    public int getStormWindsChance() {
        return stormWindsChance;
    }

    public void setLightWindChance(int chance) {
        lightWindsChance = chance;
    }

    public int getLightWindsChance() {
        return lightWindsChance;
    }

    public void setTornadoF13WindChance(int chance) {
        tornadoF13WindsChance = chance;
    }

    public int getTornadoF13WindsChance() {
        return tornadoF13WindsChance;
    }

    public void setTornadoF4WindsChance(int chance) {
        tornadoF4WindsChance = chance;
    }

    public int getTornadoF4WindsChance() {
        return tornadoF4WindsChance;
    }

    public void setDownPourChance(int chance) {
        downPourChance = chance;
    }

    public int getDownPourChance() {
        return downPourChance;
    }

    public void setLightSnowfallChance(int chance) {
        lightSnowfallChance = chance;
    }

    public int getLightSnowfallChance() {
        return lightSnowfallChance;
    }

    public void setSleetChance(int chance) {
        sleetChance = chance;
    }

    public int getSleetChance() {
        return sleetChance;
    }

    public void setIceStormChance(int chance) {
        iceStormChance = chance;
    }

    public int getIceStormChance() {
        return iceStormChance;
    }

    public void setLightHailChance(int chance) {
        lightHailChance = chance;
    }

    public int getLightHailChance() {
        return lightHailChance;
    }

    public void setHeavyHailChance(int chance) {
        heavyHailChance = chance;
    }

    public int getHeavyHailChance() {
        return heavyHailChance;
    }

    public AdvancedTerrain clone() {
        AdvancedTerrain clone = new AdvancedTerrain();
        clone.setAtmosphere(atmosphere);
        clone.setDisplayName(displayName);
        clone.setDownPourChance(downPourChance);
        clone.setDuskChance(duskChance);
        clone.setEMI(emi);
        clone.setFog(fog);
        clone.setGravity(gravity);
        clone.setHeavyfogChance(heavyFogChance);
        clone.setHeavyHailChance(heavyHailChance);
        clone.setHeavyRainfallChance(heavyRainfallChance);
        clone.setHeavySnowfallChance(heavySnowfallChance);
        clone.setHighTemp(highTemp);
        clone.setIceStormChance(iceStormChance);
        clone.setLightConditions(lightConditions);
        clone.setLightFogChance(lightFogChance);
        clone.setLightHailChance(lightHailChance);
        clone.setLightRainfallChance(lightRainfallChance);
        clone.setLightSnowfallChance(lightSnowfallChance);
        clone.setLightWindChance(lightWindsChance);
        clone.setLowTemp(lowTemp);
        clone.setMaxWindStrength(maxWindStrength);
        clone.setModerateRainFallChance(moderateRainfallChance);
        clone.setModerateSnowFallChance(moderateSnowfallChance);
        clone.setModerateWindsChance(moderateWindsChance);
        clone.setMoonLessNightChance(moonlessChance);
        clone.setName(Name);
        clone.setNightChance(fullMoonChance);
        clone.setNightTempMod(nightTempMod);
        clone.setPitchBlackNightChance(pitchBlackChance);
        clone.setShiftingWindDirection(shiftWindDirection);
        clone.setShiftingWindStrength(shiftWindStrength);
        clone.setSleetChance(sleetChance);
        clone.setStormWindsChance(stormWindsChance);
        clone.setStrongWindsChance(strongWindsChance);
        clone.setTemperature(temperature);
        clone.setTerrainAffected(terrainAffected);
        clone.setTornadoF13WindChance(tornadoF13WindsChance);
        clone.setTornadoF4WindsChance(tornadoF4WindsChance);
        clone.setWeatherConditions(weatherConditions);
        clone.setWindDirection(windDirection);
        clone.setWindStrength(windStrength);
        clone.setGustingRainChance(gustingRainChance);
        clone.setSnowFlurriesChance(snowFlurriesChance);
        clone.setLightningStormChance(lightningStormChance);
        clone.setBlizzardChance(blizzardChance);
        clone.setBlowingSandChance(blowingSandChance);
        clone.setGlareChance(glareChance);
        clone.setSolarFlareChance(solarFlareChance);
        clone.setMinWindStrength(minWindStrength);
        clone.setAtmosphericTaint(atmosphericTaint);
        clone.setBlowingSand(blowingSand);
       
        return clone;
    }

    public void setLightConditions(int light) {
        lightConditions = Math.min(Math.max(0, light), PlanetaryConditionsMapper.L_SIZE - 1);
    }

    public int getLightConditions() {
        return lightConditions;
    }

    public void setWeatherConditions(int weather) {
        weatherConditions = Math.min(Math.max(0, weather), PlanetaryConditionsMapper.WE_SIZE - 1);
    }

    public int getWeatherConditions() {
        return weatherConditions;
    }

    public void setWindStrength(int wind) {
        windStrength = wind;
    }

    public int getWindStrength() {
        return windStrength;
    }

    public void setWindDirection(int dir) {
        windDirection = dir;
    }

    public int getWindDirection() {
        return windDirection;
    }

    public void setShiftingWindDirection(boolean shift) {
        shiftWindDirection = shift;
    }

    public boolean hasShifitingWindDirection() {
        return shiftWindDirection;
    }

    public void setShiftingWindStrength(boolean strength) {
        shiftWindStrength = strength;
    }

    public boolean hasShifitingWindStrength() {
        return shiftWindStrength;
    }

    public String toStringPlanetaryConditions() {
        StringBuilder results = new StringBuilder();

        results.append(toString());
        results.append("$");
        results.append(lightConditions);
        results.append("$");
        results.append(weatherConditions);
        results.append("$");
        results.append(windStrength);
        results.append("$");
        results.append(windDirection);
        results.append("$");
        results.append(shiftWindDirection);
        results.append("$");
        results.append(shiftWindStrength);
        results.append("$");
        results.append(fog);
        results.append("$");
        results.append(temperature);
        results.append("$");
        results.append(emi);
        results.append("$");
        results.append(terrainAffected);
        results.append("$");
        results.append(maxWindStrength);
        results.append("$");
        results.append(gustingRainChance);
        results.append("$");
        results.append(snowFlurriesChance);
        results.append("$");
        results.append(lightningStormChance);
        results.append("$");
        results.append(blizzardChance);
        results.append("$");
        results.append(blowingSandChance);
        results.append("$");
        results.append(glareChance);
        results.append("$");
        results.append(solarFlareChance);
        results.append("$");
        results.append(minWindStrength);
        results.append("$");
        results.append(atmosphericTaint);
        results.append("$");
        results.append(blowingSand);

        return results.toString();

    }

    public boolean isTerrainAffected() {
        return terrainAffected;
    }

    public void setTerrainAffected(boolean terrain) {
        terrainAffected = terrain;
    }

    public boolean hasEMI() {
        return emi;
    }

    public void setEMI(boolean emi) {
        this.emi = emi;
    }

    public int getTemperature() {
        return temperature;
    }

    public void setTemperature(int temp) {
        temperature = temp;
    }

    public int getFog() {
        return fog;
    }

    public void setFog(int fog) {
        this.fog = fog;
    }

    public int getAtmosphere() {
        return atmosphere;
    }

    public void setAtmosphere(int atmo) {

        if (atmo < 0 || atmo > PlanetaryConditionsMapper.ATMO_VHIGH) {
            atmo = PlanetaryConditionsMapper.ATMO_STANDARD;
        }
        atmosphere = atmo;
    }

    public int getLightFogChance() {
        return lightFogChance;
    }

    public void setLightFogChance(int chance) {
        lightFogChance = chance;
    }

    public int getHeavyFogChance() {
        return heavyFogChance;
    }

    public void setHeavyfogChance(int chance) {
        heavyFogChance = chance;
    }

    public int getEMIChance() {
        return emiChance;
    }

    public void setEMIChance(int chance) {
        emiChance = chance;
    }

    public void setMaxWindStrength(int wind) {
        maxWindStrength = wind;
    }

    public int getMaxWindStrength() {
        return maxWindStrength;
    }

    public int getGustingRainChance() {
        return gustingRainChance;
    }

    public void setGustingRainChance(int value) {
        gustingRainChance = value;
    }

    public int getSnowFlurriesChance() {
        return snowFlurriesChance;
    }

    public void setSnowFlurriesChance(int value) {
        snowFlurriesChance = value;
    }

    public int getLightningStormChance() {
        return lightningStormChance;
    }

    public void setLightningStormChance(int value) {
        lightningStormChance = value;
    }

    public int getBlizzardChance() {
        return blizzardChance;
    }

    public void setBlizzardChance(int value) {
        blizzardChance = value;
    }

    public int getBlowingSandChance() {
        return blowingSandChance;
    }

    public void setBlowingSandChance(int value) {
        blowingSandChance = value;
    }

    public int getGlareChance() {
        return glareChance;
    }

    public void setGlareChance(int value) {
        glareChance = value;
    }

    public int getSolarFlareChance() {
        return solarFlareChance;
    }

    public void setSolarFlareChance(int value) {
        solarFlareChance = value;
    }

    public int getMinWindStrength() {
        return minWindStrength;
    }

    public void setMinWindStrength(int value) {
        minWindStrength = value;
    }

    public int getAtmosphericTaint() {
        return atmosphericTaint;
    }

    public void setAtmosphericTaint(int value) {
        atmosphericTaint = value;
    }

    public boolean hasBlowingSand() {
        return blowingSand;
    }

    public void setBlowingSand(boolean sand) {
        blowingSand = sand;
    }

	public int getId() {
		return id;
	}

	public void setId(int unusedTerrainID) {
		id = unusedTerrainID;		
	}

	public String getName() {
		return Name;
	}
	
	public void setName(String name) {
		displayName = name;
		Name = name;
	}

	public String toImageDescription() {
		 StringBuilder results = new StringBuilder();
		
		results.append("<table><TR>");
        results.append("<TD>");
        results.append("lightConditions");
        results.append("</TD><TD>");
        results.append("weatherConditions");
        results.append("</TD><TD>");
        results.append("windStrength");
        results.append("</TD><TD>");
        results.append("windDirection");
        results.append("</TD><TD>");
        results.append("shiftWindDirection");
        results.append("</TD><TD>");
        results.append("shiftWindStrength");
        results.append("</TD><TD>");
        results.append("fog");
        results.append("</TD><TD>");
        results.append("temperature");
        results.append("</TD><TD>");
        results.append("emi");
        results.append("</TD><TD>");
        results.append("terrainAffected");
        results.append("</TD><TD>");
        results.append("maxWindStrength");		
        results.append("</TD></TR><TR><TD>");
        results.append(PlanetaryConditionsMapper.getLightDisplayableName(lightConditions));
        results.append("</TD><TD>");
        results.append(PlanetaryConditionsMapper.getWeatherDisplayableName(weatherConditions));
        results.append("</TD><TD>");
        results.append(PlanetaryConditionsMapper.getWindDisplayableName(windStrength));
        results.append("</TD><TD>");
        results.append(windDirection);
        results.append("</TD><TD>");
        results.append(shiftWindDirection);
        results.append("</TD><TD>");
        results.append(shiftWindStrength);
        results.append("</TD><TD>");
        results.append(PlanetaryConditionsMapper.getFogDisplayableName(fog));
        results.append("</TD><TD>");
        results.append(temperature);
        results.append("</TD><TD>");
        results.append(emi);
        results.append("</TD><TD>");
        results.append(terrainAffected);
        results.append("</TD><TD>");
        results.append(PlanetaryConditionsMapper.getWindDisplayableName(maxWindStrength));	
        results.append("</TR><table>");
        
        
        
        return results.toString();

	}

	public String WeatherForcast()
	{
		int worstLight = PlanetaryConditionsMapper.L_DAY;
		float worstLightProb = 0;
		int likelyLight = PlanetaryConditionsMapper.L_DAY;
		float lightProb = 0;
		int worstWeather = PlanetaryConditionsMapper.WE_NONE;
		float worstWeatherProb = 0;
		int likelyWeather = PlanetaryConditionsMapper.WE_NONE;
		float weatherProb = 0;
		int worstWind = PlanetaryConditionsMapper.WI_NONE;
		float worstWindProb = 0;
		int likelyWind = PlanetaryConditionsMapper.WI_NONE;
		float windProb = 0;
		
		StringBuilder results = new StringBuilder();
		
		//find the worst light conditions and the most likely conditions (other than day)
		if(duskChance > 0) {
			likelyLight = worstLight = PlanetaryConditionsMapper.L_DUSK;
			lightProb = worstLightProb = duskChance;
		}
		if(fullMoonChance > 0) {
			if(fullMoonChance > lightProb ) {
				likelyLight = PlanetaryConditionsMapper.L_FULL_MOON;
				lightProb = fullMoonChance;
			}
			worstLight = PlanetaryConditionsMapper.L_FULL_MOON;
			worstLightProb = fullMoonChance;
		}
		if(moonlessChance > 0) {
			if(moonlessChance > lightProb ) {
				likelyLight = PlanetaryConditionsMapper.L_MOONLESS;
				lightProb = moonlessChance;
			}
			worstLight = PlanetaryConditionsMapper.L_MOONLESS;
			worstLightProb = moonlessChance;
		}
		if(pitchBlackChance > 0) {
			if(pitchBlackChance > lightProb ) {
				likelyLight = PlanetaryConditionsMapper.L_PITCH_BLACK;
				lightProb = pitchBlackChance ;
			}
			worstLight = PlanetaryConditionsMapper.L_PITCH_BLACK;
			worstLightProb = pitchBlackChance ;
		}

		results.append("likely / worst <br>");
		results.append("Light:");
		if(lightProb > 0){
			results.append(lightProb/10);
			results.append("% ");
			results.append(PlanetaryConditionsMapper.getLightDisplayableName(likelyLight));
			results.append(" / ");
			results.append(worstLightProb/10);
			results.append("% ");
			results.append(PlanetaryConditionsMapper.getLightDisplayableName(worstLight));
			results.append("<br>");			
		} else {
			results.append("100% Daylight");			
			results.append("<br>");						
		}
			
		if(lightRainfallChance > 0) {
			likelyWeather = worstWeather= PlanetaryConditionsMapper.WE_LIGHT_RAIN;
			weatherProb = worstWeatherProb = lightRainfallChance;
		}
		if(lightSnowfallChance > 0) {
			if(lightSnowfallChance > weatherProb ) {
				likelyWeather= PlanetaryConditionsMapper.WE_LIGHT_SNOW;
				weatherProb = lightSnowfallChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_LIGHT_SNOW;
			worstWeatherProb = lightSnowfallChance;
		}	
		if(moderateRainfallChance > 0) {
			if(moderateRainfallChance > weatherProb ) {
				likelyWeather= PlanetaryConditionsMapper.WE_MOD_RAIN;
				weatherProb = moderateRainfallChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_MOD_RAIN;
			worstWeatherProb = moderateRainfallChance;
		}	
		if(moderateSnowfallChance > 0) {
			if(moderateSnowfallChance > weatherProb ) {
				likelyWeather= PlanetaryConditionsMapper.WE_MOD_SNOW;
				weatherProb = moderateSnowfallChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_MOD_SNOW;
			worstWeatherProb = moderateSnowfallChance;
		}	
		if(heavyRainfallChance> 0) {
			if(heavyRainfallChance> weatherProb ) {
				likelyWeather = PlanetaryConditionsMapper.WE_HEAVY_RAIN;
				weatherProb = heavyRainfallChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_HEAVY_RAIN;
			worstWeatherProb = heavyRainfallChance;
		}	
		if(heavySnowfallChance> 0) {
			if(heavySnowfallChance > weatherProb ) {
				likelyWeather = PlanetaryConditionsMapper.WE_HEAVY_SNOW;
				weatherProb = heavySnowfallChance ;
			}
			worstWeather = PlanetaryConditionsMapper.WE_HEAVY_SNOW;
			worstWeatherProb = heavySnowfallChance ;
		}	
		if(downPourChance > 0) {
			if(downPourChance > weatherProb ) {
				likelyWeather = PlanetaryConditionsMapper.WE_DOWNPOUR;
				weatherProb = downPourChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_DOWNPOUR;
			worstWeatherProb = downPourChance ;
		}	
		if(gustingRainChance > 0) {
			if(gustingRainChance > weatherProb ) {
				likelyWeather = PlanetaryConditionsMapper.WE_GUSTING_RAIN;
				weatherProb = gustingRainChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_GUSTING_RAIN;
			worstWeatherProb = gustingRainChance;
		}
		if(snowFlurriesChance > 0) {
			if(snowFlurriesChance > weatherProb ) {
				likelyWeather = PlanetaryConditionsMapper.WE_SNOW_FLURRIES;
				weatherProb = snowFlurriesChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_SNOW_FLURRIES;
			worstWeatherProb = snowFlurriesChance;
		}
		if(blizzardChance > 0) {
			if(blizzardChance > weatherProb ) {
				likelyWeather = PlanetaryConditionsMapper.WE_HEAVY_SNOW;
				weatherProb = blizzardChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_HEAVY_SNOW;
			worstWeatherProb = blizzardChance;
		}
		if(lightningStormChance > 0) {
			if(lightningStormChance > weatherProb ) {
				likelyWeather = PlanetaryConditionsMapper.WE_LIGHTNING_STORM;
				weatherProb = lightningStormChance;
			}
			worstWeather = PlanetaryConditionsMapper.WE_LIGHTNING_STORM;
			worstWeatherProb = lightningStormChance;
		}

		results.append("Weather:");
		if(weatherProb > 0) {
			results.append(weatherProb/10);
			results.append("% ");
			results.append(PlanetaryConditionsMapper.getWeatherDisplayableName(likelyWeather));
			results.append(" / ");
			results.append(worstWeatherProb/10);
			results.append("% ");
			results.append(PlanetaryConditionsMapper.getWeatherDisplayableName(worstWeather));
			if(lightHailChance > 0 || heavyHailChance > 0)
				results.append(" (hail)");							
			if(sleetChance > 0)
				results.append(" (sleet)");		
			if(iceStormChance > 0)
				results.append(" (ice storm)");		
			if(blizzardChance > 0)
				results.append(" (blizzard)");
			results.append("<br>");									
		} else {
			results.append("100% Clear");			
			results.append("<br>");						
		}
		
		if(lightWindsChance > 0) {
			likelyWind = worstWind = PlanetaryConditionsMapper.WI_LIGHT_GALE;
			windProb = worstWindProb = lightWindsChance;
		}
		if(moderateWindsChance > 0) {
			if(moderateWindsChance > weatherProb ) {
				likelyWind = PlanetaryConditionsMapper.WI_MOD_GALE;
				windProb = moderateWindsChance;
			}
			worstWind = PlanetaryConditionsMapper.WI_MOD_GALE;
			worstWindProb = moderateWindsChance;
		}	
		if(strongWindsChance > 0) {
			if(strongWindsChance> weatherProb ) {
				likelyWind = PlanetaryConditionsMapper.WI_STRONG_GALE;
				windProb = strongWindsChance;
			}
			worstWind = PlanetaryConditionsMapper.WI_STRONG_GALE;
			worstWindProb = strongWindsChance;
		}	
		if(stormWindsChance > 0) {
			if(stormWindsChance > weatherProb ) {
				likelyWind = PlanetaryConditionsMapper.WI_STORM;
				windProb = stormWindsChance ;
			}
			worstWind = PlanetaryConditionsMapper.WI_STORM;
			worstWindProb = stormWindsChance;
		}	
		if(tornadoF13WindsChance > 0) {
			if(tornadoF13WindsChance > weatherProb ) {
				likelyWind = PlanetaryConditionsMapper.WI_TORNADO_F13;
				windProb = tornadoF13WindsChance;
			}
			worstWind = PlanetaryConditionsMapper.WI_TORNADO_F13;
			worstWindProb = tornadoF13WindsChance;
		}	
		if(tornadoF4WindsChance > 0) {
			if(tornadoF4WindsChance > weatherProb ) {
				likelyWind = PlanetaryConditionsMapper.WI_TORNADO_F4;
				windProb = tornadoF4WindsChance;
			}
			worstWind = PlanetaryConditionsMapper.WI_TORNADO_F4;
			worstWindProb = tornadoF4WindsChance;
		}	

		results.append("Wind:");
		if(windProb > 0) {
			results.append(windProb/10);
			results.append("% ");
			results.append(PlanetaryConditionsMapper.getWindDisplayableName(likelyWind));
			results.append(" / ");
			results.append(worstWindProb/10);
			results.append("% ");
			results.append(PlanetaryConditionsMapper.getWindDisplayableName(worstWind));
			results.append("<br>");			
		} else {
			results.append("100% Calm");			
			results.append("<br>");						
		}
		
		
		if(lightFogChance > 0 || heavyFogChance > 0) {
			results.append("Fog:");
			results.append((float)Math.max(lightFogChance, heavyFogChance)/10);
			results.append("% ");
		}
		if(blowingSandChance > 0) {
			results.append(" Blowing sand:");
			results.append((float)blowingSandChance/10);
			results.append("% ");
		}
		if(glareChance > 0 || solarFlareChance > 0) {
			results.append(" Glare/solar flare:");
			results.append((float)Math.max(glareChance, solarFlareChance)/10);
			results.append("% ");
		}
		results.append("<br>");						
		
		
        return results.toString();
	}

	public String getHumanReadableWeather() {
		StringBuilder results = new StringBuilder();
		int adverse = 0;
		
		results.append(PlanetaryConditionsMapper.getLightDisplayableName(lightConditions));
		results.append("/" + PlanetaryConditionsMapper.getWeatherDisplayableName(weatherConditions));
		results.append("/" + PlanetaryConditionsMapper.getWindDisplayableName(windStrength));
		results.append("/" + PlanetaryConditionsMapper.getFogDisplayableName(fog));
		results.append("/" + PlanetaryConditionsMapper.getAtmosphereDisplayableName(atmosphere));
		results.append("/");
		results.append(gravity);
		if (lightConditions != PlanetaryConditionsMapper.L_DAY) adverse++;
		if (weatherConditions != PlanetaryConditionsMapper.WE_NONE) adverse++;
		if (windStrength != PlanetaryConditionsMapper.WI_NONE) adverse++;
		if (fog != PlanetaryConditionsMapper.FOG_NONE) adverse++;
		if (atmosphere != PlanetaryConditionsMapper.ATMO_STANDARD) adverse++;
		if (gravity != 1.0) adverse++;
		
		results.append("/" + adverse);
		
		return results.toString();
	}

}
