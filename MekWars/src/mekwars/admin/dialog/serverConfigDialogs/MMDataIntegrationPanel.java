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

import javax.swing.JPanel;

/**
 * Server Configuration, MM-Data Integration: settings for using MegaMek's mm-data in the campaign.
 *
 * <p>Blank for now; options will be added later. Like the other tabs, any named JTextField or
 * JCheckBox added here is loaded and saved as a server setting by ServerConfigurationDialog.</p>
 */
public class MMDataIntegrationPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public MMDataIntegrationPanel() {
        super();
    }
}
