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
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class MekSummaryLookupTest {

    @Test
    void fileNameDropsArchivePath() {
        assertEquals("Locust LCT-1S.mtf", MekSummaryLookup.fileName("meks/3039u/Locust LCT-1S.mtf"));
        assertEquals("Locust LCT-1S.mtf", MekSummaryLookup.fileName("meks\\3039u\\Locust LCT-1S.mtf"));
        assertEquals("Locust LCT-1S.mtf", MekSummaryLookup.fileName("Locust LCT-1S.mtf"));
        assertNull(MekSummaryLookup.fileName(null));
    }

    @Test
    void stripsOnlyUnitFileExtensions() {
        assertEquals("Locust LCT-1S", MekSummaryLookup.stripUnitFileExtension("Locust LCT-1S.blk"));
        assertEquals("Locust LCT-1S", MekSummaryLookup.stripUnitFileExtension("Locust LCT-1S.MTF"));
        assertEquals("Elemental (Laser) [Sqd5]", MekSummaryLookup.stripUnitFileExtension("Elemental (Laser) [Sqd5]"));
    }

    @Test
    void mekSpellingFollowsMegaMekRenames() {
        // CHECKSTYLE IGNORE ForbiddenWords FOR 1 LINES
        assertEquals("Anti-Mek Foot Platoon (Laser)", MekSummaryLookup.mekSpelling("Anti-Mech Foot Platoon (Laser)"));
    }
}
