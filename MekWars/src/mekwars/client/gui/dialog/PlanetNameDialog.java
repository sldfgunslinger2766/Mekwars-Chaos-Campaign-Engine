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
 * part of MegaMekNET's client.gui.actions pacakge as SearchPlanetActionListener.java.
 * See http://www.sourceforge.net/projects/megameknet for more info.
 */

package mekwars.client.gui.dialog;

import java.awt.Container;
import mekwars.client.gui.baseComponents.MWAbstractButtonDialog;

//awt imports
import megamek.logging.MMLogger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.StringTokenizer;
import java.util.TreeMap;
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
import mekwars.common.Planet;
import mekwars.common.util.SpringLayoutHelper;
//util imports
//swing imports
//mekwars imports

/*
 * Base dialog, derived from MMNET's SearchPlanetListener, allows players
 * to search for planets using partial strings. Eventually, I'd like to
 * expand this to allow searching in other modes (selectable via combo box),
 * like "Active Operations" and "Contested Worlds," w/ appropriate fields
 * for selection input.
 * 
 * @urgru 5.2.05
 *
 * used code that urgru started to make cookie cut dialog boxes for faction
 * and planets for commands requiring that input.
 *  
 * @Torren 5.6.05
 */

public class PlanetNameDialog extends MWAbstractButtonDialog {
    private static final MMLogger LOGGER = MMLogger.create(PlanetNameDialog.class);


	/**
     * 
     */
    private static final long serialVersionUID = 3344329118582475184L;
    //variables
	private final TreeSet<String> planetNames;
	private final Collection<Planet> planets;
	
	private JList<String> matchingPlanetsList;
	
	private JPanel centerPane;
	private JScrollPane scrollPane;//holds the JList
	private JTextField nameField;//input field

	private String planetName = null;
	
	//constructor
	public PlanetNameDialog(MWClient mwclient, String boxText, String[] opProps) {
		
		/*
		 * NOTE: variables are final in order to
		 * allow access by caretUpdate()
		 */
		
		//super, and variable saves
		super(mwclient.getMainFrame(), true, "PlanetNameDialog", boxText);//dummy frame as owner
		this.planets = mwclient.getData().getAllPlanets();
		//setup the a list of names to feed into a list
		planetNames = new TreeSet<String>();//tree to alpha sort
		
		/*
		 * Loop thorugh planets. If there is no range info, the menu is
		 * a general planet selection dialog and may ignore any faction
		 * range info or other Operation specific filtering.
		 */
		
		if (opProps == null) { //no filtering needed
			for (Iterator<Planet> it = planets.iterator(); it.hasNext();)
				planetNames.add(it.next().getName());
		} 
		
		else {//we need to filter. ugh.
			
			Iterator<Planet> i = planets.iterator();
			while (i.hasNext()) {
				
				//get the planet
				Planet tp = (Planet)i.next();
				
				//load relevant properties.
				double range = Double.parseDouble(opProps[0]);
				String facInfo = opProps[3];
                String homeInfo = opProps[4];
				int launchOn = Integer.parseInt(opProps[5]);
				int launchFrom = Integer.parseInt(opProps[6]);
				int minOwn = Integer.parseInt(opProps[7]);
				int maxOwn = Integer.parseInt(opProps[8]);
				String legalDefenders = opProps[9];
                String allowPlanetFlags = opProps[10];
                String disallowPlanetFlags = opProps[11];
                //boolean reserveOnly is [12], not used here
                //boolean activeOnly is [13], not used here
				
				//only check for a legal defender limits if necessary
				if (!legalDefenders.equals("allFactions")) {
					
					TreeMap<String, Object> legalDefTree = new TreeMap<String, Object>();
					StringTokenizer legalDefTokenizer = new StringTokenizer(legalDefenders, "$");
					while (legalDefTokenizer.hasMoreTokens())
						legalDefTree.put(legalDefTokenizer.nextToken(),null);
					
					Iterator<House> houseIt = tp.getInfluence().getHouses().iterator();
					boolean foundDefender = false;
					while (houseIt.hasNext() && !foundDefender) {
						House currH = houseIt.next();
						if (legalDefTree.containsKey(currH.getName()))
							foundDefender = true;
					}
					
					if (!foundDefender)
						continue;
				}
				
				//see if we even want to check this world ...
				if (facInfo.equals("none") && tp.getFactoryCount() > 0)
					continue;
				else if (facInfo.equals("only") && tp.getFactoryCount() < 1)
					continue;
				
                if ( tp.isHomeWorld() && homeInfo.equals("none"))
                    continue;
                else if ( !tp.isHomeWorld() && homeInfo.equals("only") )
                    continue;
                
                //save our player's house ID, since we'll be using it frequently.
				int houseID = mwclient.getPlayer().getMyHouse().getId();
				
                double tpOwned = (double)100 * ((double)tp.getInfluence().getInfluence(houseID) / (double)tp.getConquestPoints()); 
				//check the ownership requirements
				if (tpOwned < minOwn)
					continue;
				if ( tpOwned > maxOwn)
					continue;
				
				//check the on-planet launch
				if (tp.getInfluence().getInfluence(houseID) >= launchOn) {
					planetNames.add(tp.getName());
					continue;
				}
				
                //Check for allowed planet flags. the planet most have these flags.
                if ( allowPlanetFlags.length() > 0 ){
                    //MWLogger.errLog(currOpName+" AllowPlanetFlags: "+allowPlanetFlags);
                    boolean allowOp = true;
                    StringTokenizer st = new StringTokenizer(allowPlanetFlags,"^");
                    while ( st.hasMoreTokens() ){
                        String key = st.nextToken();
                        
                        if ( key.trim().length() < 1 )
                            continue;
                        if ( !tp.getPlanetFlags().containsKey(key) ){
                            LOGGER.error(tp.getName()+" does not have flag: "+key);
                            allowOp = false;
                            break;
                        }
                    }
                    if ( !allowOp )
                        continue;
                }
                
                //Check for disallowed planet flags. If the planet has one of these flags
                // The planet will not be allowed.
                if ( disallowPlanetFlags.length() > 0){
                    //MWLogger.errLog(currOpName+" DisallowPlanetFlags: "+disallowPlanetFlags);
                    
                    boolean allowOp = true;
                    StringTokenizer st = new StringTokenizer(disallowPlanetFlags,"^");
                    while ( st.hasMoreTokens() ){
                        String key = st.nextToken();
                        
                        if ( key.trim().length() < 1 )
                            continue;
                        if ( tp.getPlanetFlags().containsKey(key)){
                            allowOp = false;
                            break;
                        }
                    }
                    if ( !allowOp )
                        continue;
                }

				//alas, we now devolve into O^2 and check all planets for possible
				//launchpads to the target world. Better to do this client side and
				//verify once on the server than to force the server to repeatedly
				//make this loop, but my skin still crawls. @urgru 10.10.05
				Iterator<Planet> i2 = planets.iterator();
				boolean launchFound = false;
				while (i2.hasNext() && !launchFound) {
					
					Planet lp = (Planet)i2.next();
					
					if (lp.getInfluence().getInfluence(houseID) >= launchFrom) {
						double tdist = lp.getPosition().distanceSq(tp.getPosition());
						if (tdist <= range) {
							launchFound = true;
							planetNames.add(tp.getName());
						}
					}
					
				}//end while(still looking for launchpoints)
			
			}//end while(more planets)
		}//end else(must filter)
         
		//final Object[] allPlanetNames = planetNames.toArray();
		final String[] allPlanetNames = planetNames.toArray(new String[planetNames.size()]);
		
		//construct the planet name list
		matchingPlanetsList = new JList<String>(allPlanetNames);
		matchingPlanetsList.setVisibleRowCount(20);
		matchingPlanetsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		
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
							matchingPlanetsList.setListData(allPlanetNames);
							return;
						}
						ArrayList<String> possiblePlanets = new ArrayList<String>();
						text = text.toLowerCase();
						for (Iterator<String> it = planetNames.iterator(); it.hasNext();) {
							String curPlanet = it.next();
							if (curPlanet.toLowerCase().indexOf(text) != -1)
								possiblePlanets.add(curPlanet);
						}
						matchingPlanetsList.setListData(possiblePlanets.toArray(new String[possiblePlanets.size()]));
						
