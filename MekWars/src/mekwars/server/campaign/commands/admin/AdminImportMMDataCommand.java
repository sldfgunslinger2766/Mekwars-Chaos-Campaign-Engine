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

import java.util.Locale;
import java.util.StringTokenizer;

import megamek.logging.MMLogger;
import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;
import mekwars.server.campaign.util.mmdata.MMDataIntegration;

/**
 * Rewrites data/factions.xml and/or data/planets.xml from the mm-data universe now, whatever the
 * MM-Data Integration boxes say. Syntax: ADMINIMPORTMMDATA#factions|planets|all[#year]; the year
 * defaults to the MM-Data Integration year. The files are only read when the server builds a new world.
 */
public class AdminImportMMDataCommand implements Command {

    private static final MMLogger LOGGER = MMLogger.create(AdminImportMMDataCommand.class);

    int accessLevel = IAuthenticator.ADMIN;
    String syntax = "factions|planets|all [#year]";

    @Override
    public int getExecutionLevel() {
        return accessLevel;
    }

    @Override
    public void setExecutionLevel(int i) {
        accessLevel = i;
    }

    @Override
    public String getSyntax() {
        return syntax;
    }

    @Override
    public void process(StringTokenizer command, String username) {
        int userLevel = CampaignMain.cm.getServer().getUserLevel(username);
        if (userLevel < getExecutionLevel()) {
            CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel
                  + ". Required: " + accessLevel + ".", username, true);
            return;
        }

        String what = command.hasMoreTokens() ? command.nextToken().trim().toLowerCase(Locale.ROOT) : "";
        boolean factions = what.equals("factions") || what.equals("all");
        boolean planets = what.equals("planets") || what.equals("all");
        if (!factions && !planets) {
            CampaignMain.cm.toUser("AM:Syntax: /c adminimportmmdata#" + syntax, username, true);
            return;
        }

        int year = MMDataIntegration.year(CampaignMain.cm);
        if (command.hasMoreTokens()) {
            try {
                year = Integer.parseInt(command.nextToken().trim());
            } catch (NumberFormatException ex) {
                CampaignMain.cm.toUser("AM:The year must be a number.", username, true);
                return;
            }
        }

        try {
            for (String line : MMDataIntegration.run(factions, planets, year,
                  MMDataIntegration.knownTerrain(CampaignMain.cm.getData()))) {
                CampaignMain.cm.toUser("AM:MM-Data import: " + line, username, true);
            }
            CampaignMain.cm.toUser("AM:The server reads these files only when it builds a new world.", username,
                  true);
            CampaignMain.cm.doSendModMail("NOTE", username + " has imported " + what + " from mm-data for "
                  + year);
        } catch (Exception ex) {
            LOGGER.error("MM-Data import failed", ex);
            CampaignMain.cm.toUser("AM:MM-Data import failed: " + ex.getMessage(), username, true);
        }
    }
}
