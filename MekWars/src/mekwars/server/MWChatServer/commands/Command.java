/*
 * MekWars - Copyright (C) 2004 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet),
 * which based its code on classes from NFCChat, a GPL chat client/server.
 * Original NFC code can be found @ http://nfcchat.sourceforge.net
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
package mekwars.server.MWChatServer.commands;

import megamek.logging.MMLogger;
import mekwars.server.ServerWrapper;
import mekwars.server.MWChatServer.MWChatClient;
import mekwars.server.MWChatServer.MWChatServer;

/**
 *
 * @author  Administrator
 */
public class Command extends CommandBase implements ICommands {
    private static final MMLogger LOGGER = MMLogger.create(Command.class);

  
  /** @return true if this message should be distributed to other clients
   */
  public boolean process(MWChatClient client, String[] args) {
    try {
		((ServerWrapper)client.getServer()).processCommand(client.getUserId(), mekwars.common.comm.TransportCodec.unescape(args[1]));
    } catch (Exception e) {
      LOGGER.error("", e);
      LOGGER.error("Not supposed to happen");
    }
    return false;
  }
  
  public void processDistributed(String client, String origin, String[] args, MWChatServer server) {
  }  
}
