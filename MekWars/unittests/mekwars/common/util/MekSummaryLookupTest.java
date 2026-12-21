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
