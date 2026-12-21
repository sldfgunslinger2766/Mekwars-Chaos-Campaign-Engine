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

import java.awt.Dimension;
import java.util.StringTokenizer;

import mekwars.client.MWClient;
import mekwars.common.util.TokenReader;

/**
 * @author Imi (immanuel.scholz@gmx.de)
 */
public class PE extends Command {

	/**
	 * @see Command#Command(MMClient)
	 */
	public PE(MWClient mwclient) {
		super(mwclient);
	}

	/**
	 * @see client.cmd.Command#execute(java.lang.String)
	 */
	@Override
	public void execute(String input) {
		StringTokenizer st = decode(input);
		mekwars.common.PlanetEnvironment pe = new mekwars.common.PlanetEnvironment(st.nextToken());
		int xsize = TokenReader.readInt(st);
		int ysize = TokenReader.readInt(st);
		int mapMedium = TokenReader.readInt(st);
		if (pe.isStaticMap())
			mwclient.setEnvironment(pe, new Dimension(pe.getXSize(),pe.getYSize()),mapMedium);
		else
			mwclient.setEnvironment(pe, new Dimension(xsize,ysize), mapMedium);
	}
}
