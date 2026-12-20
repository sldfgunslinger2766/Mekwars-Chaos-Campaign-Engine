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
        assertEquals("Anti-Mek Foot Platoon (Laser)", MekSummaryLookup.mekSpelling("Anti-Mech Foot Platoon (Laser)"));
    }
}
