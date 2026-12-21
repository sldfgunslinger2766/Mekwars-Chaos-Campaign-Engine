/*
 * MekWars - Copyright (C) 2005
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
import java.util.Collection;
import java.util.Iterator;
import java.util.TreeSet;

import javax.swing.JList;
import javax.swing.JOptionPane;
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

/*
 * Base dialog, derived from MMNET's SearchHouseListener, allows players
 * to search for factions using partial strings. Eventually, I'd like to
 * expand this to allow searching in other modes (selectable via combo box),
 * like "Active Operations" and "Contested Worlds," w/ appropriate fields
 * for selection input.
 * 
 * @urgru 5.2.05
 * used code that urgru started to make cookie cut dialog boxes for faction
 * and planets for commands requiring that input.
 *  
 * @Torren 5.6.05
 */

public class HouseNameDialog extends MWAbstractButtonDialog {

	/**
     * 
     */
    private static final long serialVersionUID = -1908461615647395978L;
    //variables
	private final Collection<House> factions;
	private final TreeSet<String> factionNames;
	
	private JList<String> matchingHousesList;
	
	private JPanel centerPane;
	private JScrollPane scrollPane;//holds the JList
	private JTextField nameField;//input field

	private String factionName = null;
	private boolean addblank = false;
	
	//constructor
	public HouseNameDialog(MWClient mwclient, String boxText, boolean addblank, boolean showCanDefectTo) {
		
		/*
		 * NOTE: variables are final in order to
		 * allow access by caretUpdate()
		 */
		
		//super, and variable saves
		super(mwclient.getMainFrame(), true, "HouseNameDialog", boxText);//dummy frame as owner
		this.factions = mwclient.getData().getAllHouses();
		this.addblank = addblank;
		
		//setup the a list of names to feed into a list
		factionNames = new TreeSet<String>();//tree to alpha sort
		for (Iterator<House> it = factions.iterator(); it.hasNext();) {
			House house = (House) it.next();
			if ( showCanDefectTo && !house.getHouseDefectionTo() )
				continue;
            factionNames.add(house.getName());
		}
		final String[] allHouseNames = factionNames.toArray(new String[factionNames.size()]);
		
		//construct the faction name list
		matchingHousesList = new JList<String>(allHouseNames);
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
							matchingHousesList.setListData(allHouseNames);
							return;
						}
						ArrayList<String> possibleHouses = new ArrayList<String>();
						text = text.toLowerCase();
						for (Iterator<String> it = factionNames.iterator(); it.hasNext();) {
							String curHouse = it.next();
							if (curHouse.toLowerCase().indexOf(text) != -1)
								possibleHouses.add(curHouse);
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

    private String typedOrSelectedHouse() {
        String selectedHouse = matchingHousesList.getSelectedValue();
        if (selectedHouse == null) {
            selectedHouse = nameField.getText();
        }
        return selectedHouse;
    }

    @Override
    protected boolean isOkAllowed() {
        String selectedHouse = typedOrSelectedHouse();
        return addblank || ((selectedHouse != null) && !selectedHouse.equals(""));
    }

    @Override
    protected void okAction() {
        String selectedHouse = typedOrSelectedHouse();
        if (matchingHousesList.getModel().getSize() == 1) {
            selectedHouse = matchingHousesList.getModel().getElementAt(0);
        }
        for (House faction : factions) {
            if (selectedHouse.equals(faction.getName())) {
                setHouseName(faction.getName());
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "Unknown House");
    }

	private void setHouseName(String name){
	    this.factionName = name;
	}
	
	public String getHouseName(){
	    return this.factionName;
	}
}
