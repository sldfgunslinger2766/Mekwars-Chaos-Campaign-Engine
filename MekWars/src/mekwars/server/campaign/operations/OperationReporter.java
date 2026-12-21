	/*
	 * MekWars - Copyright (C) 2008 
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

package mekwars.server.campaign.operations;

import megamek.logging.MMLogger;
import mekwars.common.util.AuditLog;
import java.util.Iterator;
import java.util.TreeMap;
import java.util.Vector;

import mekwars.common.CampaignData;
import mekwars.common.Unit;
import megamek.common.interfaces.IEntityRemovalConditions;
import mekwars.server.campaign.CampaignMain;
import mekwars.server.campaign.SArmy;
import mekwars.server.campaign.SPlayer;
import mekwars.server.campaign.SUnit;

public class OperationReporter {
    private static final MMLogger LOGGER = MMLogger.create(OperationReporter.class);


	private OperationReportEntry opData = new OperationReportEntry();
	private Vector<String> winnerSet = new Vector<String>();
	private Vector<String> loserSet = new Vector<String>();
	
	private TreeMap<Integer, String> attackerUnits = new TreeMap<Integer, String>();
	private TreeMap<Integer, String> defenderUnits = new TreeMap<Integer, String>();
	private TreeMap<String, String> attackerMap = new TreeMap<String, String>();
	private TreeMap<String, String> defenderMap = new TreeMap<String, String>();
	
	private void setWinners(TreeMap<String, SPlayer> winners) {
		
		for(String winner : winners.keySet()) {
			winnerSet.add(winner);
		}
		Iterator<String> it = winnerSet.iterator();
		int count = 0;
		StringBuilder wNames = new StringBuilder();
		
		while(it.hasNext()) {
			if (count > 0)
				wNames.append(", ");
			String name = it.next();
			
			if (name.equalsIgnoreCase("Draw") ) {
			    wNames.append("Draw");
			} else {
				try {
					wNames.append(winners.get(name).getName());
				} catch (Exception e) {
					if (wNames==null) {
						LOGGER.debug("wNames is null");
					} else if (winners == null) {
						LOGGER.debug("winners is null");
					} else {
						LOGGER.debug("Winners must have returned a null object");
						LOGGER.debug("looking for: " + name);
						LOGGER.debug("size: " + winners.size());
						LOGGER.debug("conents: " + winners.keySet().toString());
					}
				}
			}
			count++;
		}
		opData.setWinnerName(wNames.toString());
	}
	
	private void setLosers(TreeMap<String, SPlayer> losers) {
		for (String loser : losers.keySet())
			loserSet.add(loser);
		Iterator<String> it = loserSet.iterator();
		int count = 0;
		StringBuilder lNames = new StringBuilder();
		
		while(it.hasNext()) {
			if (count > 0)
				lNames.append(", ");
			lNames.append(losers.get(it.next()).getName());
			count++;
		}
		opData.setLoserName(lNames.toString());
	}
	
	public void setWinnersAndLosers(TreeMap<String, SPlayer> winners, TreeMap<String, SPlayer> losers) {
		setWinners(winners);
		setLosers(losers);
	}
	
	public void setPlanetInfo(String pName, String tName, String thName) {
		opData.setPlanetInfo(pName, tName, thName);
	}
	
	public void setAttackerStartBV(int BV) {
		opData.setBV(true, true, BV);
	}
	
	public void setDefenderStartBV(int BV) {
		opData.setBV(false, true, BV);
	}
	
	public void setAttackerEndBV(int BV) {
		opData.setBV(true, false, BV);
	}
	
	public void setDefenderEndBV(int BV) {
		opData.setBV(false, false, BV);
	}
	
	public void commit() {
		opData.setEndTime(System.currentTimeMillis());
				
		AuditLog.results("Operation Finished: ");
		AuditLog.results("  OpType: " + opData.getOpType());
		AuditLog.results("  Planet: " + opData.getPlanet() + ", Terrain: " + opData.getTerrain() + ", Theme: " + opData.getTheme());
		AuditLog.results("  Attacker(s): " + opData.getAttackers() + " (" + opData.getAttackerSize() + " units)  --  Defender(s): " + opData.getDefenders() + " (" + opData.getDefenderSize() + " units)");
		AuditLog.results("  BVs: Attacker: " + opData.getAttackerStartBV() + " / " + opData.getAttackerEndBV() + "  --  Defender: " + opData.getDefenderStartBV() + " / " + opData.getDefenderEndBV());
		AuditLog.results("  Attacker Won: " + Boolean.toString(opData.attackerIsWinner()));
		AuditLog.results("  Winner(s): " + opData.getWinners() + "  --  Loser(s): " + opData.getLosers());
		AuditLog.results("  Game Length: " + opData.getHumanReadableGameLength());
	}
	
	public void closeOperation(boolean draw, boolean attackerWon) {
		opData.setDrawGame(draw);
		opData.setAttackerWon(attackerWon);
		
	}
	
	public void setUpOperation(String operationName, String planetName, String terrainName, String themeName) {
         setPlanetInfo(planetName, terrainName, themeName);
         opData.setOpType(operationName);
         opData.setStartTime(System.currentTimeMillis());
	}
	
	public void addAttacker(String playerName, int armyID) {
		attackerMap.put(playerName, CampaignMain.cm.getPlayer(playerName).getHouseFightingFor().getName());
		String playerString = playerName + " (" + attackerMap.get(playerName) + ")"; 
		SArmy army = CampaignMain.cm.getPlayer(playerName).getArmy(armyID);
		if(army != null) {
			opData.addStartingBV(true, army.getBV());
			addArmy(true, army);
			String s = opData.getAttackers();
			if(s.length() == 0)
				opData.setAttackerName(playerString);
			else
				opData.setAttackerName(s + ", " + playerString);
		}
	}
	
	public void addDefender(String playerName, int armyID) {
		defenderMap.put(playerName, CampaignMain.cm.getPlayer(playerName).getHouseFightingFor().getName());
		String playerString = playerName + " (" + defenderMap.get(playerName) + ")"; 
		SArmy army = CampaignMain.cm.getPlayer(playerName).getArmy(armyID);
		if(army != null) {
			opData.addStartingBV(false, army.getBV());
			addArmy(false, army);
			String s = opData.getDefenders();
			if(s.length() == 0)
				opData.setDefenderName(playerString);
			else
				opData.setDefenderName(s + ", " + playerString);
		}
	}
		
	public void addArmy(boolean attackerArmy, SArmy army) {
		// Keep a list of units for each side
		int numUnits = army.getAmountOfUnits();
		if(attackerArmy)
			opData.setAttackerSize(numUnits);
		else
			opData.setDefenderSize(numUnits);
		
		for(Unit currU : army.getUnits()) {
			int ID = currU.getId();
			String model = ((SUnit)currU).getModelName();
			if(attackerArmy)
				attackerUnits.put(ID, model);
			else
				defenderUnits.put(ID, model);
		}
	}
	
	public void addEndingUnit(SUnit unit, int removalReason) {
		if(removalReason == IEntityRemovalConditions.REMOVE_DEVASTATED || removalReason == IEntityRemovalConditions.REMOVE_PUSHED || removalReason == IEntityRemovalConditions.REMOVE_EJECTED || removalReason == IEntityRemovalConditions.REMOVE_NEVER_JOINED) {
			// Nothing to do here, as the unit doesn't count for BV
			return;
		}
		// The unit is still part of an army.  Add it's current BV to the ending BVs
		addEndingBV(unit.getId(), unit.calcBV());
	}

	private void addEndingBV(int unitID, int BV) {
		// First, figure if it's an attacking or defending unit
		if(attackerUnits.containsKey(unitID))
			opData.addEndingBV(true, BV);
		else if(defenderUnits.containsKey(unitID))
			opData.addEndingBV(false, BV);
	}
	
	public OperationReporter () {

	}
}
