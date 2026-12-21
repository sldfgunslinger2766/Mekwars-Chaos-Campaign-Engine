/*
 * MekWars - Copyright (C) 2005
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

package mekwars.server.campaign.commands.mod;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.commands.Command;
import mekwars.server.campaign.operations.ShortOperation;


public class ModGamesCommand implements Command {
	
	int accessLevel = IAuthenticator.MODERATOR;
	String syntax = "[Faction]";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}
	
	public void process(StringTokenizer command,String Username) {
		
		int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
		if(userLevel < getExecutionLevel()) {
			CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
			return;
		}
		
		//load player
		SPlayer p = CampaignMain.cm.getPlayer(Username);
		if (p == null) {
			CampaignMain.cm.toUser("Null player. Contact an administrator to report this, immediately!",Username,true);
			return;
		}
		
		//sort for a specific faction?
		boolean factionSort = false;
		String factionName = "";
		
		//look for a filtration string
		if (command.hasMoreElements()) {
			try {
				factionName = command.nextToken().toLowerCase();
				if (!factionName.equals("") && !factionName.startsWith(" "))
					factionSort = true;
			} catch (Exception ex) {
				CampaignMain.cm.toUser("Games command failed. Check your input. It should be:" +
						"/c modames (to get all games) or /c modgames#faction (for a filtered list)",Username,true);
				return;
			}
		}
		
		//setup headers
		String runningGames = "<h2>Running Games (MOD VIEW):</h2><br>";
		String finishedGames = "<h2>Finished Games (MOD VIEW):</h2><br>";
		
		int runningGamesCount = 0;
		int finishedGamesCount = 0;
		
		for (ShortOperation currO : CampaignMain.cm.getOpsManager().getRunningOps().values()) {
			
			//filter, if we're sorting by faction
			if (factionSort && !currO.hasPlayerWhoseHouseBeginsWith(factionName))
				continue;
			
			//get the infoString appropriate for the player
			String currInfo = "";
			currInfo += currO.getInfo(true,true) + "<br>";
			
			//if the game is finished, add it to finishedGames
			if (currO.getStatus() == ShortOperation.STATUS_FINISHED) {
				finishedGames += currInfo;
				finishedGamesCount++;
			}
			
			//add waiting, running and reporting games to runningGames
			else {
				runningGames += currInfo;
				runningGamesCount++;
			}
		}
		
		if (runningGamesCount == 0)
			runningGames += "- None<br>";
		
		if (finishedGamesCount ==0)
			finishedGames += "- None<br>";
		
		CampaignMain.cm.toUser("SM|" + runningGames + finishedGames, Username, false);
		
		//show use of command to mods.
		//server.MWLogger.modLog(Username + " used /c modgames.");
		CampaignMain.cm.doSendModMail("NOTE",Username + " used /c modgames.");
	}
}