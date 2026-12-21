/*
 * MekWars - Copyright (C) 2007 
 *
 * Original author - jtighe (torren@users.sourceforge.net)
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

/**
 * Strip the Players parts cache.
 */
public class StripAllPartsCacheCommand implements Command {
	
	int accessLevel = IAuthenticator.MODERATOR;
	String syntax = "Player Name#CONFIRM";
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
		
		if ( !CampaignMain.cm.getBooleanConfig("UsePartsRepair") ){
            CampaignMain.cm.toUser("Parts repair not used on this server!",Username);
            return;
		}
		//get the player you wish to use
        
        if ( !command.hasMoreTokens() ){
            CampaignMain.cm.toUser("Syntax: StripAllPartsCache#Name#CONFIRM",Username);
            return;
        }
		SPlayer p = CampaignMain.cm.getPlayer(command.nextToken());

        if ( !command.hasMoreTokens() ){
            CampaignMain.cm.toUser("Syntax: StripAllPartsCache#Name#CONFIRM",Username);
            return;
        }

        String confirm = command.nextToken();
        
        if ( !confirm.equals("CONFIRM") ){
            CampaignMain.cm.toUser("Syntax: StripAllPartsCache#Name#CONFIRM",Username);
            return;
        }

        p.getUnitParts().clear();
        
        CampaignMain.cm.toUser("PL|CPPC", Username);
        CampaignMain.cm.doSendModMail("NOTE",Username+" has stripped all of "+p.getName()+"'s parts cache.");
	}
}