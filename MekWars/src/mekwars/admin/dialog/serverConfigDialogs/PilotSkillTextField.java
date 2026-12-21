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

package mekwars.admin.dialog.serverConfigDialogs;

import java.awt.Dimension;

import javax.swing.JTextField;
import javax.swing.text.Document;

public class PilotSkillTextField extends JTextField {

	private static final long serialVersionUID = -312611296349397491L;

	public PilotSkillTextField() {
		// TODO Auto-generated constructor stub
	}

	public PilotSkillTextField(String text) {
		super(text);
		// TODO Auto-generated constructor stub
	}

	public PilotSkillTextField(int columns) {
		super(columns);
		Dimension fieldSize = new Dimension(5, 10);
		this.setMaximumSize(fieldSize);
		this.setPreferredSize(fieldSize);
	}

	public PilotSkillTextField(String text, int columns) {
		super(text, columns);
		// TODO Auto-generated constructor stub
	}

	public PilotSkillTextField(Document doc, String text, int columns) {
		super(doc, text, columns);
		// TODO Auto-generated constructor stub
	}

	public PilotSkillTextField(int columns, Dimension fieldSize) {
		super(columns);
		this.setMaximumSize(fieldSize);
		this.setPreferredSize(fieldSize);
	}
}
