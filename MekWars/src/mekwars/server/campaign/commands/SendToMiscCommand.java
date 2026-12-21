/*
 * MekWars - Copyright (C) 2005
 * 
 * Original author - nmorris (urgru@users.sourceforge.net)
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

package mekwars.server.campaign.commands;

import java.util.StringTokenizer;

import mekwars.server.campaign.CampaignMain;


public class SendToMiscCommand implements Command {
	
	int accessLevel = 200;
	public int getExecutionLevel(){return 200;}
	public void setExecutionLevel(int i) {accessLevel = 200;}
	String syntax = "";
	public String getSyntax() { return syntax;}

	public void process(StringTokenizer command,String Username) {
		
		String endUser = command.nextToken();
		
		if ( !Username.startsWith("[Dedicated]"))
		    return;
		
		if ( command.hasMoreTokens() ){
		    StringBuilder result = new StringBuilder();
		    while( command.hasMoreElements() ){
		        result.append(command.nextToken());
		        result.append(" ");
		    }
			CampaignMain.cm.toUser("DMML|"+Username+"|"+result.toString(),endUser,false);
		}
	}
}
	