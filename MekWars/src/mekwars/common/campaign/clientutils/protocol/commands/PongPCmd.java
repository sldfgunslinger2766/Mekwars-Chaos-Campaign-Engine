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

import java.util.StringTokenizer;

import mekwars.common.campaign.clientutils.protocol.IClient;

/**
 * Pong command
 */

public class PongPCmd extends CProtCommand {

	public PongPCmd(IClient mwclient) {
		super(mwclient);
		name = "pong";
	}

	// execute command
	@Override
	public boolean execute(String input) {

		StringTokenizer ST = new StringTokenizer(input, delimiter);
		if (check(ST.nextToken()) && ST.hasMoreTokens()) {
			input = decompose(input);
			echo(input);
			return true;
		}

		//else
		return false; 
	}

	// echo command in GUI
	@Override
	protected void echo(String input) {
		StringTokenizer ST = new StringTokenizer(input, delimiter);
		String sender = ST.nextToken();
		if (sender.equals("server")) {return;}
		float time = (float)(System.currentTimeMillis() - Long.parseLong(ST.nextToken())) / 1000;
		client.systemMessage("Ping reply from " + sender + ": " + time + " s");
	}

}