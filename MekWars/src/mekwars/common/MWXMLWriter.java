/*
 * MekWars - Copyright (C) 2013 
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
 *
 */

package mekwars.common;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import mekwars.common.util.MMNetXStream;

public class MWXMLWriter {
	String _folderName;
	String _fileName;
	Object _o;
	
	public MWXMLWriter(String folderName, String fileName, Object o) {
		_folderName = folderName;
		_fileName = fileName;
		_o = o;
	}
	
	public void writeToFile() {
		File folder = new File(_folderName);
		if (!folder.exists()) {
			folder.mkdirs();
		}
		
		MMNetXStream xml = new MMNetXStream();
		try {
			xml.toXML(_o, new FileWriter(_folderName + "/" + _fileName));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
