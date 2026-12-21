/*
 * MekWars - Copyright (C) 2004 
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
 */

package mekwars.server.dataProvider.commands;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import mekwars.common.CampaignData;
import mekwars.common.House;
import mekwars.common.Planet;
import mekwars.common.util.BinWriter;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.data.TimeUpdatePlanet;
import mekwars.server.dataProvider.ServerCommand;

/**
 * Request for data diff.
 * 
 * @author Imi (immanuel.scholz@gmx.de)
 */

public class PDiff implements ServerCommand {

	public void execute(Date timestamp, BinWriter out, CampaignData data)
			throws Exception {

	    boolean fullUpdate = false;
		// System.err.println("PDiff Timestamp: "+timestamp.toString());
		if (timestamp == null || CampaignMain.cm.getHousePlanetUpdate().compareTo(timestamp)  > 0 ) {
			// make a date far in the past to retrieve all..
			timestamp = new Date(-1);
			fullUpdate = true;
		}
		ArrayList<House> houses = new ArrayList<House>();
		for (House e : data.getAllHouses()) {
				houses.add(e);
		}
		data.binHousesOut(houses, out);
		
		ArrayList<Planet> planets = new ArrayList<Planet>();
		synchronized (data.getAllPlanets()) {

			for (Planet e : data.getAllPlanets()) {
				TimeUpdatePlanet tPlanet = (TimeUpdatePlanet) e;
				// System.err.println("Planet time:
				// "+tPlanet.getLastChanged().toString());
				if (tPlanet.getLastChanged() != null
						&& tPlanet.getLastChanged().compareTo(timestamp) > 0) {
					planets.add(e);
					// ids.add(new Integer(e.getId()));
				}
			}
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
			out.println(sdf.format(new Date()), "lasttimestamp");
			out.println(fullUpdate, "FullUpdate");
			
			data.binPlanetsOut(planets, out);

		}
	}
}
