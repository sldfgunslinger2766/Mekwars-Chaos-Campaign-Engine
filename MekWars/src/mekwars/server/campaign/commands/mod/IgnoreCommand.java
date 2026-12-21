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

import java.util.StringTokenizer;

import mekwars.server.MWClientInfo;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;


/**
 * Moving the Ignore command from MWServ into the normal command structure.
 *
 * Syntax  /c Ignore#Player
 */
public class IgnoreCommand implements Command {
	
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
        
        String user = command.nextToken();
        MWClientInfo client = CampaignMain.cm.getServer().getUser(user);
        
        //Offline users may only be de-listed.
        if (client.getName().equals("Nobody")) {
        	   CampaignMain.cm.getServer().getIgnoreList().remove(user);
               CampaignMain.cm.getServer().getFactionLeaderIgnoreList().remove(client.getName());
               //MWLogger.modLog(Username + " unmuted " + client.getName());
               CampaignMain.cm.toUser("AM:You set " + user + " to be ignored to: false. He/She is currently not in the channel.", Username);
               return;
        }
        
        //standard mute/unmute
        if (CampaignMain.cm.getServer().getIgnoreList().indexOf(client.getName()) == -1) {
        	CampaignMain.cm.getServer().getIgnoreList().add(client.getName());
        	//MWLogger.modLog(Username + " muted " + client.getName());
        	CampaignMain.cm.getServer().sendChat("AM:"+Username + " muted " + client.getName());
        } else {
        	CampaignMain.cm.getServer().getIgnoreList().remove(client.getName());
        	CampaignMain.cm.getServer().getFactionLeaderIgnoreList().remove(client.getName());
        	CampaignMain.cm.getServer().sendChat("AM:"+Username + " unmuted " + client.getName());
        	//MWLogger.modLog(Username + " unmuted " + client.getName());
        }

	}
}