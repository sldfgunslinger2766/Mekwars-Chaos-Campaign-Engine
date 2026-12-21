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

package mekwars.client.gui.utilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
