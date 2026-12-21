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

package mekwars.server.campaign.commands;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;

public class SetPlayerFlagsCommand implements Command {

	int accessLevel = IAuthenticator.MODERATOR;;
	String syntax = "/c SetPlayerFlags#Player#FlagName#[true|false|toggle]...";
	
	public int getExecutionLevel() {
		return accessLevel;
	}

	public String getSyntax() {
		return syntax;
	}

	public void setExecutionLevel(int i) {
		accessLevel = i;
	}
	
	public void process(StringTokenizer command, String Username) {

		int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
		if(userLevel < getExecutionLevel()) {
			CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
			return;
		}
		
		String pName = command.nextToken();
		if (pName == null) {
			CampaignMain.cm.toUser("AM: missing user name, use syntax " + getSyntax(), Username, true);
			return;
		}
		
		SPlayer p = CampaignMain.cm.getPlayer(pName);
		if (p == null) {
			CampaignMain.cm.toUser("AM: unable to load player " + pName, Username, true);
			return;
		}
		
		while(command.hasMoreTokens()) {
			String fName = command.nextToken();
			String value;
			if (command.hasMoreTokens()) {
				value = command.nextToken();
			} else {
				CampaignMain.cm.toUser("AM: Missing value for flag " + fName, Username, true);
				return;
			}
			if (value.equalsIgnoreCase("toggle")) {
				value = Boolean.toString(!p.getFlagStatus(fName));
			}
			String userCommand = "PF|SF|" + fName + "|" + value + "|";
			p.setFlagStatus(fName, value);
			CampaignMain.cm.toUser(userCommand, pName, false);
		}
		CampaignMain.cm.toUser("AM: Flags set for " + pName, Username, true);
	}


}
