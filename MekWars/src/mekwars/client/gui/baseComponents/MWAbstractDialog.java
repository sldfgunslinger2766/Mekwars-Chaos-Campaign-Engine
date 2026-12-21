/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; either version 2 of the License, or (at your option)
 * any later version.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License
 * for more details.
 */

package mekwars.client.gui.baseComponents;

import javax.swing.JFrame;

import megamek.client.ui.dialogs.abstractDialogs.AbstractDialog;

/**
 * Base class for MekWars dialogs without OK/Cancel buttons, built on MegaMek's
 * {@link AbstractDialog}: subclasses build their content in {@code createCenterPane()} and call
 * {@code initialize()} at the end of the constructor. Size and position are remembered between
 * sessions and Escape closes the dialog.
 */
public abstract class MWAbstractDialog extends AbstractDialog {
    /**
     * @param frame the owner, usually the client's main frame
     * @param modal whether the dialog blocks its owner
     * @param name  the dialog's name, used as the key for its stored size and position
     * @param title the title text (a MegaMek resource key also works)
     */
    protected MWAbstractDialog(JFrame frame, boolean modal, String name, String title) {
        super(frame, modal, MWResources.getInstance(), name, title);
    }
}
