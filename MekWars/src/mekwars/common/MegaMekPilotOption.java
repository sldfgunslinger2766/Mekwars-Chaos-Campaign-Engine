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

/*
 * Created on 18.04.2004
 *
 */
package mekwars.common;

/**
 * This can be used as a container for LVL3 Megamek Pilot options in MMNet
 * @author Helge Richter
 *
 */
public class MegaMekPilotOption {
	private String mmname;
	private boolean value;
	
	public MegaMekPilotOption() {
		
	}
	
	public MegaMekPilotOption(String name, boolean value) {
		mmname = name;
		this.value = value;
	}
	/**
	 * @return Returns the mmname.
	 */
	public String getMmname() {
		return mmname;
	}
	/**
	 * @return Returns the value.
	 */
	public boolean isValue() {
		return value;
	}
}
