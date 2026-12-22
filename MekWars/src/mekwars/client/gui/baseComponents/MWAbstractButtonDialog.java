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

package mekwars.client.gui.baseComponents;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

import megamek.client.ui.dialogs.buttonDialogs.AbstractButtonDialog;

/**
 * Base class for MekWars dialogs with OK and Cancel buttons, built on MegaMek's
 * {@link AbstractButtonDialog}: subclasses build their content in {@code createCenterPane()},
 * put the OK work in {@code okAction()} and call {@code initialize()} at the end of the
 * constructor. Size and position are remembered between sessions (MegaMek's mm.preferences),
 * Escape cancels, and the result is available from {@code getResult()}.
 *
 * <p>Compared with MegaMek's class it keeps the MekWars look and behaviour: a centred row of
 * "OK" and "Cancel" buttons with OK as the default button, OK can be refused with
 * {@link #isOkAllowed()}, a minimum size, and the dialog is disposed once closed.</p>
 */
public abstract class MWAbstractButtonDialog extends AbstractButtonDialog {
    private JButton okButton;
    private Dimension minimumDialogSize;

    /**
     * @param frame the owner, usually the client's main frame
     * @param modal whether the dialog blocks its owner
     * @param name  the dialog's name, used as the key for its stored size and position
     * @param title the title text (a MegaMek resource key also works)
     */
    protected MWAbstractButtonDialog(JFrame frame, boolean modal, String name, String title) {
        super(frame, modal, MWResources.getInstance(), name, title);
    }

    /** Sets a minimum size the dialog is grown to after packing and restoring its stored size. */
    protected void setMinimumDialogSize(int width, int height) {
        minimumDialogSize = new Dimension(width, height);
    }

    @Override
    protected JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        okButton = new MWButton("OK");
        okButton.setName("okButton");
        okButton.addActionListener(this::okButtonActionPerformed);
        JButton cancelButton = new MWButton("Cancel");
        cancelButton.setName("cancelButton");
        cancelButton.addActionListener(this::cancelActionPerformed);
        panel.add(okButton);
        panel.add(cancelButton);
        return panel;
    }

    @Override
    protected void finalizeInitialization() throws Exception {
        super.finalizeInitialization();
        if (minimumDialogSize != null) {
            setSize(Math.max(getWidth(), minimumDialogSize.width), Math.max(getHeight(), minimumDialogSize.height));
        }
        if (okButton != null) {
            getRootPane().setDefaultButton(okButton);
        }
        setResizable(true);
    }

    /**
     * @return {@code false} to keep the dialog open when OK is pressed (for example when nothing
     *       is selected yet)
     */
    protected boolean isOkAllowed() {
        return true;
    }

    @Override
    protected void okButtonActionPerformed(ActionEvent evt) {
        if (!isOkAllowed()) {
            return;
        }
        super.okButtonActionPerformed(evt);
        dispose();
    }

    @Override
    protected void cancelActionPerformed(ActionEvent evt) {
        super.cancelActionPerformed(evt);
        dispose();
    }
}
