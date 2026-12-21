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

package mekwars.client.gui.baseComponents;

import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import megamek.MegaMek;

/**
 * The resource bundle MekWars passes to MegaMek's dialog base classes. MekWars text is not
 * translated, so a key MegaMek does not know is returned as the text itself: a dialog can be
 * given its literal title ("Select a Player") where MegaMek expects a resource key.
 */
public final class MWResources extends ResourceBundle {
    private static final MWResources INSTANCE = new MWResources();

    private final ResourceBundle megamek;

    private MWResources() {
        ResourceBundle bundle;
        try {
            Locale locale = MegaMek.getMMOptions().getLocale();
            bundle = ResourceBundle.getBundle("megamek.client.messages", locale);
        } catch (MissingResourceException ex) {
            bundle = null;
        }
        megamek = bundle;
    }

    public static MWResources getInstance() {
        return INSTANCE;
    }

    @Override
    protected Object handleGetObject(String key) {
        if ((megamek != null) && megamek.containsKey(key)) {
            return megamek.getObject(key);
        }
        return key;
    }

    @Override
    public Enumeration<String> getKeys() {
        return (megamek != null) ? megamek.getKeys() : Collections.emptyEnumeration();
    }
}
