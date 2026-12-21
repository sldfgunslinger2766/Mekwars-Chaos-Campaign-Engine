/*
 * MekWars - Copyright (C) 2005 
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

import megamek.logging.MMLogger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.Date;

import mekwars.common.CampaignData;
import mekwars.common.util.BinWriter;
import mekwars.server.dataProvider.ServerCommand;

/**
 * Command which calcaulates and returns the 
 * timestamp of the current OpList.txt file.
 */
public class OpListTimestamp implements ServerCommand {
    private static final MMLogger LOGGER = MMLogger.create(OpListTimestamp.class);


    public void execute(Date timestamp, BinWriter out, CampaignData data) throws Exception {
    	
    	String oplistTimestamp = "-1";
        File opList = new File("./data/operations/OpList.txt");
    	if (opList.exists()) {
    		
    		try {
				FileInputStream in = new FileInputStream("./data/operations/OpList.txt");
				BufferedReader br = new BufferedReader(new InputStreamReader(in));
				String tempTime = br.readLine();
				br.close();
				in.close();
				
				oplistTimestamp = tempTime.substring(11);//remove "#Timestamp="
			} catch (Exception e) {
				LOGGER.info("Error reading first line from OpList.txt");       
			}
    	
    	}//end if(oplist exists)
    		
    	else
    		LOGGER.info("OpList.txt didn't exist. Returning falsified timestamp to requesting client.");
       
        out.println(oplistTimestamp, "OpListTimestamp");
        out.flush();
    }
}
