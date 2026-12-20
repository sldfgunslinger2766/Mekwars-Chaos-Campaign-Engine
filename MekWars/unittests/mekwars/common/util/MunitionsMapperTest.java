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
