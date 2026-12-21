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

package mekwars.server.campaign.commands.admin;

import java.util.StringTokenizer;

import mekwars.common.flags.PlayerFlags;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;


public class AdminUpdateDefaultPlayerFlagsCommand implements Command {

	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "[D or S]#flagname[#value if action is Set]...";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}
		
	public void process(StringTokenizer command,String Username) {
		if (accessLevel != 0) {
			int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
			if(userLevel < getExecutionLevel()) {
				CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
				return;
			}
		}
		PlayerFlags flags = CampaignMain.cm.getDefaultPlayerFlags();
		String action;
		String flagName;
		boolean value = false;
		
		while(command.hasMoreTokens()) {
			action = command.nextToken();
			flagName = command.nextToken();
			
			if (action.equalsIgnoreCase("S")) {
				value = Boolean.parseBoolean(command.nextToken());
				if (!flags.getFlagNames().contains(flagName)) {
					int id = flags.getAvailableID();
					flags.addFlag(flagName, id, value);
					CampaignMain.cm.doSendToAllOnlinePlayers("PF|AF|" + flagName + "|" + Integer.toString(id) + "|" + Boolean.toString(value) + "|", false);
					CampaignMain.cm.toUser("Added DefaultPlayerFlag " + flagName + " with a value of " + Boolean.toString(value), Username, true);
				} else {
					flags.setFlag(flagName, value);
					CampaignMain.cm.doSendToAllOnlinePlayers("PF|SSDF|" + flagName + "|" + Boolean.toString(value) + "|", false);
					CampaignMain.cm.toUser("Setting DefaultPlayerFlag " + flagName + " to a value of " + Boolean.toString(value), Username, true);
				}
			} else if(action.equalsIgnoreCase("D")) {
				flags.clearFlag(flagName);
				CampaignMain.cm.doSendToAllOnlinePlayers("PF|DF|" + flagName + "|", false);
				CampaignMain.cm.toUser("Removed DefaultPlayerFlag " + flagName, Username, true);
			}
		}
		CampaignMain.cm.getDefaultPlayerFlags().save();
	}
		
}


