/*
 * MekWars - Copyright (C) 2004-2026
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

package mekwars.server.campaign.commands.admin;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.commands.Command;

public class AdminDestroyFactionCommand implements Command {

	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "name";

	
	public int getExecutionLevel() {
		return accessLevel;
	}

	public void setExecutionLevel(int i) {
		accessLevel = i;
		}
	
	public String getSyntax() {
		return syntax;
		}

	public void process(StringTokenizer command, String Username) {
		// TODO Auto-generated method stub
		
		/*
		 * Need to:
		 * 
		 * 1) Reassign planetary points
		 * 2) Reassign players
		 * 3) Take care of house bay units
		 * 4) Reassign factories to new build tables
		 * 5) Remove subfaction affiliations
		 * 6) Remove faction / subfaction access from operations
		 * 7) Update clients to remove faction
		 * 8) Remove faction from memory
		 * 
		 */

	}


}
