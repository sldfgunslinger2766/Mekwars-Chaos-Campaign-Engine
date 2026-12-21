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
import mekwars.server.dataProvider.ServerCommand;

/**
 * Retrieve the MD5 of the current campaignconfig file.
 */
public class BanTargetingTimeStamp implements ServerCommand {
    private static final MMLogger LOGGER = MMLogger.create(BanTargetingTimeStamp.class);


    public void execute(Date timestamp, BinWriter out, CampaignData data) throws Exception {
    	
        String bannedAmmoTimestamp = "-1";
        File bannedAmmo = new File("./campaign/bantargeting.dat");
        
        if (bannedAmmo.exists()) {
            
            try {
                FileInputStream in = new FileInputStream(bannedAmmo);
                BufferedReader br = new BufferedReader(new InputStreamReader(in));
                bannedAmmoTimestamp = br.readLine();
                br.close();
                in.close();
                
            } catch (Exception e) {
                LOGGER.info("Error reading first line from bantargeting.dat");       
            }
        } 
        
        else
            LOGGER.info("bantargeting.dat didn't exist. returning ficticious timestamp to requesting client.");       
        
        out.println(bannedAmmoTimestamp, "BanTargetingTimeStamp");
    }

}
