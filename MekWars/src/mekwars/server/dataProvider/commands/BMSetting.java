/*
 * MekWars - Copyright (C) 2007 
 * 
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

import java.util.Date;

import mekwars.common.CampaignData;
import mekwars.common.Equipment;
import mekwars.common.util.BinWriter;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.dataProvider.ServerCommand;

public class BMSetting implements ServerCommand {

    /**
     * @see server.dataProvider.ServerCommand#execute(java.util.Date,
     *      java.io.PrintWriter, common.CampaignData)
     */
    public void execute(Date timestamp, BinWriter out, CampaignData data)
            throws Exception {
    	out.println(CampaignMain.cm.getBlackMarketEquipmentTable().size(), "BMSetting");
    	
        for ( String key : CampaignMain.cm.getBlackMarketEquipmentTable().keySet() ){
        	Equipment bme = CampaignMain.cm.getBlackMarketEquipmentTable().get(key);
        	
            out.println(key,"BMSetting");
            out.println(bme.getMinCost(),"BMSetting");
            out.println(bme.getMaxCost(),"BMSetting");
            out.println(bme.getMinProduction(),"BMSetting");
            out.println(bme.getMaxProduction(),"BMSetting");
        }
    }
}
