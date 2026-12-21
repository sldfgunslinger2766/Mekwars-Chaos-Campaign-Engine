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

package mekwars.client.gui.commands;

import java.awt.event.ActionEvent;
import java.util.StringTokenizer;

import mekwars.client.MWClient;

/**
 * Ping command
 */
public class PingGCmd extends CGUICommand
{
	/**
     * 
     */
    private static final long serialVersionUID = -1052902282489028283L;

    public PingGCmd(MWClient mwclient)
	{
		super(mwclient);
		name = "ping";
		command = "ping";
	}

	@Override
	public boolean execute(String input) {
		StringTokenizer ST = new StringTokenizer(input, " ");
		if (check(ST.nextToken())) {
			input = decompose(input);
			send(input + delimiter + String.valueOf(System.currentTimeMillis()));
			return true;
		}
		//else {
		return false;
	}

	public void actionPerformed(ActionEvent e) {}
}