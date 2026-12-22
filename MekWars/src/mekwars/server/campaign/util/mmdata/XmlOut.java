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

package mekwars.server.campaign.util.mmdata;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/** Small XML helpers for the mm-data importers. */
final class XmlOut {

    /** Suffix of the one-time copy kept of a hand-made file before the first import replaces it. */
    static final String BACKUP_SUFFIX = ".orig";

    private XmlOut() {
    }

    /** A faction as listed in an existing factions.xml. */
    record ListedFaction(String name, String abbreviation) {
    }

    static void element(StringBuilder xml, int indent, String tag, String value) {
        xml.append("\t".repeat(indent)).append('<').append(tag).append('>').append(escape(value)).append("</")
              .append(tag).append(">\n");
    }

    static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Writes the file through a temporary file, so a failed import never leaves half a file. The
     * first time an existing file is replaced, it is kept as name.orig.
     */
    static void replace(Path out, String content) throws IOException {
        Path folder = out.toAbsolutePath().getParent();
        Files.createDirectories(folder);
        Path backup = out.resolveSibling(out.getFileName() + BACKUP_SUFFIX);
        if (Files.exists(out) && !Files.exists(backup)) {
            Files.copy(out, backup);
        }
        Path temp = Files.createTempFile(folder, out.getFileName().toString(), ".tmp");
        try {
            Files.writeString(temp, content, StandardCharsets.UTF_8);
            Files.move(temp, out, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /** Reads the factions (name and abbreviation) of a MekWars factions.xml. */
    static List<ListedFaction> readFactions(Path factionsXml) throws IOException {
        List<ListedFaction> factions = new ArrayList<>();
        try (InputStream in = Files.newInputStream(factionsXml)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setExpandEntityReferences(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(in);
            NodeList nodes = document.getElementsByTagName("FACTION");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element faction = (Element) nodes.item(i);
                String name = child(faction, "NAME");
                if (!name.isEmpty()) {
                    factions.add(new ListedFaction(name, child(faction, "ABBREVIATION")));
                }
            }
        } catch (ParserConfigurationException | SAXException ex) {
            throw new IOException("Could not read " + factionsXml + ": " + ex.getMessage(), ex);
        }
        return factions;
    }

    private static String child(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        return (nodes.getLength() == 0) ? "" : nodes.item(0).getTextContent().trim();
    }
}
