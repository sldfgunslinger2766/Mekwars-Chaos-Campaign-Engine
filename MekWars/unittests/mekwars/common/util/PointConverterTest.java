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