						/*
						 * Try to select a planet with a STARTING string which matched
						 * the seach index. If none is available, use the first planet.
						 * 
						 * Hacky, but functional. @urgru 5.2.05
						 */
						boolean shouldContinue = true;
						int element = 0;
						Iterator<String> it = possiblePlanets.iterator();
						while (it.hasNext() && shouldContinue) {
							String name = it.next();
							if (name.toLowerCase().startsWith(text)) {
								matchingPlanetsList.setSelectedIndex(element);
								shouldContinue = false;
							}
							element++;
						}
						
						//looped through without finding a starting match. set 0.
						if (shouldContinue) {
							matchingPlanetsList.setSelectedIndex(0);
						}
						
					}
				}.start();
			}
		});
		
		//put the list in a scroll pane
		scrollPane = new JScrollPane(matchingPlanetsList);
		scrollPane.setAlignmentX(LEFT_ALIGNMENT);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		
		centerPane = new JPanel(new SpringLayout());
		centerPane.add(nameField);
		centerPane.add(scrollPane);
		SpringLayoutHelper.setupSpringGrid(centerPane, 2, 1);

		setMinimumDialogSize(300, 300);
		initialize();
       
	}
	
	
    @Override
    protected Container createCenterPane() {
        return centerPane;
    }

    private String typedOrSelectedPlanet() {
        String selectedPlanet = matchingPlanetsList.getSelectedValue();
        if (selectedPlanet == null) {
            selectedPlanet = nameField.getText();
        }
        return selectedPlanet;
    }

    @Override
    protected boolean isOkAllowed() {
        String selectedPlanet = typedOrSelectedPlanet();
        return (selectedPlanet != null) && !selectedPlanet.equals("");
    }

    @Override
    protected void okAction() {
        String selectedPlanet = typedOrSelectedPlanet();
        if (matchingPlanetsList.getModel().getSize() == 1) {
            selectedPlanet = matchingPlanetsList.getModel().getElementAt(0);
        }
        for (Planet planet : planets) {
            if (selectedPlanet.equals(planet.getName())) {
                setPlanetName(planet.getName());
                return;
            }
        }
        setPlanetName(null);
    }

	private void setPlanetName(String name){
	    this.planetName = name;
	}
	
	public String getPlanetName(){
	    return this.planetName;
	}
}
