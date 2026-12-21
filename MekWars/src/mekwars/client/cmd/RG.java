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

import mekwars.client.MWClient;

/**
 * @author Salient 
 * RG = Refresh GUI
 * just a command that makes the mwclient refresh
 * I'm sure there was some preexisting way of doing this
 * but I looked, and got tired of looking
 * So...
 */
public class RG extends Command {

	/**
	 * @param client
	 */
	public RG(MWClient mwclient) {
		super(mwclient);
	}

	/**
	 * @see client.cmd.Command#execute(java.lang.String)
	 */
	@Override
	public void execute(String input) {
		mwclient.refreshGUI(MWClient.REFRESH_HQPANEL);
		mwclient.refreshGUI(MWClient.REFRESH_PLAYERPANEL);
		mwclient.refreshGUI(MWClient.REFRESH_BMPANEL);
		mwclient.refreshGUI(MWClient.REFRESH_STATUS);
		mwclient.refreshGUI(MWClient.REFRESH_BATTLETABLE);
		mwclient.refreshGUI(MWClient.REFRESH_USERLIST);
	}
}
