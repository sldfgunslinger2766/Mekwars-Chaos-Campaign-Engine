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

import java.awt.Color;
import java.awt.Graphics;

import javax.swing.Action;
import javax.swing.ButtonModel;
import javax.swing.Icon;

import mekhq.gui.baseComponents.roundedComponents.RoundedJButton;
import mekhq.gui.baseComponents.roundedComponents.RoundedLineBorder;
import mekwars.client.gui.utilities.ButtonColors;
import mekwars.common.util.ButtonColorDefaults;

/**
 * The MekWars client button: MekHQ's rounded button, filled and framed in the colors the server
 * admin set for its role (Server Configuration, Button Colors). The role comes from the label
 * ("Delete", "OK", ...) unless set with {@link #withRole}. STANDARD buttons, and every button
 * while the colors are off, keep the theme's normal button colors.
 *
 * <p>The colors are looked up when the button paints, so admin changes show up without
 * rebuilding any window. Client only: the server does not ship MekHQ.</p>
 */
public class MWButton extends RoundedJButton {

    private static final long serialVersionUID = 1L;

    private ButtonColorDefaults role;
    private transient Color frameColor;
    private transient RoundedLineBorder frameBorder;

    public MWButton() {
        super();
    }

    public MWButton(String text) {
        super(text);
    }

    public MWButton(Icon icon) {
        super();
        setIcon(icon);
    }

    public MWButton(String text, Icon icon) {
        super(text);
        setIcon(icon);
    }

    public MWButton(Action action) {
        super();
        setAction(action);
    }

    /** Gives the button a fixed role instead of the one its label matches. */
    public MWButton withRole(ButtonColorDefaults fixedRole) {
        role = fixedRole;
        repaint();
        return this;
    }

    /** The fixed role, or the role the label matches. */
    public ButtonColorDefaults getRole() {
        return (role != null) ? role : ButtonColors.roleFor(getText());
    }

    /** The colors to paint with, or null for the theme's normal look. */
    protected ButtonColors.Style getStyle() {
        return ButtonColors.styleFor(getRole());
    }

    @Override
    public Color getBackground() {
        ButtonColors.Style style = getStyle();
        return (style != null) ? style.face() : super.getBackground();
    }

    @Override
    public Color getForeground() {
        ButtonColors.Style style = getStyle();
        if (style == null) {
            return super.getForeground();
        }
        if (!isEnabled()) {
            return style.disabledText();
        }
        // Called from the JButton constructor too, before the model exists.
        ButtonModel model = getModel();
        if (((model != null) && model.isRollover()) || hasFocus()) {
            return style.hoverText();
        }
        return style.text();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (!isBorderPainted()) {
            // Image buttons that turn their frame off (the user list's activity button with server
            // images) stay plain: no rounded fill behind the image.
            if (ui != null) {
                Graphics scratch = graphics.create();
                try {
                    ui.update(scratch, this);
                } finally {
                    scratch.dispose();
                }
            }
            return;
        }
        super.paintComponent(graphics);
    }

    @Override
    protected void paintBorder(Graphics graphics) {
        if (!isBorderPainted()) {
            return;
        }
        ButtonColors.Style style = getStyle();
        if (style == null) {
            super.paintBorder(graphics);
            return;
        }
        if (!style.frame().equals(frameColor)) {
            frameColor = style.frame();
            frameBorder = new RoundedLineBorder(frameColor, THICKNESS, ARC);
        }
        frameBorder.paintBorder(this, graphics, 0, 0, getWidth(), getHeight());
    }
}
