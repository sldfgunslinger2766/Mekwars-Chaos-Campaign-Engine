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
 * Created on 10.05.2005
 *  
 */
package mekwars.server.campaign.commands;

import megamek.logging.MMLogger;
import java.util.StringTokenizer;

import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.SUnit;

/**
 * @author Torren (Jason Tighe)
 * this parses out what the User wants reparied on thier unit and sends that data
 * to the repair thread
 */
public class StopRepairJobCommand implements Command {
    private static final MMLogger LOGGER = MMLogger.create(StopRepairJobCommand.class);

	
	int accessLevel = 0;
	String syntax = "";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}
	
	public void process(StringTokenizer command,String Username) {
		
		if (accessLevel != 0) {
			int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
			if(userLevel < getExecutionLevel()) {
				CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
				return;
			}
		}
		
        try{
        
            int unitID = Integer.parseInt(command.nextToken());
            int location = Integer.parseInt(command.nextToken());
            int slot = Integer.parseInt(command.nextToken());
            boolean armor = Boolean.parseBoolean(command.nextToken()); 

            SPlayer player = CampaignMain.cm.getPlayer(Username);
            SUnit unit = player.getUnit(unitID);
            
            if ( !CampaignMain.cm.getRTT().isBeingRepaired(unitID,location,slot,armor) ){
                CampaignMain.cm.toUser("FSM|There is no repair order for this section at the present.",Username,false);
                return;
            }
            
            if ( CampaignMain.cm.getRTT().getState() == Thread.State.TERMINATED ){
                CampaignMain.cm.toUser("FSM|Sorry your repair order could not be processed - the repair thread terminated. Staff was notified.",Username,false);
                LOGGER.error("NOTE: Repair Thread terminated! Use the restartrepairthread command to restart the thread. If all else fails reboot!");
                return;
            }

            CampaignMain.cm.getRTT().stopRepair(unitID,location,slot,armor);
            
            CampaignMain.cm.toUser("PL|UU|"+unitID+"|"+unit.toString(true),Username,false);

        }catch(Exception ex){
            LOGGER.error("AM:Unable to Process Repair Unit Command!");
            LOGGER.error("", ex);
        }
        
	}//end process()

  

}//end RepairUnitCommand