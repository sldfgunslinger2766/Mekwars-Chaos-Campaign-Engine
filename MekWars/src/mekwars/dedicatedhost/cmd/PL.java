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

package mekwars.dedicatedhost.cmd;

import java.util.StringTokenizer;

import mekwars.dedicatedhost.MWDedHost;

/**
 * @author Imi (immanuel.scholz@gmx.de)
 */

public class PL extends Command {
	
	/**
	 * @param client
	 */
	public PL(MWDedHost mwclient) {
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

		if(cmd.equals("GBB"))//Go bye bye
			mwclient.getConnector().closeConnection();
        else if(cmd.equals("RSOD"))//Retrieve Short Op Data
            mwclient.retrieveOpData("short",st.nextToken());
        else if(cmd.equals("UCP"))//Update/Set a clients param
            mwclient.updateParam(st);
        else if ( cmd.equals("RMF") ) {
        	mwclient.retrieveMul(st.nextToken());
        } else if ( cmd.equals("UAR") ) {
            while ( st.hasMoreTokens() ){
                mwclient.getConfig().setParam(st.nextToken(), st.nextToken());
            }
            mwclient.getConfig().saveConfig();
        }
		else
			return;
	}
}
