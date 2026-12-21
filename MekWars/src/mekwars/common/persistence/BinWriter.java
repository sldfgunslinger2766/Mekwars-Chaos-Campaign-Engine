/*
 * MekWars - Copyright (C) 2004 
 * 
 * Derived from MegaMekNET (http://www.sourceforge.net/projects/megameknet)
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

package mekwars.common.persistence;

import java.io.PrintWriter;

import org.mekwars.libpk.converters.HTML;



/**
 * BinWriter is a minimal textual based writer optimized to output as few 
 * characters as possible. To do so, the structure information is silently
 * ignored. So no error handling is provided and invalid data structures will
 * not be detectable by BinReader.
 * 
 * @author Imi (immanuel.scholz@gmx.de)
 */
public class BinWriter{

    /**
     * Output goes here
     */
    private PrintWriter out;
    
    /**
     * Construct a BinWriter.
     * @param out The place to write the output to.
     */
    public BinWriter(PrintWriter out) {
        this.out = out;
    }
    
    /**
     * @see common.persistence.TreeWriter#write(int, java.lang.String)
     */
    public void write(int v, String name) {
        out.println(v);
    }

    /**
     * @see common.persistence.TreeWriter#write(boolean, java.lang.String)
     */
    public void write(boolean v, String name) {
        out.println(v);
    }

    /**
     * @see common.persistence.TreeWriter#write(double, java.lang.String)
     */
    public void write(double v, String name) {
        out.println(v);
    }

    /**
     * @see common.persistence.TreeWriter#write(java.lang.String, java.lang.String)
     */
    public void write(String v, String name) {
        // TODO: This encoding is not safe. If there are <br> in the 
        // string, they will be converted back in BinReader.
        out.println(HTML.cr2br(v));
    }

    /**
     * @see common.persistence.TreeWriter#write(common.persistence.MMNetSerializable, java.lang.String)
     *
    public void write(MMNetSerializable v, String name) {
        v.binOut(this);
    }

    /**
     * @see common.persistence.TreeWriter#write(java.util.Collection, java.lang.String)
     *
    public void write(Collection<?> v, String name) {
        write(v.size(), null);
        for (Object it : v)
            write((MMNetSerializable)it,null);
    }*/

    /**
     * @see common.persistence.TreeWriter#flush()
     */
    public void flush() {
        out.flush();
    }

    /**
     * @see common.persistence.TreeWriter#close()
     */
    public void close() {
        out.close();
    }

    /**
     * Ignored, since no additional structure information is saved anyway...
     */
    public void startDataBlock(String name) {
    }

    /**
     * Ignored, since no additional structure information is saved anyway...
     */
    public void endDataBlock(String name) {
    }
}
