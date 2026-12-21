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


import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;

public class AdminSetServerAmmoBanCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "Munition Number";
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
		
		String ammoName = "";
		try{
			ammoName = command.nextToken();
		}
		catch (Exception ex){
			CampaignMain.cm.toUser("Invalid syntax. Try: adminsetserveradmmoban#munitionnumber",Username,true);
		}
		
		if ( CampaignMain.cm.getServerBannedAmmo().get(ammoName)!= null ){
			CampaignMain.cm.getServerBannedAmmo().remove(ammoName);
            CampaignMain.cm.getData().setServerBannedAmmo(CampaignMain.cm.getServerBannedAmmo());
			ammoName = CampaignMain.cm.getData().getMunitionsByNumber().get(Long.parseLong(ammoName));
			CampaignMain.cm.toUser("Server-wide ban on " + ammoName + " lifted.",Username,true);
			CampaignMain.cm.doSendModMail("NOTE",Username + " lifted the server-wide ban on " + ammoName+ ".");
		}
		else {
			CampaignMain.cm.getServerBannedAmmo().put(ammoName,"banned");
            CampaignMain.cm.getData().setServerBannedAmmo(CampaignMain.cm.getServerBannedAmmo());
			ammoName = CampaignMain.cm.getData().getMunitionsByNumber().get(Long.parseLong(ammoName));
			CampaignMain.cm.toUser(ammoName + " banned server-wide.",Username,true);
			CampaignMain.cm.doSendModMail("NOTE",Username + " banned " + ammoName+ " server-wide.");
		}
		
        CampaignMain.cm.saveBannedAmmo();
	}
}