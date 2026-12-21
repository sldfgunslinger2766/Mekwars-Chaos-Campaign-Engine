/*
 * MekWars - Copyright (C) 2005 
 * 
 * Original author - Jason Tighe (urgru@users.sourceforge.net)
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

/**
 * Sends Access Levels for each command back to the user.
 * 
 * @author Torren (Jason Tighe) 8.15.05 
 * 
 */
package mekwars.server.dataProvider.commands;

import java.util.Date;
import java.util.Enumeration;
import java.util.Hashtable;

import mekwars.common.CampaignData;
import mekwars.common.util.BinWriter;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;
import mekwars.server.dataProvider.ServerCommand;

/**
 * Retrieve all planet information (if the data cache is lost at client side)
 * 
 * @author Imi (immanuel.scholz@gmx.de)
 */
public class CommandAccessLevels implements ServerCommand {

    /**
     * @see server.dataProvider.ServerCommand#execute(java.util.Date,
     *      java.io.PrintWriter, common.CampaignData)
     */
    public void execute(Date timestamp, BinWriter out, CampaignData data)
            throws Exception {
		Hashtable<String,Command> commandTable = CampaignMain.cm.getServerCommands();
		Enumeration<String> commands = commandTable.keys();

		out.println(commandTable.size(),"CommandSize");
		while (commands.hasMoreElements())
		{
			String commandName = commands.nextElement();
			Command commandMethod = commandTable.get(commandName);
			
			out.println(commandName,"CommandName");
	        out.println(commandMethod.getExecutionLevel(),"AccessLevel");
		}
    }
}
