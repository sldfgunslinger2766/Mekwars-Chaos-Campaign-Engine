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

package mekwars.common.util;

import java.util.Properties;

/**
 * The button roles of the MekHQ-style client buttons and their default server settings. Each role
 * has a face (fill), text and frame color and the button labels it applies to. The server admin
 * changes them in Server Configuration, Button Colors; the client reads them from the server
 * configs.
 *
 * <p>Colors are stored as hex without the leading #, since admin config changes are sent as
 * "AdminChangeServerConfig#key#value#CONFIRM" and a # would split the value. {@link #THEME}
 * means "the theme's normal button look" (an empty value cannot be sent either).</p>
 *
 * <p>Plain data with no Swing types: the server reads the defaults too.</p>
 */
public enum ButtonColorDefaults {
    // Face, text and frame follow MekHQ's AccentRoundedJButton accents (REFERENCE, HAZARD, CAUTION).
    CONFIRM("Confirm", "08752C", "E1FFD7", "96DC78",
          "OK, Okay, Yes, Save, Accept, Apply, Confirm, Submit, Buy, Purchase, Activate, Join, Send, Create,"
                + " Done, Finish"),
    DANGER("Danger", "751108", "FFDD00", "FFCC00",
          "Delete, Remove, Scrap, Kick, Ban, Defect, Deactivate, Disband, Retire, Destroy, Unenroll"),
    CAUTION("Caution", "FFCC00", "1A1A1A", "1A1A1A", "Reset, Clear, Sell, Unlock, Retreat, Abort, Defaults"),
    /** Every other button. Theme by default; an admin can give all of them a color too. */
    STANDARD("Standard", "theme", "theme", "theme", "");

    /** Value meaning "the theme's normal look" for a color. */
    public static final String THEME = "theme";
    /** Server setting that turns the colored buttons on or off. */
    public static final String ENABLED_KEY = "ButtonColors_Enabled";

    private final String label;
    private final String face;
    private final String text;
    private final String frame;
    private final String words;

    ButtonColorDefaults(String label, String face, String text, String frame, String words) {
        this.label = label;
        this.face = face;
        this.text = text;
        this.frame = frame;
        this.words = words;
    }

    /** Name shown in the admin panel. */
    public String getLabel() {
        return label;
    }

    public String getFaceKey() {
        return key("Face");
    }

    public String getTextKey() {
        return key("Text");
    }

    public String getFrameKey() {
        return key("Frame");
    }

    public String getWordsKey() {
        return key("Words");
    }

    public String getDefaultFace() {
        return face;
    }

    public String getDefaultText() {
        return text;
    }

    public String getDefaultFrame() {
        return frame;
    }

    /** Comma separated button labels that get this role. Empty for STANDARD. */
    public String getDefaultWords() {
        return words;
    }

    /** Whether this role has a label list (STANDARD is everything not matched). */
    public boolean hasWords() {
        return this != STANDARD;
    }

    private String key(String part) {
        return "ButtonColors_" + label + "_" + part;
    }

    /** Adds every button color default to the server's default options. */
    public static void addTo(Properties defaults) {
        defaults.setProperty(ENABLED_KEY, "true");
        for (ButtonColorDefaults role : values()) {
            defaults.setProperty(role.getFaceKey(), role.face);
            defaults.setProperty(role.getTextKey(), role.text);
            defaults.setProperty(role.getFrameKey(), role.frame);
            if (role.hasWords()) {
                defaults.setProperty(role.getWordsKey(), role.words);
            }
        }
    }
}
