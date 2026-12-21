/*
 * MekWars - Copyright (C) 2005
 * 
 * Original author - nmorris (urgru@users.sourceforge.net)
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

/**
 * @author Torren (Jason Tighe)
 * sends server stored mail to the user!
 * 
 */
package mekwars.server.campaign.commands;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;

// refreshfactory#planet#factory
public class RequestServerMailCommand implements Command {
	
	int accessLevel = IAuthenticator.GUEST;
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
		
        if (CampaignMain.cm.getServer().getServerMail().get(Username.toLowerCase()) != null) {
            CampaignMain.cm.toUser("PM|SERVER|" + (CampaignMain.cm.getServer().getServerMail().get(Username.toLowerCase())), Username,false);
    		CampaignMain.cm.getServer().getServerMail().remove(Username.toLowerCase());
            CampaignMain.cm.getServer().doWriteMailFile();
        }
        else
            CampaignMain.cm.toUser("AM:Sorry but you do not have any mail waiting for you.",Username,true);
	}
}