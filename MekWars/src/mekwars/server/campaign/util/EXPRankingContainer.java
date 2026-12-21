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

package mekwars.server.campaign.util;

import mekwars.server.campaign.SHouse;
import mekwars.server.campaign.SmallPlayer;

public class EXPRankingContainer implements Comparable<Object> {
	
	SmallPlayer player;
	public EXPRankingContainer(SmallPlayer p) {
		player = p;
	}
	
	public SHouse getMyHouse() {
		return player.getMyHouse();
	}
	
	public String getFluffText() {
		return player.getFluffText();
	}
	
	public int getExperience() {
		return player.getExperience();
	}
	
	public String getName() {
		return player.getName();
	}
	
	public int compareTo(Object o) {
		EXPRankingContainer p = (EXPRankingContainer)o;
		if (this.getExperience() > p.getExperience())
			return 1;
		else if (this.getExperience() < p.getExperience())
			return -1;
		return p.getName().compareTo(this.getName());
	}
}
