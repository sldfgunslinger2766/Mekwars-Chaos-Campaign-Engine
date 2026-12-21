/*
 * MekWars - Copyright (C) 2004 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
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

/*
 * Created on 14.04.2004
 *
 */
package mekwars.server.campaign.commands.admin;

import java.util.HashMap;
import java.util.StringTokenizer;

import mekwars.common.Influences;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SHouse;
import mekwars.server.campaign.SPlanet;
import mekwars.server.campaign.commands.Command;


/**
 * @author Helge Richter
 *
 */
public class AdminCreatePlanetCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "Planet Name#Xcood#YCoord#";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}
	
	public void process(StringTokenizer command,String Username) {
		
		//access level check
		int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
		if(userLevel < getExecutionLevel()) {
			CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
			return;
		}
		
		SHouse faction = CampaignMain.cm.getHouseFromPartialString(CampaignMain.cm.getConfig("NewbieHouseName"),Username);
		String PlanetName = command.nextToken();
		double xcood = Double.parseDouble(command.nextToken());
		double ycood = Double.parseDouble(command.nextToken());
		if (faction == null || PlanetName == null)
			return;
		HashMap<Integer,Integer> flu = new HashMap<Integer,Integer>();
		flu.put(faction.getId(),100);
		SPlanet planet = new SPlanet(CampaignMain.cm.getData().getUnusedPlanetID(),PlanetName, new Influences(flu), 0, 0, xcood, ycood);
		CampaignMain.cm.addPlanet(planet);
		planet.setOwner(null,faction,true);
		planet.setOriginalOwner(faction.getName());
        planet.updated();
        
		CampaignMain.cm.toUser("Planet created!",Username,true);
		CampaignMain.cm.doSendModMail("NOTE",Username + " has created planet " + PlanetName);
		
	}
}
