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

import java.util.ArrayList;
import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.commands.Command;
import mekwars.server.campaign.operations.OperationManager;
import mekwars.server.campaign.operations.ShortOperation;

public class AdminTerminateAllCommand implements Command {
	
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
		
		//get the player
		SPlayer tp = CampaignMain.cm.getPlayer(Username);
		if (tp == null) {
			CampaignMain.cm.toUser("Null player. Report this immediately!",Username,true);
			return;
		}
		
		//determine which should cancel
		ArrayList<ShortOperation> opsToCancel = new ArrayList<ShortOperation>();		
		for (ShortOperation currO : CampaignMain.cm.getOpsManager().getRunningOps().values()) {
			if (currO.getStatus() != ShortOperation.STATUS_REPORTING && currO.getStatus() != ShortOperation.STATUS_FINISHED)
				opsToCancel.add(currO);
		}
		
		//do the cancelling
		for (ShortOperation currO : opsToCancel) {
			CampaignMain.cm.getOpsManager().terminateOperation(currO, OperationManager.TERM_TERMCOMMAND, tp);
		}

		//MWLogger.modLog(Username + " terminated all unfinished games.");
		CampaignMain.cm.doSendToAllOnlinePlayers(Username + " terminated all unfinished games.", true);
		CampaignMain.cm.doSendModMail("NOTE",Username + " terminated all unfinished games.");
		
	}//end process()
}//end AdminTerminateAllCommand