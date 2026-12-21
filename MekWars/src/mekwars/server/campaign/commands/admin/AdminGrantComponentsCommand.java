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

package mekwars.server.campaign.commands.admin;

import java.util.StringTokenizer;

import mekwars.common.Unit;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SHouse;
import mekwars.server.campaign.commands.Command;

// AdminGrantComponents#Faction#Type#WeightClass#Components
public class AdminGrantComponentsCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "faction#type#weight#numcomponents";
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
		SHouse h = null;
		String typestring = "";
		String weightstring = "";
		int comps = -1;
		int unitType = Unit.MEK;
		int unitWeight = Unit.LIGHT;
		
		try {
			h = (SHouse)CampaignMain.cm.getData().getHouseByName(command.nextToken());
			typestring = command.nextToken();
			weightstring = command.nextToken();
			comps = Integer.parseInt(command.nextToken());
		} catch (Exception e) {
			CampaignMain.cm.toUser("Improper command. Try: /c admingrancomponents#faction#type#weight#numcomponents", Username, true);
			return;
		}
		
		if (h == null) {
			CampaignMain.cm.toUser("Couldn't find a faction with that name.", Username, true);
			return;
		}
		
		try {
			unitType = Integer.parseInt(typestring);
		} catch (Exception ex) {
			unitType = Unit.getTypeIDForName(typestring);
		}
		
		try {
			unitWeight = Integer.parseInt(weightstring);
		} catch (Exception ex) {
			unitWeight = Unit.getWeightIDForName(weightstring.toUpperCase());
		}
		
		h.addPP(unitWeight,unitType,comps,true);
		CampaignMain.cm.toUser("You granted " + comps + " Comps to " + h.getName(),Username,true);
		//server.MWLogger.modLog(Username + " granted " + comps+ " Comps to " + h.getName());
		CampaignMain.cm.doSendModMail("NOTE",Username + " granted " + comps+ " Comps to " + h.getName());
		
	}
}