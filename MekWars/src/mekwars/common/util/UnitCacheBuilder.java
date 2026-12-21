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
import java.util.Map;
import java.util.concurrent.TimeUnit;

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
    /** A full parse of unit_files.zip takes about a minute; anything near this is stuck. */
    private static final long TIMEOUT_MINUTES = 15;

    private UnitCacheBuilder() {
    }

    public static void main(String[] args) {
        // getAllMeks() waits until MegaMek's loader thread finishes. If that thread dies (for example
        // with a NoClassDefFoundError because MegaMek.jar was rewritten by a second build running at
        // the same time), it never finishes and the build would wait forever. Fail instead.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            System.err.println("UnitCacheBuilder: thread \"" + thread.getName() + "\" failed; no unit cache written.");
            error.printStackTrace();
            System.exit(1);
        });
        Thread watchdog = new Thread(() -> {
            try {
                Thread.sleep(TimeUnit.MINUTES.toMillis(TIMEOUT_MINUTES));
            } catch (InterruptedException e) {
                return;
            }
            System.err.println("UnitCacheBuilder: units not loaded after " + TIMEOUT_MINUTES + " minutes; giving up.");
            System.exit(1);
        }, "UnitCacheBuilder watchdog");
        watchdog.setDaemon(true);
        watchdog.start();

        MekSummaryCache cache = MekSummaryCache.getInstance();
        int units = cache.getAllMeks().length;
        Map<String, String> failed = cache.getFailedFiles();
        File cacheFile = new File(MekSummaryCache.getUnitCacheDir(), "units.cache");
        System.out.printf("%d units, %d failed to load, cache %s (%d bytes)%n", units,
              failed.size(), cacheFile, cacheFile.length());
        // The pinned MegaMek data loads without failures. Failures mean a broken or half-written
        // MegaMek.jar (missing loader classes), and the cache would ship without those units.
        failed.entrySet().stream().limit(10)
              .forEach(entry -> System.err.println("  " + entry.getKey() + ": " + entry.getValue()));
        boolean ok = (units > 0) && failed.isEmpty() && cacheFile.isFile();
        if (!ok) {
            System.err.println("UnitCacheBuilder: unit cache is incomplete; rebuild with no other build running.");
            cacheFile.delete();
        }
        // MegaMek's loader thread is not a daemon thread.
        System.exit(ok ? 0 : 1);
    }
}
