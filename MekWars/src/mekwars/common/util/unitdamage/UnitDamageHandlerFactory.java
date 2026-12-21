/*
 * MekWars - Copyright (C) 2004-2026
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
