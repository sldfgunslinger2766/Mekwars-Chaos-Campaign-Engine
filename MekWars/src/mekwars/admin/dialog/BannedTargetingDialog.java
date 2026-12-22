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

package mekwars.admin.dialog;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SpringLayout;

import mekwars.client.MWClient;
import mekwars.common.campaign.targetsystems.TargetSystem;
import mekwars.common.campaign.targetsystems.TargetTypeNotImplementedException;
import mekwars.common.campaign.targetsystems.TargetTypeOutOfBoundsException;
import mekwars.common.util.SpringLayoutHelper;
import mekwars.client.gui.baseComponents.MWButton;

public class BannedTargetingDialog implements ActionListener {

	private TargetSystem ts = new TargetSystem();
	private JDialog dialog;
	private MWClient mwclient = null; 
	private final static String okayCommand = "Add";
	private final static String cancelCommand = "Close";

	private String windowName = "Server Banned Target System Editor";	
	private final JButton okayButton = new MWButton("Save");
	private final JButton cancelButton = new MWButton("Close");	
	private JOptionPane pane;
	
	private HashMap<Integer, JCheckBox> newBans = new HashMap<Integer, JCheckBox>();
	
	public BannedTargetingDialog(MWClient c) {
		mwclient = c;
		
		okayButton.setActionCommand(okayCommand);
		cancelButton.setActionCommand(cancelCommand);
		
		okayButton.addActionListener(this);
		cancelButton.addActionListener(this);
		okayButton.setToolTipText("Save");
        cancelButton.setToolTipText("Exit without saving changes");
        
		JPanel banPanel = new JPanel();//player name, etc
		
		banPanel.setLayout(new BoxLayout(banPanel,BoxLayout.Y_AXIS));
		
		JPanel tsPanel = new JPanel(new SpringLayout());

		JCheckBox baseCheckBox;
		
		// Add the target systems
		int max = TargetSystem.TS_TYPE_MAX;
		for (int i = 0; i <= max; i++) {
			try {
				baseCheckBox = new JCheckBox(ts.getTypeName(i));
				baseCheckBox.setSelected(getTargetSystemBanStatus(i));
				tsPanel.add(baseCheckBox);
				newBans.put(i, baseCheckBox);
				
			} catch (TargetTypeOutOfBoundsException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (TargetTypeNotImplementedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
		SpringLayoutHelper.setupSpringGrid(tsPanel,2);
		banPanel.add(tsPanel);
		
		Object[] options = { okayButton, cancelButton };
		
		// Create the pane containing the buttons
		pane = new JOptionPane(banPanel,JOptionPane.PLAIN_MESSAGE,JOptionPane.DEFAULT_OPTION, null, options, null);
		
        //if ( house != null  )
        //   windowName = this.house.getName() +" Banned Ammo Dialog";
		// Create the main dialog and set the default button
		dialog = pane.createDialog(tsPanel, windowName);
		dialog.getRootPane().setDefaultButton(cancelButton);


		dialog.setModal(true);
		dialog.pack();
		dialog.setVisible(true);
	}

	public void actionPerformed(ActionEvent e) {
		String command = e.getActionCommand();
		if (command.equals(okayCommand)) {
			// Send it
			int max = TargetSystem.TS_TYPE_MAX;
			StringBuilder bans = new StringBuilder("/adminsetservertargetban ");
			for (int i = 0; i <= max; i++) {
				if(newBans.get(i).isSelected()) {
					bans.append(i + "#");
				}
			}
			mwclient.sendChat(bans.toString());
			dialog.dispose();
			return;
		} else {
			// Kill it
			dialog.dispose();
			return;
		}
		
	}
	
	private boolean getTargetSystemBanStatus(int type) {
		return mwclient.getTargetSystemBanStatus(type);
	}
}
