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

package mekwars.server.campaign.util.mmdata;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import mekwars.server.campaign.util.mmdata.MMDataUniverse.Faction;
import mekwars.server.campaign.util.mmdata.MMDataUniverse.StarSystem;

/**
 * Builds data/factions.xml from the mm-data canon factions for one year.
 *
 * <p>A faction is written when it exists in that year, holds at least one canon system then, and is
 * a real power rather than a placeholder (factions tagged SPECIAL, AGGREGATE, INACTIVE, ABANDONED or
 * MERC are left out; MekWars adds its own mercenary and training factions). Major factions come
 * first, then the rest by name. The faction key becomes the MekWars abbreviation, which is how the
 * planet import finds the owners again. Game settings (money, pilot skills, flags) get the same
 * values as the stock factions.xml.</p>
 */
public final class MMDataFactionImporter {

    /** Tags of mm-data factions that are not playable powers in a MekWars map. */
    static final Set<String> EXCLUDED_TAGS = Set.of("SPECIAL", "AGGREGATE", "INACTIVE", "ABANDONED", "MERC");

    private static final String NO_LOGO = "http://www.megamek.com/NoLogo.jpg";
    private static final String DEFAULT_COLOR = "#808080";

    private MMDataFactionImporter() {
    }

    /** One faction as written to factions.xml. */
    public record Row(String key, String name, String color) {
    }

    /** Picks and names the factions for the given year. */
    public static List<Row> selectFactions(Map<String, Faction> factions, List<StarSystem> systems, int year) {
        Set<String> holders = new HashSet<>();
        for (StarSystem system : systems) {
            holders.addAll(system.owners());
        }

        List<Faction> chosen = new ArrayList<>();
        for (Faction faction : factions.values()) {
            if (faction.activeIn(year) && holders.contains(faction.key())
                  && faction.tags().stream().noneMatch(EXCLUDED_TAGS::contains)
                  && !MMDataUniverse.cleanName(faction.nameIn(year)).isEmpty()) {
                chosen.add(faction);
            }
        }
        chosen.sort(Comparator.comparing((Faction f) -> !f.hasTag("MAJOR"))
              .thenComparing(f -> MMDataUniverse.cleanName(f.nameIn(year)), String.CASE_INSENSITIVE_ORDER));

        List<Row> rows = new ArrayList<>();
        Set<String> usedNames = new HashSet<>();
        for (Faction faction : chosen) {
            String name = MMDataUniverse.cleanName(faction.nameIn(year));
            if (!usedNames.add(name.toLowerCase(Locale.ROOT))) {
                name = name + " (" + MMDataUniverse.cleanName(faction.key()) + ")";
                usedNames.add(name.toLowerCase(Locale.ROOT));
            }
            rows.add(new Row(faction.key(), name, faction.hexColor(DEFAULT_COLOR)));
        }
        return rows;
    }

    /** Writes factions.xml for the given year and returns the factions written. */
    public static List<Row> writeFactionsXml(Map<String, Faction> factions, List<StarSystem> systems, int year,
          Path out) throws IOException {
        List<Row> rows = selectFactions(factions, systems, year);
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<!DOCTYPE DOCUMENT SYSTEM \"factions.dtd\">\n");
        xml.append("<!-- Generated from mm-data (data/universe/factions) for the year ").append(year)
              .append(". Turn off MM-Data Integration, Factions to edit this file by hand. -->\n");
        xml.append("<DOCUMENT>\n\t<MEGAMEKNETFACTIONDATA>\n");
        int id = 0;
        for (Row row : rows) {
            xml.append("\t\t<FACTION>\n");
            XmlOut.element(xml, 3, "NAME", row.name());
            XmlOut.element(xml, 3, "MONEY", "180");
            XmlOut.element(xml, 3, "COLOR", row.color());
            XmlOut.element(xml, 3, "ABBREVIATION", row.key());
            XmlOut.element(xml, 3, "ISMERCENARY", "false");
            XmlOut.element(xml, 3, "LOGO", NO_LOGO);
            XmlOut.element(xml, 3, "BASEGUNNER", "4");
            XmlOut.element(xml, 3, "BASEPILOT", "5");
            XmlOut.element(xml, 3, "CONQUERABLE", "true");
            XmlOut.element(xml, 3, "INHOUSEATTACKS", "false");
            XmlOut.element(xml, 3, "MAYUSEBM", "true");
            XmlOut.element(xml, 3, "HOUSEPLAYERCOLOR", row.color());
            XmlOut.element(xml, 3, "DEFECTTO", "true");
            XmlOut.element(xml, 3, "DEFECTFROM", "true");
            XmlOut.element(xml, 3, "ISNEWBIE", "false");
            XmlOut.element(xml, 3, "ID", Integer.toString(id++));
            xml.append("\t\t</FACTION>\n");
        }
        xml.append("\t</MEGAMEKNETFACTIONDATA>\n</DOCUMENT>\n");
        XmlOut.replace(out, xml.toString());
        return rows;
    }
}
