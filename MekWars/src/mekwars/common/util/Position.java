/*
 * MekWars - Copyright (C) 2004
 *
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
 * Original author - helge richter (mcwizard@gmx.de)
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

package mekwars.common.util;

public class Position {
	public double x, y;

	private Integer id;
    private String color;

	public Position(double xpos, double ypos){
		x = xpos;
		y = ypos;
	}

    /**
     *
     * @return
     */
    public String getColor() {
        return color;
    }

    /**
     *
     * @param color
     */
    public void setColor(String color) {

        if (color.startsWith("#")) {
            this.color = color;
        } else {
            this.color = "#" + color;
        }

    }

    /**
     * @return Integer
     */
	public Integer getId() {
		return id;
	}

	/**
	 * @param id The id to set.
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	public double getX() {
		return x;
	}

	/**
	 * @param x The x to set.
	 */
	public void setX(double x) {
		this.x = x;
	}

	public double getY() {
		return y;
	}

	/**
	 * @param y The y to set.
	 */
	public void setY(double y) {
		this.y = y;
	}

	public double distanceSq(double xpos, double ypos){
		return Math.sqrt(Math.pow(x - xpos,2) + Math.pow(y - ypos,2));
	}

	public double distanceSq(Position p){
		return distanceSq(p.x, p.y);
	}
}