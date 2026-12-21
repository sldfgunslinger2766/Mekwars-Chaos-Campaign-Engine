/*
 * MekWars - Copyright (C) 2004-2026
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

package mekwars.server.campaign.operations.resolvers;

import megamek.logging.MMLogger;
import java.util.HashMap;
import java.util.Vector;

import mekwars.common.CampaignData;
import mekwars.server.campaign.SPlayer;

public class ShortOpPlayers {
    private static final MMLogger LOGGER = MMLogger.create(ShortOpPlayers.class);

	private HashMap<Integer, Team> teams;
	
	public void addTeam(int id, Vector<SPlayer> p) {
		Team t = new Team(id, p);
		teams.put(Integer.valueOf(id), t);
	}
	
	/**
	 * @author Spork
	 * @param id
	 * @return Team if the id exists, null if not
	 */
	public Team getTeam(int id) {
		return teams.get(id);
	}
	
	/**
	 * Temporary method for troubleshooting
	 */
	public void reportTeams() {
		for( int id : teams.keySet()) {
			LOGGER.debug("SOP Reporting: TeamID " + id);
			Team t = getTeam(id);
			for(SPlayer p : t.getPlayers()) {
				LOGGER.debug("==> " + p.getName());
			}
		}
	}
	
	/**
	 * @author Spork
	 * 
	 * @param pName - the name of the player to find
	 * @return int teamID.  If the player is not found, the method returns -1
	 */
	int getTeamByPlayer(String pName) {
		for(Team t : teams.values()) {
			if(t.playerPlaysFor(pName)) {
				return t.getID();
			}
		}
		return -1;
	}
	
	public ShortOpPlayers() {
		teams = new HashMap<Integer, Team>();
	}
}
