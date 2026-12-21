/*
 * MekWars - Copyright (C) 2009  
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
import mekwars.server.campaign.util.ChatRoom;

public class CreateChatRoomCommand implements Command {

    int accessLevel = 0;
    String syntax = "ChatRoomName#Private";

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

        if (accessLevel != 0) {
            int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
            if (userLevel < getExecutionLevel()) {
                CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".", Username, true);
                return;
            }
        }

        // check if they player already owns a ChatRoom 1 per player.
        for (ChatRoom room : CampaignMain.cm.getChatRoomList()) {
            if (room.isOwner(Username)) {
                CampaignMain.cm.toUser("AM:You already own a chat room " + room.getRoomName() + " and cannot own another.", Username, true);
                return;
            }
        }

        try {
            String chatRoomName = command.nextToken();
            boolean isPrivate = Boolean.parseBoolean(command.nextToken());
            ChatRoom chatroom = new ChatRoom(chatRoomName, Username, isPrivate);
            CampaignMain.cm.addChatRoom(chatRoomName, chatroom);
        } catch (Exception ex) {
            CampaignMain.cm.toUser("AM:Invalid Syntax: " + syntax, Username, true);
            return;
        }
    }
}// end DefendCommand