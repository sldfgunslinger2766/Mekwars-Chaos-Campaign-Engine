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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.util.Properties;

import org.junit.jupiter.api.Test;

import mekwars.client.gui.baseComponents.MWButton;
import mekwars.common.util.ButtonColorDefaults;

/** Button roles and colors with no server configs loaded, so the defaults apply. */
class ButtonColorsTest {

    @Test
    void labelsGetTheirRoles() {
        assertEquals(ButtonColorDefaults.CONFIRM, ButtonColors.roleFor("OK"));
        assertEquals(ButtonColorDefaults.CONFIRM, ButtonColors.roleFor("Save..."));
        assertEquals(ButtonColorDefaults.DANGER, ButtonColors.roleFor("<html><b>Delete</b> Unit</html>"));
        assertEquals(ButtonColorDefaults.DANGER, ButtonColors.roleFor("Deactivate"));
        assertEquals(ButtonColorDefaults.CAUTION, ButtonColors.roleFor("Reset"));
        assertEquals(ButtonColorDefaults.STANDARD, ButtonColors.roleFor("Close"));
        assertEquals(ButtonColorDefaults.STANDARD, ButtonColors.roleFor("Okayish"));
        assertEquals(ButtonColorDefaults.STANDARD, ButtonColors.roleFor(""));
        assertEquals(ButtonColorDefaults.STANDARD, ButtonColors.roleFor(null));
    }

    @Test
    void defaultColorsFollowMekHqAccents() {
        ButtonColors.Style confirm = ButtonColors.styleFor(ButtonColorDefaults.CONFIRM);
        assertNotNull(confirm);
        assertEquals(new Color(0x08752C), confirm.face());
        assertEquals(new Color(0xE1FFD7), confirm.text());
        assertEquals(new Color(0x96DC78), confirm.frame());
        assertNull(ButtonColors.styleFor(ButtonColorDefaults.STANDARD));
    }

    @Test
    void colorSettingsParse() {
        assertEquals(new Color(0x08752C), ButtonColors.parse("08752C"));
        assertEquals(new Color(0x08752C), ButtonColors.parse("#08752c"));
        assertNull(ButtonColors.parse("theme"));
        assertNull(ButtonColors.parse(""));
        assertNull(ButtonColors.parse("green"));
        assertEquals("08752C", ButtonColors.toSetting(new Color(0x08752C)));
        assertNull(ButtonColors.style("theme", "FFFFFF", "000000"));
        ButtonColors.Style themedText = ButtonColors.style("751108", "theme", "theme");
        assertNotNull(themedText);
        assertEquals(new Color(0x751108).darker(), themedText.frame());
    }

    @Test
    void hoverAndDisabledTextStayDistinct() {
        ButtonColors.Style style = ButtonColors.style("08752C", "E1FFD7", "96DC78");
        assertTrue(!style.hoverText().equals(style.text()));
        assertTrue(!style.disabledText().equals(style.text()));
    }

    @Test
    void serverDefaultsCoverEveryRole() {
        Properties defaults = new Properties();
        ButtonColorDefaults.addTo(defaults);
        assertEquals("true", defaults.getProperty(ButtonColorDefaults.ENABLED_KEY));
        for (ButtonColorDefaults role : ButtonColorDefaults.values()) {
            assertNotNull(defaults.getProperty(role.getFaceKey()));
            assertNotNull(defaults.getProperty(role.getTextKey()));
            assertNotNull(defaults.getProperty(role.getFrameKey()));
            assertTrue(!defaults.getProperty(role.getFaceKey()).contains("#"));
        }
    }

    @Test
    void buttonsPaintInTheirRoleColors() {
        MWButton ok = new MWButton("OK");
        assertEquals(new Color(0x08752C), ok.getBackground());
        assertEquals(new Color(0xE1FFD7), ok.getForeground());
        MWButton close = new MWButton("Close");
        assertTrue(!new Color(0x08752C).equals(close.getBackground()));
        MWButton fixed = new MWButton("Close").withRole(ButtonColorDefaults.DANGER);
        assertEquals(new Color(0x751108), fixed.getBackground());
        ok.setText("Delete");
        assertEquals(new Color(0x751108), ok.getBackground());
    }
}
