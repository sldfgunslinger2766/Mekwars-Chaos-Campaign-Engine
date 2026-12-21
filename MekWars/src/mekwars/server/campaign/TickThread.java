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

package mekwars.server.campaign;


import megamek.logging.MMLogger;
import mekwars.common.util.AuditLog;
import java.io.FileWriter;
import java.io.IOException;

import mekwars.server.campaign.util.Statistics;

public class TickThread extends Thread {
    private static final MMLogger LOGGER = MMLogger.create(TickThread.class);

	
	mekwars.server.campaign.CampaignMain myCampaign;
	private long until;
	private int Duration = 900000;
	private int tickid = 0;
	
	public TickThread(mekwars.server.campaign.CampaignMain main, int Duration) {
	    super("Tick Thread");
		this.Duration = Duration;
		myCampaign = main;
	}
	
	public int getTickID() {
		return tickid;
	}
	
	public void extendedWait(int time) {
		until = System.currentTimeMillis() + time;
		try {
			this.wait(time);
		} catch (Exception ex) {
			LOGGER.error("", ex);
		}
		
	}
	
	public long getRemainingSleepTime() {
		return Math.max(0, until - System.currentTimeMillis());
	}
	
	@Override
	public synchronized void run() {
		try {
			while (true) {
				
				this.extendedWait(Duration);  //15 mins by default
				
				tickid++;
				AuditLog.tick("Tick (" + tickid + ") Started");
				
				try {
					myCampaign.tick(true,tickid);
				} catch (Exception ex) {
					LOGGER.error("", ex);
					myCampaign.doSendToAllOnlinePlayers("Tick skipped. Errors occured", true);
				}
				
				if (true) {
					try {
						myCampaign.toFile();
					} catch (Exception ex) {
						myCampaign.doSendToAllOnlinePlayers("Warning! AutoSave failed!", true);
					}
				}
				
				if (this.tickid % 8 == 0) {
					this.myCampaign.addToNewsFeed("Faction Rankings", "Server News", Statistics.getReadableHouseRanking(false));
					if(CampaignMain.cm.getBooleanConfig("DiscordEnable")) {
						CampaignMain.cm.postToDiscord(Statistics.getReadableHouseRanking(false));
					}
					
					try {
						FileWriter out = new FileWriter(myCampaign.getConfig("HouseRankPath"), true); // opened in APPEND mode; will be controlled by config setting
						out.write(Statistics.getReadableHouseRanking(false)); // dump actual SHouse Ranking data to a permanent file
						out.write("\n");
						out.close();
					} catch (IOException e) {
						LOGGER.error("", e);
					}
				}
				
				AuditLog.tick("Tick (" + tickid + ") Finished");
				myCampaign.doSendToAllOnlinePlayers("CC|NT|" + this.Duration + "|" + true,false);
			}
		}
		catch (Exception ex) {
			LOGGER.error("", ex);
		}
	}
}