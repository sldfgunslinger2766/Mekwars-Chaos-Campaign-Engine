	/*
	 * MekWars - Copyright (C) 2007 
	 * 
	 * Original author - Bob Eldred (billypinhead@users.sourceforge.net)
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

	
package mekwars.client.cmd;

import megamek.logging.MMLogger;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.StringTokenizer;

import mekwars.client.MWClient;
import mekwars.client.gui.panels.CCommPanel;

/**
 * @author Spork
 * 
 * Handles Build Table up/downloading for admins/mods
 * 
 */
public class BT extends Command {
    private static final MMLogger LOGGER = MMLogger.create(BT.class);


	/**
	 * @param client
	 */
	public BT(MWClient mwclient) {
		super(mwclient);
	}

	/**
	 * @see client.cmd.Command#execute(java.lang.String)
	 */
	@Override
	public void execute(String input) {
		StringTokenizer st = decode(input);
		
		String cmd = st.nextToken();
		boolean viewer = false;
		if(cmd.equalsIgnoreCase("LS")) {
			StringTokenizer folderT = new StringTokenizer(st.nextToken(), "?");
			if ( st.hasMoreTokens() ) {
			    viewer = Boolean.parseBoolean(st.nextToken());
			}
			while(folderT.hasMoreTokens()) {
				//Token 1 is the folder
				String dName = folderT.nextToken();
				LOGGER.info(dName);
				// Token 2 is the names of the lists
				if(folderT.hasMoreTokens()) {
					StringTokenizer listT = new StringTokenizer(folderT.nextToken(), "*");
					while (listT.hasMoreTokens()) {
						String fileName = listT.nextToken();
						long time = 0;
						File file = new File("./data/buildtables/" + dName + "/" + fileName);
						
						if ( file.exists() ) {
						    time = file.lastModified();
						}
						mwclient.sendChat(MWClient.CAMPAIGN_PREFIX + "AdminRequestBuildTable get#" + dName + "#" + fileName + "#" + time);
					}
				}
					
			}
            if ( viewer ) {
                mwclient.sendChat(MWClient.CAMPAIGN_PREFIX + "AdminRequestBuildTable view");
            }

		} if(cmd.equalsIgnoreCase("PLS")) {
            StringTokenizer folderT = new StringTokenizer(st.nextToken(), "?");
            if ( st.hasMoreTokens() ) {
                viewer = Boolean.parseBoolean(st.nextToken());
            }
            while(folderT.hasMoreTokens()) {
                //Token 1 is the folder
                String dName = folderT.nextToken();
                LOGGER.info(dName);
                // Token 2 is the names of the lists
                if(folderT.hasMoreTokens()) {
                    StringTokenizer listT = new StringTokenizer(folderT.nextToken(), "*");
                    while (listT.hasMoreTokens()) {
                        String fileName = listT.nextToken();
                        long time = 0;
                        File file = new File("./data/buildtables/" + dName + "/" + fileName);
                        
                        if ( file.exists() ) {
                            time = file.lastModified();
                        }
                        mwclient.sendChat(MWClient.CAMPAIGN_PREFIX + "RequestBuildTable get#" + dName + "#" + fileName + "#" + time);
                    }
                }
                    
            }
            if ( viewer ) {
                mwclient.sendChat(MWClient.CAMPAIGN_PREFIX + "RequestBuildTable view");
            }
        } else if (cmd.equalsIgnoreCase("BT")) {
			String folder = st.nextToken();
			String table = st.nextToken();
			boolean isMod = mwclient.isMod();
			File file = new File("./data/buildtables");
			if(!file.exists())
				file.mkdir();
			file = new File("./data/buildtables/" + folder);
			if(!file.exists())
				file.mkdir();
			file = new File("./data/buildtables/" + folder + "/" + table);
			try {
				file.createNewFile();
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			FileOutputStream out;
			try {
				out = new FileOutputStream(file);
				PrintStream p = new PrintStream(out);
				while(st.hasMoreTokens())
					p.println(st.nextToken());
				if ( isMod ){
				    mwclient.addToChat("Received build table " + folder + "/" + table,CCommPanel.CHANNEL_MISC);
				}
				p.close();
				try {
					out.close();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					LOGGER.error("", e);
				}
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				LOGGER.error("", e);
			}
		} else if ( cmd.equalsIgnoreCase("VS") ) {
		    mwclient.setWaiting(false);
		}
	}
}
