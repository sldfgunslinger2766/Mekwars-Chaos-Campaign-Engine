/*
 * MekWars - Copyright (C) 2007  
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

import mekwars.common.util.AuditLog;
import java.util.StringTokenizer;


public class SendClientDataCommand implements Command {
	
	public int getExecutionLevel(){return 0;}
	public void setExecutionLevel(int i) {}
	String syntax = "";
	public String getSyntax() { return syntax;}

	public void process(StringTokenizer command,String Username) {
		
		try{

			StringBuilder userData = new StringBuilder("USERDATA:");
			StringBuilder verifyData = new StringBuilder("File Info for " + Username + ": ");
			userData.append(Username);
			userData.append(";");
			
			int count = 0;

			while ( command.hasMoreElements() ){
				if (count == 0) {
					// what file we're running
					verifyData.append(command.nextToken());
				} else if (count ==1 ) {
					// MD5
					verifyData.append("  MD5: " + command.nextToken());
				} else if (count == 2) {
					// MMNet MD5
					verifyData.append("  MegaMek MD5: " + command.nextToken());
				} else {
					userData.append(command.nextToken() + ";");
				}
				count++;
			}
			AuditLog.ip(userData.toString());
			AuditLog.ip(verifyData.toString());
		}catch (Exception ex){
			//do nothing
		}
	}//end process
	
}//end AttackFromReserveCommand