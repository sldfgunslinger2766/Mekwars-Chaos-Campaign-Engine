/*
 * MekWars - Copyright (C) 2026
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

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;

import megamek.common.equipment.AmmoType;
import megamek.common.equipment.AmmoType.Munitions;

/**
 * MekWars identifies ammunition munition types by the 64-bit codes MegaMek used up to 0.49
 * ({@code AmmoType.M_*} bit flags). Those codes are persisted, for example as the keys of the
 * server and faction banned-ammo lists, and sent between client and server. MegaMek 0.50+ uses
 * {@code EnumSet<AmmoType.Munitions>} instead. This class keeps the old codes (same names and
 * values) and converts between them and MegaMek's enum by name.
 *
 * <p>Munitions added to MegaMek after 0.49 have no MekWars code; they map to {@link #UNKNOWN},
 * which matches no banned-ammo entry and no other code. {@code M_FAE} no longer exists in MegaMek.
 */
public final class MunitionsMapper {

    /** Code for a munition set that contains a munition with no MekWars code. */
    public static final long UNKNOWN = -1L;

    public static final long M_STANDARD = 0L;
    public static final long M_CLUSTER = 1L;
    public static final long M_ARMOR_PIERCING = 2L;
    public static final long M_FLECHETTE = 4L;
    public static final long M_INCENDIARY_AC = 8L;
    public static final long M_PRECISION = 16L;
    public static final long M_TRACER = 32L;
    public static final long M_FLAK = 64L;
    public static final long M_CASELESS = 4611686018427387904L;
    public static final long M_EXTENDED_RANGE = 128L;
    public static final long M_HIGH_EXPLOSIVE = 256L;
    public static final long M_IATM_IMP = 144115188075855872L;
    public static final long M_IATM_IIW = 288230376151711744L;
    public static final long M_FRAGMENTATION = 512L;
    public static final long M_LISTEN_KILL = 1024L;
    public static final long M_ANTI_TSM = 2048L;
    public static final long M_NARC_CAPABLE = 4096L;
    public static final long M_ARTEMIS_CAPABLE = 8192L;
    public static final long M_DEAD_FIRE = 16384L;
    public static final long M_HEAT_SEEKING = 32768L;
    public static final long M_TANDEM_CHARGE = 65536L;
    public static final long M_ARTEMIS_V_CAPABLE = 131072L;
    public static final long M_SMOKE_WARHEAD = 262144L;
    public static final long M_INCENDIARY_LRM = 524288L;
    public static final long M_FLARE = 1048576L;
    public static final long M_SEMIGUIDED = 2097152L;
    public static final long M_SWARM = 4194304L;
    public static final long M_SWARM_I = 8388608L;
    public static final long M_THUNDER = 16777216L;
    public static final long M_THUNDER_AUGMENTED = 33554432L;
    public static final long M_THUNDER_INFERNO = 67108864L;
    public static final long M_THUNDER_VIBRABOMB = 134217728L;
    public static final long M_THUNDER_ACTIVE = 268435456L;
    public static final long M_FOLLOW_THE_LEADER = 536870912L;
    public static final long M_MULTI_PURPOSE = 1073741824L;
    public static final long M_INFERNO = 2147483648L;
    public static final long M_AX_HEAD = 4294967296L;
    public static final long M_TORPEDO = 8589934592L;
    public static final long M_NARC_EX = 17179869184L;
    public static final long M_ECM = 34359738368L;
    public static final long M_HAYWIRE = 68719476736L;
    public static final long M_NEMESIS = 137438953472L;
    public static final long M_EXPLOSIVE = 274877906944L;
    public static final long M_HOMING = 549755813888L;
    public static final long M_FASCAM = 1099511627776L;
    public static final long M_INFERNO_IV = 2199023255552L;
    public static final long M_VIBRABOMB_IV = 4398046511104L;
    public static final long M_SMOKE = 8796093022208L;
    public static final long M_LASER_INHIB = 17592186044416L;
    public static final long M_DAVY_CROCKETT_M = 35184372088832L;
    public static final long M_WATER = 281474976710656L;
    public static final long M_PAINT_OBSCURANT = 562949953421312L;
    public static final long M_OIL_SLICK = 1125899906842624L;
    public static final long M_ANTI_FLAME_FOAM = 2251799813685248L;
    public static final long M_CORROSIVE = 4503599627370496L;
    public static final long M_COOLANT = 9007199254740992L;
    public static final long M_CHAFF = 18014398509481984L;
    public static final long M_INCENDIARY = 36028797018963968L;
    public static final long M_AIRBURST = 576460752303423488L;
    public static final long M_ANTI_PERSONNEL = 1152921504606846976L;
    public static final long M_MINE_CLEARANCE = 2305843009213693952L;
    public static final long M_FAE = -9223372036854775808L;

    /** Old code by name, in MegaMek 0.49 declaration order. */
    private static final Map<String, Long> CODES_BY_NAME = new LinkedHashMap<>();
    private static final Map<Munitions, Long> CODES = new EnumMap<>(Munitions.class);

    private static void put(String name, long code) {
        CODES_BY_NAME.put(name, code);
    }

