/*
 * MekWars - Copyright (C) 2006
 * 
 * Original author - Jason Tighe (torren@users.sourceforge.net)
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

import megamek.logging.MMLogger;
import mekwars.common.util.AuditLog;
import java.util.StringTokenizer;

import mekwars.server.MWChatServer.MWChatServer;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;


/**
 * Moving the Kick command from MWServ into the normal command structure.
 *
 * Syntax  /c Kick#Player
 */
public class KickCommand implements Command {
    private static final MMLogger LOGGER = MMLogger.create(KickCommand.class);

	
	int accessLevel = IAuthenticator.MODERATOR;
	String syntax = "Player Name";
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
		
		String toKick = null;
		try {
			toKick = command.nextToken();
		} catch (Exception e) {
			CampaignMain.cm.toUser("Improper format. Try: /c kick#NAME", Username);
        	return;
		}

		if (CampaignMain.cm.getServer().isAdmin(toKick) && !Username.startsWith("[Dedicated]")) {
			CampaignMain.cm.toUser("AM:You may not kick an admin.", Username);
			return;
		}
		
		CampaignMain.cm.toUser("AM:You were kicked by " + Username,toKick,true);
		CampaignMain.cm.toUser("PL|GBB|Bye Bye", toKick,false);
		
		//Use this to kick ghost players from the clients.
		CampaignMain.cm.getServer().sendRemoveUserToAll(toKick,false);
		CampaignMain.cm.getServer().sendChat("AM:"+Username + " kicked " + toKick);
		AuditLog.mod(Username + " kicked " + toKick);
		
		/*try {
			Thread.sleep(100);//Why do we sleep here? Anyone?
		} catch (Exception ex) {
			MWLogger.errLog(ex);
		} */       
		
		try {
			
			CampaignMain.cm.getOpsManager().doDisconnectCheckOnPlayer(toKick);
			CampaignMain.cm.doLogoutPlayer(toKick);
			if (CampaignMain.cm.getServer().getClient(MWChatServer.clientKey(toKick)) != null)
				CampaignMain.cm.getServer().killClient(toKick,Username);
			
		} catch (Exception ex) {
			LOGGER.error("", ex);
		}
       

	}
}