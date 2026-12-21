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

package mekwars.common.util;


import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.reflection.PureJavaReflectionProvider;
import com.thoughtworks.xstream.core.ReferenceByIdMarshallingStrategy;
import com.thoughtworks.xstream.io.HierarchicalStreamDriver;

import mekwars.common.House;
import mekwars.common.Planet;


/**
 * 
 * @author Imi (immanuel.scholz@gmx.de)
 */
public class MMNetXStream extends XStream {

    /**
     * MekWars classes moved from top-level packages (common, server, ...) to mekwars.*.
     * XML files written before the move name the classes by their old packages, so each
     * old package is aliased to its new one. XStream uses the alias in both directions:
     * old files still load, and files written now keep the old names.
     */
    private static final String[][] LEGACY_PACKAGES = {
            {"common", "mekwars.common"},
            {"server", "mekwars.server"},
            {"client", "mekwars.client"},
            {"admin", "mekwars.admin"},
            {"dedicatedhost", "mekwars.dedicatedhost"},
            {"tracker", "mekwars.tracker"},
            {"hpgnet", "mekwars.hpgnet"},
            {"updaters", "mekwars.updaters"},
            {"OperationsEditor", "mekwars.operationsEditor"},
    };

    public MMNetXStream() {
        super(new PureJavaReflectionProvider());
        configure();
    }

    public MMNetXStream(HierarchicalStreamDriver hierarchicalStreamDriver){
    	super(hierarchicalStreamDriver);
        configure();
    }

    private void configure() {
        // you may add shortcuts here, so XStream will not
        // write the whole class name each time ;-)
        alias("faction",House.class);
        alias("planet",Planet.class);
        for (String[] legacy : LEGACY_PACKAGES) {
            aliasPackage(legacy[0], legacy[1]);
        }
        // Enables reference marshalling.
        registerConverter(new PointConverter());
        // XStream 1.4.18+ rejects types that are not allowed explicitly (security framework). Besides
        // the defaults (primitives, strings, collections), MekWars reads its own and MegaMek types.
        // Legacy package names are aliased to mekwars.* above, so they resolve to allowed classes.
        allowTypesByWildcard(new String[] { "mekwars.**", "megamek.**" });
        allowTypes(new Class[] { java.awt.Point.class });
        setMarshallingStrategy(new ReferenceByIdMarshallingStrategy());
    }
}
