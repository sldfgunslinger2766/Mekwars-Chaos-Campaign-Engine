/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; either version 2 of the License, or (at your option)
 * any later version.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License
 * for more details.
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
