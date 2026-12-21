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

package mekwars.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Point;

import org.junit.jupiter.api.Test;

class PointConverterTest {

    @Test
    void pointRoundTripsWithLegacyLayout() {
        MMNetXStream xstream = new MMNetXStream();
        String xml = xstream.toXML(new Point(12, -7));
        assertTrue(xml.contains("<x>12</x>") && xml.contains("<y>-7</y>"), xml);
        assertEquals(new Point(12, -7), xstream.fromXML(xml));
    }
}
