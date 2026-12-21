/*
 * MekWars - Copyright (C) 2005 
 * 
 * Original author - nmorris (urgru@users.sourceforge.net)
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

/**
 * @author Torren (Jason Tighe)
 * 
 * Seperate app to create operations from. This files will then have
 * to be loaded to the server.
 * 
 */
package mekwars.operationsEditor;


import mekwars.operationsEditor.dialog.OperationsDialog;

public class MainOperations{

    //Main-Method
    /**
     * main call. Clean and simple 
     */
    public static void main(String[] args) {
        try {
        	new OperationsDialog(null);
        } catch (Exception e) {
        	System.err.println(e);
        }
    }
    
    public static void main(Object o) {
        try {
        	new OperationsDialog(o);
        } catch (Exception e) {
        	System.err.println(e);
        }
    }
}