/*
 * MekWars - Copyright (C) 2004 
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

import mekwars.client.MWClient;

/**
 * @author Imi (immanuel.scholz@gmx.de)
 */
public class BM extends Command {

	/**
	 * @param client
	 */
	public BM(MWClient mwclient) {
		super(mwclient);
	}

	/**
	 * @see client.cmd.Command#execute(java.lang.String)
	 */
	@Override
	public void execute(String input) {
		
		StringTokenizer st = decode(input);
		String cmd = st.nextToken();
		
		if (!st.hasMoreTokens())
			return;
		else if (cmd.equals("AD")) //all BM data, BM|AD|
			mwclient.getCampaign().setBMData(st.nextToken());
		else if (cmd.equals("AU")) //add BM unit BM|AU|
			mwclient.getCampaign().addBMUnit(st.nextToken());
		else if (cmd.equals("RU")) //remove BM unit, BM|RU|
			mwclient.getCampaign().removeBMUnit(st.nextToken());
		else if (cmd.equals("CU")) //change BM unit, BM|CU
			mwclient.getCampaign().changeBMUnit(st.nextToken());
		
		mwclient.refreshGUI(MWClient.REFRESH_HQPANEL);
		mwclient.refreshGUI(MWClient.REFRESH_PLAYERPANEL);
		mwclient.refreshGUI(MWClient.REFRESH_BMPANEL);
		
	}
}
