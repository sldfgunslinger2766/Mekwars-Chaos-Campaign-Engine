/*
 * MekWars - Copyright (C) 2004 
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

package mekwars.server.campaign.commands.admin;

import megamek.logging.MMLogger;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.Iterator;
import java.util.StringTokenizer;
import java.util.TreeMap;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;


public class AdminSaveCommandLevelsCommand implements Command {
    private static final MMLogger LOGGER = MMLogger.create(AdminSaveCommandLevelsCommand.class);

	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}
	
	
    public void process(StringTokenizer command,String Username) {
		
		//access level check
		int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
		if(userLevel < getExecutionLevel()) {
			CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
			return;
		}
		
		TreeMap<String,Command> commandTable = new TreeMap<String, Command>(CampaignMain.cm.getServerCommands());
		PrintStream p = null;
        try{
		    
		    File fp = new File("./data/commands");
		    if ( !fp.exists() )
		        fp.mkdir();
		    
			FileOutputStream out = new FileOutputStream("./data/commands/commands.dat");
			p = new PrintStream(out);
			
            String commandName = "";
			for(Iterator<String> i = commandTable.keySet().iterator(); i.hasNext(); commandName = (String)i.next() )
			{
				Command commandMethod = CampaignMain.cm.getServerCommands().get(commandName);
                if ( commandName == null || commandMethod == null)
                    continue;
				p.println(commandName.toUpperCase()+"#"+commandMethod.getExecutionLevel());
			}	
		}
		catch (Exception ex){
		    LOGGER.error("", ex);
		    LOGGER.error("Unable to save command levels");
		} finally {
			p.close();
		}
		CampaignMain.cm.toUser("AM:Command levels saved!",Username,true);
		CampaignMain.cm.doSendModMail("NOTE",Username + " has saved the command levels to file.");
		
	}
}