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
 * their process() methods. Used to provide html/link which removes one
 * no-play entry and adds another simultaneousnly (previously had to
 * present the users with 2 links, one for each command operation).
 * 
 * @urgru
 */

package mekwars.server.campaign.commands.helpers;

//imports
import java.util.StringTokenizer;

import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;
import mekwars.server.campaign.commands.NoPlayCommand;

public class RemoveAndAddNoPlayHelper implements Command {
	
	//process the command.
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
		
		String nameToRemove = "remove#" + command.nextToken() + "#CONFIRM";
		String nameToAdd = "add#" + command.nextToken() + "#CONFIRM";
		
		StringTokenizer removeTokenizer = new StringTokenizer(nameToRemove, "#");
		StringTokenizer addTokenizer = new StringTokenizer(nameToAdd, "#");
		
		//do the remove
		NoPlayCommand noplayCommand = new NoPlayCommand();
		noplayCommand.process(removeTokenizer, Username);
		
		//then the add
		noplayCommand.process(addTokenizer, Username);
		
	}//end process()
	
}//end HireAndRequestNewHelper