    static {
        put("M_STANDARD", M_STANDARD);
        put("M_CLUSTER", M_CLUSTER);
        put("M_ARMOR_PIERCING", M_ARMOR_PIERCING);
        put("M_FLECHETTE", M_FLECHETTE);
        put("M_INCENDIARY_AC", M_INCENDIARY_AC);
        put("M_PRECISION", M_PRECISION);
        put("M_TRACER", M_TRACER);
        put("M_FLAK", M_FLAK);
        put("M_CASELESS", M_CASELESS);
        put("M_EXTENDED_RANGE", M_EXTENDED_RANGE);
        put("M_HIGH_EXPLOSIVE", M_HIGH_EXPLOSIVE);
        put("M_IATM_IMP", M_IATM_IMP);
        put("M_IATM_IIW", M_IATM_IIW);
        put("M_FRAGMENTATION", M_FRAGMENTATION);
        put("M_LISTEN_KILL", M_LISTEN_KILL);
        put("M_ANTI_TSM", M_ANTI_TSM);
        put("M_NARC_CAPABLE", M_NARC_CAPABLE);
        put("M_ARTEMIS_CAPABLE", M_ARTEMIS_CAPABLE);
        put("M_DEAD_FIRE", M_DEAD_FIRE);
        put("M_HEAT_SEEKING", M_HEAT_SEEKING);
        put("M_TANDEM_CHARGE", M_TANDEM_CHARGE);
        put("M_ARTEMIS_V_CAPABLE", M_ARTEMIS_V_CAPABLE);
        put("M_SMOKE_WARHEAD", M_SMOKE_WARHEAD);
        put("M_INCENDIARY_LRM", M_INCENDIARY_LRM);
        put("M_FLARE", M_FLARE);
        put("M_SEMIGUIDED", M_SEMIGUIDED);
        put("M_SWARM", M_SWARM);
        put("M_SWARM_I", M_SWARM_I);
        put("M_THUNDER", M_THUNDER);
        put("M_THUNDER_AUGMENTED", M_THUNDER_AUGMENTED);
        put("M_THUNDER_INFERNO", M_THUNDER_INFERNO);
        put("M_THUNDER_VIBRABOMB", M_THUNDER_VIBRABOMB);
        put("M_THUNDER_ACTIVE", M_THUNDER_ACTIVE);
        put("M_FOLLOW_THE_LEADER", M_FOLLOW_THE_LEADER);
        put("M_MULTI_PURPOSE", M_MULTI_PURPOSE);
        put("M_INFERNO", M_INFERNO);
        put("M_AX_HEAD", M_AX_HEAD);
        put("M_TORPEDO", M_TORPEDO);
        put("M_NARC_EX", M_NARC_EX);
        put("M_ECM", M_ECM);
        put("M_HAYWIRE", M_HAYWIRE);
        put("M_NEMESIS", M_NEMESIS);
        put("M_EXPLOSIVE", M_EXPLOSIVE);
        put("M_HOMING", M_HOMING);
        put("M_FASCAM", M_FASCAM);
        put("M_INFERNO_IV", M_INFERNO_IV);
        put("M_VIBRABOMB_IV", M_VIBRABOMB_IV);
        put("M_SMOKE", M_SMOKE);
        put("M_LASER_INHIB", M_LASER_INHIB);
        put("M_DAVY_CROCKETT_M", M_DAVY_CROCKETT_M);
        put("M_WATER", M_WATER);
        put("M_PAINT_OBSCURANT", M_PAINT_OBSCURANT);
        put("M_OIL_SLICK", M_OIL_SLICK);
        put("M_ANTI_FLAME_FOAM", M_ANTI_FLAME_FOAM);
        put("M_CORROSIVE", M_CORROSIVE);
        put("M_COOLANT", M_COOLANT);
        put("M_CHAFF", M_CHAFF);
        put("M_INCENDIARY", M_INCENDIARY);
        put("M_AIRBURST", M_AIRBURST);
        put("M_ANTI_PERSONNEL", M_ANTI_PERSONNEL);
        put("M_MINE_CLEARANCE", M_MINE_CLEARANCE);
        put("M_FAE", M_FAE);
        for (Map.Entry<String, Long> entry : CODES_BY_NAME.entrySet()) {
            try {
                CODES.put(Munitions.valueOf(entry.getKey()), entry.getValue());
            } catch (IllegalArgumentException e) {
                // Munition removed from MegaMek (M_FAE): the code stays reserved.
            }
        }
    }

    private MunitionsMapper() {
    }

    /** The MekWars code of a munition set: the OR of each munition's code, as in MegaMek 0.49. */
    public static long toCode(EnumSet<Munitions> munitions) {
        long code = 0L;
        for (Munitions munition : munitions) {
            Long bits = CODES.get(munition);
            if (bits == null) {
                return UNKNOWN;
            }
            code |= bits;
        }
        return code;
    }

    /** The MekWars code of an ammo type's munitions. */
    public static long toCode(AmmoType ammoType) {
        return toCode(ammoType.getMunitionType());
    }

    /** The MegaMek munitions for a MekWars code (empty for {@link #UNKNOWN} or unused bits). */
    public static EnumSet<Munitions> toMunitions(long code) {
        EnumSet<Munitions> result = EnumSet.noneOf(Munitions.class);
        if (code == UNKNOWN) {
            return result;
        }
        for (Map.Entry<Munitions, Long> entry : CODES.entrySet()) {
            long bits = entry.getValue();
            if ((bits == 0L && code == 0L) || (bits != 0L && (code & bits) == bits)) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /** True if the ammo type has exactly the munitions of the given MekWars code. */
    public static boolean is(AmmoType ammoType, long code) {
        return toCode(ammoType) == code;
    }

    /** All codes by MegaMek 0.49 constant name (read-only). */
    public static Map<String, Long> codesByName() {
        return Collections.unmodifiableMap(CODES_BY_NAME);
    }
}
