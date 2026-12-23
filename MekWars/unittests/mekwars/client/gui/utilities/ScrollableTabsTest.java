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

package mekwars.client.gui.utilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;

import org.junit.jupiter.api.Test;

class ScrollableTabsTest {

    /** The server configuration dialog has some forty tabs; every one must survive wrapping. */
    @Test
    void wrapTabsKeepsEveryTab() {
        JTabbedPane tabs = new JTabbedPane();
        List<JPanel> panels = new ArrayList<>();
        for (int index = 0; index < 40; index++) {
            JPanel panel = new JPanel();
            panel.add(new JLabel("Option " + index));
            panels.add(panel);
            tabs.addTab("Tab " + index, panel);
        }

        ScrollableTabs.wrapTabs(tabs);

        assertEquals(40, tabs.getTabCount());
        for (int index = 0; index < 40; index++) {
            assertEquals("Tab " + index, tabs.getTitleAt(index));
            assertInstanceOf(JScrollPane.class, tabs.getComponentAt(index));
            assertSame(panels.get(index), ScrollableTabs.panelAt(tabs, index));
            // A tabbed pane hides the panels of the tabs not selected; the tabbed pane now shows and
            // hides the scroll panes, so the panels inside them must be visible.
            assertTrue(panels.get(index).isVisible(), "panel of tab " + index + " is hidden");
        }
    }

    @Test
    void wrapTabsLeavesScrollPanesAlone() {
        JTabbedPane tabs = new JTabbedPane();
        JScrollPane alreadyScrolling = new JScrollPane(new JPanel());
        tabs.addTab("Scrolling", alreadyScrolling);
        tabs.addTab("Plain", new JPanel());

        ScrollableTabs.wrapTabs(tabs);
        ScrollableTabs.wrapTabs(tabs);

        assertEquals(2, tabs.getTabCount());
        assertSame(alreadyScrolling, tabs.getComponentAt(0));
        assertInstanceOf(JScrollPane.class, tabs.getComponentAt(1));
        assertInstanceOf(JPanel.class, ScrollableTabs.panelAt(tabs, 1));
    }

    @Test
    void showVerticalScrollBarsShowsThemOnEveryScrollingTab() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("One", new JPanel());
        tabs.addTab("Two", new JPanel());
        ScrollableTabs.wrapTabs(tabs);

        ScrollableTabs.showVerticalScrollBars(tabs);

        for (int index = 0; index < tabs.getTabCount(); index++) {
            JScrollPane scrollPane = (JScrollPane) tabs.getComponentAt(index);
            assertEquals(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, scrollPane.getVerticalScrollBarPolicy());
        }
    }

    @Test
    void resizableDialogHoldsTheContentAndTheButtons() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display");
        JTabbedPane tabs = new JTabbedPane();
        JButton okay = new JButton("OK");
        JButton cancel = new JButton("Cancel");

        JDialog dialog = ScrollableTabs.resizableDialog(null, "Options", tabs, okay, cancel);
        try {
            assertTrue(dialog.isResizable());
            assertEquals(Dialog.ModalityType.APPLICATION_MODAL, dialog.getModalityType());
            assertEquals(WindowConstants.DISPOSE_ON_CLOSE, dialog.getDefaultCloseOperation());
            BorderLayout layout = (BorderLayout) dialog.getContentPane().getLayout();
            assertSame(tabs, layout.getLayoutComponent(BorderLayout.CENTER));
            Container buttons = (Container) layout.getLayoutComponent(BorderLayout.SOUTH);
            assertEquals(List.of(okay, cancel), Arrays.asList(buttons.getComponents()));
        } finally {
            dialog.dispose();
        }
    }
}
