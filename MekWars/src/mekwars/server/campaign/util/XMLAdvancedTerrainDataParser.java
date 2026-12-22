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

/**
 * 
 */
package mekwars.server.campaign.util;

import megamek.logging.MMLogger;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Hashtable;
import java.util.Locale;
import java.util.StringTokenizer;

import mekwars.common.AdvancedTerrain;
import gd.xml.ParseException;
import gd.xml.XMLParser;
import gd.xml.XMLResponder;
import mekwars.server.campaign.CampaignMain;

/**
 * @author mike
 *
 */
public class XMLAdvancedTerrainDataParser implements XMLResponder{
    private static final MMLogger LOGGER = MMLogger.create(XMLAdvancedTerrainDataParser.class);

    private String prefix;
    String lastElement = "";
    String filename;

    /** The terrain being read: a fresh one per ADVANCEDTERRAIN, so no value carries over to the next. */
    private AdvancedTerrain planetTerrain = new AdvancedTerrain();
    
    public XMLAdvancedTerrainDataParser(String filename) {
        this.filename = filename;
        if (!(new File(filename).exists())){
        	return;
        }
        try {
            XMLParser xp = new XMLParser();
            xp.parseXML(this);
        } catch (Exception ex) {
            LOGGER.error("Error parsing " + filename);
            LOGGER.error("", ex);
        }
    }	
    
    public void recordNotationDeclaration(String name, String pubID, String sysID) throws ParseException {
        System.out.print(prefix + "!NOTATION: " + name);
        if (pubID != null)
            System.out.print("  pubID = " + pubID);
        if (sysID != null)
            System.out.print("  sysID = " + sysID);
        LOGGER.info("");
    }
    

    public void recordEntityDeclaration(String name, String value, String pubID, String sysID, String notation) throws ParseException {
        System.out.print(prefix + "!ENTITY: " + name);
        if (value != null)
            System.out.print("  value = " + value);
        if (pubID != null)
            System.out.print("  pubID = " + pubID);
        if (sysID != null)
            System.out.print("  sysID = " + sysID);
        if (notation != null)
            System.out.print("  notation = " + notation);
        LOGGER.info("");
    }

    public void recordElementDeclaration(String name, String content) throws ParseException {
        System.out.print(prefix + "!ELEMENT: " + name);
        LOGGER.info("  content = " + content);
    }

    public void recordAttlistDeclaration(String element, String attr, boolean notation, String type, String defmod, String def) throws ParseException {
        System.out.print(prefix + "!ATTLIST: " + element);
        System.out.print("  attr = " + attr);
        System.out.print("  type = " + ((notation) ? "NOTATIONS " : "") + type);
        System.out.print("  def. modifier = " + defmod);
        LOGGER.info((def == null) ? "" : "  def = " + notation);
    }

    public void recordDoctypeDeclaration(String name, String pubID, String sysID) throws ParseException {
        System.out.print(prefix + "!DOCTYPE: " + name);
        if (pubID != null)
            System.out.print("  pubID = " + pubID);
        if (sysID != null)
            System.out.print("  sysID = " + sysID);
        LOGGER.info("");
        prefix = "";
    }

    /* DOC METHDODS */

    public void recordDocStart() {
    }

    public void recordDocEnd() {
        LOGGER.info("");
        LOGGER.info("Parsing finished without error");
    }

    @SuppressWarnings("rawtypes")
	public void recordElementStart(String name, Hashtable attr) throws ParseException {
        // MWLogger.mainLog(prefix+"Element: "+name);
        lastElement = name;
        if (name.equalsIgnoreCase("ADVANCEDTERRAIN")) {
            planetTerrain = new AdvancedTerrain();
        }
    }

    public void recordElementEnd(String tagName) throws ParseException {
        LOGGER.info("Advanced Terrain READ");
        if (tagName.equals("ADVANCEDTERRAIN")) {
            LOGGER.info("ADVTERRAIN: adding " + planetTerrain.getName());
            CampaignMain.cm.getData().addAdvancedTerrain(planetTerrain);
        }
        if (tagName.equals("ADVTERRAIN")) {
        }
    }

	@Override
	public InputStream getDocumentStream() throws ParseException {
        try {
            return new FileInputStream(filename);
        } catch (FileNotFoundException e) {
            throw new ParseException("could not find the specified file: " + filename);
        }
	}

	@Override
	public void recordCharData(String charData) {
		LOGGER.info(prefix + charData);
        if (!charData.equalsIgnoreCase("")) {
            LOGGER.info(lastElement + " --> " + charData);
        } else {
            lastElement = "";
        }

        String value = charData.trim();
        if (lastElement.isEmpty() || value.isEmpty()) {
            return;
        }
        if (lastElement.equalsIgnoreCase("NAME")) {
            planetTerrain.setName(charData);
            return;
        }
        try {
            readValue(lastElement.toLowerCase(Locale.ROOT), value);
        } catch (NumberFormatException ex) {
            LOGGER.error("advterr.xml: " + planetTerrain.getName() + ": bad value for " + lastElement + ": " + value);
        }
	}

