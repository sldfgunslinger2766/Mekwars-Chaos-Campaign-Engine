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

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorkingDirectoryCheckTest {

    @Test
    void emptyFolderIsMissingMmconf(@TempDir Path folder) {
        assertEquals("mmconf/milestoneReleases.yml", WorkingDirectoryCheck.findMissing(folder.toFile()));
    }

    @Test
    void installFolderPasses(@TempDir Path folder) throws IOException {
        Files.createDirectories(folder.resolve("mmconf"));
        Files.createFile(folder.resolve("mmconf/milestoneReleases.yml"));
        Files.createDirectories(folder.resolve("data"));
        assertNull(WorkingDirectoryCheck.findMissing(folder.toFile()));
    }

    @Test
    void builtServerInstallPasses() {
        File install = new File("build/install/MekWarsServer");
        if (install.isDirectory()) {
            assertNull(WorkingDirectoryCheck.findMissing(install));
        }
    }
}
