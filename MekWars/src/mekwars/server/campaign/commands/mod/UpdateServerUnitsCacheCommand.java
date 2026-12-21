/*
 * MekWars - Copyright (C) 2008 
 *
 * Original author - jtighe (torren@users.sourceforge.net)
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

import megamek.common.Configuration;
import java.io.File;
import java.util.StringTokenizer;

import megamek.common.loaders.MekSummaryCache;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;

/**
 * Remove a part from a player.
 */
public class UpdateServerUnitsCacheCommand implements Command {

    int accessLevel = IAuthenticator.MODERATOR;
    String syntax = "Player Name";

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

        /*
         * clear any cache'd unit files. these will be rebuilt later in the
         * start process. clearing @ each start ensures that updates take hold
         * properly.
         */
        File cache = new File(Configuration.unitsDir(), "units.cache");
        if (cache.exists())
            cache.delete();

        MekSummaryCache.getInstance();
        
        CampaignMain.cm.doSendModMail("NOTE", Username + " has updated the servers unit cache.");

    }
}