/*
 * MekWars - Copyright (C) 2007 
 * 
 * Original author - Torren (torren@users.sourceforge.net)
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

package mekwars.common.campaign.clientutils;

import java.util.Enumeration;

import mekwars.common.Unit;
import mekwars.common.util.UnitUtils;
import megamek.common.units.Aero;
import megamek.common.battleArmor.BattleArmor;
import megamek.common.units.BipedMek;
import megamek.common.CriticalSlot;
import megamek.common.units.EjectedCrew;
import megamek.common.units.Entity;
import megamek.common.interfaces.IEntityRemovalConditions;
import megamek.common.units.Mek;
import megamek.common.units.MekWarrior;
import megamek.common.units.ProtoMek;
import megamek.common.units.QuadMek;
import megamek.common.units.Tank;

public class SerializeEntity{
	public static String serializeEntity (Entity e, boolean fullStatus, boolean forceDevastate, boolean useRepairs) {
		
		StringBuilder result = new StringBuilder();

		int externalID;

		 /*
		  * James Allred (wildj79@gmail.com) 2016-08-09
		  *
		  * MM was changed to assign a UUID to the externalID field of
		  * an entity when it was created in MM. This was causing issues
		  * with Mekwars, because MW uses integers to keep track of Unit ID's
		  * internally. This block of code would attempt to call Entity.getExternalId
		  * and would fail because Integer.parse() won't parse a UUID that is stored as
		  * a string correctly.  The fix is to catch the exception, assign a sane default
		  * and then let MW go on it's way.
		  */
		try {
			externalID = e.getExternalId();
		} catch (NumberFormatException ex) {
			externalID = -1;
		}

		if (fullStatus) {
			if ( !(e instanceof MekWarrior) && !(e instanceof EjectedCrew))
			{
				result.append(externalID + "*");
				result.append(e.getOwner().getName().trim() + "*");
				result.append(e.getCrew().getHits() + "*");
				
				if (forceDevastate)
					result.append(IEntityRemovalConditions.REMOVE_DEVASTATED + "*");
				else
					result.append(e.getRemovalCondition() + "*");
				
				if ( e instanceof BipedMek )
					result.append(Unit.MEK +"*");
				else if ( e instanceof QuadMek )
					result.append(Unit.QUAD + "*");
				else if ( e instanceof Tank)
					result.append(Unit.VEHICLE +"*");
				else if ( e instanceof ProtoMek)
					result.append(Unit.PROTOMEK +"*");
				else if ( e instanceof BattleArmor )
					result.append(Unit.BATTLEARMOR+"*");
                else if ( e instanceof Aero )
                    result.append(Unit.AERO+"*");
				else
					result.append(Unit.INFANTRY +"*");
				//result.append(e.getMovementType() + "*"); bad code
				//Collect kills
				Enumeration<Entity> en = e.getKills();
				//No kills? Add an empty space
				if (!en.hasMoreElements())
					result.append(" *");
				while (en.hasMoreElements()) {
					Entity kill = en.nextElement();

					// James Allred (wildj79@gmail.com) 2016-08-09
					// Same issue as above. UUID's and int's don't mix.
					try {
						externalID = kill.getExternalId();
					} catch (NumberFormatException ex) {
						externalID = -1;
					}
					result.append(externalID);
					if (en.hasMoreElements())
						result.append("~");
					else
						result.append("*");
				}
			}
			
			if (e instanceof Mek ) {
				result.append(e.getCrew().isUnconscious() + "*");
				result.append(e.getInternal(Mek.LOC_CENTER_TORSO) + "*");
				result.append(e.getInternal(Mek.LOC_HEAD) + "*");
				result.append(e.getInternal(Mek.LOC_LEFT_LEG) + "*");
				result.append(e.getInternal(Mek.LOC_RIGHT_LEG) + "*");
				result.append(e.getInternal(Mek.LOC_LEFT_ARM) + "*");
				result.append(e.getInternal(Mek.LOC_RIGHT_ARM) + "*");
				result.append(e.getBadCriticalSlots(CriticalSlot.TYPE_SYSTEM, Mek.SYSTEM_GYRO, Mek.LOC_CENTER_TORSO) + "*");
				result.append(((Mek)e).getCockpitType()+"*");
				if ( useRepairs ){
					result.append(UnitUtils.unitBattleDamage(e, true)+"*");
				}
	            result.append(UnitUtils.getEntityFileName(e));
			} else if (e instanceof Tank ) {
				result.append(e.isRepairable() + "*");
				result.append(e.isImmobile() + "*");
				result.append(e.getCrew().isDead() + "*");
				if ( useRepairs ){
					result.append(UnitUtils.unitBattleDamage(e, true)+"*");
				}
	            result.append(UnitUtils.getEntityFileName(e));
			}else if (e instanceof Aero ) {
                result.append(e.isRepairable() + "*");
                result.append(e.isImmobile() + "*");
                result.append(e.getCrew().isDead() + "*");
                result.append(UnitUtils.getEntityFileName(e));
            }
			else if (e instanceof MekWarrior) {
				MekWarrior mw = (MekWarrior)e;
				result.append("MW*");
				result.append(originalRideExternalId(mw) + "*");
				result.append(mw.getPickedUpByExternalIdAsString() + "*");
				result.append(mw.isDestroyed()+"*");
			}
			
			if (  e.isOffBoard() ){
				result.append("*" + e.getOffBoardDistance());
			}
		}
		
		/*
		 * FullStatus is used when autoreporting. This status, which 
		 * sends less information, is used for InProgressUpdates.
		 */
		else {
			//if the entity is a mekwarrior, send an IPU command
			//(InProgressUpdate) to the server.
			if (e instanceof MekWarrior) {
				MekWarrior mw = (MekWarrior)e;
				result.append("MW*" + originalRideExternalId(mw) + "*");
				result.append(mw.getPickedUpByExternalIdAsString() + "*");
				result.append(mw.isDestroyed()+"*");
			} 
			
			//else (the entity is a real unit)
			else {
				result.append(e.getOwner().getName() + "*");
				result.append(externalID + "*");
				
				if (forceDevastate)
					result.append(IEntityRemovalConditions.REMOVE_DEVASTATED + "*");
				else
					result.append(e.getRemovalCondition() + "*");
				
				if (e instanceof Mek ) {
					result.append(e.getInternal(Mek.LOC_CENTER_TORSO) + "*");
					result.append(e.getInternal(Mek.LOC_HEAD) + "*");
				} else {
					result.append("1*");
					result.append("1*");
				}
				result.append(e.isRepairable() + "*");
			}
		} //end else(un-full status)
		
		return result.toString();
	}

	/**
	 * The MekWars unit id of the unit a MekWarrior ejected from. MegaMek 0.51 deprecates its own
	 * original-ride external id getters, so the ride is looked up by its game id instead; entities
	 * created by MegaMek carry UUID external ids, which are reported as -1 as elsewhere in this class.
	 */
	private static String originalRideExternalId(MekWarrior mw) {
		Entity ride = (mw.getGame() == null) ? null : mw.getGame().getEntityFromAllSources(mw.getOriginalRideId());
		if (ride == null) {
			return "-1";
		}
		try {
			return Integer.toString(ride.getExternalId());
		} catch (NumberFormatException ex) {
			return "-1";
		}
	}
}
