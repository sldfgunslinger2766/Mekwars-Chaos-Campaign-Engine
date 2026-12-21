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

package mekwars.server.campaign.commands;

import java.util.StringTokenizer;

import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.util.scheduler.MWScheduler;

/**
 * A command that takes a player out of active status.
 * @version 2016.10.06
 */
public class DeactivateCommand implements Command {
	
	int accessLevel = 0;
	String syntax = "";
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
		
		SPlayer p = CampaignMain.cm.getPlayer(Username);
		if (p == null) {
			CampaignMain.cm.toUser("AM:Null player. Big Failure. Report to admin immediately.",Username,true);
			return;
		}
		
		int currentStatus = p.getDutyStatus();
		if (currentStatus == SPlayer.STATUS_RESERVE) {
			CampaignMain.cm.toUser("AM:You're already on reserve duty.",Username,true);
			return;
		}
		
		if (currentStatus == SPlayer.STATUS_FIGHTING) {
			CampaignMain.cm.toUser("AM:You're currently fighting! You cannot go into the reserve!",Username,true);
			return;
		}
			
		if (System.currentTimeMillis() - p.getActiveSince() < Long.parseLong(CampaignMain.cm.getConfig("MinActiveTime")) * 1000) {
			CampaignMain.cm.toUser("AM:You haven't even reached the front yet! (Must meet minimum activity requirement before deactivating)",Username,true);
			return;
		}

		// Stop the Activity Jobs
		MWScheduler.getInstance().deactivateUser(p.getName());

		p.setActive(false);
		p.leechCount = 0;
		CampaignMain.cm.toUser("AM:[*] You've left active duty and are now in reserve.",Username,true);
		
		/*
		 * Note: Old code to stop offensive tasks was here. This is handled
		 * elsewhere now (in SHouse.doLogout and SPlayer.setActive).
		 */
		
		CampaignMain.cm.sendPlayerStatusUpdate(p,!Boolean.parseBoolean(CampaignMain.cm.getConfig("HideActiveStatus")));
	}//end process()
	
}//end DeactivateCommand class