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

import java.awt.Color;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;

import javax.swing.BorderFactory;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;

import megamek.SuiteConstants;
import megamek.client.ui.util.FontRenderingDefaults;
import megameklab.MegaMekLab;
import mekhq.MekHQ;
import mekhq.gui.baseComponents.roundedComponents.RoundedLineBorder;
import mekhq.utilities.ReportingUtilities;
import mekwars.common.util.StringUtils;

/**
 * Sets the MekWars client up the way MekHQ sets itself up, so MekHQ's GUI classes (the
 * {@code mekhq.gui.baseComponents} panes and dialogs, the rounded buttons, the Immersive controls and
 * dialogs) look and behave in MekWars as they do in MekHQ.
 *
 * <p>MekHQ's themes are MegaMek's: the FlatLaf themes {@code MegaMek.initializeSuiteGraphicalSetups}
 * installs. MekWars keeps applying the theme from MegaMek's GUIPreferences (see
 * {@code MWClient.setLookAndFeel}), so the client, its MegaMek games and these components share one
 * theme and GUI scale. MekHQ's own theme setting ({@code selectedTheme} in mhq.preferences) is only
 * set up by MekHQ's startup, so MekWars does not use {@link MekHQ#getSelectedTheme()} or
 * {@link MekHQ#updateGuiScaling()}; both fail outside MekHQ.</p>
 *
 * <p>What MekHQ adds at startup, and what this class repeats:</p>
 * <ul>
 *     <li>{@link #prepareRendering()}: MegaMek's font rendering defaults, before any Swing use.</li>
 *     <li>{@link #initialize()}: MegaMekLab's and MekHQ's preferences (window sizes and positions of
 *     their dialogs and panes) and MekHQ's tooltip timing.</li>
 *     <li>{@link #save()}: writes those preferences back.</li>
 * </ul>
 *
 * <p>MekHQ's components need no campaign except the Immersive dialogs with speakers or MekHQ links, and
 * the nag dialogs. They load images from data/images (misc, universe/factions) and fonts from data/fonts
 * relative to the working directory, all of which the client distribution ships.</p>
 */
public final class MekHQLook {

    private static final int MENU_SELECTION_ARC = 8;
    private static final int MENU_GAP = 2;
    private static final int MENU_PADDING = 4;

    private MekHQLook() {
    }

    /**
     * Sets MegaMek's font rendering defaults, as MekHQ does first thing in main. Call before anything
     * touches fonts or Swing. The launchers already pass the same setting as a JVM option; this covers
     * {@code java -jar}.
     */
    public static void prepareRendering() {
        FontRenderingDefaults.apply();
    }

    /**
     * Loads MegaMekLab's and MekHQ's preferences and applies MekHQ's tooltip timing. Call after
     * {@code MegaMek.initializeSuiteGraphicalSetups}, as MekHQ does.
     */
    public static void initialize() {
        MegaMekLab.getMMLPreferences().loadFromFile(SuiteConstants.MML_PREFERENCES_FILE);
        MekHQ.getMHQPreferences().loadFromFile(SuiteConstants.MHQ_PREFERENCES_FILE);
        applyTooltipSettings();
        applyTabAndMenuDefaults();
    }

    /**
     * Saves MegaMekLab's and MekHQ's preferences.
     */
    public static void save() {
        MegaMekLab.getMMLPreferences().saveToFile(SuiteConstants.MML_PREFERENCES_FILE);
        MekHQ.getMHQPreferences().saveToFile(SuiteConstants.MHQ_PREFERENCES_FILE);
    }

    /**
     * MekHQ's tooltip timing: a tooltip stays until the mouse leaves, and reappears at once when the
     * mouse moves to another component. The initial delay is left as it is (MegaMek's setting).
     */
    public static void applyTooltipSettings() {
        ToolTipManager tooltipManager = ToolTipManager.sharedInstance();
        tooltipManager.setDismissDelay(Integer.MAX_VALUE);
        tooltipManager.setReshowDelay(0);
    }

    /**
     * Whether the current theme is dark, judged as MekHQ does: by the luminance of the panel
     * background. MekHQ picks its default text colors with this.
     */
    public static boolean isDarkTheme() {
        Color background = UIManager.getColor("Panel.background");
        if (background == null) {
            return false;
        }
        double luminance = (0.2126 * background.getRed()) + (0.7152 * background.getGreen())
                + (0.0722 * background.getBlue());
        return luminance < 128;
    }

    /** MekHQ's text color for good results, as a hex color for HTML (theme-aware, user-adjustable). */
    public static String positiveColor() {
        return ReportingUtilities.getPositiveColor();
    }

    /** MekHQ's text color for bad results, as a hex color for HTML. */
    public static String negativeColor() {
        return ReportingUtilities.getNegativeColor();
    }

    /** MekHQ's text color for warnings, as a hex color for HTML. */
    public static String warningColor() {
        return ReportingUtilities.getWarningColor();
    }

    /** MekHQ's text color for exceptional results, as a hex color for HTML. */
    public static String amazingColor() {
        return ReportingUtilities.getAmazingColor();
    }

    /** The message in an HTML span of the given hex color, as MekHQ writes colored report text. */
    public static String colored(String hexColor, String message) {
        return ReportingUtilities.messageSurroundedBySpanWithColor(hexColor, message);
    }

