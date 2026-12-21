/*
 * MekWars - Copyright (C) 2005 
 * 
 * original author: nmorris (urgru@users.sourceforge.net)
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

package mekwars.server.campaign.market2;

import mekwars.server.campaign.SUnit;

/**
 * Interface which defines the methods needed by an actor
 * who is able to buy units from the market. At this time,
 * only the SPlayer should be an IBuyer; however, buying may
 * be expanded to SHouse once leadership is implemented.
 */
public interface IBuyer {
	
	public abstract void addMoney(int amountToAdd);
	public abstract int getMoney();
	public abstract String addUnit(SUnit toAdd, boolean isNew, boolean sendUpdate);
	public abstract boolean isHuman();
	
}