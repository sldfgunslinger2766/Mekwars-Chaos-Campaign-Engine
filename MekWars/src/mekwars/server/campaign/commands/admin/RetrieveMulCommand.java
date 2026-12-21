/*
 * MekWars - Copyright (C) 2006 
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

package mekwars.server.campaign.commands.admin;

import megamek.logging.MMLogger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.commands.Command;


public class RetrieveMulCommand implements Command {
    private static final MMLogger LOGGER = MMLogger.create(RetrieveMulCommand.class);


	/*
	 * This command allows an Admin to upload a single build table
	 * from a directory on their local machine.  The directory structure
	 * on the local machine must match that on the server - i.e, ./buildtables/rare
	 * ./buildtables/reward and ./buildtables/standard.  The replacement build
	 * table is put into place and a backup of the original build table is created.
	 */
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "FileName";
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
		String fileName = "./data/armies/" + command.nextToken();
		BufferedReader br = null;
		try {
			File mul = new File(fileName);
			if(!mul.exists()) {
				CampaignMain.cm.toUser("Unable to find file "+fileName, Username);
			}
			StringBuffer sendData = new StringBuffer("PL|RMF|");
			FileInputStream fis = new FileInputStream(mul);
			br = new BufferedReader(new InputStreamReader(fis));
			
			sendData.append(mul.getName());
			sendData.append("#");
			while ( br.ready() ){
				sendData.append(br.readLine());
				
				if ( sendData.lastIndexOf("#") == sendData.length()-1)
					sendData.append(" ");
				sendData.append("#");
			}
			CampaignMain.cm.toUser(sendData.toString(), Username,false);
			
		}
		catch ( Exception ex){
			CampaignMain.cm.toUser("File Not found",Username,true);
			if (br != null) {
				try {
					br.close();
				} catch (IOException e) {
					LOGGER.error("", e);
				}
			}
			return;
		} finally {
			try {
				br.close();
			} catch (IOException e) {
				LOGGER.error("", e);
			}
		}
		
		CampaignMain.cm.doSendModMail("NOTE", Username+" has retrived mul file "+fileName);
		
	}
}