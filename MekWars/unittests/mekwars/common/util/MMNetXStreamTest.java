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

package mekwars.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import mekwars.common.House;
import mekwars.common.Planet;
import org.junit.jupiter.api.Test;

class MMNetXStreamTest {

    @Test
    void legacyPackageNamesResolveToMekwarsPackages() {
        MMNetXStream xstream = new MMNetXStream();
        // Data written before the move to the mekwars.* root package names classes like "common.House".
        assertEquals(House.class, xstream.getMapper().realClass("common.House"));
        assertEquals(Planet.class, xstream.getMapper().realClass("common.Planet"));
        assertEquals(House.class, xstream.getMapper().realClass("faction"));
    }
}
