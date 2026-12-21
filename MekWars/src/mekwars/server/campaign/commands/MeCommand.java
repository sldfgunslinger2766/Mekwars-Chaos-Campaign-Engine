/*
 * MekWars - Copyright (C) 2006
 * 
 * Original author - Jason Tighe (torren@users.sourceforge.net)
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

//import java.io.File;
//import java.io.IOException;
//import java.io.UnsupportedEncodingException;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.nio.file.StandardOpenOption;
import java.util.StringTokenizer;

//
//import common.CampaignData;
import mekwars.server.MWClientInfo;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;


/**
 * Moving the Me command from MWServ into the normal command structure.
 *
 * Syntax  /c me blah
 */
public class MeCommand implements Command {
	
	int accessLevel = 0;
	String syntax = "";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}
	
	public void process(StringTokenizer command,String Username) {
		
		if (accessLevel != 0) {
			int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
			if(userLevel < getExecutionLevel()) {
				CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
				return;
			}
		}
        
        StringBuilder buffer = new StringBuilder();
        
        //grab the first command
        if ( command.hasMoreTokens() )
        	buffer.append(command.nextToken());
        
        while (command.hasMoreTokens()){
        	buffer.append("#");
            buffer.append(command.nextToken());
        }

        
        StringTokenizer channels = new StringTokenizer(buffer.toString(),"|");

        String toSend = "";
        String channel = "";

        if ( channels.hasMoreTokens() )
        	toSend = channels.nextToken();
        else
        	toSend = buffer.toString();
        
    	if (toSend.trim().length() == 0)
			return;
        if (channels.hasMoreTokens())
        	channel = channels.nextToken();

        //if client is somehow null, just send the message
        MWClientInfo client = CampaignMain.cm.getServer().getUser(Username);
        if (client == null) {
        	CampaignMain.cm.doSendToAllOnlinePlayers(Username + "|#me " + toSend,true);
        	return;
        }
        
        //check to see if the player is muted
        boolean generalMute = CampaignMain.cm.getServer().getIgnoreList().indexOf(client.getName()) > -1;
        boolean factionMute = CampaignMain.cm.getServer().getFactionLeaderIgnoreList().indexOf(client.getName()) > -1;
       
        if (generalMute || factionMute)
            CampaignMain.cm.toUser("AM:You've been set to ignore mode and cannot participate in chat.", Username,true);
        else
		if ( channel.equalsIgnoreCase("hm") ){
			SPlayer player = CampaignMain.cm.getPlayer(Username);
			CampaignMain.cm.doSendHouseMail(player.getHouseFightingFor(),Username,"#me " + toSend);
		}
		else if ( channel.equalsIgnoreCase("mm") ){
			CampaignMain.cm.doSendModMail(Username,"#me " + toSend);
		}
		else if ( channel.equalsIgnoreCase("ic") ){
			CampaignMain.cm.doSendToAllOnlinePlayers("(In Character)"+Username + ":#me " + toSend,true);
		}
		else if ( channel.equalsIgnoreCase("mail") ){
			String reciever = channels.nextToken();
			CampaignMain.cm.getServer().doStoreMail(reciever+",#me " + toSend, Username);
		}
		else {
	        CampaignMain.cm.doSendToAllOnlinePlayers(Username+"|#me " + toSend,true);
	        //captureAllChatForBot(Username, toSend);
		}
	}
	
	//this works, but needs a bit of touch up, copy code from other command @salient
//	private void captureAllChatForBot(String Username, String chatMsg)
//	{
//		if(!Boolean.parseBoolean(CampaignMain.cm.getConfig("Enable_Bot_Chat"))) 
//			return;
//		
//		File file = new File(CampaignMain.cm.getConfig("Bot_Buffer_Location")); 
//		
//		try 
//		{
//			Files.write(Paths.get(file.toURI()), chatMsg.getBytes("utf-8"), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
//			CampaignMain.cm.toUser(chatMsg,Username,true);
//
//		} 
//		catch (UnsupportedEncodingException e) 
//		{
//			MWLogger.errLog(e);
//			CampaignMain.cm.toUser(e.toString(),Username,true);
//
//		} 
//		catch (IOException e) 
//		{
//			MWLogger.errLog(e);
//			CampaignMain.cm.toUser(e.toString(),Username,true);
//
//		}
//	}
}