    /** Applies one advterr.xml element (lower-cased name) to the terrain being read. */
    private void readValue(String element, String value) {
        AdvancedTerrain t = planetTerrain;
        switch (element) {
            case "lowtemp" -> t.setLowTemp(Integer.parseInt(value));
            case "hitemp" -> t.setHighTemp(Integer.parseInt(value));
            case "temp" -> t.setTemperature(Integer.parseInt(value));
            case "gravity" -> t.setGravity(Double.parseDouble(value));
            case "atmosphere" -> t.setAtmosphere(Integer.parseInt(value));
            case "atmospherictaint" -> t.setAtmosphericTaint(Integer.parseInt(value));
            case "effectterrain" -> t.setTerrainAffected(Boolean.parseBoolean(value));
            case "emi" -> t.setEMI(Boolean.parseBoolean(value));
            case "emichance" -> t.setEMIChance(Integer.parseInt(value));
            // light
            case "lightconditions" -> t.setLightConditions(Integer.parseInt(value));
            case "nightchance" -> t.setNightChance(Integer.parseInt(value));
            case "nightmod" -> t.setNightTempMod(Integer.parseInt(value));
            case "duskchance" -> t.setDuskChance(Integer.parseInt(value));
            case "moonlessnightchance" -> t.setMoonLessNightChance(Integer.parseInt(value));
            case "pitchblackchance" -> t.setPitchBlackNightChance(Integer.parseInt(value));
            case "glarechance" -> t.setGlareChance(Integer.parseInt(value));
            case "solarflarechance" -> t.setSolarFlareChance(Integer.parseInt(value));
            // weather
            case "lightrainfallchance" -> t.setLightRainfallChance(Integer.parseInt(value));
            case "moderaterainfallchance" -> t.setModerateRainFallChance(Integer.parseInt(value));
            case "heavyrainfallchance" -> t.setHeavyRainfallChance(Integer.parseInt(value));
            case "downpourchance" -> t.setDownPourChance(Integer.parseInt(value));
            case "gustingrainchance" -> t.setGustingRainChance(Integer.parseInt(value));
            case "ligthsnowfallchance", "lightsnowfallchance" -> t.setLightSnowfallChance(Integer.parseInt(value));
            case "moderatesnowfallchance" -> t.setModerateSnowFallChance(Integer.parseInt(value));
            case "heavysnowfallchance" -> t.setHeavySnowfallChance(Integer.parseInt(value));
            case "snowflurrieschance" -> t.setSnowFlurriesChance(Integer.parseInt(value));
            case "blizzardchance" -> t.setBlizzardChance(Integer.parseInt(value));
            case "sleetchance" -> t.setSleetChance(Integer.parseInt(value));
            case "icestormchance" -> t.setIceStormChance(Integer.parseInt(value));
            case "lighthailchance" -> t.setLightHailChance(Integer.parseInt(value));
            case "heavyhailchance" -> t.setHeavyHailChance(Integer.parseInt(value));
            case "lightningstormchance" -> t.setLightningStormChance(Integer.parseInt(value));
            case "blowingsandchance" -> t.setBlowingSandChance(Integer.parseInt(value));
            // wind
            case "lightwindchance" -> t.setLightWindChance(Integer.parseInt(value));
            case "moderatewindschance" -> t.setModerateWindsChance(Integer.parseInt(value));
            case "strongwindschance" -> t.setStrongWindsChance(Integer.parseInt(value));
            case "stormwindschance" -> t.setStormWindsChance(Integer.parseInt(value));
            case "tornadof13windchance" -> t.setTornadoF13WindChance(Integer.parseInt(value));
            case "tornadof4windchance" -> t.setTornadoF4WindsChance(Integer.parseInt(value));
            case "windstrength" -> t.setWindStrength(Integer.parseInt(value));
            case "minwindstrength" -> t.setMinWindStrength(Integer.parseInt(value));
            case "maxwindsstrength", "maxwindstrength" -> t.setMaxWindStrength(Integer.parseInt(value));
            case "winddir", "winddirection" -> t.setWindDirection(Integer.parseInt(value));
            case "shiftingwinddirection" -> t.setShiftingWindDirection(Boolean.parseBoolean(value));
            case "shiftingwindstrength" -> t.setShiftingWindStrength(Boolean.parseBoolean(value));
            // fog
            case "fogchance" -> t.setFog(Integer.parseInt(value));
            case "lightfogchance" -> t.setLightFogChance(Integer.parseInt(value));
            case "heavyfogchance" -> t.setHeavyfogChance(Integer.parseInt(value));
            // vacuum is the old form of atmosphere 0; highWindsChance has no MegaMek wind level
            default -> {
            }
        }
    }
	@Override
    public void recordComment(String comment) {
        LOGGER.info(prefix + "*Comment: " + comment);
    }

	@Override

    public void recordPI(String name, String pValue) {
        LOGGER.info(prefix + "*" + name + " PI: " + pValue);
    }


    public InputStream resolveDTDEntity(String name, String pubID, String sysID) throws ParseException {
        return resolveExternalEntity(name, pubID, sysID);
    }

    public static String newLineToBR(String data) {
        StringTokenizer tokened = new StringTokenizer(data, "\n");
        String result = new String();
        while (tokened.hasMoreElements()) {
            result += tokened.nextElement();
            if (tokened.hasMoreElements()) {
                result += "<BR>";
            }
        }
        return result;
    }


	@Override
	public InputStream resolveExternalEntity(String name, String pubID, String sysID) throws ParseException {
        if (sysID != null) {
            File f = new File((new File(filename)).getParent(), sysID);
            try {
                return new FileInputStream(f);
            } catch (FileNotFoundException e) {
                throw new ParseException("file not found (" + f + ")");
            }
        }
        // else
        return null;
	}
}
