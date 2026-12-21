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

import java.io.File;

import megamek.common.loaders.MekSummaryCache;

/**
 * Build-time tool: writes MegaMek's unit list cache, data/mekfiles/units.cache, for the unit
 * files under data/mekfiles in the working directory. The distributions ship the result so that
 * the first start of a client or server reads the cache (a few seconds) rather than parsing every
 * unit in unit_files.zip (about a minute).
 *
 * <p>MegaMek only trusts cache entries when unit_files.zip is older than units.cache, so the build
 * must keep the cache's timestamp the later of the two. The paths stored in the cache are
 * relative (data/mekfiles/unit_files.zip), so it works from any install folder.</p>
 */
public final class UnitCacheBuilder {
    private UnitCacheBuilder() {
    }

    public static void main(String[] args) {
        MekSummaryCache cache = MekSummaryCache.getInstance();
        int units = cache.getAllMeks().length;
        File cacheFile = new File(MekSummaryCache.getUnitCacheDir(), "units.cache");
        System.out.printf("%d units, %d failed to load, cache %s (%d bytes)%n", units,
              cache.getFailedFiles().size(), cacheFile, cacheFile.length());
        // MegaMek's loader thread is not a daemon thread.
        System.exit((units > 0) && cacheFile.isFile() ? 0 : 1);
    }
}
