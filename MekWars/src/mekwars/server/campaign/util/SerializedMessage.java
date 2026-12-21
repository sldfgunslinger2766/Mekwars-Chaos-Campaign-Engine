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

package mekwars.server.campaign.util;

public class SerializedMessage {
	private final String delimiter;
	private final StringBuilder message;
	
	public SerializedMessage(String delimiter) {
		this.delimiter = delimiter;
		this.message = new StringBuilder();
	}
	
	public void append(String element){
		message.append(element);
		message.append(delimiter);
	}

	public void append(int element){
		message.append(element);
		message.append(delimiter);
	}
	
	public void append(long element){
		message.append(element);
		message.append(delimiter);
	}
	
	public void append(double element){
		message.append(element);
		message.append(delimiter);
	}

	public void append(boolean element){
		message.append(element);
		message.append(delimiter);
	}

	
	public String getMessage(){
		return message.toString();
	}
	
	public String toString(){
		return getMessage();
	}
}
