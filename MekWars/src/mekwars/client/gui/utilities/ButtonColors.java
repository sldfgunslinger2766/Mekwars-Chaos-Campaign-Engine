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
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.UIManager;

import mekwars.common.CampaignData;
import mekwars.common.util.ButtonColorDefaults;

/**
 * Colors of the MekHQ-style client buttons ({@code MWButton}), from the server's Button Colors
 * settings (see {@link ButtonColorDefaults}). Before the client has the server configs, or for a
 * setting an older server lacks, the defaults apply.
 *
 * <p>A button's role comes from its label: "Delete Unit" is DANGER because it starts with a DANGER
 * word. DANGER wins over CAUTION, CAUTION over CONFIRM; anything unmatched is STANDARD.</p>
 */
public final class ButtonColors {

    /** How often the settings are read again, so admin changes show up without a restart. */
    private static final long REFRESH_MILLIS = 2000;
    private static final ButtonColorDefaults[] MATCH_ORDER = {
        ButtonColorDefaults.DANGER, ButtonColorDefaults.CAUTION, ButtonColorDefaults.CONFIRM
    };

    private static volatile Snapshot snapshot;

    private ButtonColors() {
    }

    /**
     * The face, text and frame colors of a colored button.
     *
     * @param face  fill color
     * @param text  label color
     * @param frame border color
     */
    public record Style(Color face, Color text, Color frame) {

        /** Label color while the mouse is over the button or it has focus. */
        public Color hoverText() {
            return blend(text, isLight(text) ? Color.WHITE : Color.BLACK, 0.4);
        }

        /** Label color of a disabled button: halfway to the face. */
        public Color disabledText() {
            return blend(text, face, 0.5);
        }
    }

    /** The role of a button with this label. */
    public static ButtonColorDefaults roleFor(String label) {
        return current().roleFor(label);
    }

    /** The colors for a role, or null for the theme's normal button look. */
    public static Style styleFor(ButtonColorDefaults role) {
        return current().styles.get(role);
    }

    /** Reads the settings again on the next lookup (after the server configs changed). */
    public static void refresh() {
        snapshot = null;
    }

    /**
     * Builds a style from setting values, or null if the face is "theme" or not a color. A text or
     * frame of "theme" becomes the theme's button text color or a darker face.
     */
    public static Style style(String face, String text, String frame) {
        Color faceColor = parse(face);
        if (faceColor == null) {
            return null;
        }
        Color textColor = parse(text);
        if (textColor == null) {
            Color themeText = UIManager.getColor("Button.foreground");
            textColor = (themeText != null) ? themeText : (isLight(faceColor) ? Color.BLACK : Color.WHITE);
        }
        Color frameColor = parse(frame);
        if (frameColor == null) {
            frameColor = faceColor.darker();
        }
        return new Style(faceColor, textColor, frameColor);
    }

    /** Parses "08752C" or "#08752C"; null for "theme", blank or anything else. */
    public static Color parse(String value) {
        if ((value == null) || value.isBlank() || value.trim().equalsIgnoreCase(ButtonColorDefaults.THEME)) {
            return null;
        }
        String hex = value.trim();
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        if (!hex.matches("[0-9A-Fa-f]{6}")) {
            return null;
        }
        return new Color(Integer.parseInt(hex, 16));
    }

    /** Hex for a color as stored in the settings: no leading #. */
    public static String toSetting(Color color) {
        return String.format("%06X", color.getRGB() & 0xFFFFFF);
    }

    /** Label text without HTML, mnemonic markers, ellipsis or trailing punctuation, lower case. */
    static String normalize(String label) {
        if (label == null) {
            return "";
        }
        String text = label.replaceAll("<[^>]*>", " ").replace("&nbsp;", " ").replace("&", "");
        text = text.replaceAll("[.:!?\\u2026]+\\s*$", "").replaceAll("\\s+", " ").trim();
        return text.toLowerCase(Locale.ROOT);
    }

    static List<String> words(String list) {
        List<String> words = new ArrayList<>();
        if (list != null) {
            for (String word : list.split(",")) {
                String normalized = normalize(word);
                if (!normalized.isEmpty()) {
                    words.add(normalized);
                }
            }
        }
        return words;
    }

    private static Snapshot current() {
        Snapshot current = snapshot;
        long now = System.currentTimeMillis();
        if ((current == null) || ((now - current.created) > REFRESH_MILLIS)) {
            current = new Snapshot(now, serverConfigs());
            snapshot = current;
        }
        return current;
    }

    private static Properties serverConfigs() {
        CampaignData data = CampaignData.cd;
        return (data == null) ? null : data.getServerConfigs();
    }

    private static boolean isLight(Color color) {
        return ((0.2126 * color.getRed()) + (0.7152 * color.getGreen()) + (0.0722 * color.getBlue())) >= 128;
    }

    private static Color blend(Color from, Color to, double amount) {
        return new Color((int) Math.round(from.getRed() + ((to.getRed() - from.getRed()) * amount)),
              (int) Math.round(from.getGreen() + ((to.getGreen() - from.getGreen()) * amount)),
              (int) Math.round(from.getBlue() + ((to.getBlue() - from.getBlue()) * amount)));
    }

    /** The settings as read at one moment; labels are matched once and remembered. */
    private static final class Snapshot {
        private final long created;
        private final Map<ButtonColorDefaults, Style> styles = new EnumMap<>(ButtonColorDefaults.class);
        private final Map<ButtonColorDefaults, List<String>> roleWords = new EnumMap<>(ButtonColorDefaults.class);
        private final Map<String, ButtonColorDefaults> labelRoles = new ConcurrentHashMap<>();

        Snapshot(long created, Properties configs) {
            this.created = created;
            boolean enabled = !"false".equalsIgnoreCase(setting(configs, ButtonColorDefaults.ENABLED_KEY, "true"));
            for (ButtonColorDefaults role : ButtonColorDefaults.values()) {
                if (enabled) {
                    Style style = style(setting(configs, role.getFaceKey(), role.getDefaultFace()),
                          setting(configs, role.getTextKey(), role.getDefaultText()),
                          setting(configs, role.getFrameKey(), role.getDefaultFrame()));
                    if (style != null) {
                        styles.put(role, style);
                    }
                }
                if (role.hasWords()) {
                    roleWords.put(role, words(setting(configs, role.getWordsKey(), role.getDefaultWords())));
                }
            }
        }

        ButtonColorDefaults roleFor(String label) {
            String normalized = normalize(label);
            if (normalized.isEmpty()) {
                return ButtonColorDefaults.STANDARD;
            }
            return labelRoles.computeIfAbsent(normalized, this::match);
        }

        private ButtonColorDefaults match(String normalized) {
            for (ButtonColorDefaults role : MATCH_ORDER) {
                for (String word : roleWords.getOrDefault(role, List.of())) {
                    if (normalized.equals(word) || normalized.startsWith(word + " ")) {
                        return role;
                    }
                }
            }
            return ButtonColorDefaults.STANDARD;
        }

        private static String setting(Properties configs, String key, String fallback) {
            String value = (configs == null) ? null : configs.getProperty(key);
            return ((value == null) || value.isBlank()) ? fallback : value.trim();
        }
    }
}
