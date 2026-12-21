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

/**
 * MekWars, like MegaMek, reads data/ and mmconf/ relative to the working directory. Started from
 * anywhere else (for example an IDE launch in the project folder), MegaMek fails deep inside its
 * startup with "mmconf\milestoneReleases.yml" not found. Check first and say what to do.
 */
public final class WorkingDirectoryCheck {
    private static final String[] REQUIRED = { "mmconf/milestoneReleases.yml", "data" };

    private WorkingDirectoryCheck() {
    }

    /**
     * Exits with a message if the working directory is not a MekWars install folder.
     *
     * @param installFolder the install folder the program runs from, for example
     *                      MekWars/build/install/MekWarsServer
     */
    public static void require(String installFolder) {
        String missing = findMissing(new File("."));
        if (missing == null) {
            return;
        }
        System.err.println("MekWars must run from its install folder, which holds data/ and mmconf/.");
        System.err.println("  Working directory: " + new File(".").getAbsoluteFile().getParent());
        System.err.println("  Missing: " + missing);
        System.err.println("  Run gradlew :MekWars:installServerDist installClientDist, then start it from "
              + installFolder + " (in IntelliJ, use the shared \"MekWars Server\"/\"MekWars Client\""
              + " run configurations, or set the working directory to that folder).");
        System.exit(1);
    }

    /** Returns the first required file missing under the given folder, or null if all exist. */
    static String findMissing(File folder) {
        for (String path : REQUIRED) {
            if (!new File(folder, path).exists()) {
                return path;
            }
        }
        return null;
    }
}
