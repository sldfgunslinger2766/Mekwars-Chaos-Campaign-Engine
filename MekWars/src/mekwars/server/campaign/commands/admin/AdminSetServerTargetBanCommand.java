/*
 * MekWars - Copyright (C) 2010 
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
import java.util.Vector;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;

public class AdminSetServerTargetBanCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "Banned TargetSystem String - list of integers separated by #";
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
		
		CampaignMain.cm.getData().getBannedTargetingSystems().clear();
		Vector<Integer> bans = new Vector<Integer>(1,1);
		while (command.hasMoreTokens()) {
			bans.add(Integer.parseInt(command.nextToken()));
		}
		CampaignMain.cm.getData().setBannedTargetingSystems(bans);
		
		// Send updates to everyone
		StringBuilder sb = new StringBuilder();
		sb.append("SBT|");
		for (int ban : bans) {
			sb.append(ban);
			sb.append("|");
		}
		CampaignMain.cm.saveBannedTargetSystems();
		CampaignMain.cm.doSendToAllOnlinePlayers(sb.toString(), false);
		CampaignMain.cm.toUser("AM: Server Target Bans set", Username, true);
	}
}