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

/**
 * @author jtighe
 * 
 * Command Saves the black market sales and Production data.
 */
package mekwars.server.campaign.commands.admin;

import megamek.logging.MMLogger;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.StringTokenizer;

import mekwars.common.Equipment;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;

public class AdminSaveBlackMarketConfigsCommand implements Command {
    private static final MMLogger LOGGER = MMLogger.create(AdminSaveBlackMarketConfigsCommand.class);

	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}
	
	public void process(StringTokenizer command,String Username) {
		
		//access level check
		int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
		if(userLevel < getExecutionLevel()) {
			CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
			return;
		}
		
		
		try{
			PrintStream ps = new PrintStream(new FileOutputStream("./data/blackmarketsettings.dat"));
			ps.println("#Timestamp="+System.currentTimeMillis());
            
			for ( String key : CampaignMain.cm.getBlackMarketEquipmentTable().keySet() ) {
				Equipment bme = CampaignMain.cm.getBlackMarketEquipmentTable().get(key);
				if (bme.getMaxProduction() <= 0 )
					continue;
				ps.print(bme.getEquipmentInternalName());
				ps.print("#");//if the maxCost is less then mincost set min cost to the same as max
				ps.print(Math.min(bme.getMaxCost(),bme.getMinCost()));
				ps.print("#");
				ps.print(bme.getMaxCost());
				ps.print("#");//if the maxProduction is less then minProduction set minProduction to the same as max.
				ps.print(Math.min(bme.getMaxProduction(),bme.getMinProduction()));
				ps.print("#");
				ps.print(bme.getMaxProduction());
				ps.println("#");
			}
			ps.close();
		} catch (FileNotFoundException fe) {
			LOGGER.error("blackmarketsettings.dat not found");
		} catch (Exception ex) {
			LOGGER.error("", ex);
		}   

		CampaignMain.cm.toUser("AM:Black Market Settings saved!",Username,true);
		CampaignMain.cm.doSendModMail("NOTE",Username + " has saved the Black Market Settings");
		
	}//end process
}