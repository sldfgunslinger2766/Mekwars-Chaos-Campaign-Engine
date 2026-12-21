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
import mekwars.server.campaign.SHouse;
import mekwars.server.campaign.SPlayer;


public class TransferMoneyCommand implements Command {
	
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
		SHouse house = player.getMyHouse();

		if (player.getMyHouse().isNewbieHouse()) {
			CampaignMain.cm.toUser("AM:You may not transfer " + house.getConfig("MoneyLongName") + " while in a training faction.",Username,true);
			return;
		}
		
		//Acquire needed Data
		String targetPlayer;
		int amount;
		try {
			targetPlayer = (String) command.nextElement();
			amount = Integer.parseInt((String) command.nextElement());
		} catch (Exception e) {
			CampaignMain.cm.toUser("AM:Improper format. Try: /c transferunit#TargetPlayer#UnitID",Username,true);
			return;
		}
		
		SPlayer targetplayer = CampaignMain.cm.getPlayer(targetPlayer);
		if (targetplayer == null) {
			CampaignMain.cm.toUser("AM:Could not find a player named " + targetPlayer + ".",Username,true);
			return;
		}
		
		//no negative amounts
		if (amount < 1) {
			CampaignMain.cm.toUser("AM:You must transfer at least 1 " + house.getConfig("MoneyLongName") + ".",Username,true);
			return;
		}
		
		// check for same-ip interaction
		boolean ipcheck = Boolean.parseBoolean(house.getConfig("IPCheck"));
		if (ipcheck && CampaignMain.cm.getServer().getIP(player.getName()).toString().equals(CampaignMain.cm.getServer().getIP(targetplayer.getName()).toString())) {
			CampaignMain.cm.toUser("AM:"+targetplayer.getName() + " has the same IP as you do. You can't send them "+house.getConfig("MoneyLongName"), Username, true);
			return;
		}
		
		// if the player is neither in the faction of the target, nor fighting for that faction
		if (!targetplayer.getHouseFightingFor().equals(player.getMyHouse()) && !targetplayer.getMyHouse().equals(player.getMyHouse())) {
			CampaignMain.cm.toUser("AM:"+targetplayer.getName() + " is not from your faction! You can't send them "+house.getConfig("MoneyLongName"), Username, true);
			return;
		} 
		
		// welfare check
		if (player.getMoney() - Integer.parseInt(house.getConfig("WelfareCeiling")) <= amount) {
			CampaignMain.cm.toUser("AM:You may not send that much money!",Username,true);
			return;
		} 
		
		//do the transfer
		player.addMoney(-amount);
		targetplayer.addMoney(amount);
		CampaignMain.cm.toUser("AM:You've transferred " + CampaignMain.cm.moneyOrFluMessage(true,true,amount)+" to " + targetplayer.getName(), Username, true);
		CampaignMain.cm.toUser("AM:"+player.getName() + " sends you " +CampaignMain.cm.moneyOrFluMessage(true,true,amount)+".", targetPlayer, true);

	}
}