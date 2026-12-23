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

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;

/**
 * Scroll bars for tabbed option dialogs: every tab's panel goes in a scroll pane, so options that
 * do not fit on the screen can still be reached, and the dialog is kept within the screen.
 *
 * <p>The option dialogs walk their tabs' panels to fill in and save settings; use
 * {@link #panelAt} for that, which looks inside the scroll pane.</p>
 */
public final class ScrollableTabs {

    /** Scroll speed in pixels per mouse wheel notch / arrow click. */
    private static final int SCROLL_UNIT = 16;
    /** Share of the screen a dialog may take. */
    private static final double SCREEN_SHARE = 0.9;

    private ScrollableTabs() {
    }

    /** Puts every tab's content in a scroll pane (tabs already in one are left alone). */
    public static void wrapTabs(JTabbedPane tabs) {
        for (int index = 0; index < tabs.getTabCount(); index++) {
            Component content = tabs.getComponentAt(index);
            if ((content != null) && !(content instanceof JScrollPane)) {
                // Detach the content from the tab first: putting a tab's content straight into a
                // scroll pane removes it from the tabbed pane, and a tabbed pane drops the whole
                // tab when its content is removed. Replacing it keeps the tab.
                tabs.setComponentAt(index, new JPanel());
                // The tabbed pane hid the content of every tab not selected. It shows and hides
                // the scroll pane from now on, so the content inside must be visible.
                content.setVisible(true);
                tabs.setComponentAt(index, scroll(content));
            }
        }
    }

    /** A scroll pane for one panel: no extra border, a sensible scroll speed. */
    public static JScrollPane scroll(Component content) {
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(SCROLL_UNIT);
        return scrollPane;
    }

    /** The panel of a tab, inside its scroll pane if it has one; null if the tab is not a panel. */
    public static JPanel panelAt(JTabbedPane tabs, int index) {
        Component content = tabs.getComponentAt(index);
        if (content instanceof JScrollPane scrollPane) {
            content = scrollPane.getViewport().getView();
        }
        return (content instanceof JPanel panel) ? panel : null;
    }

    /**
     * A modal dialog for tabbed options that can be resized: the content fills the dialog and
     * follows its size, the buttons sit in a row at the bottom right. Closing the window disposes
     * of it.
     *
     * <p>Used instead of an option pane's dialog, which keeps its message at the preferred size:
     * it could not be resized, and a message taller than the screen was cut off.</p>
     */
    public static JDialog resizableDialog(Window owner, String title, Component content, JButton... buttons) {
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setResizable(true);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        for (JButton button : buttons) {
            buttonPanel.add(button);
        }
        Container contentPane = dialog.getContentPane();
        contentPane.setLayout(new BorderLayout());
        contentPane.add(content, BorderLayout.CENTER);
        contentPane.add(buttonPanel, BorderLayout.SOUTH);
        return dialog;
    }

    /** Every tab that is in a scroll pane shows its vertical scroll bar, needed or not. */
    public static void showVerticalScrollBars(JTabbedPane tabs) {
        for (int index = 0; index < tabs.getTabCount(); index++) {
            if (tabs.getComponentAt(index) instanceof JScrollPane scrollPane) {
                scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
            }
        }
    }

    /**
     * Sizes a dialog to its content, centers it on a component and keeps it on the screen, then
     * shows it; for a modal dialog this returns once it is closed.
     */
    public static void show(JDialog dialog, Component relativeTo) {
        dialog.pack();
        dialog.setLocationRelativeTo(relativeTo);
        fitToScreen(dialog);
        dialog.setVisible(true);
    }

    /**
     * Shrinks a packed window that is taller or wider than the screen and keeps it on the screen.
     *
     * <p>Shrinking the window alone is not enough: an option pane, for one, keeps its message at
     * the preferred size and centers it, cutting off the tab rows at the top and the options at
     * the bottom, and the scroll panes never get smaller than their panels, so they show no scroll
     * bars. So the window's tabbed pane is made smaller by the overflow and the window packed
     * again; the tab contents then get scroll bars.</p>
     */
    public static void fitToScreen(Window window) {
        Rectangle screen = usableScreen(window);
        int maxWidth = (int) (screen.width * SCREEN_SHARE);
        int maxHeight = (int) (screen.height * SCREEN_SHARE);
        Dimension size = window.getSize();
        if ((size.width <= maxWidth) && (size.height <= maxHeight)) {
            return;
        }
        JTabbedPane tabs = findTabbedPane(window);
        if (tabs != null) {
            Dimension preferred = tabs.getPreferredSize();
            int width = preferred.width - Math.max(0, size.width - maxWidth);
            int height = preferred.height - Math.max(0, size.height - maxHeight);
            tabs.setPreferredSize(new Dimension(Math.max(width, 1), Math.max(height, 1)));
            window.pack();
            size = window.getSize();
        }
        window.setSize(Math.min(size.width, maxWidth), Math.min(size.height, maxHeight));
        window.setLocation(screen.x + ((screen.width - window.getWidth()) / 2),
              screen.y + ((screen.height - window.getHeight()) / 2));
    }

    /** The first tabbed pane in a window's component tree, or null. */
    private static JTabbedPane findTabbedPane(Container container) {
        for (Component child : container.getComponents()) {
            if (child instanceof JTabbedPane tabs) {
                return tabs;
            }
            if (child instanceof Container inner) {
                JTabbedPane found = findTabbedPane(inner);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static Rectangle usableScreen(Window window) {
        GraphicsConfiguration configuration = window.getGraphicsConfiguration();
        if (configuration == null) {
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
            return new Rectangle(0, 0, screen.width, screen.height);
        }
        Rectangle bounds = configuration.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(configuration);
        return new Rectangle(bounds.x + insets.left, bounds.y + insets.top,
              bounds.width - insets.left - insets.right, bounds.height - insets.top - insets.bottom);
    }
}
