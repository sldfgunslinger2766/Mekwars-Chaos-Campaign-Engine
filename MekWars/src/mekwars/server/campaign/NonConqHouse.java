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

package mekwars.server.campaign;


public class NonConqHouse extends SHouse {
	
	/**
     * 
     */
    private static final long serialVersionUID = 7378173181135107451L;

    public NonConqHouse (int id, String name, String HouseColor, int BaseGunner, int BasePilot, String abbreviation) {
		super(id,name,HouseColor,BaseGunner,BasePilot,abbreviation);
		setConquerable(false);
	}
	
	public NonConqHouse(int id) {
        super(id);
	}
    
    /**
     * Used for serialization
     */
    public NonConqHouse() {
    	super();
    }

    @Override
	public String toString() {
		StringBuilder result = new StringBuilder();
		result.append("[C]");
		result.append(super.toString());
		return result.toString();
	}
}
	