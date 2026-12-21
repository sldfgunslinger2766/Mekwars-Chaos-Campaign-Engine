/*
 * MekWars - Copyright (C) 2004 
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

package mekwars.server.campaign.commands.mod;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.commands.Command;

public class ModDeactivateCommand implements Command {
	
	int accessLevel = IAuthenticator.MODERATOR;
	String syntax = "Player Name";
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
		
		String targetPlayerString = (String) command.nextElement();
		SPlayer targetPlayer = CampaignMain.cm.getPlayer(targetPlayerString);
		
		if (targetPlayer == null) {
			CampaignMain.cm.toUser(targetPlayerString + " cannot be found.",Username,true);
			return;
		}
		
		if (targetPlayer.getDutyStatus() == SPlayer.STATUS_FIGHTING) {
			CampaignMain.cm.toUser(targetPlayerString + " is fighting. Cancel his game before deactivating.",Username,true);
			return;
		}
		
		if (targetPlayer.getDutyStatus() != SPlayer.STATUS_ACTIVE) {
			CampaignMain.cm.toUser("Target player is logged out or is already in reserve state. Nice try though.",Username,true);
			return;
		}
		
		//the above caught all non-active players, so can continure assuming activity.
		targetPlayer.setActive(false);
		CampaignMain.cm.toUser(Username + " forced you to return to reserve duty.",targetPlayerString,true);
		CampaignMain.cm.toUser("You forced " + targetPlayerString + " into reserve status.",Username,true);
		//server.MWLogger.modLog(Username + " force-deactivated " + targetPlayerString + ".");
		CampaignMain.cm.doSendModMail("NOTE",Username + " force-deactivated " + targetPlayerString + ".'");
		CampaignMain.cm.sendPlayerStatusUpdate(targetPlayer,!Boolean.parseBoolean(CampaignMain.cm.getConfig("HideActiveStatus")));	
		
	}//end process()
	
}//end ModCancelCommand