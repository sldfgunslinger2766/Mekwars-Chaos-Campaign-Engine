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
