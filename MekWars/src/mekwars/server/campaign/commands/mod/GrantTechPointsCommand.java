/*
 * MekWars - Copyright (C) 2008 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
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

package mekwars.server.campaign.commands.mod;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SHouse;
import mekwars.server.campaign.commands.Command;

public class GrantTechPointsCommand implements Command {

    int accessLevel = IAuthenticator.MODERATOR;
    String syntax = "Faction Name#Amount";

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

        int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
        if (userLevel < getExecutionLevel()) {
            CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".", Username, true);
            return;
        }

        SHouse faction = CampaignMain.cm.getHouseFromPartialString(command.nextToken(), Username);
        int amount = Integer.parseInt(command.nextToken());
        if (faction != null) {
            faction.addTechResearchPoint(amount);

            String toRecipient = "AM:" + Username + " granted you " + amount + " Tech Research Points";

            CampaignMain.cm.doSendHouseMail(faction, "NOTE", toRecipient);
            if (faction.getTechResearchPoints() >= CampaignMain.cm.getIntegerConfig("TechPointsNeedToLevel")) {
                faction.updateHouseTechLevel();
                CampaignMain.cm.doSendHouseMail(faction, "NOTE", Username + " has increased your factions Tech Level!");
            }
            CampaignMain.cm.toUser("AM:You granted " + amount + " Tech Research Points to " + faction.getName(), Username, true);
            CampaignMain.cm.doSendModMail("NOTE", Username + " granted " + amount + " Tech Research Points to " + faction.getName());
        }
    }// end process()

}