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

import mekwars.server.MWChatServer.MWChatClient;
import mekwars.server.MWChatServer.RoomServer;

/**
 * Interface for objects that will handle authentication.  The server will delegate signOn
 * calls to us.
 */
public interface IRoomAuthenticator {
	/** default constructor will always be invoked by ChatServer */

	/** Call on create. */
	// we need to include password here so we can reject
	// attempts to create w/ password a room that's supposed
	// to be open to all.
	public boolean isCreateAllowed(MWChatClient client, String room, String password);
    
    /** Call on join.  returns one of the values defined by IAuthenticator. */
    // clints whose AccessLevel is MODERATOR will be added to ops list.
    public int getAccessLevel(MWChatClient client, RoomServer room);
    
    /** Call on create and whenever last op leaves.  Returns null for nobody. */
	// allows implemenation of "user longest in room gets to be op."
    public MWChatClient getNextOp(RoomServer room);
}
