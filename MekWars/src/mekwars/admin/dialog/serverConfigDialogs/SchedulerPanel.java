/*
 * MekWars - Copyright (C) 2016
 *
 * Original author - Bob Eldred (billypinhead@users.sourceforge.net)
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

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SpringLayout;
import javax.swing.SwingConstants;

import mekwars.common.util.SpringLayoutHelper;
import mekwars.client.gui.utilities.MekHQLook;

/**
 * A JPanel for scheduled tasks.  In this panel, admins can set the frequency with which tasks will execute.
 * @author Spork
 * @version 2016.10.06
 */
public class SchedulerPanel extends JPanel {
	private JTextField tf;
	private static final long serialVersionUID = 4836798646993460609L;
	
	public SchedulerPanel() {
		super();
		JPanel factionsPanel;
		JPanel activityPanel;
		
		factionsPanel = new JPanel(new SpringLayout());
		factionsPanel.setBorder(MekHQLook.panelBorder("Factions"));
		//factionsPanel.setLayout(new SpringLayout());
		
		tf = new JTextField(5);
		tf.setName("Scheduler_FactionSave");
		tf.setToolTipText("How often (in seconds) factions save their status"); 
		//label = new JLabel("Save every");
		factionsPanel.add(new JLabel("Save every", SwingConstants.TRAILING));
		factionsPanel.add(tf);
		tf.setEnabled(false); // Not Yet Implemented
		
		activityPanel = new JPanel(new SpringLayout());
		activityPanel.setBorder(MekHQLook.panelBorder("Player Activity"));

		tf = new JTextField(5);
		tf.setName("Scheduler_PlayerActivity_flu");
		tf.setToolTipText("How often (in seconds) an active player will be granted influence");
		activityPanel.add(new JLabel("Flu every", SwingConstants.TRAILING));
		activityPanel.add(tf);
		
		tf = new JTextField(5);
		tf.setName("Scheduler_PlayerActivity_comps");
		tf.setToolTipText("How often (in seconds) an active player will generate componentss for his faction");
		activityPanel.add(new JLabel("Comps every", SwingConstants.TRAILING));
		activityPanel.add(tf);

		SpringLayoutHelper.setupSpringGrid(factionsPanel, 2);
		SpringLayoutHelper.setupSpringGrid(activityPanel, 2);
		this.add(factionsPanel);
		this.add(activityPanel);
		
	}

}
