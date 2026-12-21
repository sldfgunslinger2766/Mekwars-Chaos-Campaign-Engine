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

package mekwars.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Map;

import megamek.common.equipment.AmmoType.Munitions;
import org.junit.jupiter.api.Test;

class MunitionsMapperTest {

    @Test
    void standardIsZero() {
        assertEquals(MunitionsMapper.M_STANDARD, MunitionsMapper.toCode(EnumSet.of(Munitions.M_STANDARD)));
        assertEquals(EnumSet.of(Munitions.M_STANDARD), MunitionsMapper.toMunitions(MunitionsMapper.M_STANDARD));
    }

    @Test
    void everyCodeRoundTripsByName() {
        for (Map.Entry<String, Long> entry : MunitionsMapper.codesByName().entrySet()) {
            if (entry.getValue() == 0L) {
                continue;
            }
            Munitions munition = Munitions.valueOf(entry.getKey());
            assertEquals(entry.getValue(), MunitionsMapper.toCode(EnumSet.of(munition)), entry.getKey());
            assertTrue(MunitionsMapper.toMunitions(entry.getValue()).contains(munition), entry.getKey());
        }
    }

    @Test
    void combinedCodesAreOred() {
        long code = MunitionsMapper.toCode(EnumSet.of(Munitions.M_SEMIGUIDED, Munitions.M_INFERNO));
        assertEquals(MunitionsMapper.M_SEMIGUIDED | MunitionsMapper.M_INFERNO, code);
        assertEquals(EnumSet.of(Munitions.M_SEMIGUIDED, Munitions.M_INFERNO), MunitionsMapper.toMunitions(code));
    }

    @Test
    void unknownCodeMapsToNoMunitions() {
        assertTrue(MunitionsMapper.toMunitions(MunitionsMapper.UNKNOWN).isEmpty());
    }
}
