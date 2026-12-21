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

import megamek.logging.MMLogger;
import megamek.common.units.Aero;
import megamek.common.battleArmor.BattleArmor;
import megamek.common.units.Entity;
import megamek.common.units.Infantry;
import megamek.common.units.Mek;
import megamek.common.units.ProtoMek;
import megamek.common.units.Tank;

public final class UnitDamageHandlerFactory {
    private static final MMLogger LOGGER = MMLogger.create(UnitDamageHandlerFactory.class);

	public static AbstractUnitDamageHandler getHandler(Entity e) {
		if (e instanceof Mek) {
			return new MekDamageHandler();
		}
		
		if (e instanceof BattleArmor) {
			return new BattleArmorDamageHandler();
		}
		
		if (e instanceof Aero) {
			return new AeroDamageHandler();
		}
		
		if (e instanceof ProtoMek) {
			return new ProtoDamageHandler();
		}
		
		if (e instanceof Tank) {
			return new VehicleDamageHandler();
		}
		
		if (e instanceof Infantry) {
			return new InfantryDamageHandler();
		}
		
		LOGGER.error("Unknown Unit Type in UnitDamageHandlerFactory.getHandler(): " + e.getModel());
		
		return new GenericDamageHandler();
	}
}
