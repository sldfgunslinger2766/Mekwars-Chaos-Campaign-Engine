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

package mekwars.common;

import megamek.logging.MMLogger;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;

import megamek.common.units.Entity;
import megamek.common.game.Game;
import megamek.common.Player;


public class GameWrapper implements GameInterface {
    private static final MMLogger LOGGER = MMLogger.create(GameWrapper.class);

	
	private final Game game;
	
	public GameWrapper(Game game) {
		this.game = game;
	}

	public Enumeration<Entity> getDevastatedEntities() {
		return game.getDevastatedEntities();
	}

	public Enumeration<Entity> getGraveyardEntities() {
		return game.getGraveyardEntities();
	}

	public Iterator<Entity> getEntities() {
		return game.getEntitiesVector().iterator();
	}

	public Enumeration<Entity> getRetreatedEntities() {
		return game.getRetreatedEntities();
	}

	public List<String> getWinners() {
		ArrayList<String> result = new ArrayList<String>();
		
		//TODO: Winners sometimes coming up empty. Let's see why
		
		Enumeration<Player> en = java.util.Collections.enumeration(game.getPlayersList());
		
		LOGGER.error("  :: game.getPlayers(): " + en.toString());
		LOGGER.error("  :: VictoryTeam: " + game.getVictoryTeam());
		
		while (en.hasMoreElements()){
			final Player player = en.nextElement();
			LOGGER.error("  :: ==> Player: " + player.getName().trim() + " :: Team: " + player.getTeam());
			
			if (player.getTeam() == game.getVictoryTeam()){
				result.add(player.getName().trim());
			}
		}
		return result;
	}

	public boolean hasWinner() {
		return game.getVictoryTeam() != Player.TEAM_NONE;
	}


}
