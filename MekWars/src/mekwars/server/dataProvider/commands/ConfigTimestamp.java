/*
 * MekWars - Copyright (C) 2004 
 * 
 * Original Author: nmorris (urgru@users.sourceforge.net)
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
//import java.io.BufferedReader;
//import java.io.FileInputStream;
//import java.io.InputStreamReader;
//import server.campaign.CampaignMain;
import mekwars.server.dataProvider.ServerCommand;

/**
 * Retrieve the MD5 of the current campaignconfig file.
 */
public class ConfigTimestamp implements ServerCommand {
    private static final MMLogger LOGGER = MMLogger.create(ConfigTimestamp.class);


    public void execute(Date timestamp, BinWriter out, CampaignData data) throws Exception {
    	
    	String serverConfigTimestamp = "-1";
        File serverConfig = new File("./data/campaignconfig.txt");
    	
        if (serverConfig.exists()) {
        	 
			try {
				FileInputStream in = new FileInputStream("./data/campaignconfig.txt");
				BufferedReader br = new BufferedReader(new InputStreamReader(in));
				String tempTime = br.readLine();
				br.close();
				in.close();
				
				serverConfigTimestamp = tempTime.substring(11);//remove "#Timestamp="
			} catch (Exception e) {
				LOGGER.info("Error reading first line from campaignconfig.txt");       
			}
    	} 
        
        else
        	LOGGER.info("campaignconfig.txt didn't exist. returning ficticious timestamp to requesting client.");       
        
        out.println(serverConfigTimestamp, "ConfigTimestamp");
    }
}
