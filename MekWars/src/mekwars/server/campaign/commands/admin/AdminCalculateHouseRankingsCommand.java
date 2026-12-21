/*
 * MekWars - Copyright (C) 2006 
 * 
 * Original author - coelocanth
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

import java.util.Collection;
import java.util.HashMap;
import java.util.StringTokenizer;
import java.util.TreeSet;

import mekwars.common.House;
import mekwars.common.Planet;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;
import mekwars.server.campaign.util.HouseRankingHelpContainer;
import mekwars.server.campaign.util.Statistics;

public class AdminCalculateHouseRankingsCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}

	//calculate faction rankings by comparing with original owner
	public void process(StringTokenizer command,String Username) {
		
		//access level check
		int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
		if(userLevel < getExecutionLevel()) {
			CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
			return;
		}
		
		//do the calculations...
		HashMap<Integer,Integer> original = new HashMap<Integer,Integer>();
		HashMap<Integer,Integer> current = new HashMap<Integer,Integer>();
		for(House h:CampaignMain.cm.getData().getAllHouses()) {
			original.put(h.getId(), 0);
			current.put(h.getId(), 0);
		}
		Collection<Planet> planets = CampaignMain.cm.getData().getAllPlanets();
		for (Planet planet:planets) {
			int originalHouseId = CampaignMain.cm.getData().getHouseByName(planet.getOriginalOwner()).getId();
			original.put(originalHouseId, original.get(originalHouseId)+100);
			for(House h:planet.getInfluence().getHouses()) {
				current.put(h.getId(), current.get(h.getId())+planet.getInfluence().getInfluence(h.getId()));
			}
		}
		
		TreeSet<HouseRankingHelpContainer> s = CampaignMain.cm.getHouseRanking();
		for (HouseRankingHelpContainer h : s) {
			h.getHouse().setInitialHouseRanking(original.get(h.getHouse().getId()));
			h.setAmount(current.get(h.getHouse().getId()));
		}
		
		CampaignMain.cm.doSendModMail("NOTE",Username + " has recalculated the faction rankings");
		CampaignMain.cm.toUser("You have recalculated the faction rankings",Username,true);
		
		String result = "SM|" + Statistics.getReadableHouseRanking(true);
		CampaignMain.cm.toUser(result,Username,false);
	}
}
