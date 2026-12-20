package mekwars.common.util;

import java.util.List;
import java.util.Locale;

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
        return null;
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
