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

package mekwars.admin.dialog.serverConfigDialogs;

import java.awt.FlowLayout;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import mekwars.client.gui.utilities.MekHQLook;
import mekwars.common.VerticalLayout;

/**
 * Server Configuration, MM-Data Integration: fill data/factions.xml and data/planets.xml from the
 * canon universe data of MegaMek's mm-data (data/universe).
 *
 * <p>The named fields are loaded and saved as server settings by ServerConfigurationDialog; the
 * server side is mekwars.server.campaign.util.mmdata.MMDataIntegration.</p>
 */
public class MMDataIntegrationPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public MMDataIntegrationPanel() {
        super();
        setLayout(new VerticalLayout(5, VerticalLayout.CENTER, VerticalLayout.TOP));

        add(new JLabel("<html>With a box ticked, the server rebuilds that file from mm-data each time it starts, using<br>"
              + "the factions, owners and capitals of the year below. With it cleared, the file is left as it is<br>"
              + "and can be edited by hand; /c adminimportmmdata#factions|planets|all[#year] still imports<br>"
              + "on demand. The first import keeps the old file as factions.xml.orig / planets.xml.orig.<br><br>"
              + "The server only reads these files to build a new world (no factions or planets saved yet),<br>"
              + "so a running campaign is not changed.</html>"));

        JPanel options = new JPanel(new VerticalLayout(5, VerticalLayout.LEFT, VerticalLayout.TOP));
        options.setBorder(MekHQLook.panelBorder("Canon Universe Data"));

        JCheckBox factions = new JCheckBox("Integrate faction data (data/factions.xml)");
        factions.setName("MMData_IntegrateFactions");
        factions.setToolTipText("<html>Writes every canon faction that holds at least one system in the year,<br>"
              + "with its canon name and color. Placeholders, aggregates and mercenaries are left out.</html>");
        options.add(factions);

        JCheckBox planets = new JCheckBox("Integrate planet data (data/planets.xml)");
        planets.setName("MMData_IntegratePlanets");
        planets.setToolTipText("<html>Writes every canon system held by a faction of factions.xml in the year,<br>"
              + "at its canon position, with its holders' influence, capitals as homeworlds and<br>"
              + "terrain from the planet's climate. Works with hand-made factions.xml too: owners<br>"
              + "match by abbreviation, name, or the classic names (Davion, Steiner, Liao, Marik, ...).</html>");
        options.add(planets);

        JPanel yearRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JTextField year = new JTextField(5);
        year.setName("MMData_Year");
        year.setToolTipText("Year of the map, for example 3025 (Succession Wars), 3052 (Clan Invasion) or 3067");
        yearRow.add(new JLabel("Year:"));
        yearRow.add(year);
        options.add(yearRow);

        add(options);
    }
}
