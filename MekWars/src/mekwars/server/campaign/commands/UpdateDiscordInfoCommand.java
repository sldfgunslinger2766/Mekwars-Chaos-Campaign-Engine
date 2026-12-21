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

package mekwars.server.campaign.commands;

import java.util.StringTokenizer;

import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;

public class UpdateDiscordInfoCommand implements Command 
{
	int accessLevel = 1;
	String syntax = "updatediscordinfo id";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}

	public void process(StringTokenizer command,String Username) 
	{
		//access level checks
		int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
		
		if(userLevel < getExecutionLevel()) 
		{
			CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
			return;
		}

		if(!Boolean.parseBoolean(CampaignMain.cm.getConfig("Enable_BotPlayerInfo"))) 
		{
			CampaignMain.cm.toUser("AM:This command is disabled on this server.",Username,true);
			return;
		}
		
		SPlayer player = CampaignMain.cm.getPlayer(Username);
		
		player.toSelf("AM:Discord ID currently set to: " + player.getDiscordID());
		
		String discordName = "";
		int discordIdNumber = 0;
		if (command.hasMoreTokens()) 
		{
			discordName = command.nextToken();
		}
		
		if (command.hasMoreTokens()) 
		{
			discordIdNumber = Integer.parseInt(command.nextToken());
		}
		
		if(discordIdNumber != 0) 
		{
			player.setDiscordID(discordName+"#"+discordIdNumber);
			player.toSelf("AM:Discord ID set to " + player.getDiscordID());			
		}
		else
			player.toSelf("AM:Error occured, please try again. Ex: /updatediscordinfo myname#0023");
	}
}

