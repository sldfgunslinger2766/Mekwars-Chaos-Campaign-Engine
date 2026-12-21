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

import megamek.logging.MMLogger;
import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlanet;
import mekwars.server.campaign.SUnitFactory;
import mekwars.server.campaign.commands.Command;

// AdminLockPlanet#Planet#factory#true/false
public class AdminLockFactoryCommand implements Command {
    private static final MMLogger LOGGER = MMLogger.create(AdminLockFactoryCommand.class);

	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "Planet#factory#true/false";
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
			SPlanet p = (SPlanet) CampaignMain.cm.getData().getPlanetByName(command.nextToken());
			if (p == null){
				CampaignMain.cm.toUser("Unknown planet!",Username,true);
				return;   
			}
			
			SUnitFactory uf = (SUnitFactory)CampaignMain.cm.getData().getFactoryByName(p,command.nextToken());
			if ( uf == null ){
				CampaignMain.cm.toUser("Unknown factory!",Username,true);
				return;               
			}
			
			boolean lock; 
			if (command.hasMoreElements())
				lock = Boolean.parseBoolean(command.nextToken());
			else {
				if (uf.isLocked())
					lock = false;
				else
					lock = true;
			}
			uf.setLock(lock);
			
			if (lock) {
				
				//set 9999 miniticks so factory can be used. use add instead of set so HSUpdates are sent.
				int currMiniTicks = uf.getTicksUntilRefresh();
				uf.addRefresh(9999 - currMiniTicks, true);
				
				//send messages
				CampaignMain.cm.toUser("You locked "+ uf.getName()+" on planet "+p.getName(),Username,true);
				//server.MWLogger.modLog(Username + " has locked "+ uf.getName()+" on planet "+p.getName());
				CampaignMain.cm.doSendModMail("NOTE",Username + " has locked "+ uf.getName()+" on planet "+p.getName());
				
			}
			else {
				
				//reset miniticks so factory can be used. use add instead of set so HSUpdates are sent.
				int miniTicksToRemove = uf.getTicksUntilRefresh();
				uf.addRefresh(-miniTicksToRemove, true);
				
				//send messages
				CampaignMain.cm.toUser("You unlocked "+ uf.getName()+" on planet "+p.getName(),Username,true);
				//server.MWLogger.modLog(Username + " has unlocked "+ uf.getName()+" on planet "+p.getName());
				CampaignMain.cm.doSendModMail("NOTE",Username + " has unlocked "+ uf.getName()+" on planet "+p.getName());
			}

		} catch (Exception ex){
			CampaignMain.cm.toUser("Command failed. Make sure format was: /c adminlockfactory#planetname#factoryname", Username, true);
			LOGGER.error("", ex);
		}
		
	}
}