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

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import megamek.common.loaders.MekSummary;
import megamek.common.loaders.MekSummaryCache;

/**
 * Finds MegaMek unit summaries for the unit references used in MekWars data (build tables,
 * hangars, saved units).
 *
 * <p>MekWars data names units by file name, for example {@code "Locust LCT-1S.mtf"}. MegaMek 0.51's
 * {@link MekSummaryCache#getMek(String)} accepts either the unit name ({@code "Locust LCT-1S"},
 * including old names listed in name_changes.txt) or the exact file name. Older MekWars data
 * sometimes has the wrong extension ({@code "Locust LCT-1S.blk"}), so this tries the exact
 * reference, then the reference without extension as a unit name, then each unit-file extension.</p>
 */
public final class MekSummaryLookup {
    private static final List<String> UNIT_FILE_EXTENSIONS = List.of(".mtf", ".blk", ".hmp", ".hmv", ".mep",
          ".tdb");

    private MekSummaryLookup() {
    }

    public static MekSummary find(String reference) {
        if (reference == null) {
            return null;
        }
        MekSummaryCache cache = MekSummaryCache.getInstance();
        MekSummary summary = cache.getMek(reference.trim());
        if (summary != null) {
            return summary;
        }
        String trimmed = fileName(reference.trim());
        summary = cache.getMek(trimmed);
        if (summary != null) {
            return summary;
        }
        String baseName = stripUnitFileExtension(trimmed);
        if (!baseName.equals(trimmed)) {
            summary = cache.getMek(baseName);
            if (summary != null) {
                return summary;
            }
        }
        for (String extension : UNIT_FILE_EXTENSIONS) {
            summary = cache.getMek(baseName + extension);
            if (summary != null) {
                return summary;
            }
        }
        // CHECKSTYLE IGNORE ForbiddenWords FOR 2 LINES
        // Case differences ("Battlemaster" vs "BattleMaster") and MegaMek's Mech -> Mek renames
        // ("Anti-Mech Foot Platoon" -> "Anti-Mek Foot Platoon").
        Map<String, MekSummary> index = caseInsensitiveIndex(cache);
        summary = index.get(baseName.toLowerCase(Locale.ROOT));
        if (summary == null) {
            summary = index.get(mekSpelling(baseName).toLowerCase(Locale.ROOT));
        }
        return summary;
    }

    // CHECKSTYLE IGNORE ForbiddenWords FOR 3 LINES
    /** MegaMek 0.50 renamed "Mech" to "Mek" in unit and equipment names. */
    static String mekSpelling(String name) {
        return name.replace("Mech", "Mek").replace("mech", "mek").replace("MECH", "MEK");
    }

    private static Map<String, MekSummary> index;
    private static MekSummary[] indexedSummaries;

    /** Unit names and unit-file base names, lower case; rebuilt when the cache is reloaded. */
    private static synchronized Map<String, MekSummary> caseInsensitiveIndex(MekSummaryCache cache) {
        MekSummary[] summaries = cache.getAllMeks();
        if ((index == null) || (indexedSummaries != summaries)) {
            Map<String, MekSummary> newIndex = new HashMap<>();
            for (MekSummary summary : summaries) {
                newIndex.putIfAbsent(summary.getName().toLowerCase(Locale.ROOT), summary);
                String file = fileName(summary.getEntryName());
                if (file == null) {
                    file = summary.getSourceFile().getName();
                }
                newIndex.putIfAbsent(stripUnitFileExtension(file).toLowerCase(Locale.ROOT), summary);
            }
            index = newIndex;
            indexedSummaries = summaries;
        }
        return index;
    }

    /**
     * MegaMek 0.51 entry names are paths inside the unit archive ({@code "meks/3039u/Locust LCT-1S.mtf"});
     * MekWars stores and sends only the file name, as it did with the older flat archives.
     *
     * @return the part after the last '/' or '\', or {@code null} for {@code null}
     */
    public static String fileName(String entryName) {
        if (entryName == null) {
            return null;
        }
        int separator = Math.max(entryName.lastIndexOf('/'), entryName.lastIndexOf('\\'));
        return (separator >= 0) ? entryName.substring(separator + 1) : entryName;
    }

    static String stripUnitFileExtension(String reference) {
        String lower = reference.toLowerCase(Locale.ROOT);
        for (String extension : UNIT_FILE_EXTENSIONS) {
            if (lower.endsWith(extension)) {
                return reference.substring(0, reference.length() - extension.length());
            }
        }
        return reference;
    }
}
