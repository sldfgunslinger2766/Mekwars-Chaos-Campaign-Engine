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
package mekwars.server.util.discord;

import megamek.logging.MMLogger;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;

import mekwars.server.campaign.CampaignMain;

/**
 * Provides integration with a Discord webhook.  Status messages and
 * Operation outcome can be sent to the webhook.  
 * 
 * @author Spork
 *
 */
public class DiscordMessageHandler {
    private static final MMLogger LOGGER = MMLogger.create(DiscordMessageHandler.class);

	private String webhookAddress = "";
	
	public DiscordMessageHandler() {
		if(!CampaignMain.cm.getBooleanConfig("DiscordEnable")) {
			return;
		}
		webhookAddress = CampaignMain.cm.getConfig("DiscordWebHookAddress");
	}
	
	/**
	 * Post a message to the webhook
	 * @param message the message to send
	 */
	public void post(String message) {		
		if(webhookAddress.equalsIgnoreCase("") || webhookAddress.length() < 1 || webhookAddress == null) {
			return;
		}
		
		HttpClient httpclient = HttpClients.createDefault();
		HttpPost httppost = new HttpPost(webhookAddress);

		// Request parameters and other properties.
		List<NameValuePair> params = new ArrayList<NameValuePair>(2);
		params.add(new BasicNameValuePair("content", message));
		try {
			httppost.setEntity(new UrlEncodedFormEntity(params, "UTF-8"));
		} catch (UnsupportedEncodingException e) {
			LOGGER.error("", e);
		}

		try {
			httpclient.execute(httppost);
		} catch (IOException e) {
			LOGGER.error("", e);
		}
	}
}
