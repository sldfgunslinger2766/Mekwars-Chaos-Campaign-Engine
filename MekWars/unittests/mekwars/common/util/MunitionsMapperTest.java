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
