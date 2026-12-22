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

package mekwars.admin.dialog.serverConfigDialogs;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import mekwars.client.gui.baseComponents.MWButton;
import mekwars.client.gui.utilities.ButtonColors;
import mekwars.client.gui.utilities.MekHQLook;
import mekwars.common.util.ButtonColorDefaults;

/**
 * Server Configuration, Button Colors: the colors of the MekHQ-style client buttons for each role
 * (Confirm, Danger, Caution, Standard) and which button labels get each role. Every named field is
 * saved by ServerConfigurationDialog like any other server setting; clients pick the change up
 * within a few seconds.
 */
public class ButtonColorsPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int COLOR_COLUMNS = 7;
    private static final int WORDS_COLUMNS = 45;

    private final JCheckBox enabledBox = new JCheckBox("Use colored buttons");
    private final java.util.List<RoleFields> roles = new java.util.ArrayList<>();

    public ButtonColorsPanel() {
        super(new BorderLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEADING));
        enabledBox.setName(ButtonColorDefaults.ENABLED_KEY);
        enabledBox.setSelected(true); // the default; the dialog fills in the server setting
        enabledBox.setToolTipText("<html>Off: every client button uses the theme's normal colors.<br>"
              + "On: buttons are colored by role, as set below.</html>");
        enabledBox.addItemListener(event -> repaintPreviews());
        top.add(enabledBox);
        MWButton resetButton = new MWButton("Reset to defaults").withRole(ButtonColorDefaults.CAUTION);
        resetButton.setToolTipText("Put every color and label list on this tab back to the defaults (saved on OK).");
        resetButton.addActionListener(event -> resetToDefaults());
        top.add(resetButton);
        content.add(top);

        JLabel help = new JLabel("<html><body style='width: 560px'>Colors are hex (for example 08752C) or <b>theme</b> for the theme's"
              + " normal look. A button gets a role when its label is, or starts with, one of the role's"
              + " labels (Danger wins over Caution, Caution over Confirm). Every other button is Standard."
              + "</html>");
        JPanel helpPanel = new JPanel(new BorderLayout());
        helpPanel.add(help, BorderLayout.CENTER);
        helpPanel.setBorder(MekHQLook.subtleBorder());
        content.add(helpPanel);

        for (ButtonColorDefaults role : ButtonColorDefaults.values()) {
            RoleFields fields = new RoleFields(role);
            roles.add(fields);
            content.add(fields.panel);
        }

        // ServerConfigurationDialog puts each tab in a scroll pane (ScrollableTabs).
        add(content, BorderLayout.NORTH);
    }

    private void resetToDefaults() {
        enabledBox.setSelected(true);
        for (RoleFields fields : roles) {
            fields.reset();
        }
    }

    private void repaintPreviews() {
        for (RoleFields fields : roles) {
            fields.preview.repaint();
        }
    }

    /** The fields and preview for one role. */
    private final class RoleFields {
        private final ButtonColorDefaults role;
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final JTextField face = colorField();
        private final JTextField text = colorField();
        private final JTextField frame = colorField();
        private final JTextField words = new JTextField(WORDS_COLUMNS);
        private final MWButton preview;

        RoleFields(ButtonColorDefaults role) {
            this.role = role;
            face.setName(role.getFaceKey());
            text.setName(role.getTextKey());
            frame.setName(role.getFrameKey());
            words.setName(role.getWordsKey());
            ((AbstractDocument) words.getDocument()).setDocumentFilter(new NoHashFilter(false));

            preview = new MWButton(previewLabel()) {
                private static final long serialVersionUID = 1L;

                @Override
                protected ButtonColors.Style getStyle() {
                    if ((face == null) || !enabledBox.isSelected()) {
                        return null; // still being built, or colors off: theme look
                    }
                    return ButtonColors.style(face.getText(), text.getText(), frame.getText());
                }
            };
            preview.setToolTipText("How a " + role.getLabel() + " button looks with these colors.");

            panel.setBorder(MekHQLook.panelBorder(role.getLabel() + " buttons"));
            int row = 0;
            addColorRow(row++, "Face:", face, "Button fill color.");
            addColorRow(row++, "Text:", text, "Label color. theme: the theme's button text color.");
            addColorRow(row++, "Frame:", frame, "Border color. theme: a darker face.");
            if (role.hasWords()) {
                words.setToolTipText("Comma separated button labels that get the " + role.getLabel() + " colors.");
                add(row++, new JLabel("Labels:"), words, null);
            } else {
                add(row++, new JLabel(""), new JLabel("Every button not matched by another role."), null);
            }
            GridBagConstraints constraints = constraints(1, row);
            constraints.anchor = GridBagConstraints.LINE_START;
            constraints.fill = GridBagConstraints.NONE;
            panel.add(preview, constraints);

            DocumentListener repaint = new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) {
                    preview.repaint();
                    preview.setText(previewLabel());
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    insertUpdate(event);
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    insertUpdate(event);
                }
            };
            face.getDocument().addDocumentListener(repaint);
            text.getDocument().addDocumentListener(repaint);
            frame.getDocument().addDocumentListener(repaint);
            words.getDocument().addDocumentListener(repaint);
            reset();
        }

        void reset() {
            face.setText(role.getDefaultFace());
            text.setText(role.getDefaultText());
            frame.setText(role.getDefaultFrame());
            if (role.hasWords()) {
                words.setText(role.getDefaultWords());
            }
        }

        private String previewLabel() {
            if (role.hasWords() && (words != null)) {
                String first = words.getText().split(",")[0].trim();
                if (!first.isEmpty()) {
                    return first;
                }
            }
            return role.getLabel();
        }

        private void addColorRow(int row, String label, JTextField field, String tooltip) {
            field.setToolTipText(tooltip);
            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 0));
            controls.add(field);
            MWButton pick = new MWButton("Pick...");
            pick.setToolTipText("Choose the color.");
            pick.addActionListener(event -> {
                Color current = ButtonColors.parse(field.getText());
                Color chosen = JColorChooser.showDialog(panel, role.getLabel() + " " + label.replace(":", "")
                      + " color", (current != null) ? current : Color.GRAY);
                if (chosen != null) {
                    field.setText(ButtonColors.toSetting(chosen));
                }
            });
            controls.add(pick);
            MWButton theme = new MWButton("Theme");
            theme.setToolTipText("Use the theme's normal look.");
            theme.addActionListener(event -> field.setText(ButtonColorDefaults.THEME));
            controls.add(theme);
            add(row, new JLabel(label), field, controls);
        }

        private void add(int row, JLabel label, java.awt.Component field, JPanel controls) {
            GridBagConstraints labelConstraints = constraints(0, row);
            labelConstraints.anchor = GridBagConstraints.LINE_END;
            panel.add(label, labelConstraints);
            GridBagConstraints fieldConstraints = constraints(1, row);
            fieldConstraints.anchor = GridBagConstraints.LINE_START;
            fieldConstraints.fill = (controls == null) ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
            fieldConstraints.weightx = 1.0;
            panel.add((controls != null) ? controls : field, fieldConstraints);
        }

        private GridBagConstraints constraints(int column, int row) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = column;
            constraints.gridy = row;
            constraints.insets = new Insets(2, 4, 2, 4);
            return constraints;
        }

        private JTextField colorField() {
            JTextField field = new JTextField(COLOR_COLUMNS);
            ((AbstractDocument) field.getDocument()).setDocumentFilter(new NoHashFilter(true));
            return field;
        }
    }

    /**
     * Drops # (it would split the AdminChangeServerConfig message), and for color fields spaces too.
     */
    private static final class NoHashFilter extends DocumentFilter {
        private final boolean dropSpaces;

        NoHashFilter(boolean dropSpaces) {
            this.dropSpaces = dropSpaces;
        }

        private String clean(String text) {
            if (text == null) {
                return null;
            }
            String cleaned = text.replace("#", "");
            return dropSpaces ? cleaned.replaceAll("\\s", "") : cleaned;
        }

        @Override
        public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
              throws BadLocationException {
            super.insertString(bypass, offset, clean(text), attributes);
        }

        @Override
        public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
              throws BadLocationException {
            super.replace(bypass, offset, length, clean(text), attributes);
        }
    }
}
