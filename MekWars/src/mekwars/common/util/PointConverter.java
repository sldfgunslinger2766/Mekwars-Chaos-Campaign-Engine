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

package mekwars.common.util;

import java.awt.Point;

import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.MarshallingContext;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;

/**
 * XStream converter for {@link Point}. Java 17+ does not open java.awt to reflection, so XStream's
 * reflection converter can no longer handle it. Writes the same {@code <x>}/{@code <y>} elements the
 * reflection converter used to, so existing files (for example the client's mapconf.xml) still load.
 */
public class PointConverter implements Converter {

    @Override
    public boolean canConvert(Class type) {
        return Point.class.equals(type);
    }

    @Override
    public void marshal(Object source, HierarchicalStreamWriter writer, MarshallingContext context) {
        Point point = (Point) source;
        writer.startNode("x");
        writer.setValue(Integer.toString(point.x));
        writer.endNode();
        writer.startNode("y");
        writer.setValue(Integer.toString(point.y));
        writer.endNode();
    }

    @Override
    public Object unmarshal(HierarchicalStreamReader reader, UnmarshallingContext context) {
        Point point = new Point();
        while (reader.hasMoreChildren()) {
            reader.moveDown();
            String value = reader.getValue().trim();
            if ("x".equals(reader.getNodeName())) {
                point.x = Integer.parseInt(value);
            } else if ("y".equals(reader.getNodeName())) {
                point.y = Integer.parseInt(value);
            }
            reader.moveUp();
        }
        return point;
    }
}
