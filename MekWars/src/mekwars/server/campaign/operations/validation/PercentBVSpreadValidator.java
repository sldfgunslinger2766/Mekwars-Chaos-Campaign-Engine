/*
 * MekWars - Copyright (C) 2013 
 * 
 * Original author - Spork (billypinhead@users.sourceforge.net)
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
package mekwars.server.campaign.operations.validation;

import megamek.logging.MMLogger;
import mekwars.common.campaign.operations.Operation;
import mekwars.server.campaign.SArmy;

/**
 * @author 	Spork
 * @version	1.0
 * @since	2013-06-19
 */
public class PercentBVSpreadValidator extends BVSpreadValidator implements
		I_SpreadValidator {
    private static final MMLogger LOGGER = MMLogger.create(PercentBVSpreadValidator.class);


	protected double percent;
	protected int base;
	
	@Override
	public boolean validate(SArmy a, Operation o) {
		int maximum = base;
		int spreadPercent = (int) (a.getBV() * percent);
		maximum += spreadPercent;
		
		if(getDebug()) {
			LOGGER.debug("Base = " + base + ", spreadPercent = " + spreadPercent + ", maximum = " + maximum);
			LOGGER.debug("Army BV = " + a.getBV() + ", percent = " + percent);
		}

		
		setMaxAllowed(maximum);
		setMinActual(a, o);
		setMaxActual(a, o);
		
		calcError();
		
		if(getDebug()) {
			logDebugInfo(a, o);
		}
		
		if(getError() == I_SpreadValidator.ERROR_NONE) {
			return true;
		} else {
			return false;
		}
	}
	
	/**
	 * Validates BV spread based on percent of army total BV
	 * 
	 * @param base		BV added to the percent spread
	 * @param percent	Percent of army BV added to the base
	 */
	public PercentBVSpreadValidator(int base, double percent) {
		setValidatorClass(I_SpreadValidator.VALIDATOR_CLASS_BV_PERCENT);
		setSpreadType(I_SpreadValidator.SPREADTYPE_BV);
		setMinAllowed(0);
		this.base = base;
		this.percent = percent;
	}
}
