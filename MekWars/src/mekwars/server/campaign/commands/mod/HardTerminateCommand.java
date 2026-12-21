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
import mekwars.server.campaign.operations.OperationManager;
import mekwars.server.campaign.operations.ShortOperation;

public class HardTerminateCommand implements Command {
	
	int accessLevel = IAuthenticator.MODERATOR;
	String syntax = "Game Number";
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
		
		//get the Op ID and the Army ID
		int opID = -1;
		
		try {
			opID = Integer.parseInt(command.nextToken());
		} catch (Exception e) {
			CampaignMain.cm.toUser("Improper format. Try: /c hardterminate#game number",Username,true);
			return;
		}
		
		//get the player
		SPlayer tp = CampaignMain.cm.getPlayer(Username);
		if (tp == null) {
			CampaignMain.cm.toUser("Null player. Report this immediately!",Username,true);
			return;
		}
		
		//check the attack
		ShortOperation so = CampaignMain.cm.getOpsManager().getRunningOps().get(opID);
		if (so == null) {
			CampaignMain.cm.toUser("Terminate failed. Attack #" + opID + " does not exist.",Username,true);
			return;
		}
		
		//terminate
		CampaignMain.cm.getOpsManager().terminateOperation(so, OperationManager.TERM_TERMCOMMAND, tp, true);
		
		CampaignMain.cm.toUser("AM:You hard-terminated Attack #" + opID + ".",Username,true);
		//server.MWLogger.modLog(Username + " hard-terminated Attack #" + opID + ".");
		CampaignMain.cm.doSendModMail("NOTE",Username + " hard-terminated Attack #" + opID + ".");
	
	}//end process()
	
}//end ModCancelCommand