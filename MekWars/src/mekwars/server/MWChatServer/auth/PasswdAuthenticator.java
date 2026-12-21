/*
 * Copyright (c) 2000 Lyrisoft Solutions, Inc.
 * Used by permission
 */
/*
 * MekWars - Copyright (C) 2005 
 * 
 * Original author - Torren (torren@users.sourceforge.net)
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


/*
 * Derived from NFCChat, a GPL chat client/server. 
 * Original code can be found @ http://nfcchat.sourceforge.net
 * Our thanks to the original authors.
 */ 
/**
 * 
 * @author Torren (Jason Tighe) 11.5.05 
 * 
 */

package mekwars.server.MWChatServer.auth;

import megamek.logging.MMLogger;
import java.io.IOException;

import mekwars.server.MWChatServer.MWChatClient;
import mekwars.server.MWChatServer.MWChatServer;
import mekwars.server.util.MWPasswd;
import mekwars.server.util.MWPasswdRecord;

/**
 * Authenitcator that reads from a password file.<p>
 *
 * The file is made up of colon-delimited fields:
 * <userId>:<access_level>:<password>
 * <p>
 * If a user if found in the password file, his password is checked.
 * If a user is not found in the password file, the access level IAuthenticator.USER
 * is returned.
 */
public class PasswdAuthenticator extends NullAuthenticator {
    private static final MMLogger LOGGER = MMLogger.create(PasswdAuthenticator.class);

	
	public PasswdAuthenticator(MWChatServer server, boolean allowGuests, boolean storeGuests) {
		super(server, allowGuests, storeGuests);
	}
			
    @Override
	public Auth authenticate(MWChatClient client, String password) throws Exception {
    	String userId = client.getUserId();
        try {
            MWPasswdRecord record = MWPasswd.getRecord(userId, password);
            
            if (record == null) {
            	LOGGER.debug("record is null for: "+userId);
            	if (_allowGuests) {
            		Auth auth = super.authenticate(client, password);
            		if (_storeGuests) {
		            	MWPasswd.writeRecord(auth.getUserId(), IAuthenticator.GUEST, password);
            		}
    	            return auth;
            	} 
            	//else
            	throw new Exception(userId);
            }
            
            //else
            return new Auth(userId, record.access);
            
        }
        catch (IOException e) {
            LOGGER.error("", e);
            throw new Exception(userId);
        }
    }
    
	/** checks all stored users besides just those currently logged on */
    @Override
	public String getUserId(String target) {
    	return MWPasswd.getUserId(target);
    }
    
}
