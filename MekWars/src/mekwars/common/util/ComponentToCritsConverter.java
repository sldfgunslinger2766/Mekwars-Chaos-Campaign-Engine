/*
 * MekWars - Copyright (C) 2008 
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

/**
 * 
 * @author Torren (Jason Tighe) 3.9.08 
 * 
 */

package mekwars.common.util;

import mekwars.common.Unit;

public class ComponentToCritsConverter{

    private int minCritLevel = 10;
    private int componentUsedType = Unit.MEK;
    private int componentUsedWeight = Unit.LIGHT;
    private String critName = "All";
    
    /**
     * 
     * @param int level
     */
    public void setMinCritLevel(int level) {
        this.minCritLevel = level;
    }
    
    /**
     * 
     * @return int
     */
    public int getMinCritLevel() {
        return this.minCritLevel;
    }
    
    /**
     * 
     * @param int type
     */
    public void setComponentUsedType(int type) {
        this.componentUsedType = type;
    }

    /**
     * 
     * @return int
     */
    public int getComponentUsedType() {
        return this.componentUsedType;
    }
    
    /**
     * 
     * @param int weight
     */
    public void setComponentUsedWeight(int weight) {
        this.componentUsedWeight = weight;
    }
    
    /**
     * 
     * @return int
     */
    public int getComponentUsedWeight() {
        return this.componentUsedWeight;
    }
    
    /**
     * 
     * @param String crit
     */
    public void setCritName(String crit) {
        this.critName = crit;
    }
    
    /**
     * 
     * @return string
     */
    public String getCritName() {
        return this.critName;
    }

    public String toString() {
        return this.toString("|");
    }
    
    public String toString(String token) {
        StringBuffer results = new StringBuffer();
        
        results.append(critName);
        results.append(" ");
        results.append(token);
        results.append(minCritLevel);
        results.append(token);
        results.append(componentUsedType);
        results.append(token);
        results.append(componentUsedWeight);
        results.append(token);
        
        return results.toString();
    }
    
}
