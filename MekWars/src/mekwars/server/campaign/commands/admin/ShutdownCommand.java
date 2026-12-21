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

package mekwars.server.campaign.commands.admin;

import megamek.logging.MMLogger;
import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;
import mekwars.server.campaign.util.scheduler.MWScheduler;
import mekwars.server.util.MWPasswd;


/**
 * Moving the Shutdown command from MWServ into the normal command structure.
 *
 * Syntax  /c Shutdown
 */
public class ShutdownCommand implements Command {
    private static final MMLogger LOGGER = MMLogger.create(ShutdownCommand.class);

	
	int accessLevel = IAuthenticator.ADMIN;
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
		MWScheduler.getInstance().shutdown();
		
        CampaignMain.cm.getMarket().removeAllListings();
		CampaignMain.cm.toFile();
		CampaignMain.cm.forceSavePlayers(Username);
        CampaignMain.cm.saveBannedAmmo();
        CampaignMain.cm.getDefaultPlayerFlags().save();
        CampaignMain.cm.toUser("AM:You halted the server. Have a nice day.", Username,true);
        LOGGER.info(Username + " halted the server. Have a nice day!");
        CampaignMain.cm.addToNewsFeed("Server halted!", "Server News", "");
        CampaignMain.cm.postToDiscord("Server halted!");
        try {
            MWPasswd.save();
        } catch(Exception ex) {
            LOGGER.error("Unable to save passwords before shutdown!");
            LOGGER.error("", ex);
        }
        
        System.exit(0);
	}
}