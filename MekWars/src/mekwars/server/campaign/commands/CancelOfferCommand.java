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
import mekwars.server.campaign.mercenaries.ContractInfo;

public class CancelOfferCommand implements Command {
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
		
		boolean contractRemoved = false;
		String receivingPlayerName = "";
		for (int i = 0; i < CampaignMain.cm.getUnresolvedContracts().size(); i++) {
			ContractInfo info = CampaignMain.cm.getUnresolvedContracts().get(i);
			if (info.getOfferingPlayerName().equalsIgnoreCase(Username)) {
				//if contract belong to offering player, remove the contract and set boolean to true
				receivingPlayerName = info.getPlayerName();
				CampaignMain.cm.getUnresolvedContracts().remove(i);
				contractRemoved = true;
				CampaignMain.cm.getUnresolvedContracts().trimToSize();
				break;
			}//end if(offering player has contract outstanding)
		}//end for(length of vector)
		if (contractRemoved == true) {
			CampaignMain.cm.toUser("AM:You have cancelled your offer to " + receivingPlayerName,Username,true);
			CampaignMain.cm.toUser(Username + " has rescinded his contract offer",receivingPlayerName,true);
		}//end if(a contract was removed)
		else if (contractRemoved == false) {
			CampaignMain.cm.toUser("AM:There was no outstanding contract to cancel!",Username,true);
		}//end elseif(no contract was removed)
	}//end process
}