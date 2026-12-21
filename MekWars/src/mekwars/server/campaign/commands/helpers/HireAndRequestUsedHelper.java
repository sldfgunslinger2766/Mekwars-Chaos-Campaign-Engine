/*
 * MekWars - Copyright (C) 2005 
 * 
 * Original Author - Nathan Morris (urgru)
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
 * A simple helper which takes in data for 2 commands, and fires
 * their process() methods. Used to provide html/links which hire
 * and buy used units simultaneousnly (previously had to present
 * the users with 2 links, one for each command operation).
 * 
 * @urgru
 */

package mekwars.server.campaign.commands.helpers;

//imports
import java.util.StringTokenizer;

import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.BuyBaysCommand;
import mekwars.server.campaign.commands.Command;
import mekwars.server.campaign.commands.HireTechsCommand;
import mekwars.server.campaign.commands.RequestDonatedCommand;

public class HireAndRequestUsedHelper implements Command {

	int accessLevel = 0;
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	String syntax = "";
	public String getSyntax() { return syntax;}

	public void process(StringTokenizer command,String Username) {
		
		if (accessLevel != 0) {
			int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
			if(userLevel < getExecutionLevel()) {
				CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
				return;
			}
		}
		
        //find out if your are using advanced repair if so buy bays instead of hiring techs.
        boolean useBays = CampaignMain.cm.isUsingAdvanceRepair();
        
		//get number of techs to hire from the command
		String numtohire = command.nextToken();
		
		/*
		 * Assemble a new StringTokenize which contains only the
		 * Tokens needed by RequestDonatedCommand. Its safe to assume that
		 * the Request would have failed initially if any of the
		 * inputs were wrong, so just pass them along without checking.
		 */
		String requestText = "";
		while (command.hasMoreTokens())
			requestText += command.nextToken() + "#";
		
		StringTokenizer requestTokenizer = new StringTokenizer(requestText, "#");
		
        if ( useBays ){
    		//purchase bays
    		BuyBaysCommand buyCommand = new BuyBaysCommand();
    		buyCommand.process(new StringTokenizer(numtohire), Username);
        }
        else{
            //hire the techs
            HireTechsCommand hireCommand = new HireTechsCommand();
            hireCommand.process(new StringTokenizer(numtohire), Username);
        }
		
		//fire the request
		RequestDonatedCommand requestCommand = new RequestDonatedCommand();
		requestCommand.process(requestTokenizer, Username);
		
	}//end process()
	
}//end HireAndRequestNewHelper