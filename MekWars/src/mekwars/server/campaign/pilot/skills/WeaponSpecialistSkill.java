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
package mekwars.server.campaign.pilot.skills;

import java.util.Enumeration;
import java.util.Hashtable;

import mekwars.common.MegaMekPilotOption;
import mekwars.common.Unit;
import mekwars.common.campaign.pilot.Pilot;
import megamek.common.units.Entity;
import megamek.common.equipment.Mounted;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SHouse;
import mekwars.server.campaign.pilot.SPilot;


/**
 * A pilot who specializes in a particular weapon receives a -2 to hit modifier on all attacks with that weapon.
 * @@author Torren (Jason Tighe)
 */

public class WeaponSpecialistSkill extends SPilotSkill {

	public WeaponSpecialistSkill(int id) {
		super(id, "Weapon Specialist", "WS");
		setDescription("A pilot who specializes in a particular weapon receives a -2 to hit modifier on all attacks with that weapon.");
	}

	public WeaponSpecialistSkill() {
		//TODO: replace with ReflectionProvider
	}

	@Override
	public int getChance(int unitType, Pilot pilot) {
		if (pilot.getSkills().has(this)) {
            return 0;
        }

		String chance = "chancefor"+getAbbreviation()+"for"+Unit.getTypeClassDesc(unitType);

		SHouse house = CampaignMain.cm.getHouseFromPartialString(pilot.getCurrentFaction());

		if ( house == null ) {
            return CampaignMain.cm.getIntegerConfig(chance);
        }

		return house.getIntegerConfig(chance);
	}

	@Override
	public void modifyPilot(Pilot pilot) {
		pilot.addMegamekOption(new MegaMekPilotOption("weapon_specialist",true));
		//pilot.setBvMod(pilot.getBVMod() +  0.02);
	}

	@Override
	public int getBVMod(Entity unit){
		//no weapon spec skill for non-meks
		return 0;
	}

    @Override
    public int getBVMod(Entity unit, SPilot pilot) {
    	//new bv cost for GunneryX and Weapon Specialist skills, 
    	//also known as "if it gets a 1 better gunnery with all its weapons then it should pay for the full level of gunnery" 
    	//the formula applies the "PilotBVSkillMultiplier" delta to (bv% of effected weapons verse all weapons) 
    	//parallel code is used in GunneryLaserSkill.java, GunneryMissileSkill.java, GunneryBallisticsSkill.java, and WeaponSpecialistSkill.java  
    	double sumWeaponBV = 0;
    	double effectedWeaponBV = 0;
        double bvSkillDelta = 
        		megamek.common.battleValue.BVCalculator.bvSkillMultiplier(unit.getCrew().getGunnery() - 2, unit.getCrew().getPiloting())
        		/megamek.common.battleValue.BVCalculator.bvSkillMultiplier(unit.getCrew().getGunnery() , unit.getCrew().getPiloting())
        		;
        for (Mounted weapon : unit.getWeaponList()) {
        	sumWeaponBV += weapon.getType().getBV(unit);
        	if (weapon.getName().equalsIgnoreCase(pilot.getWeapon()) ) {
        		effectedWeaponBV += weapon.getType().getBV(unit);
            }
        }
        //MWLogger.debugLog("bvSkillDelta=" + bvSkillDelta + " effectedWeaponBV=" + effectedWeaponBV + 
        //		" sumWeaponBV=" + sumWeaponBV);
        return (int) (unit.calculateBattleValue(false, true) *  (effectedWeaponBV /sumWeaponBV) * (bvSkillDelta - 1));
    }
    
	public void assignWeapon(Entity entity, Pilot pilot){
		Hashtable<String, Boolean> uniqueWeapons = new Hashtable<String, Boolean>();
		String bannedWeapons = CampaignMain.cm.getConfig("BannedWSWeapons");
		for (Mounted m : entity.getWeaponList()) {
			if ( bannedWeapons.indexOf(m.getDesc()) >= 0) {
                continue;
            }
			uniqueWeapons.put(m.getName(),true);
		}

		int selectedWeapon = 0;

		if (uniqueWeapons.size() == 0) {
            return;
        }

		if (uniqueWeapons.size() > 1) {
            selectedWeapon = CampaignMain.cm.getRandomNumber(uniqueWeapons.size());
        }


		for (Enumeration<String> e = uniqueWeapons.keys(); e.hasMoreElements(); selectedWeapon--) {
			String weaponName = e.nextElement();
			if ( selectedWeapon == 0){
				pilot.setWeapon(weaponName);
				break;
			}
		}

	}
}
