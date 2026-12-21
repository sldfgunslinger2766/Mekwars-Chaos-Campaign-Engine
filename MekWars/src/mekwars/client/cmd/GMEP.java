/*
 * MekWars - Copyright (C) 2004 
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

package mekwars.client.cmd;

import java.util.StringTokenizer;

import mekwars.client.MWClient;

/**
 * @@author Torren (Jason Tighe)
 * 
 * Used for Game Map Edge Placement
 * Normally used when you have buildings being placed on the map
 * and want the defender to start near them.
 * 
 */

public class GMEP extends Command {

	/**
	 * @see Command#Command(MMClient)
	 */
	public GMEP(MWClient mwclient) {
		super(mwclient);
	}

	/**
	 * @see client.cmd.Command#execute(java.lang.String)
	 */
	@Override
	public void execute(String input) {
		StringTokenizer st = decode(input);
        int edge = Integer.parseInt(st.nextToken());
        mwclient.setPlayerStartingEdge(edge);
	}
}
