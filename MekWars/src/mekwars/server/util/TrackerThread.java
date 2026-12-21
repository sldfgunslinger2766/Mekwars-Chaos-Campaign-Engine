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

package mekwars.server.util;

import megamek.logging.MMLogger;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.UUID;

import mekwars.server.MWServ;
import mekwars.server.campaign.CampaignMain;

/**
 * 
 * @author urgru
 * @author Torren
 * 
 * @version 2.0
 * 
 * A thread which communicates with the tracker.
 * 
 * ChangeLog: Updated to use campaignconfig instead of ServerConfig, so we don't
 * have to reboot to affect change.  *
 */
public class TrackerThread extends Thread {
    private static final MMLogger LOGGER = MMLogger.create(TrackerThread.class);

	
	//VARIABLE
	MWServ serv;
	private String trackerID = "0";
	
	//CONSTRUCTOS
	public TrackerThread(MWServ s) {
	    super("Tracker Thread");
		serv = s;
		if(trackerID.equalsIgnoreCase("0")) {
			// Tracker ID not loaded yet
			if((trackerID = serv.getCampaign().getConfig("TrackerUUID")).equalsIgnoreCase("0")) {
				// The tracker ID is not yet set by the server.  Let's set it so this never happens again
				trackerID = UUID.randomUUID().toString();
				serv.getCampaign().getConfig().setProperty("TrackerUUID", trackerID);
				serv.saveConfigs();
			}
		}		
		LOGGER.info("Created TrackerThread");
	}
	
	//METHODS
	
	@Override
	public synchronized void run() {
		
		LOGGER.info("TrackerThread running.");
		
		//core info
		String name = serv.getCampaign().getConfig("ServerName");
		String link = serv.getCampaign().getConfig("TrackerLink");
		String desc = serv.getCampaign().getConfig("TrackerDesc");
		
		//ip of tracker
		//String trackerAddress = serv.getConfigParam("TRACKERADDRESS");
		String trackerAddress = serv.getCampaign().getConfig("TrackerAddress");
		LOGGER.info(name + " " + link + " " + desc + " " + trackerAddress);
		
		/*
		 * Immediately send core info to tracker.
		 */
		Socket sock = null;
		try {
			LOGGER.info("TrackerThread attempting to send ServerStart information.");
			sock = new Socket(trackerAddress, 13731);//fixed port
			PrintWriter pw = new PrintWriter(sock.getOutputStream());
			
			pw.println("SS%" + name + "%" + link + "%" + MWServ.SERVER_VERSION + "%" + desc);
			pw.flush();
			pw.close();
			LOGGER.info("TrackerThread sent server start information.");
		} catch (Exception e) {
			LOGGER.info("TrackerThread could not contact tracker. Shutting down.");
			LOGGER.error("Could not contact tracker. Shutting down trackerthread.");
			LOGGER.error("", e);
			return;
		} finally {
			try {
				if(sock != null)
					sock.close();
			} catch (IOException e) {
				LOGGER.error("", e);
			}
		}
		
		/*
		 * socket is closed server side after this
		 * line is read from a buffered stream.
		 */ 
		
		/*
		 * now that the first run is done, start a forever-long
		 * phone home loop which updates tracker with player
		 * counts, game counts, etc. every 10 minutes.
		 */
		try {
			while (true) {
				
				//10 minute wait between updates

				try {
					Thread.sleep(600000);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
					break;
				}
				
				//set up substrings
				//name - already saved from ServerStart
				int playersOnline = serv.userCount(false);
				int gamesInProgress = 0;
				int gamesCompleted = 0;
				
				//get campaign main. if not null, get game info.
				CampaignMain campaign = serv.getCampaign();
				if (campaign != null) {
					gamesInProgress = campaign.getOpsManager().getRunningOps().size();
					gamesCompleted = campaign.getGamesCompleted();
					campaign.setGamesCompleted(0);
				}
				
				//string to send to tracker
				String toSend = "PH%" + name + "%" + playersOnline + "%" + gamesInProgress + "%" + gamesCompleted;
				
				//set up a socket to the tracker and send this record
				try {
					LOGGER.info("TrackerThread attempting to send PhoneHome information.");
					sock = new Socket(trackerAddress, 13731);//fixed port
					PrintWriter pw = new PrintWriter(sock.getOutputStream());
					
					pw.println(toSend);
					pw.flush();
					pw.close();
					LOGGER.info("TrackerThread sent PH% information.");
				} catch (Exception e) {
					LOGGER.info("TrackerThread could not reach tracker for PH%.");
					LOGGER.error("Could not contact tracker.");
					LOGGER.error("", e);
				}
			}//end (forever)	
		}
		catch (Exception ex) {
			LOGGER.error("", ex);
		}
	}
}