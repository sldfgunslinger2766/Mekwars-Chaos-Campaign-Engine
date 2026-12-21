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
import mekwars.server.util.MWPasswd;

public class SetMyLogoCommand implements Command {
	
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
		
        SPlayer player = CampaignMain.cm.getPlayer(Username);
        
        if ( !command.hasMoreTokens() ){
            player.setMyLogo(player.getMyHouse().getLogo());
        }else{
    		String newLogo = command.nextToken();
    		if (MWPasswd.getRecord(Username) == null) {
    			CampaignMain.cm.toUser("AM:You cannot set a logo until you registered your Name. Please use the File Menu -> Register Nickname to do so!",Username,true);
    			return;
    		}
            // this way for some reason doesn't work anymore so I'm moving everything to SPlayer. -- Torren
            if ( newLogo.trim().length() < 1 )
                player.setMyLogo(player.getMyHouse().getLogo());
            else
                player.setMyLogo(newLogo);
        }
        CampaignMain.cm.toUser("PL|SUL|"+ player.getMyLogo(),Username,false);
		CampaignMain.cm.toUser("AM:You've set your Logo to " + player.getMyLogo(),Username,true);
		CampaignMain.cm.toUser("AM:It'll look like this: <img height=\"150\" width=\"150\" src =\"" + player.getMyLogo() +"\">",Username,true);
	}
}