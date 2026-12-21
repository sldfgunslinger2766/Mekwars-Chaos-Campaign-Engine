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
 */

package mekwars.client.gui.dialog;

import java.awt.Container;
import mekwars.client.gui.baseComponents.MWAbstractButtonDialog;

//awt imports
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Vector;

import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SpringLayout;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;

import mekwars.client.CUser;
import mekwars.client.MWClient;
import mekwars.common.util.SpringLayoutHelper;
//util imports
//swing imports
//mekwars imports

/*
 * Dialog, based on HouseNameDialog, which allows players
 * to search for players using partial strings. Takes a
 * boolean to indicate whether to use all players, or only
 * those in the player's faction.
 * 
 * @urgru 6.17.05
 */

public class PlayerNameDialog extends MWAbstractButtonDialog {
	
	/**
     * 
     */
    private static final long serialVersionUID = -2185532842152633162L;
    //variables
	private JList<String> matchingPlayersList;
	private JPanel centerPane;
	private JScrollPane scrollPane;//holds the JList
	private JTextField nameField;//input field
	
    public static final int ANY_PLAYER = 0;
    public static final int FACTION_ONLY = 1;
    public static final int MERCS_ONLY = 2;
    
	private String toReturn = null;
	private ArrayList<String> possiblePlayers = null;
	
	//constructor
	public PlayerNameDialog(MWClient client, String boxText, int playerType) {
		
		/*
		 * NOTE: variables are final in order to
		 * allow access by caretUpdate()
		 */
		
		//super, and variable saves
		super(client.getMainFrame(), true, "PlayerNameDialog", boxText);//dummy frame as owner
		
		//loop through all players, checking faction, if needed
		Vector<String> factionPlayers = new Vector<String>(1,1);
		Iterator<CUser> i = client.getUsers().iterator();
		if (playerType == FACTION_ONLY) {
			while (i.hasNext()) {
				CUser user = i.next();
                if ( user.isInvis() && user.getUserlevel() > client.getUser(client.getPlayer().getName()).getUserlevel() )
                    continue;
				if (user.getHouse().equalsIgnoreCase(client.getPlayer().getHouse()) && !user.getName().equals(client.getPlayer().getName()))
					factionPlayers.add(user.getName());
			}
		} else if ( playerType == MERCS_ONLY ) {
            while (i.hasNext()) {
                CUser user = (CUser)i.next();
                if ( user.isInvis() && user.getUserlevel() > client.getUser(client.getPlayer().getName()).getUserlevel() )
                    continue;
                if ( user.isMerc())
                    factionPlayers.add(user.getName());
            }
        }
         else {
			while (i.hasNext()) {
				CUser user = (CUser)i.next();
                if ( user.isInvis() && user.getUserlevel() > client.getUser(client.getPlayer().getName()).getUserlevel() )
                    continue;
				factionPlayers.add(user.getName());
			}
		}
		
		//alpha sort the users
		Collections.sort(factionPlayers);
		
		//setup the a list of names to feed into a list
		final String[] playerNames = factionPlayers.toArray(new String[factionPlayers.size()]);
		
		
		//construct the faction name list
		matchingPlayersList = new JList<String>(playerNames);
		matchingPlayersList.setVisibleRowCount(10);
		matchingPlayersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		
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
							matchingPlayersList.setListData(playerNames);
							return;
						}
						
						possiblePlayers = new ArrayList<String>();
						text = text.toLowerCase();
						
						int until = playerNames.length;
						for (int i = 0; i < until; i++) {
							String currPlayer = (String)playerNames[i];
							if (currPlayer.toLowerCase().indexOf(text) != -1)
								possiblePlayers.add(currPlayer);
						}
						
						matchingPlayersList.setListData(possiblePlayers.toArray(new String[possiblePlayers.size()]));
						
						/*
						 * Try to select a player with a STARTING string which matched
						 * the seach index. If none is available, use the first faction.
						 * 
						 * Hacky, but functional. @urgru 5.2.05
						 */
						boolean shouldContinue = true;
						int element = 0;
						Iterator<String> it = possiblePlayers.iterator();
						while (it.hasNext() && shouldContinue) {
							String name = it.next();
							if (name.toLowerCase().startsWith(text)) {
								matchingPlayersList.setSelectedIndex(element);
								shouldContinue = false;
							}
							element++;
						}
						
						//looped through without finding a starting match. set 0.
						if (shouldContinue) {
							matchingPlayersList.setSelectedIndex(0);
						}
						
					}
				}.start();
			}
		});
		
		//put the list in a scroll pane
		scrollPane = new JScrollPane(matchingPlayersList);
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

    /** The list selection, or the typed text; the only match if just one is left. */
    private String chosenPlayer() {
        String selectedPlayer = matchingPlayersList.getSelectedValue();
        if (selectedPlayer == null) {
            selectedPlayer = nameField.getText();
        }
        if (matchingPlayersList.getModel().getSize() == 1) {
            selectedPlayer = matchingPlayersList.getModel().getElementAt(0);
        }
        return selectedPlayer;
    }

    @Override
    protected boolean isOkAllowed() {
        String selectedPlayer = chosenPlayer();
        return (selectedPlayer != null) && !selectedPlayer.equals("");
    }

    @Override
    protected void okAction() {
        setPlayerName(chosenPlayer());
    }
	
	private void setPlayerName(String name){
		this.toReturn = name;
	}
	
	public String getPlayerName(){
		return this.toReturn;
	}
}
