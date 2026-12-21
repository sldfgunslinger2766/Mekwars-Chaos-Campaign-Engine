package mekwars.client.gui.utilities;

import java.util.Comparator;

import megamek.common.loaders.MekSummary;

/**
 * Sort orders for unit lists, indexed like the sort choices in the unit viewer dialogs. Replaces
 * MegaMek's {@code megamek.common.comparators.MekSummaryComparator}, which is deprecated for removal
 * in MegaMek 0.51; same orders and indexes.
 */
public final class MekSummarySorts {
    public static final int CHASSIS = 0;
    public static final int MODEL = 1;
    public static final int WEIGHT = 2;
    public static final int BV = 3;
    public static final int YEAR = 4;
    public static final int COST = 5;
    public static final int LEVEL = 6;

    private MekSummarySorts() {
    }

    public static Comparator<MekSummary> byIndex(int index) {
        return switch (index) {
            case CHASSIS -> Comparator.comparing(MekSummary::getChassis);
            case MODEL -> Comparator.comparing(MekSummary::getModel);
            case WEIGHT -> Comparator.comparingDouble(MekSummary::getTons);
            case BV -> Comparator.comparingInt(MekSummary::getBV);
            case YEAR -> Comparator.comparingInt(MekSummary::getYear);
            case COST -> Comparator.comparingLong(MekSummary::getCost);
            case LEVEL -> Comparator.comparing(MekSummary::getLevel);
            default -> (first, second) -> 0;
        };
    }
}
