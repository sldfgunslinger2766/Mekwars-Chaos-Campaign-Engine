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
import mekwars.server.campaign.SArmy;
import mekwars.server.campaign.SPlayer;

public class RemoveArmyCommand implements Command {
	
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
		
		//get the player
		SPlayer p = CampaignMain.cm.getPlayer(Username);
		
		if (p == null) {
			CampaignMain.cm.toUser("AM:Null player while removing army. Report this to an admin. Remove fails.",Username,true);
			return;
		}
		
		//get ID to remove
		int id = -1;
		try {
			id = Integer.parseInt(command.nextToken());
		} catch (Exception e) {
			CampaignMain.cm.toUser("AM:Improper usage. Try: /c removearmy#ID",Username,true);
			return;
		}
		
		//try to load the army, and check for a null
		SArmy toRemove = p.getArmy(id);
		if (toRemove == null) {
			CampaignMain.cm.toUser("AM:No army with that ID. Remove failed.",Username,true);
			return;
		}
		
		if (CampaignMain.cm.getOpsManager().getShortOpForPlayer(p) != null) {
			CampaignMain.cm.toUser("AM:You may not modify your armies while in a game.",Username,true);
			return;
		}
		
		if (p.getDutyStatus() == SPlayer.STATUS_ACTIVE && toRemove.getAmountOfUnits() != 0){
			CampaignMain.cm.toUser("AM:You may not modify armies while active.",Username,true);
			return;
		}
		
		//break outs passed, so remove the army.
		p.removeArmy(id);
		p.resetWeightedArmyNumber();
		CampaignMain.cm.toUser("AM:Army #" + id + " was removed.",Username,true);
		
		
	}//end process()
}