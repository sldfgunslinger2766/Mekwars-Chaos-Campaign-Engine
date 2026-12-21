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

import mekwars.common.Unit;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SHouse;
import mekwars.server.campaign.commands.Command;

/**
 * @author Torren (Jason Tighe)
 */
public class RemoveFactionPilotCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "Faction Name#Type[Mek,Vehicle,Infantry,Proto,BattleArmor,Aero]/ALL#Position[Not used if ALL is selected]";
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
		
        String house = "";
        String type = "";
        String weight = "";
        String position = "";

        try{
            house = command.nextToken();
            type = command.nextToken();
        }catch (Exception ex){
            CampaignMain.cm.toUser(syntax,Username);
            return;
        }
        SHouse h =  CampaignMain.cm.getHouseFromPartialString(house,Username);

        try {
            if ( type.equalsIgnoreCase("all") ){
               if ( weight.equalsIgnoreCase("all") ){
                   h.getPilotQueues().flushQueue();
               }
            }
            else{
                position = command.nextToken();
                if ( position.equalsIgnoreCase("all") ){
                    h.getPilotQueues().getPilotQueue(Unit.getTypeIDForName(type)).clear();
                }
                else if ( position.indexOf("-") > 0){
                    int end = Integer.parseInt(position.substring(0,position.indexOf("-")));
                    int start = Integer.parseInt(position.substring(position.indexOf("-")+1));
                    //search backwards through the queue so you stay ahead of the shrinkinage.
                    for (int pos = start ;pos >= end; pos--){
                       h.getPilotQueues().getPilotQueue(Unit.getTypeIDForName(type)).remove(pos);
                    }
                }
                else {
                    h.getPilotQueues().getPilotQueue(Unit.getTypeIDForName(type)).remove(Integer.parseInt(position));
                }
            }
        }catch(Exception ex) {
            CampaignMain.cm.toUser(syntax,Username);
            return;
        }

        h.updated();
        CampaignMain.cm.doSendModMail("NOTE",Username+" has removed pilots from "+h.getName()+"'s pilot queue");
	}
}

