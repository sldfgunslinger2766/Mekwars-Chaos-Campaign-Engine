/*
 * MekWars - Copyright (C) 2008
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

import megamek.logging.MMLogger;
import java.util.StringTokenizer;

import mekwars.common.util.TokenReader;
import mekwars.dedicatedhost.MWDedHost;

public class SSC extends Command {
    private static final MMLogger LOGGER = MMLogger.create(SSC.class);

	
	public SSC(MWDedHost mwclient) {
		super(mwclient);
	}
	
	/**
	 * @see client.cmd.Command#execute(java.lang.String)
	 */
	@Override
	public void execute(String input) {

	    try {
	        StringTokenizer st = decode(input);
	        
	        while ( st.hasMoreTokens() ) {
	            mwclient.getServerConfigs().put(TokenReader.readString(st), TokenReader.readString(st));
	        }
	    }catch( Exception ex) {
	        LOGGER.error("", ex);
	    }
		//mwclient.setWaiting(false);
	}//end execute
}//end SC.java
