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

package mekwars.client.gui.utilities;

import mekwars.client.gui.panels.CHSPanel;
import mekwars.client.gui.panels.InnerStellarMap;

import megamek.logging.MMLogger;
import java.util.StringTokenizer;

import javax.swing.JEditorPane;
import javax.swing.JOptionPane;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLFrameHyperlinkEvent;

import mekwars.client.MWClient;
import mekwars.common.Planet;

public class MMNetHyperLinkListener implements HyperlinkListener {
    private static final MMLogger LOGGER = MMLogger.create(MMNetHyperLinkListener.class);

	
	MWClient mwclient;
	protected boolean isHovering = false;
	protected String Tooltip = null;
	protected CHSPanel HSPanel = null;
	
	/*
	 * Construct which takes only MWClient
	 * is used for chat tabs.
	 * 
	 * Construct which takes CHSPanel is
	 * used exclusively within that panel.
	 */
	public MMNetHyperLinkListener(MWClient f) {
		mwclient = f;
	}
	
	public MMNetHyperLinkListener(MWClient f, CHSPanel p) {
		mwclient = f;
		HSPanel = p;
	}
	
	public boolean isHoveringOverHyperlink() {
		return isHovering;
	}
	
	/**
	 * Gets the URL being hovered over.
	 *
	 * @return   The URL value if mouse is currently hovering over a URL, or
	 * <code>null</code> if not currently hovering over a URL
	 */
	public String getTooltip() {
		return Tooltip;
	}
	
	public void hyperlinkUpdate(HyperlinkEvent e) {
		if (e.getEventType() == HyperlinkEvent.EventType.ENTERED) {
			isHovering = true;
			try
			{
				Tooltip = (String)e.getSourceElement().getAttributes().getAttribute(HTML.getAttributeKey("alt"));
				LOGGER.info(Tooltip);
				if (HSPanel != null)
					HSPanel.setInfoText(Tooltip);
			}
			catch (Exception ex)
			{
				LOGGER.error("", ex);
			}
			//MWLogger.infoLog("hyperlinkUpdate fired");
			//MWLogger.infoLog("     entered->");
		}
		else if (e.getEventType() == HyperlinkEvent.EventType.EXITED) {
			isHovering = false;
			if (HSPanel != null)
				HSPanel.setInfoText("");
			Tooltip = null;
			//MWLogger.infoLog("     <-exited");
		}
		
		
		if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
			JEditorPane pane = (JEditorPane) e.getSource();
			if (e instanceof HTMLFrameHyperlinkEvent) {
				HTMLFrameHyperlinkEvent  evt = (HTMLFrameHyperlinkEvent)e;
				HTMLDocument doc = (HTMLDocument)pane.getDocument();
				doc.processHTMLFrameHyperlinkEvent(evt);
			} else {
				try {
					
					if (e.getDescription().startsWith("MEKWARS"))
					{
						String command = e.getDescription();
						command = command.substring(7);
						mwclient.sendChat(command);
					}else if (e.getDescription().startsWith("MEKMAIL")) {
						String command = e.getDescription();
						command = command.substring(7);
						StringTokenizer commandStr = new StringTokenizer(command,"*");
						command = commandStr.nextToken() +", "+commandStr.nextToken(); 
						LOGGER.error("Command "+command);	
						mwclient.sendChat("/mail "+command);
					}
					else if (e.getDescription().startsWith("MEKINFO")) {
						String command = e.getDescription();
						command = command.substring(7);
						StringTokenizer ST = new StringTokenizer(command,"#");
						String filename = ST.nextToken().replace("%22", "\"");
						int BV = Integer.parseInt(ST.nextToken());
						int gunnery = Integer.parseInt(ST.nextToken());
						int piloting = Integer.parseInt(ST.nextToken());
                        String battleDamage = "";
                        if ( ST.hasMoreTokens() )
                            battleDamage = ST.nextToken();
						mwclient.getMainFrame().getMainPanel().getHSPanel().showInfoWindow(filename, BV, gunnery, piloting, battleDamage);
					}
                    else if (e.getDescription().startsWith("MWUSERP")) {
						String command = e.getDescription();
						command = command.substring(7);
						mwclient.rewardPointsDialog();
					}
                    else if (e.getDescription().startsWith("MWREG")) {
						String command = e.getDescription();
						command = command.substring(5);
						mwclient.getMainFrame().jMenuFileRegister_actionPerformed();
					}
					else if (e.getDescription().startsWith("JUMPTOPLANET")) {
						String command = e.getDescription();
						command = command.substring(12);
						StringTokenizer ST = new StringTokenizer(command,"#");
						String planetName = ST.nextToken();
						
						//fetch the map
						InnerStellarMap map = mwclient.getMainFrame().getMainPanel().getMapPanel().getMap();
						
						//get the planet
						Planet currPlanet = mwclient.getData().getPlanetByName(planetName);
						
						if (currPlanet != null) {
							map.setSelectedPlanet(currPlanet);
							map.activate(currPlanet, true);
							map.saveMapSelection(currPlanet);
							
							/*
							 * If the map is visible and we're supposed to jump to it, get the
							 * main panel and call .selectMapTab(). selectMap will check where
							 * the map is (top or bottom) and send the correct tab to the front.
							 */
							if (mwclient.getConfig().isParam("MAPTABONCLICK") && mwclient.getConfig().isParam("MAPTABVISIBLE"))
								mwclient.getMainFrame().getMainPanel().selectMapTab();
						}
					}
					
					else if (e.getDescription().startsWith("MWDEFECTDLG")){
						String command = e.getDescription();
						command = command.substring(11);//strip command code
						
						//open a warning dialog
						Object[] options = { " Defect ", " Cancel " };
						int confirmed = JOptionPane.showOptionDialog(mwclient.getMainFrame(),"Are you SURE you want to defect?",
					                        "Defection Confirmation", JOptionPane.DEFAULT_OPTION,
					                        JOptionPane.WARNING_MESSAGE, null, options, options[1]);

						//if confirmed, send CONFIRM command
						if (confirmed == JOptionPane.OK_OPTION)
							mwclient.sendChat(command);
					}
					
					else if (e.getDescription().startsWith("MWSOLDEFECT")) {
						mwclient.getMainFrame().jMenuCommanderDefect_actionPerformed();
					}
					
                    else if (e.getDescription().startsWith("REMOVEQUEUEDWORKORDER")){
                        String command = e.getDescription();
                        StringTokenizer ST = new StringTokenizer(command,"|");
                        ST.nextToken();//strip command code
                        int tech=Integer.parseInt(ST.nextToken());
                        String position=ST.nextToken();
                        
                        mwclient.getRMT().removeWorkOrder(tech,position);
                        
                    }
                    else if (e.getDescription().startsWith("REMOVESALVAGEQUEUEDWORKORDER")){
                        String command = e.getDescription();
                        StringTokenizer ST = new StringTokenizer(command,"|");
                        ST.nextToken();//strip command code
                        int tech=Integer.parseInt(ST.nextToken());
                        String position=ST.nextToken();
                        
                        mwclient.getSMT().removeWorkOrder(tech,position);
                        
                    }
					else {
						Browser.displayURL(e.getURL().toExternalForm());
					}
				}
				catch (Throwable t) {
					LOGGER.error((Exception)t);
				}
			}
		}
	}
}
