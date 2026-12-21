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
