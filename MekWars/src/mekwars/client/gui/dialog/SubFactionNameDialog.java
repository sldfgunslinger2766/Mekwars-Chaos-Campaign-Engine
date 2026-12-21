/*
 * MekWars - Copyright (C) 2007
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
 * 
 * Portions of this dialog derived from work done by Imanuel Schultz. Original
 * part of MegaMekNET's client.gui.actions pacakge as SearchHouseActionListener.java.
 * See http://www.sourceforge.net/projects/megameknet for more info.
 */

package mekwars.client.gui.dialog;

import java.awt.Container;
import mekwars.client.gui.baseComponents.MWAbstractButtonDialog;

//awt imports
import java.util.ArrayList;
import java.util.Iterator;
import java.util.TreeSet;

import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SpringLayout;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;

import mekwars.client.MWClient;
import mekwars.common.House;
import mekwars.common.util.SpringLayoutHelper;
//util imports
//swing imports
//mekwars imports



public class SubFactionNameDialog extends MWAbstractButtonDialog {

	/**
     * 
     */
    private static final long serialVersionUID = 3552906075410667280L;
    //variables
	private final TreeSet<String>subFactionNames;
	private House faction = null;
	
	private JList<String> matchingHousesList;
	
	private JPanel centerPane;
	private JScrollPane scrollPane;//holds the JList
	private JTextField nameField;//input field

	private String subFactionName = null;
	private boolean addblank = false;
	
	//constructor
	public SubFactionNameDialog(MWClient mwclient, String boxText, String factionName) {
		
		/*
		 * NOTE: variables are final in order to
		 * allow access by caretUpdate()
		 */
		
		//super, and variable saves
		super(mwclient.getMainFrame(), true, "SubFactionNameDialog", boxText);//dummy frame as owner
		this.faction = mwclient.getData().getHouseByName(factionName);
		
		//setup the a list of names to feed into a list
		this.subFactionNames = new TreeSet<String>();//tree to alpha sort

		if ( faction == null )
			return;
		
		for (String subFaction : faction.getSubFactionList().keySet()) {
			subFactionNames.add(subFaction);
		}
		final String[] allSubFactionNames = subFactionNames.toArray(new String[subFactionNames.size()]);
		
		//construct the faction name list
		matchingHousesList = new JList<String>(allSubFactionNames);
		matchingHousesList.setVisibleRowCount(10);
		matchingHousesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		
		//the name field, for user input. caretUpdate
		//does most of the work to update list contents
		nameField = new JTextField();//field for user input
		nameField.addCaretListener(new CaretListener(){
			public void caretUpdate(CaretEvent e) {
				new Thread() {
					@Override
					public void run(){
						String text = nameField.getText();
						if (text == null || text.equals("")) {
							matchingHousesList.setListData(allSubFactionNames);
							return;
						}
						ArrayList<String> possibleHouses = new ArrayList<String>();
						text = text.toLowerCase();
						for (String subFaction : faction.getSubFactionList().keySet()) {	
							if (subFaction.toLowerCase().indexOf(text) != -1)
								possibleHouses.add(subFaction);
						}
						matchingHousesList.setListData(possibleHouses.toArray(new String[possibleHouses.size()]));
						
						/*
						 * Try to select a faction with a STARTING string which matched
						 * the seach index. If none is available, use the first faction.
						 * 
						 * Hacky, but functional. @urgru 5.2.05
						 */
						boolean shouldContinue = true;
						int element = 0;
						Iterator<String> it = possibleHouses.iterator();
						while (it.hasNext() && shouldContinue) {
							String name = it.next();
							if (name.toLowerCase().startsWith(text)) {
								matchingHousesList.setSelectedIndex(element);
								shouldContinue = false;
							}
							element++;
						}
						
						//looped through without finding a starting match. set 0.
						if (shouldContinue) {
							matchingHousesList.setSelectedIndex(0);
						}
						
					}
				}.start();
			}
		});
		
		//put the list in a scroll pane
		scrollPane = new JScrollPane(matchingHousesList);
		scrollPane.setAlignmentX(LEFT_ALIGNMENT);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		
		centerPane = new JPanel(new SpringLayout());
		centerPane.add(nameField);
		centerPane.add(scrollPane);
		SpringLayoutHelper.setupSpringGrid(centerPane, 2, 1);

		setMinimumDialogSize(300, 150);
		initialize();
       
	}
	
	
    @Override
    protected Container createCenterPane() {
        return centerPane;
    }

    private String typedOrSelectedSubFaction() {
        String selectedHouse = matchingHousesList.getSelectedValue();
        if (selectedHouse == null) {
            selectedHouse = nameField.getText();
        }
        return selectedHouse;
    }

    @Override
    protected boolean isOkAllowed() {
        String selectedHouse = typedOrSelectedSubFaction();
        return addblank || ((selectedHouse != null) && !selectedHouse.equals(""));
    }

    @Override
    protected void okAction() {
        String selectedHouse = typedOrSelectedSubFaction();
        if (matchingHousesList.getModel().getSize() == 1) {
            selectedHouse = matchingHousesList.getModel().getElementAt(0);
        }
        for (String subFaction : faction.getSubFactionList().keySet()) {
            if (selectedHouse.equals(subFaction)) {
                setSubFactionName(subFaction);
                return;
            }
        }
        // A new sub-faction.
        setSubFactionName(nameField.getText());
    }

	private void setSubFactionName(String name){
	    this.subFactionName = name;
	}
	
	public String getSubFactionName(){
	    return this.subFactionName;
	}
}
