/*
 * MekWars - Copyright (C) 2004
 *
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megamek)
 * Original author Helge Richter (McWizard)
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

package mekwars.client.cmd;

import megamek.logging.MMLogger;
import java.util.StringTokenizer;

import mekwars.client.MWClient;
import mekwars.client.gui.dialog.RepodSelectorDialog;
import megamek.client.ui.dialogs.UnitLoadingDialog;

/**
 * @@author jtighe
 */
public class RUD extends Command {
    private static final MMLogger LOGGER = MMLogger.create(RUD.class);


    /**
     * @param client
     */
    public RUD(MWClient mwclient) {
        super(mwclient);
    }

    /**
     * @see client.cmd.Command#execute(java.lang.String)
     */
    @Override
    public void execute(String input) {
        StringTokenizer ST = decode(input);

        try {

            String unitId = ST.nextToken();

            if (!ST.hasMoreTokens()) {
                String toUser = "CH|CLIENT: Your faction has no repod options for Unit "
                        + unitId + ".";
                mwclient.doParseDataInput(toUser);
            } else {
                String chassieList = ST.nextToken();
                UnitLoadingDialog unitLoadingDialog = new UnitLoadingDialog(
                        mwclient.getMainFrame());
                RepodSelectorDialog repodSelector = new RepodSelectorDialog(
                        mwclient.getMainFrame(), unitLoadingDialog, mwclient,
                        chassieList, unitId);
                Thread.sleep(125);
                new Thread(repodSelector).start();
            }

        } catch (Exception ex) {
            LOGGER.error("", ex);
            LOGGER.error("Unable to run Repod Dialog");
        }
    }
}
