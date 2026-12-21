/*
 * MekWars - Copyright (C) 2006
 * 
 * Original author - jtighe (torren@users.sourceforge.net)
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

import megamek.logging.MMLogger;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.StringTokenizer;

import mekwars.client.MWClient;

/**
 * @author Torren
 * Ded MegaMekLog
 */
public class DMML extends Command {
    private static final MMLogger LOGGER = MMLogger.create(DMML.class);


	/**
	 * @see Command#Command(MMClient)
	 */
	public DMML(MWClient mwclient) {
		super(mwclient);
	}

	/**
	 * @see client.cmd.Command#execute(java.lang.String)
	 */
	@Override
	public void execute(String input) {
		StringTokenizer st = decode(input);
        if (st.hasMoreElements())
        {
        	String logName = st.nextToken();
        	
        	File logFile = new File("./logs/"+logName+".log");
        	
        	try {
        		logFile.createNewFile();
        		FileOutputStream fos = new FileOutputStream(logFile,true);
    			PrintStream p = new PrintStream(fos);

    			while ( st.hasMoreElements() ){
    			    p.append(st.nextToken());
    			    p.append(" ");
    			}
    			p.append('\n');
    			p.flush();
    			p.close();
        	}catch(Exception ex) {
        		LOGGER.error("", ex);
        	}
        }
	}
}
