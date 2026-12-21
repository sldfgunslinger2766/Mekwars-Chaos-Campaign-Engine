/*
 * MekWars - Copyright (C) 2004-2026
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; either version 2 of the License, or (at your option)
 * any later version.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License
 * for more details.
 */

package mekwars.server.campaign.autoresolve;

public class BattleReport {

	private StringBuilder report = new StringBuilder();
	
	
	public void addMovementEvent(VirtualUnit unit, String text){
		report.append("M: " + text);
	}
	
	public void addFireEvent(VirtualUnit unit, String text){
		report.append("F: " + text);
	}

	public StringBuilder getReport() {
		return report;
	}

	public void addTargetEvent(VirtualUnit unit, VirtualUnit target) {
		report.append("T: " + unit.getUnit().getSmallDescription() + " has targeted " + target.getUnit().getSmallDescription() + "<br>");
	}
	
	
	
}
