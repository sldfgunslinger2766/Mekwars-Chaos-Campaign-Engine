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

import megamek.logging.MMLogger;
import mekwars.common.util.MekSummaryLookup;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.TreeSet;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import mekwars.client.MWClient;
import mekwars.client.gui.panels.MWUnitDisplay;
import mekwars.common.House;
import mekwars.common.Unit;
import megamek.client.ui.dialogs.unitDisplay.UnitDisplayPanel;
import megamek.common.units.Entity;
import megamek.common.loaders.MekFileParser;
import megamek.common.loaders.MekSummary;
import megamek.common.loaders.MekSummaryCache;
import megamek.common.loaders.EntityLoadingException;

/**
 * A JPanel containing a JTable representing a BuildTable
 * @author Spork
 *
 */
public class TablePanel extends JPanel implements ActionListener {
    private static final MMLogger LOGGER = MMLogger.create(TablePanel.class);

	
	private static final long serialVersionUID = 1348587767892438630L;
	private SelectorPanel selector;
	private BuildTableViewer viewer;
	private MWClient client;
	
	private HashMap<String, BuildTable> tables = new HashMap<String, BuildTable>();
	
	private JPanel displayPanel = new JPanel();
	
	/**
	 * Build a TablePanel containing a JTable representing a BuildTable
	 * @param v the BuildTableViewer itself
	 * @param s the SelectorPanel containing the faction/type/weight JCombos
	 * @param c the client
	 */
	public TablePanel(BuildTableViewer v, SelectorPanel s, MWClient c) {
		viewer = v;
		selector = s;
		client = c;
		selector.addActionListener(this);
		//this.setBorder(BorderFactory.createLineBorder(Color.black));
				
		prepTables();
		add(displayPanel);
		selector.setDefaultSelectedFaction(client.getPlayer().getHouse());
	}

	/**
	 * The Selector changed, so display the new table
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		String tableToDisplay = selector.getSelectionString();
		BuildTable bt = tables.get(tableToDisplay);
		
		remove(displayPanel);
		
		displayPanel = new JPanel();
		//displayPanel.setLayout(new BorderLayout());
		Component table = bt.getTable();
		if(table instanceof JTable) {
			//displayPanel.add(((JTable)table).getTableHeader(), BorderLayout.NORTH);
			table.addMouseListener(new MouseAdapter() {
				public void mouseClicked(MouseEvent e) {
					if (e.getClickCount() == 2) {
						JTable target = (JTable) e.getSource();
						int row = target.getSelectedRow();
						String unit = (String) target.getValueAt(row, 1);
						actOnCell(unit);
					}
				}
			});
			JScrollPane pane = new JScrollPane(table);
			pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
			displayPanel.add(pane);
		} else {
			displayPanel.add(bt.getTable(),BorderLayout.CENTER);			
		}

		
		add(displayPanel);
		this.revalidate();
		viewer.refresh();
	}
	
	/**
	 * Get the tables ready.  This currently does not handle anything that does not contain a 
	 * faction name.  For instance, on MMNet, we have a table called Contest_Light.txt.  That's
	 * a valid table, but the viewer will not currently display it.  On the to-do list
	 */
	private void prepTables() {
		//TODO: Make the viewer deal with non-faction tables
		TreeSet<String> factionNamesOrdered = new TreeSet<String>();
		Iterator<House> i = client.getData().getAllHouses().iterator();
        while (i.hasNext()) {
            House house = i.next();

            if (house.getId() > -1) {
                factionNamesOrdered.add(house.getName());
            }
        }
        LinkedHashSet<String> factionNames = new LinkedHashSet<String>(factionNamesOrdered);
        factionNames.add("Common");
        
        Iterator<String> iterator = factionNames.iterator();
        while(iterator.hasNext()) {
        	String factionName = iterator.next();
        	for(int unitWeight = Unit.LIGHT; unitWeight <= Unit.ASSAULT; unitWeight++) {
        		for(int unitType = Unit.MEK; unitType <= Unit.MAXBUILD; unitType++) {
        			BuildTable bt = new BuildTable();
        			
        			//Build the file name
        			StringBuilder sb = new StringBuilder();
        			sb.append(factionName);
        			sb.append("_");
        			sb.append(Unit.getWeightClassDesc(unitWeight));
        			if(unitType != Unit.MEK) {
        				sb.append(Unit.getTypeClassDesc(unitType));
        			}
        			sb.append(".txt");
        			
        			bt.setName(sb.toString());
        			bt.loadTable();
        			tables.put(bt.getName(), bt);
        		}
        	}
        }   
	}
	
	/**
	 * The user double-clicked a cell. Either display the selected table or the selected unit
	 * @param cellContents A string indicating either a table or a unit
	 */
	private void actOnCell(String cellContents) {
		Entity entity;
		
		if(cellContents.indexOf('.') == -1) {
			// Table
			selector.setSelectedFaction(cellContents);
		} else {
			// Unit
			// Show a unit dialog
			String fileName = cellContents.trim();
			fileName = fileName.substring(0, fileName.length() - 4);
			
			MekSummary ms = MekSummaryLookup.find(fileName);
			try {
				entity = new MekFileParser(ms.getSourceFile(), ms.getEntryName()).getEntity();
				
                JFrame infoWindow = new JFrame();
                UnitDisplayPanel unitdisplay = new MWUnitDisplay(null, client);
                entity.loadAllWeapons();
                infoWindow.getContentPane().add(unitdisplay);
                infoWindow.setSize(300, 400);
                infoWindow.setResizable(false);
                infoWindow.setTitle(entity.getModel());
                infoWindow.setLocationRelativeTo(null);
                infoWindow.setVisible(true);
                unitdisplay.displayEntity(entity);
				
			} catch (EntityLoadingException e) {
				LOGGER.error("", e);
			}
		}
	}
}
