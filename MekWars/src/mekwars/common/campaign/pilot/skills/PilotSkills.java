/*
 * MekWars - Copyright (C) 2004 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
 * Original author Helge Richter (McWizard)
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

package mekwars.common.campaign.pilot.skills;

import java.util.Iterator;
import java.util.LinkedList;

/**
 * Encapsulates a set of piloting skills.
 * @author Immanuel Scholz (immanuel.scholz@gmx.de)
 */

public class PilotSkills {
    /**
     * The data storage for the skills.
     */
    private LinkedList<PilotSkill> skills = new LinkedList<PilotSkill>();

	/**
     * Return whether a pilot obtains a specific skill or not.
     */
    public boolean has(PilotSkill p) {
        if (p == null)
            return false;
        return skills.contains(p);
    }
    
    public boolean has(int id) {
    	Iterator<PilotSkill> it = getSkillIterator();
    	while (it.hasNext()) {
    		if (((PilotSkill) it.next()).getId() == id)
				return true;
    	}
    	return false;
    }

    /**
     * Add a skill to the pilot's skill list.
     */
    public void add(PilotSkill p) {
        if (p != null && !has(p))
            skills.add(p);
    }
    
    /**
     * Removes a skill from the pilot's skill list
     */
    public void remove(PilotSkill p) {
        if (p != null)
            skills.remove(p);
    }
    
    /**
     * Returns the amount of Skills
     * @author Helge Richter
     *
     */
    public int size() {
    	return skills.size();
    }
    
    /**
     * Returns an Iterator for the skills
     * 
     * @author Helge Richter
     *
     */
    public Iterator<PilotSkill> getSkillIterator() {
    	return skills.iterator();
    }
    
    public LinkedList<PilotSkill> getPilotSkills(){
    	return skills;
    }
    
    public PilotSkill getPilotSkill(int skillid){
        
    	PilotSkill pSkill;
        Iterator<PilotSkill> skills = this.getSkillIterator();
        
        while (skills.hasNext()){
            pSkill = (PilotSkill)skills.next();
            if ( pSkill.getId() == skillid )
                return pSkill;
        }
        return null;
    }
    /**
     * Returns a readable description of the skills
     * @author Helge Richter
     *
     */
    public String getDescription() {
    	Iterator<PilotSkill> i = getSkillIterator();
    	String result = "";
    	if (i.hasNext()) {
    		result = " Skills: ";
    	}
    	while (i.hasNext()){
    		PilotSkill skill = ((PilotSkill)i.next());
    		result += skill.getName();
    		/*if ( skill.getName().equals("Weapon Specialist"))
    		    result += " "+((WeaponSpecialistSkill)skill).getWeapon();*/
    		if (skill.getLevel() > 1)
    			result += " " + skill.getLevel();
    		if (i.hasNext()) {
    			result +=", ";
    		}
    	}
    	return result;
    }
}
