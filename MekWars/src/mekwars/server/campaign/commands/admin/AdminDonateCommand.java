/*
 * MekWars - Copyright (C) 2005 
 * 
 * Original Author - Nathan Morris (urgru@users.sourceforge.net)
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
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.SUnit;
import mekwars.server.campaign.commands.Command;

public class AdminDonateCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "";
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
		
		
		String targetName = "name#unitid";
		SPlayer target = null;
		int unitID = -1;
		SUnit m = null;
		
		try {
			targetName = (String)command.nextElement();
			target = CampaignMain.cm.getPlayer(targetName);
		} catch (Exception e) {
			CampaignMain.cm.toUser("Improper format. Try: /c admindonate#name#unitid", Username, true);
			return;
		}
		
		if (target == null) {
			CampaignMain.cm.toUser("Target player could not be found. Try again.", Username, true);
			return;
		}
		
		//non null target, so attempt the scrap
		try {
			unitID = Integer.parseInt((String)command.nextElement());
			m = target.getUnit(unitID);
		} catch (Exception e) {
			CampaignMain.cm.toUser("Improper format. Try: /c admindonate#name#unitid", Username, true);
			return;
		}
		
		//break out if the player doesn't have a unit with that id
		if (m == null) {
			CampaignMain.cm.toUser("Target player doesn't have a unit with ID# " + unitID + ".", Username, true);
			return;
		}
		
		//tell the user about the scrap
		CampaignMain.cm.toUser("You forced " + targetName + " to donate his " + m.getModelName() + " (ID#" + m.getId() + ").", Username, true);
		CampaignMain.cm.toUser(Username + " forced you to donate your " + m.getModelName() + " (ID#" + m.getId() + ")", targetName, true);
		//server.MWLogger.modLog(Username + " forced + " + targetName + " to donate his " + m.getModelName() + " (ID#" + m.getId() + ").");	
		CampaignMain.cm.doSendModMail("NOTE",Username + " forced " + targetName + " to donate his " + m.getModelName() + " (ID#" + m.getId() + ").");
		
		//and then do it ...
		target.removeUnit(unitID, true);
		target.getMyHouse().addUnit(m,true);
	}
}//end AdminDonateCommand