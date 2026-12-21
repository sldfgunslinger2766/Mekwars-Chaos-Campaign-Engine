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

package mekwars.common;

import java.util.Collection;


/**
 * This interface enables the class to provide information about terrains. It
 * is used, as example by PlanetEnvironments to retrieve the real terrains 
 * behind the terrain id.
 * @author Imi (immanuel.scholz@gmx.de)
 */
public interface TerrainProvider {
    /**
     * Return the terrain to a given id.
     */
    public Terrain getTerrain(int id);

    /**
     * Return all terrains
     */
    public Collection<Terrain> getAllTerrains();

    /**
     * Add a terrain to the list
     */
    public void addAdvancedTerrain(AdvancedTerrain terrain);
    
    /*add the advanced terrain provisions*/
    /**
     * Return the terrain to a given id.
     */
    public AdvancedTerrain getAdvancedTerrain(int id);

    /**
     * Return all terrains
     */
    public Collection<AdvancedTerrain> getAllAdvancedTerrains();

    
}
