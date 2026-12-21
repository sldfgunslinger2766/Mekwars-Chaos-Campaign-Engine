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

import mekwars.common.UnitFactory;
import mekwars.server.campaign.SPlanet;
import mekwars.server.campaign.operations.ShortOperation;

public class NewShortResolver {
	int gameID;
	ShortOpPlayers players;
	SPlanet planet;
	ShortOperation op;
	UnitFactory factory;
	String opName;
	
	boolean canTakeLand;
	boolean canTakeUnits;
	boolean canTakeComponents;
	boolean affectsELO;
	
	private int calculateLandExchange() {
		return 0;
	}
	
	private int calculateUnitExchange() {
		return 0;
	}
	
	private int calculateComponentExchange() {
		return 0;
	}
	
	public NewShortResolver(int gameId, SPlanet p, ShortOperation o, ShortOpPlayers sop) {
		this.gameID = gameId;
		planet = p;
		op = o;
		players = sop;
		opName = op.getName();
		
		
	}
}
