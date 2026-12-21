/*
 * MekWars - Copyright (C) 2004 
 * 
 * Original Author: jtighe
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

package mekwars.server.campaign.commands.admin;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SHouse;
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.commands.Command;

public class AdminSetHousePlayerColorCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "Faction Name#htmlhexcolor";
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
		
		String HouseName = "";
		SHouse faction = null;
		String houseColor;
		SPlayer player = CampaignMain.cm.getPlayer(Username);
		
		try {
			HouseName = command.nextToken();
		} catch (Exception e) {
			CampaignMain.cm.toUser("Improper command. Try: /c adminsethouseplayercolormod#faction#htmlhexcolor", Username, true);
			return;
		}
		
		faction = CampaignMain.cm.getHouseFromPartialString(HouseName);
		if (faction == null) {
			CampaignMain.cm.toUser("Couldn't find a faction with that name.", Username, true);
			return;
		}
		
		if ( userLevel < IAuthenticator.MODERATOR )
		    faction = player.getMyHouse();
		
		try {
			houseColor = command.nextToken();
		} catch (Exception e) {
			CampaignMain.cm.toUser("Improper command. Try: /c adminsethouseplayercolormod#faction#htmlhexcolor", Username, true);
			return;
		}
		
		faction.setHousePlayerColors(houseColor);
		faction.updated();
		
		CampaignMain.cm.doSendModMail("NOTE",Username + " changed the faction playerlist color for " + HouseName);
		//server.MWLogger.modLog(Username + " changed the faction playerlist color for " + HouseName);
		
		CampaignMain.cm.toUser(HouseName +" color changed.",Username,true);
		
	}
}