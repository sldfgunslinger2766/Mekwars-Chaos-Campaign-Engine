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

/**
 * @author Torren (Jason Tighe)
 * Created on 11.08.2005
 *  Allows SO's to set a planets component production base 
 *  on the fly.
 */
package mekwars.server.campaign.commands.admin;

import java.util.StringTokenizer;

import mekwars.server.MWChatServer.auth.IAuthenticator;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SPlanet;
import mekwars.server.campaign.commands.Command;

public class SetPlanetCompProductionCommand implements Command {
	
	int accessLevel = IAuthenticator.ADMIN;
	String syntax = "Planet Name#Number Of Components";
	public int getExecutionLevel(){return accessLevel;}
	public void setExecutionLevel(int i) {accessLevel = i;}
	public String getSyntax() { return syntax;}
	
	public void process(StringTokenizer command,String Username) {
		
		//access level check
		int userLevel = CampaignMain.cm.getServer().getUserLevel(Username);
		if(userLevel < getExecutionLevel()) {
			CampaignMain.cm.toUser("AM:Insufficient access level for command. Level: " + userLevel + ". Required: " + accessLevel + ".",Username,true);
			return;
		}
		
		String PlanetName = command.nextToken();
        int compProduction = 0;
        SPlanet planet = CampaignMain.cm.getPlanetFromPartialString(PlanetName,Username);
        
        if ( planet == null ){
            CampaignMain.cm.toUser(PlanetName+" not found.",Username,true);
            return;
        }
        
        try{
            if ( command.hasMoreTokens() )
                compProduction = Integer.parseInt(command.nextToken());
        }catch (Exception ex){
            CampaignMain.cm.toUser("Invalid Syntax: SetPlanetCompProduction#PlanetName#NumberOfComponents",Username,true);
            return;
        }
        
        if ( planet.getOwner() != null ) {
        	planet.getOwner().setComponentProduction(planet.getOwner().getComponentProduction()-planet.getCompProduction());
        	planet.getOwner().setComponentProduction(planet.getOwner().getComponentProduction()+compProduction);
        }
        	
        planet.setCompProduction(compProduction);
        
		CampaignMain.cm.toUser(planet.getName()+" has had its component production set to "+planet.getCompProduction(),Username,true);
		CampaignMain.cm.doSendModMail("NOTE",Username + " has set planet " + PlanetName+"'s component production to "+planet.getCompProduction());
		planet.updated();
	}
}
