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

package mekwars.server.campaign.autoresolve;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import mekwars.common.GameInterface;
import megamek.common.units.Entity;

public class Battlefield implements GameInterface {
	
	private Hashtable<VirtualUnit, Hashtable<VirtualUnit, Integer>> distance = new Hashtable<VirtualUnit, Hashtable<VirtualUnit, Integer>>(); 
	private List<VirtualUnit> attackers;
	private List<VirtualUnit> defenders;
	private List<VirtualUnit> allUnits;
	private BattleReport battleReport;
	
	private int startingBVAttacker = 0;
	private int startingBVDefender = 0;
	
	private List<String> winners = new ArrayList<String>();
	
	public Battlefield(List<VirtualUnit> attackers,	List<VirtualUnit> defenders, BattleReport battleReport) {
		this.attackers = attackers;
		for (VirtualUnit unit: attackers){
			startingBVAttacker += unit.getUnit().getBV();
		}
		this.defenders = defenders;
		for (VirtualUnit unit: defenders){
			startingBVDefender += unit.getUnit().getBV();
		}
		this.battleReport = battleReport;
		allUnits = new ArrayList<VirtualUnit>();
		allUnits.addAll(attackers);
		allUnits.addAll(defenders);
	}
	
	public int getDistance(VirtualUnit a, VirtualUnit b){
		return distance.get(a).get(b);
	}
	
	public void setDistance(VirtualUnit a, VirtualUnit b, int newDistance){
		//Do it in both ways, so we don't have to care..
		fillDistance(a, b, newDistance);
		fillDistance(b, a, newDistance);
	}
	
	private void fillDistance(VirtualUnit a, VirtualUnit b, int newDistance){
		Hashtable<VirtualUnit, Integer> dist = distance.get(a);
		if (dist == null){
			dist = new Hashtable<VirtualUnit, Integer>();
			distance.put(a, dist);
		}
		dist.put(b, newDistance);
	}

	public List<VirtualUnit> getAttackers() {
		return attackers;
	}

	public List<VirtualUnit> getDefenders() {
		return defenders;
	}

	public List<VirtualUnit> getAllUnits() {
		return allUnits;
	}

	public BattleReport getBattleReport() {
		return battleReport;
	}

	
	public List<String> getWinners() {
		return winners;
	}

	
	public boolean hasWinner() {
		return true; //For now there is no draw..
	}

	
	public Enumeration<Entity> getDevastatedEntities() {
		//For now there is no way to retreat
		return new Vector<Entity>().elements();
	}

	
	public Enumeration<Entity> getGraveyardEntities() {
		//For now there is no way to retreat
		return new Vector<Entity>().elements();
	}

	
	public Iterator<Entity> getEntities() {
		Vector<Entity> result = new Vector<Entity>();
		for (VirtualUnit unit: getAllUnits()){
			result.add(unit.getUnit().getEntity());
		}
		return result.iterator();
	}

	
	public Enumeration<Entity> getRetreatedEntities() {
		//For now there is no way to retreat
		return new Vector<Entity>().elements();
	}
	
	protected void addWinner(String winnerName){
		winners.add(winnerName);
	}

	public int getStartingBVAttacker() {
		return startingBVAttacker;
	}

	public void setStartingBVAttacker(int startingBVAttacker) {
		this.startingBVAttacker = startingBVAttacker;
	}

	public int getStartingBVDefender() {
		return startingBVDefender;
	}

	public void setStartingBVDefender(int startingBVDefender) {
		this.startingBVDefender = startingBVDefender;
	}
	
	
	
	
}
