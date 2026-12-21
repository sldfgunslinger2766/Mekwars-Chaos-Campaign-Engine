/*
 * MekWars - Copyright (C) 2004 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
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

package mekwars.server.dataProvider.commands;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.Date;

import mekwars.common.CampaignData;
import mekwars.common.util.BinWriter;
import mekwars.server.dataProvider.ServerCommand;

/**
 * Retrieve all planet information (if the data cache is lost at client side)
 * 
 * @author Imi (immanuel.scholz@gmx.de)
 */
public class BannedAmmo implements ServerCommand {

    /**
     * @see server.dataProvider.ServerCommand#execute(java.util.Date,
     *      java.io.PrintWriter, common.CampaignData)
     */
    public void execute(Date timestamp, BinWriter out, CampaignData data)
            throws Exception {
    		FileInputStream configFile; 
    	    try{
    	    	configFile = new FileInputStream("./campaign/banammo.dat");
    	    }catch (FileNotFoundException FNFE){
    			FileOutputStream ban = new FileOutputStream("./campaign/banammo.dat");
    			PrintStream p = new PrintStream(ban);
    			
    			//server banned ammo
    			p.println(System.currentTimeMillis());
    			p.println("server#");
    			ban.close();
    			p.close();
    			configFile = new FileInputStream("./campaign/banammo.dat");
    	    }
            BufferedReader config = new BufferedReader(new InputStreamReader(configFile));
            
            while (config.ready()) {
                out.println(config.readLine(),"BannedAmmo");
            }
            config.close();
            configFile.close();
        }
}
