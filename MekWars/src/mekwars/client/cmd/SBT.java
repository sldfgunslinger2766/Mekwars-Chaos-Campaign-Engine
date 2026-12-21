/*
 * MekWars - Copyright (C) 2010 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megamek)
 * Original author Helge Richter (McWizard)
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
import java.util.Vector;

import mekwars.client.MWClient;

/**
 * @author Spork (billypinhead@users.sourceforge.net)
 */
public class SBT extends Command {

	/**
	 * @see Command#Command(MMClient)
	 */
	public SBT(MWClient mwclient) {
		super(mwclient);
	}

	/**
	 * @see client.cmd.Command#execute(java.lang.String)
	 */
	@Override
	public void execute(String input) {
		StringTokenizer st = decode(input);
		mwclient.getData().getBannedTargetingSystems().clear();
		Vector<Integer> bans = new Vector<Integer>(1,1);
		while(st.hasMoreTokens()) {
			int ban = Integer.parseInt(st.nextToken());
			if (ban != 0 ) {
				// Don't ban standard TS
				bans.add(ban);
			}
		}
		mwclient.getData().setBannedTargetingSystems(bans);
	}
}
