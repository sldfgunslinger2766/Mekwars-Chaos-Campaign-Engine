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

import java.lang.reflect.Field;

import megamek.common.equipment.Mounted;
import megamek.logging.MMLogger;

/**
 * Helpers for MegaMek {@link Mounted} state that MegaMek 0.51 no longer exposes.
 */
public final class MountedUtil {
    private static final MMLogger LOGGER = MMLogger.create(MountedUtil.class);
    private static final Field BY_SHOT = findField("byShot");

    private MountedUtil() {
    }

    /**
     * Replacement for the removed {@code Mounted.byShot()}. MegaMek still records whether ammo is
     * tracked by shot (large craft) but only offers a setter, so the field is read reflectively.
     */
    public static boolean isByShot(Mounted<?> mounted) {
        if ((mounted == null) || (BY_SHOT == null)) {
            return false;
        }
        try {
            return BY_SHOT.getBoolean(mounted);
        } catch (IllegalAccessException e) {
            LOGGER.error("Unable to read Mounted.byShot", e);
            return false;
        }
    }

    private static Field findField(String name) {
        try {
            Field field = Mounted.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("Mounted." + name + " is not available", e);
            return null;
        }
    }
}
