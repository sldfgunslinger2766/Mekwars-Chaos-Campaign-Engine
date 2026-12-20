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
