/*
 * MekWars - Copyright (C) 2008 
 * 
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
 * @author jtighe
 * 
 * Allows for the reading of a StringTokenizer Token and for easy to use Error Trapping
 */

package mekwars.common.util;

import java.util.StringTokenizer;

public class TokenReader{
    
    public static String readString(StringTokenizer st){
        try{
            return st.nextToken().trim();
        }catch(Exception ex){
            //MWLogger.errLog(ex);
            return "-1";
        }
    }

    public static int readInt(StringTokenizer st){
        try{
            return Integer.parseInt(st.nextToken());
        }catch(Exception ex){
            //MWLogger.errLog(ex);
            return -1;
        }
    }
    
    public static long readLong(StringTokenizer st){
        try{
            return Long.parseLong(st.nextToken());
        }catch(Exception ex){
            //MWLogger.errLog(ex);
            return -1;
        }
    }
    
    public static float readFloat(StringTokenizer st){
        try{
            return Float.parseFloat(st.nextToken());
        }catch(Exception ex){
            //MWLogger.errLog(ex);
            return -1;
        }
    }
    
    public static double readDouble(StringTokenizer st){
        try{
            return Double.parseDouble(st.nextToken());
        }catch(Exception ex){
            //MWLogger.errLog(ex);
            return -1;
        }
    }
    
    public static Boolean readBoolean(StringTokenizer st){
        try{
            return Boolean.parseBoolean(st.nextToken());
        }catch(Exception ex){
            //MWLogger.errLog(ex);
            return false;
        }
    }
    
}