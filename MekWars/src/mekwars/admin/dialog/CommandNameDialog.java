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

package mekwars.admin.dialog;

import java.awt.Container;
import mekwars.client.gui.baseComponents.MWAbstractButtonDialog;

//awt imports
import java.util.ArrayList;
import java.util.Collection;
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
import mekwars.common.util.SpringLayoutHelper;
//util imports
//swing imports
//mekwars imports

/*
 * Base dialog, derived from MMNET's SearchHouseListener, allows players
 * to search for commands using partial strings. Eventually, I'd like to
 * expand this to allow searching in other modes (selectable via combo box),
 * like "Active Operations" and "Contested Worlds," w/ appropriate fields
 * for selection input.
 * 
 * @urgru 5.2.05
 * used code that urgru started to make cookie cut dialog boxes for command
 * and planets for commands requiring that input.
 *  
 * @Torren 5.6.05
 * 
 * Created to list all of the Commands for the SO's
 * 
 * @Torren 11.8.05
 */

public class CommandNameDialog extends MWAbstractButtonDialog {

	/**
     * 
     */
    private static final long serialVersionUID = -1024120117465498506L;
    //variables
	private final Collection<String> commands;
	private final TreeSet<String> CommandNames;
    
	private JList<String> matchingCommandList;
    
	private JPanel centerPane;
	private JScrollPane scrollPane;//holds the JList
	private JTextField nameField;//input field

	private String commandName = null;
    private int accessLevel = 0;
	
	//constructor
	public CommandNameDialog(MWClient mwclient, String boxText) {
		
		/*
		 * NOTE: variables are final in order to
		 * allow access by caretUpdate()
		 */
        
		//super, and variable saves
		super(mwclient.getMainFrame(), true, "CommandNameDialog", boxText);//dummy frame as owner
        loadCommands(mwclient);
        accessLevel = mwclient.getUser(mwclient.getPlayer().getName()).getUserlevel();
        commands = mwclient.getData().getCommandTable().keySet();
  		//setup the a list of names to feed into a list
        CommandNames = new TreeSet<String>();//tree to alpha sort
		for (String command : commands ){
            
			if ( command.equalsIgnoreCase("SendClientDataCommand") )
				continue;
            if ( accessLevel >= mwclient.getData().getCommandTable().get(command) )
                CommandNames.add(command.substring(0,1)+command.substring(1).toLowerCase());
            
        }
		final String[] allCommandNames = CommandNames.toArray(new String[CommandNames.size()]);

		//construct the command name list
        matchingCommandList = new JList<String>(allCommandNames);
        matchingCommandList.setVisibleRowCount(10);
        matchingCommandList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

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
                            matchingCommandList.setListData(allCommandNames);
							return;
						}
						ArrayList<String> possibleCommands = new ArrayList<String>();
						text = text.toLowerCase();
						for (String curCommand : commands ) {
							if (curCommand.toLowerCase().indexOf(text) != -1)
								possibleCommands.add(curCommand.substring(0,1)+curCommand.substring(1).toLowerCase());
						}
						matchingCommandList.setListData(possibleCommands.toArray(new String[possibleCommands.size()]));
						
						/*
						 * Try to select a command with a STARTING string which matched
						 * the seach index. If none is available, use the first command.
						 * 
						 * Hacky, but functional. @urgru 5.2.05
						 */
						boolean shouldContinue = true;
						int element = 0;
						for (String name : possibleCommands) {
							if (name.toLowerCase().startsWith(text)) {
								matchingCommandList.setSelectedIndex(element);
								shouldContinue = false;
								break;
							}
							element++;
						}
                       // MWLogger.errLog("7");

						//looped through without finding a starting match. set 0.
						if (shouldContinue) {
							matchingCommandList.setSelectedIndex(0);
						}
						
					}
				}.start();
			}
		});

		//put the list in a scroll pane
		scrollPane = new JScrollPane(matchingCommandList);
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

    private String typedOrSelectedCommand() {
        String selectedCommand = matchingCommandList.getSelectedValue();
        if (selectedCommand == null) {
            selectedCommand = nameField.getText();
        }
        return selectedCommand;
    }

    @Override
    protected boolean isOkAllowed() {
        String selectedCommand = typedOrSelectedCommand();
        return (selectedCommand != null) && !selectedCommand.equals("");
    }

    @Override
    protected void okAction() {
        String selectedCommand = typedOrSelectedCommand();
        if (matchingCommandList.getModel().getSize() == 1) {
            selectedCommand = matchingCommandList.getModel().getElementAt(0);
        }
        for (String commandName : commands) {
            if (selectedCommand.equalsIgnoreCase(commandName)) {
                setCommandName(commandName);
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "Unknown Command");
    }

	private void setCommandName(String name){
	    this.commandName = name.substring(0,1)+name.toLowerCase().substring(1);
	}
	
	public String getCommandName(){
	    return this.commandName;
	}
    
    private void loadCommands(MWClient mwclient){
        mwclient.loadServerCommmands();
    }
}
