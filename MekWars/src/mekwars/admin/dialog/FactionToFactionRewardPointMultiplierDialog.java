/*
 * MekWars - Copyright (C) 2007 
 * 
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

/**
 * @author jtighe
 * 
 */

package mekwars.admin.dialog;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Hashtable;
import java.util.TreeSet;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SpringLayout;

import mekwars.client.MWClient;
import mekwars.common.House;
import mekwars.common.util.SpringLayoutHelper;
import mekwars.client.gui.baseComponents.MWButton;

public final class FactionToFactionRewardPointMultiplierDialog implements ActionListener, KeyListener{
	
	private final static String okayCommand = "okay";
	private final static String cancelCommand = "cancel";
	private String windowName = "";
	
	private JTextField multiplierText = new JTextField(5);
    
    private final JButton okayButton = new MWButton("OK");
	private final JButton cancelButton = new MWButton("Cancel");
	
	private JDialog dialog;
	private JOptionPane pane;
	
	private JComboBox faction1 = null;
	private JComboBox faction2 = null;
	private Hashtable<String,String> configChanges = new Hashtable<String, String>();
	
    MWClient mwclient = null;
	/**
	 * @author jtighe
	 * 
	 * Opens the server config page in the client.
	 * @param client
	 */
    
	public FactionToFactionRewardPointMultiplierDialog(MWClient mwclient) {
		
        this.mwclient = mwclient;
        this.windowName = "MekWars Faction to Faction Reward Point Multiplier";
        
		//TAB PANELS (these are added to the root pane as tabs)
		JPanel mainPanel = new JPanel();
		JPanel mainBoxPanel = new JPanel(new SpringLayout());
		
		TreeSet<String>factionNames = new TreeSet<String>();
		
		for ( House faction : mwclient.getData().getAllHouses() )
			factionNames.add(faction.getName());
		
		faction1 = new JComboBox(factionNames.toArray());
		faction1.setSelectedIndex(0);
		faction1.addActionListener(this);
		faction2 = new JComboBox(factionNames.toArray());
		faction2.addActionListener(this);
		faction2.setSelectedIndex(0);
		
		multiplierText.addKeyListener(this);
		
		//finalize the layout.
        mainBoxPanel.add(faction1);
        mainBoxPanel.add(new JLabel(" to "));
        mainBoxPanel.add(faction2);
        mainBoxPanel.add(new JLabel(" multipler "));
        mainBoxPanel.add(multiplierText);

        SpringLayoutHelper.setupSpringGrid(mainBoxPanel,5);
        mainPanel.add(mainBoxPanel);
		
		// Set the actions to generate
		okayButton.setActionCommand(okayCommand);
		cancelButton.setActionCommand(cancelCommand);
		okayButton.addActionListener(this);
		cancelButton.addActionListener(this);
		
		/*
		 * NEW OPTIONS - need to be sorted into proper menus.
		 */
		
		// Set tool tips (balloon help)	
		okayButton.setToolTipText("Save Options");
		cancelButton.setToolTipText("Exit without saving options");
	
		//Create the panel that will hold the entire UI
		JPanel mainConfigPanel = new JPanel();
		
		mainConfigPanel.add(mainPanel);
		// Set the user's options
		Object[] options = { okayButton, cancelButton };
		
		// Create the pane containing the buttons
		pane = new JOptionPane(mainConfigPanel, JOptionPane.PLAIN_MESSAGE,
				JOptionPane.DEFAULT_OPTION, null, options, null);
		
		// Create the main dialog and set the default button
		dialog = pane.createDialog(mainConfigPanel, windowName);
		dialog.getRootPane().setDefaultButton(cancelButton);
		
		
        //Show the dialog and get the user's input
        dialog.setLocationRelativeTo(mwclient.getMainFrame());
		dialog.setModal(true);
		dialog.pack();
		dialog.setVisible(true);
		
		if (pane.getValue() == okayButton)
		{
            
            if ( configChanges.size() > 0){
            	StringBuffer changes = new StringBuffer();
		        for (String key : configChanges.keySet() ){
		        	changes.append(key);
		        	changes.append("#");
		        	changes.append(configChanges.get(key));
		            mwclient.sendChat(MWClient.CAMPAIGN_PREFIX+ "c SetFactionToFactionRewardPointMultiplier#"+changes.toString());
		            changes.setLength(0);
		        }
            
            }
            mwclient.sendChat(MWClient.CAMPAIGN_PREFIX+ "c adminsaveserverconfigs");
			mwclient.getServerConfigData();
			
		}
		else{ 
			dialog.dispose();
			if ( configChanges.size() > 0)
				mwclient.getServerConfigData();
		}
	}

    
	public void actionPerformed(ActionEvent e) {
		String command = e.getActionCommand();
		if (command.equals(okayCommand)) {
			saveChanges();
			pane.setValue(okayButton);
			dialog.dispose();
		} else if (command.equals(cancelCommand)) {
			pane.setValue(cancelButton);
			dialog.dispose();
		}else {
			String config = faction1.getSelectedItem().toString()+"To"+faction2.getSelectedItem().toString()+"RewardPointMultiplier";
			multiplierText.setText(mwclient.getserverConfigs(config));
		}
	}
	
	public void saveChanges(){
		String config = faction1.getSelectedItem().toString()+"To"+faction2.getSelectedItem().toString()+"RewardPointMultiplier";
		mwclient.getserverConfigs().put(config,multiplierText.getText());
		configChanges.put(faction1.getSelectedItem().toString()+"#"+faction2.getSelectedItem().toString(),multiplierText.getText());
	}


	public void keyPressed(KeyEvent e) {
		saveChanges();
		
	}


	public void keyReleased(KeyEvent e) {
		saveChanges();
		
	}


	public void keyTyped(KeyEvent e) {
		saveChanges();
	}
}