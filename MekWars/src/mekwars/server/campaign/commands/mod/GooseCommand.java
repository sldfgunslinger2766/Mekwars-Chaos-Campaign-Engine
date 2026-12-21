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

package mekwars.server.campaign.commands.mod;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.commands.Command;


public class GooseCommand implements Command {
	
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
		
		try{
			String player = command.nextToken();
			SPlayer p = CampaignMain.cm.getPlayer(player);
			
			if ( p == null) {
				CampaignMain.cm.toUser("AM:Sorry you cannot find "+player+" to goose!", Username);
				return;
			}
			
			if ( p.getName().equalsIgnoreCase("torren") || p.getName().equalsIgnoreCase("spork") || userLevel < CampaignMain.cm.getServer().getUserLevel(p.getName()) ) {
				CampaignMain.cm.toUser(p.getName()+" grabs your hand and breaks it just before your able to goose 'em!", Username);
				CampaignMain.cm.toUser(Username+" tried to goose you but you deftly avoided it!",p.getName());
				CampaignMain.cm.doSendModMail("NOTE",Username + " tried to goose " + p.getName() + " and nearly lost their hand for it.");
				return;
			}
			
			
				
			CampaignMain.cm.toUser("AM:You goose " + p.getName() + ".",Username,true);
			CampaignMain.cm.toUser("AM:"+Username+" goosed you!", p.getName());
			CampaignMain.cm.doSendModMail("NOTE",Username + " goosed " + p.getName() + ".");
		}
		catch(Exception ex){
			CampaignMain.cm.toUser("AM:You really need to specify whom you would like to goose", Username);
			return;
		}
	}
}