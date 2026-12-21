/*
 * MekWars - Copyright (C) 2007 
 * 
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
 * @author jtighe
 * This Command is used by server admins to update owners for a planet.
 * 
 */

package mekwars.server.campaign.commands.admin;

import java.util.StringTokenizer;

import mekwars.common.House;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlanet;
import mekwars.server.campaign.commands.Command;

public class AdminUpdatePlanetOwnershipCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "Planet Name#Faction Name#amount";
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
		
		//vars
		SPlanet planet = null;
		House house = null;
		String houseName;
		int ownerShip = 0;
		int id = -1;
		
		try {
			planet = CampaignMain.cm.getPlanetFromPartialString(command.nextToken(),Username);
			houseName = command.nextToken();
			house = CampaignMain.cm.getHouseFromPartialString(houseName,null);
			ownerShip = Integer.parseInt(command.nextToken());
			
		} catch (Exception e) {
			CampaignMain.cm.toUser("Improper command. Try: /c adminupdateplanetownership#planet#faction#amount", Username, true);
			return;
		}
		
		if (planet == null) {
			CampaignMain.cm.toUser("Could not find a matching planet.",Username,true);
			return;
		}
		
		if ( house == null && !houseName.equalsIgnoreCase("none") ){
			CampaignMain.cm.toUser("Could not find a matching faction to remove.",Username,true);
			return;
		}
		
		if ( ownerShip <= 0 ){
			CampaignMain.cm.toUser("Ownership cannot be less then or equal to 0",Username,true);
			return;
		}
		
		if ( house != null )
		    id = house.getId();
		
		if ( ownerShip == planet.getInfluence().getInfluence(id) )
			return;
		
		planet.getInfluence().updateHouse(id, ownerShip);
		planet.updated();
		
		CampaignMain.cm.doSendModMail("NOTE",Username + " updated "+houseName+" ownership of "+ planet.getName()+" to "+ownerShip+".");
	}
}