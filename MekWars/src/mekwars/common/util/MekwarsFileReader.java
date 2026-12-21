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

package mekwars.common.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;

public class MekwarsFileReader {
	FileInputStream fis;
	BufferedReader dis;
	
	public MekwarsFileReader(String filename) throws FileNotFoundException {
        fis = new FileInputStream(new File(filename));
        dis = new BufferedReader(new InputStreamReader(fis));
	}
	
	public MekwarsFileReader(File file) throws FileNotFoundException {
        fis = new FileInputStream(file);
        dis = new BufferedReader(new InputStreamReader(fis));
	}
	
	public boolean ready() throws IOException{
		return dis.ready();
	}
	
	public String readLine() throws IOException{
		return dis.readLine();
	}
	
	public void close() throws IOException{
		dis.close();
		fis.close();
	}
	

}
