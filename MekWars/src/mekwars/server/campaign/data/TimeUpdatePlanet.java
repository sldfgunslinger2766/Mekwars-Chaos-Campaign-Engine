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

package mekwars.server.campaign.data;

import java.util.Date;

import mekwars.common.Influences;
import mekwars.common.Planet;
import mekwars.common.util.Position;



/**
 * Adds the ability to trace the last change time to a planet.
 * 
 * @author Imi (immanuel.scholz@gmx.de)
 */
public class TimeUpdatePlanet extends Planet {

    public TimeUpdatePlanet(int id, String name, Position position, Influences flu) {
        super(id, name, position, flu);
    }

    public TimeUpdatePlanet() {
        super();
    }

    /**
     * The time at which this data was changed last.
     */
    private Date timestamp;

    /**
     * @return Returns the timestamp which this data was last changed.
     */
    public Date getLastChanged() {
        return timestamp;
    }
    
    /**
     * Mark the data as updated.
     */
    public void updated() {
        timestamp = new Date();
    }
    
	/**
	 * @param timestamp The timestamp to set.
	 */
	public void setTimestamp(Date timestamp) {
		this.timestamp = timestamp;
	}
	
    /**
     * Writing itself into a stream
     *
    @Override
	public void binOut(TreeWriter out) {
        super.binOut(out);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        out.write(sdf.format(getLastChanged()),"lastChanged");
    }

    /**
     * Reading itself from a stream
     *
    @Override
	public void binIn(TreeReader in, CampaignData data) throws IOException {
        super.binIn(in, data);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        try {
			timestamp = sdf.parse(in.readString("lastChanged"));
		} catch (ParseException e) {
			throw new IOException("corrupted date format");
		}
    }*/
}
