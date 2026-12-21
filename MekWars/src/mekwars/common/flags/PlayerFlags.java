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

package mekwars.common.flags;

import java.io.File;


public class PlayerFlags extends FlagSet {

	public void save() {
		File file = new File("./data/pFlags.dat");
		super.save(file);
	}
	
	public void loadFromDisk() {
		File file = new File("./data/pFlags.dat");
		super.loadFromDisk(file);
	}
	
	public PlayerFlags() {
		super();
		flagType = FLAGTYPE_PLAYER;
	}
	
	public boolean isEmpty() {
		return (flags.isEmpty());
	}

}
