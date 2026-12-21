/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; either version 2 of the License, or (at your option)
 * any later version.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License
 * for more details.
 */

package mekwars.server.campaign.operations.resolvers;

import java.util.Vector;

import mekwars.server.campaign.SPlayer;

public class Team {
	public Vector<SPlayer> players;
	public int teamID;

	public Team(int id, Vector<SPlayer> p) {
		teamID = id;
		players = p;
	}
	
	public Team() {
		players = new Vector<SPlayer>();
	}
	
	public Vector<SPlayer> getPlayers() {
		return players;
	}
	
	int getID() {
		return teamID;
	}
	
	boolean playerPlaysFor(String name) {
		for (SPlayer p : players) {
			if (p.getName().equalsIgnoreCase(name)) {
				return true;
			}
		}
		return false;
	}
}