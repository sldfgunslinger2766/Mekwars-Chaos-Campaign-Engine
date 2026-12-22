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
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;
import javax.swing.border.Border;

import mekhq.gui.baseComponents.roundedComponents.RoundedLineBorder;
import mekwars.client.gui.utilities.MekHQLook;

/**
 * The MekWars tabbed pane: every tab title sits in its own rounded border, as MekHQ frames its
 * buttons and panels; the selected tab's border is thicker and in the theme's selection color.
 *
 * <p>Each title is a small label that reads the tab's current title, icon and colors when it
 * paints, so setTitleAt, setForegroundAt (the chat tabs' new-message highlight) and setEnabledAt
 * keep working. The label has no mouse listeners or tooltip, so clicks and tab tooltips still
 * reach the tabbed pane. Client only: the server does not ship MekHQ.</p>
 */
public class MWTabbedPane extends JTabbedPane {

    private static final long serialVersionUID = 1L;
    private static final int ARC = 12;
    private static final int SELECTED_THICKNESS = 2;
    private static final int VERTICAL_PADDING = 1;
    private static final int HORIZONTAL_PADDING = 6;

    public MWTabbedPane() {
        super();
        addChangeListener(event -> updateTabBorders());
    }

    public MWTabbedPane(int tabPlacement) {
        super(tabPlacement);
        addChangeListener(event -> updateTabBorders());
    }

    public MWTabbedPane(int tabPlacement, int tabLayoutPolicy) {
        super(tabPlacement, tabLayoutPolicy);
        addChangeListener(event -> updateTabBorders());
    }

    @Override
    public void insertTab(String title, Icon icon, Component component, String tip, int index) {
        super.insertTab(title, icon, component, tip, index);
        int inserted = (component != null) ? indexOfComponent(component) : Math.min(index, getTabCount() - 1);
        if (inserted >= 0) {
            setTabComponentAt(inserted, new TabTitle());
        }
        updateTabBorders();
    }

    @Override
    public void updateUI() {
        super.updateUI();
        // New theme: new border colors.
        updateTabBorders();
    }

    private void updateTabBorders() {
        int selected = getSelectedIndex();
        for (int index = 0; index < getTabCount(); index++) {
            if (getTabComponentAt(index) instanceof TabTitle title) {
                title.setBorder(tabBorder(index == selected));
            }
        }
    }

    private static Border tabBorder(boolean selected) {
        Border padding = BorderFactory.createEmptyBorder(VERTICAL_PADDING, HORIZONTAL_PADDING, VERTICAL_PADDING,
              HORIZONTAL_PADDING);
        Border frame;
        if (selected) {
            Color color = UIManager.getColor("TabbedPane.underlineColor");
            frame = new RoundedLineBorder((color != null) ? color : MekHQLook.borderColor(), SELECTED_THICKNESS, ARC);
        } else {
            frame = RoundedLineBorder.createSubtleRoundedLineBorder();
        }
        return BorderFactory.createCompoundBorder(frame, padding);
    }

    /** A tab title that shows whatever the tabbed pane currently holds for its tab. */
    private final class TabTitle extends JLabel {
        private static final long serialVersionUID = 1L;

        private int index() {
            return indexOfTabComponent(this);
        }

        @Override
        public String getText() {
            int index = index();
            return (index >= 0) ? getTitleAt(index) : super.getText();
        }

        @Override
        public Icon getIcon() {
            int index = index();
            return (index >= 0) ? getIconAt(index) : super.getIcon();
        }

        @Override
        public Color getForeground() {
            int index = index();
            if (index < 0) {
                return super.getForeground();
            }
            if (!isEnabledAt(index)) {
                Color disabled = UIManager.getColor("Label.disabledForeground");
                return (disabled != null) ? disabled : Color.GRAY;
            }
            return getForegroundAt(index);
        }
    }
}
