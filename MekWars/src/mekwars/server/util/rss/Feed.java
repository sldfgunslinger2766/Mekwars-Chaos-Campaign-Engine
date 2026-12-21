/*
 * MekWars - Copyright (C) 2018 
 * 
 * Original author - Bob Eldred (spork@mekwars.org)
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
package mekwars.server.util.rss;

import megamek.logging.MMLogger;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;

import mekwars.server.campaign.CampaignMain;

/**
 * The Feed class implements an RSS feed, getting the functionality out of CampaignMain
 * This feed is compliant with RSS 2.0, and will work with ITTT-Discord integration
 * 
 * @author Spork
 * @version 1.0
 * @since 2018-02-18
 */
public class Feed {
    private static final MMLogger LOGGER = MMLogger.create(Feed.class);

	private ArrayList<FeedMessage> messages = new ArrayList<FeedMessage>();

	private String header;
	private String footer;
	
	public Feed() {
		StringBuilder sb = new StringBuilder();
		sb.append("<?xml version=\"1.0\" encoding=\"ISO-8859-1\" ?>\n");
		sb.append("<rss version=\"2.0\" xmlns:atom=\"http://www.w3.org/2005/Atom\">\n");
		header = sb.toString();
		
		sb = new StringBuilder();
		sb.append("</channel>\n");
		sb.append("</rss>\n");
		footer = sb.toString();
		
	}

	/**
	 * getChannel returns the channel information at the head of the RSS feed
	 */
	private String getChannel() {
		StringBuilder sb = new StringBuilder();
		sb.append("<channel>\n");
		sb.append("<atom:link href=\"" + CampaignMain.cm.getConfig("NewsURL") + "\" rel=\"self\" type=\"application/rss+xml\" />\n");
		sb.append("<title>");
		sb.append(CampaignMain.cm.getServer().getConfigParam("SERVERNAME") + " News Feed");
		sb.append("</title>\n");
		sb.append("<link>");
		sb.append(CampaignMain.cm.getServer().getConfigParam("TRACKERLINK"));
		sb.append("</link>\n");
		sb.append("<description>Campaign News</description>\n");
		return sb.toString();
	}
	
	/**
	 * Writes the feed to disk
	 */
	private void write() {
        try {
            FileOutputStream out = new FileOutputStream(CampaignMain.cm.getConfig("NewsPath"));
            PrintStream ps = new PrintStream(out);
            ps.println(header);
            ps.println(getChannel());

            Iterator<FeedMessage>iter = messages.iterator();
            while (iter.hasNext()) {
            	ps.println(iter.next().toString());
            }

            ps.println(footer);
            ps.close();
        } catch (FileNotFoundException efnf) {
            // ignore
        } catch (Exception ex) {
            LOGGER.error("Problems writing the news feed");
        }

        
        
	}
	
	/**
	 * Adds a message to the feed
	 * @param message
	 */
	public void addMessage(FeedMessage message) {
		messages.add(message);
		if(messages.size() > 200) {
			messages.remove(0);
		}
		write();
	}
}
