/*
 * MekWars - Copyright (C) 2007 
 * 
 * Original author - jtighe (torren@users.sourceforge.net)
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

import megamek.logging.MMLogger;
import java.util.Properties;
import java.util.StringTokenizer;


public class SubFaction{
    private static final MMLogger LOGGER = MMLogger.create(SubFaction.class);

	
	private static Properties defaultSettings = new Properties();
	private Properties factionSettings = null;
	public int DBId = 0;
	
	public SubFaction(){
		factionSettings = new Properties(SubFaction.getDefault());
	}
	
	public SubFaction(String name){
		factionSettings = new Properties(SubFaction.getDefault());
		factionSettings.setProperty("Name", name);	
	}

	public SubFaction(String name, String accessLevel){
		factionSettings = new Properties(SubFaction.getDefault());
		factionSettings.setProperty("Name", name);
		factionSettings.setProperty("AccessLevel", accessLevel);
	}
	
	public static Properties getDefault(){
		defaultSettings.setProperty("Name", "");
		defaultSettings.setProperty("AccessLevel", "0");
		for (int type = 0; type < Unit.MAXBUILD; type++ ){
		    for ( int weight = 0; weight <= Unit.ASSAULT; weight++){
		        String setting = "CanBuyNew"+Unit.getWeightClassDesc(weight)+Unit.getTypeClassDesc(type);
		        defaultSettings.setProperty(setting, "true");
		        setting = "CanBuyUsed"+Unit.getWeightClassDesc(weight)+Unit.getTypeClassDesc(type);
		        defaultSettings.setProperty(setting, "true");
		    }
		}
		defaultSettings.setProperty("MinELO", "0");
		defaultSettings.setProperty("MinExp", "0");
		
		return defaultSettings;
	}
	
	public String getConfig(String key){
		
		if ( !factionSettings.containsKey(key) ){
			
			if ( SubFaction.getDefault().containsKey(key) )
				return SubFaction.getDefault().getProperty(key);
			
			LOGGER.error("Unable to find subfaction config: "+key);
			return "-1";
		}
		
		return factionSettings.getProperty(key);
	}
	
	public void setConfig(String key, String value){
		factionSettings.setProperty(key, value);
	}
	
	public String toString(){
		StringBuffer result = new StringBuffer();
		
		if ( factionSettings.size() < 1 )
			return "# #";
		for (Object key : factionSettings.keySet()){
			result.append(key.toString());
			result.append("#");
			result.append(factionSettings.getProperty(key.toString()));
			result.append("#");
		}
		
		return result.toString();
	}
	
	public void fromString(String settings){
		StringTokenizer propertyList = new StringTokenizer(settings,"#");
		
		while ( propertyList.hasMoreElements() ){
			
			String key = propertyList.nextToken();
			
			if ( !propertyList.hasMoreElements() )
				return;
			
			String value = propertyList.nextToken();
			setConfig(key, value);
		}
	}
	
	public String getName()
	{
		return factionSettings.getProperty("Name");
	}
}