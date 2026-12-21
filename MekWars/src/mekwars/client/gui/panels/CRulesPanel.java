/*
 * MekWars - Copyright (C) 2004
 *
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
 * Original author Helge Richter (McWizard)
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

package mekwars.client.gui.panels;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.IOException;
import java.net.URL;

import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import mekwars.client.MWClient;

/**
 * Class to display simple rules tab
 *
 * @author Salient
 */

public class CRulesPanel extends JPanel
{
    private static final long serialVersionUID = 5547551469995402891L;

    MWClient mwclient;

	public CRulesPanel(MWClient client)
	{
		mwclient = client;

		setLayout(new BorderLayout());
		JEditorPane editorPane = new JEditorPane();
		editorPane.setEditable(false);
		String rulesLocation = mwclient.getserverConfigs("Rules_Location");
		URL rulesURL = CRulesPanel.class.getResource(rulesLocation);

		if (rulesURL != null)
		{
		    try { editorPane.setPage(rulesURL); }
		    catch (IOException e)  { System.err.println("Bad URL: " + rulesURL); }
		}
		else { System.err.println("Couldn't find: ServerRules.html"); }

		JScrollPane editorScrollPane = new JScrollPane(editorPane);
		editorScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		editorScrollPane.setPreferredSize(new Dimension(250, 145));
		editorScrollPane.setMinimumSize(new Dimension(10, 10));

		add(editorScrollPane);
	}
}