    /**
     * The chat and user list background. BACKGROUNDCOLOR defaults to white, which predates themes;
     * while it is still white (or empty) the theme's text background is used, so a dark theme
     * gets dark chat. Any other color the player picked is kept.
     *
     * @param configured the BACKGROUNDCOLOR setting
     */
    public static Color chatBackground(String configured) {
        return themedColor(configured, Color.WHITE, "TextPane.background", Color.WHITE);
    }

    /** {@link #chatBackground(String)} as an HTML color, for BODY BGCOLOR. */
    public static String chatBackgroundHtml(String configured) {
        return StringUtils.color2html(chatBackground(configured));
    }

    /**
     * The chat text color. CHATFONTCOLOR defaults to black; while it is still black (or empty)
     * the theme's text color is used. Any other color the player picked is kept.
     *
     * @param configured the CHATFONTCOLOR setting
     */
    public static Color chatForeground(String configured) {
        return themedColor(configured, Color.BLACK, "TextPane.foreground", Color.BLACK);
    }

    /** {@link #chatForeground(String)} as an HTML color, for BODY TEXT and font tags. */
    public static String chatForegroundHtml(String configured) {
        return StringUtils.color2html(chatForeground(configured));
    }

    /** The theme's border color, for borders that used to be hardcoded black. */
    public static Color borderColor() {
        Color color = UIManager.getColor("Component.borderColor");
        return (color != null) ? color : Color.GRAY;
    }

    static Color themedColor(String configured, Color lightDefault, String uiKey, Color fallback) {
        if ((configured != null) && !configured.isBlank()) {
            Color chosen = StringUtils.html2Color(configured.trim());
            if (!chosen.equals(lightDefault)) {
                return chosen;
            }
        }
        Color themeColor = UIManager.getColor(uiKey);
        // The theme's own UIResource color, so components given it follow later theme changes.
        return (themeColor != null) ? themeColor : fallback;
    }

    /**
     * Carries a color picked for a light background over to a dark theme, for renderers whose
     * status colors are tuned for a light base (the headquarters unit table). The light base
     * itself becomes the dark base; other colors keep their hue and saturation and scale their
     * brightness by the same ratio, so lighter and darker shades keep their order and light theme
     * text stays readable on them.
     *
     * @param color     the color chosen for the light theme
     * @param lightBase the light theme's base background
     * @param darkBase  the dark theme's base background (for example the table background)
     */
    public static Color forDarkTheme(Color color, Color lightBase, Color darkBase) {
        if ((color == null) || color.equals(lightBase)) {
            return darkBase;
        }
        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        float lightBrightness = Color.RGBtoHSB(lightBase.getRed(), lightBase.getGreen(), lightBase.getBlue(), null)[2];
        float darkBrightness = Color.RGBtoHSB(darkBase.getRed(), darkBase.getGreen(), darkBase.getBlue(), null)[2];
        float brightness = hsb[2] * (darkBrightness / Math.max(lightBrightness, 0.01f));
        brightness = Math.max(0.12f, Math.min(0.6f, brightness));
        return Color.getHSBColor(hsb[0], hsb[1], brightness);
    }

    /**
     * MekHQ's rounded panel border with a bold title, for panels that had a titled, etched or
     * line border.
     *
     * @param title the panel title
     */
    public static Border panelBorder(String title) {
        return RoundedLineBorder.createRoundedLineBorder(title);
    }

    /** MekHQ's thin, quiet rounded panel border, for inner and secondary panels. */
    public static Border subtleBorder() {
        return RoundedLineBorder.createSubtleRoundedLineBorder();
    }

    /** A plain line in the theme's border color, for scroll pane viewports. */
    public static Border lineBorder() {
        return new LineBorder(borderColor());
    }

    /**
     * Menu bar defaults for the MekHQ look: rounded menu bar highlights. (Tabs get their rounded
     * borders from MWTabbedPane.) UIManager.put values stay
     * in place when the theme changes, so this runs once at startup.
     */
    public static void applyTabAndMenuDefaults() {
        UIManager.put("MenuBar.selectionArc", MENU_SELECTION_ARC);
    }

    /**
     * Gives every top-level menu in the bar (File, Campaign, Host, ...) MekHQ's subtle rounded
     * border, including menus added later (the mod, admin and operations menus come and go).
     */
    public static void styleMenuBar(JMenuBar menuBar) {
        for (int index = 0; index < menuBar.getMenuCount(); index++) {
            styleTopMenu(menuBar.getMenu(index));
        }
        menuBar.addContainerListener(new ContainerAdapter() {
            @Override
            public void componentAdded(ContainerEvent event) {
                if (event.getChild() instanceof JMenu menu) {
                    styleTopMenu(menu);
                }
            }
        });
    }

    private static void styleTopMenu(JMenu menu) {
        if (menu == null) {
            return;
        }
        menu.setBorder(BorderFactory.createCompoundBorder(
              BorderFactory.createEmptyBorder(MENU_GAP, MENU_GAP, MENU_GAP, MENU_GAP),
              BorderFactory.createCompoundBorder(RoundedLineBorder.createSubtleRoundedLineBorder(),
                    BorderFactory.createEmptyBorder(0, MENU_PADDING, 0, MENU_PADDING))));
    }
}
