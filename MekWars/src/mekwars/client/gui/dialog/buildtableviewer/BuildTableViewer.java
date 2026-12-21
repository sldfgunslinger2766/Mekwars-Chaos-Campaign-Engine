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
package mekwars.client.gui.dialog.buildtableviewer;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

import mekwars.client.MWClient;
import mekwars.common.VerticalLayout;

/**
 * A JDialog displaying a set of selectable build tables
 * @author Spork
 *
 */
public class BuildTableViewer extends JDialog implements Runnable {

	private static final long serialVersionUID = 4541668930226551934L;
	JFrame mainframe;
	MWClient client;
	
	private SelectorPanel selectorPanel;
	private TablePanel tablePanel;
	
	/**
	 * Constructor to create a new viewer
	 * @param mainframe the main display panel in the client
	 * @param c the client
	 */
	public BuildTableViewer(JFrame mainframe, MWClient c) {
		//JOptionPane.showMessageDialog(null, "Blah");
		this.setLayout(new VerticalLayout(5));
		this.mainframe = mainframe;
		this.client = c;
	}
	
	/**
	 * Creates the viewer in a new Thread
	 */
	@Override
	public void run() {
        if (client.getUserLevel() >= client.getData().getAccessLevel("AdminRequestBuildTable")) {
            client.sendChat(MWClient.CAMPAIGN_PREFIX + "c AdminRequestBuildTable#list#true");
        }
        else if (client.getUserLevel() >= client.getData().getAccessLevel("RequestBuildTable")) {
            client.sendChat(MWClient.CAMPAIGN_PREFIX + "c RequestBuildTable#list#true");
        }
        client.setWaiting(true);
        while (client.isWaiting()) {
            try {
                Thread.sleep(100);
            } catch (Exception ex) {

            }
        }
		initComponents();
	}
	
	/**
	 * Build the display
	 */
	public void initComponents() {
		selectorPanel = new SelectorPanel(client);
		tablePanel = new TablePanel(this, selectorPanel, client);
		add(selectorPanel);
		add(tablePanel);
		
		this.setResizable(true);
		this.pack();
		this.setLocationRelativeTo(mainframe);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.setVisible(true);
	}

	/**
	 * Redraw the window
	 */
	public void refresh() {
		this.pack();
	}
}
