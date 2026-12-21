/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; either version 2 of the License, or (at your option)
 * any later version.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License
 * for more details.
 */

package mekwars.common.campaign.clientutils.protocol.commands;

import megamek.logging.MMLogger;
import java.util.StringTokenizer;

import mekwars.common.campaign.clientutils.protocol.IClient;

/**
 * Ping command
 */
public class PingPCmd extends CProtCommand {
    private static final MMLogger LOGGER = MMLogger.create(PingPCmd.class);


	public PingPCmd(IClient client) {
		super(client);
		setName("ping");
	}

	// execute command
	@Override
	public boolean execute(String input) {

		StringTokenizer ST = new StringTokenizer(input, getDelimiter());
		if (check(ST.nextToken()) && ST.hasMoreTokens()) {
			input = decompose(input);
			ST = new StringTokenizer(input, getDelimiter());
			String sender = ST.nextToken();
			String stamp = ST.nextToken();

			LOGGER.info("Received server ping.");

			getConnector().send(getPrefix() + "pong" + getDelimiter() + sender + getDelimiter() + stamp);
			if (!sender.equals("server")) {echo(input);}
			else {getClient().setLastPing(System.currentTimeMillis() / 1000);}
			return true;
		}
		//else
		return false; 
	}

	// echo command in GUI
	@Override
	protected void echo(String input) {

		StringTokenizer ST = new StringTokenizer(input, getDelimiter());
		String sender = ST.nextToken();
		getClient().systemMessage("Ping request from " + sender); 
	}

}