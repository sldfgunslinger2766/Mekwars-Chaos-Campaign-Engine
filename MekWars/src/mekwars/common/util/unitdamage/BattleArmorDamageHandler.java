/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; either version 2 of the License, or (at your option)
 * any later version.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License
 * for more details.
 */

package mekwars.common.util.unitdamage;

import megamek.common.units.Entity;

public class BattleArmorDamageHandler extends AbstractUnitDamageHandler {

	@Override
	public String buildDamageString(Entity unit, boolean sendAmmo) {
		// Damage to this unit type not yet implemented
		return "%%-%%-%%";
	}

	@Override
	public void applyDamageString(Entity unit, String report, boolean isRepairing) {
		// Damage to this unit type not yet implemented
		return;
	}

}
