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

