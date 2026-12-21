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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;

import javax.swing.LookAndFeel;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MekHQLookTest {

    private static final String DARCULA = "com.formdev.flatlaf.FlatDarculaLaf";
    private static final String LIGHT = "com.formdev.flatlaf.FlatLightLaf";

    private LookAndFeel previous;

    @BeforeEach
    void rememberLookAndFeel() {
        previous = UIManager.getLookAndFeel();
    }

    @AfterEach
    void restoreLookAndFeel() throws Exception {
        UIManager.setLookAndFeel(previous);
    }

    @Test
    void darkThemeFollowsTheFlatLafTheme() throws Exception {
        UIManager.setLookAndFeel(DARCULA);
        assertTrue(MekHQLook.isDarkTheme());
        UIManager.setLookAndFeel(LIGHT);
        assertFalse(MekHQLook.isDarkTheme());
    }

    @Test
    void mekHqColorsAreHtmlHexColors() throws Exception {
        UIManager.setLookAndFeel(DARCULA);
        for (String color : new String[] { MekHQLook.positiveColor(), MekHQLook.negativeColor(),
                MekHQLook.warningColor(), MekHQLook.amazingColor() }) {
            assertTrue(color.matches("#[0-9A-Fa-f]{6}"), color);
        }
        String span = MekHQLook.colored(MekHQLook.positiveColor(), "Victory");
        assertTrue(span.contains("Victory") && span.contains(MekHQLook.positiveColor()), span);
    }

    @Test
    void tooltipsUseMekHqTiming() {
        MekHQLook.applyTooltipSettings();
        assertEquals(Integer.MAX_VALUE, ToolTipManager.sharedInstance().getDismissDelay());
        assertEquals(0, ToolTipManager.sharedInstance().getReshowDelay());
    }

    @Test
    void defaultChatColorsFollowTheDarkTheme() throws Exception {
        UIManager.setLookAndFeel(DARCULA);
        assertEquals(UIManager.getColor("TextPane.background"), MekHQLook.chatBackground("#FFFFFF"));
        assertEquals(UIManager.getColor("TextPane.foreground"), MekHQLook.chatForeground("black"));
        assertEquals(UIManager.getColor("TextPane.background"), MekHQLook.chatBackground(""));
        assertTrue(luminance(MekHQLook.chatBackground("white")) < 128);
        assertTrue(luminance(MekHQLook.chatForeground("#000000")) >= 128);
    }

    @Test
    void chosenChatColorsAreKept() throws Exception {
        UIManager.setLookAndFeel(DARCULA);
        assertEquals("#000080", MekHQLook.chatBackgroundHtml("#000080"));
        assertEquals("#ffd700", MekHQLook.chatForegroundHtml("#FFD700"));
    }

    @Test
    void lightCellColorsCarryOverToADarkBase() {
        Color lightBase = new Color(220, 220, 220);
        Color darkBase = new Color(69, 73, 74);
        assertEquals(darkBase, MekHQLook.forDarkTheme(lightBase, lightBase, darkBase));
        Color lighter = MekHQLook.forDarkTheme(new Color(200, 200, 200), lightBase, darkBase);
        Color darker = MekHQLook.forDarkTheme(new Color(150, 150, 150), lightBase, darkBase);
        assertTrue(luminance(lighter) > luminance(darker));
        Color locked = MekHQLook.forDarkTheme(new Color(235, 225, 5), lightBase, darkBase);
        assertTrue(luminance(locked) < 128);
        assertTrue(locked.getRed() > locked.getBlue());
    }

    private static double luminance(Color color) {
        return (0.2126 * color.getRed()) + (0.7152 * color.getGreen()) + (0.0722 * color.getBlue());
    }
}
