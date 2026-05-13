package com.tlbbgmtool.service;

import com.tlbbgmtool.common.ServerType;
import com.tlbbgmtool.model.GameServer;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes config/servers.xml, which lives next to the JAR
 * (or in the working directory when running from Gradle).
 */
public class ServerService {

    private static final String SERVERS_FILE = "config/servers.xml";

    private ServerService() {}

    /**
     * Loads servers from the servers.xml config file.
     * Returns an empty list (not an exception) if the file does not exist yet.
     */
    public static List<GameServer> loadServers() throws Exception {
        File file = resolveConfigFile();
        if (!file.exists()) {
            return new ArrayList<>();
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);
        doc.getDocumentElement().normalize();

        List<GameServer> servers = new ArrayList<>();
        NodeList serverNodes = doc.getElementsByTagName("server");
        for (int i = 0; i < serverNodes.getLength(); i++) {
            Element el = (Element) serverNodes.item(i);
            GameServer s = new GameServer();
            s.setServerName(el.getAttribute("name"));
            s.setDbHost(text(el, "host"));
            s.setDbPort(parseInt(text(el, "port"), 3306));
            s.setAccountDbName(textOrDefault(el, "accountDb", "web"));
            s.setGameDbName(textOrDefault(el, "gameDb", "tlbbdb"));
            s.setDbUser(text(el, "user"));
            s.setDbPassword(text(el, "password"));
            s.setDisabledSsl(parseInt(text(el, "disabled_ssl"), 1) == 1);
            s.setServerType(ServerType.fromValue(parseInt(text(el, "server_type"), 0)));
            s.setClientPath(textOrDefault(el, "client_path", ""));
            servers.add(s);
        }
        return servers;
    }

    /**
     * Persists the full server list to servers.xml, overwriting the file.
     */
    public static void saveServers(List<GameServer> servers) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        Element root = doc.createElement("servers");
        doc.appendChild(root);

        for (GameServer s : servers) {
            Element el = doc.createElement("server");
            el.setAttribute("name", s.getServerName() != null ? s.getServerName() : "");
            appendText(doc, el, "host", s.getDbHost());
            appendText(doc, el, "port", String.valueOf(s.getDbPort()));
            appendText(doc, el, "accountDb", s.getAccountDbName());
            appendText(doc, el, "gameDb", s.getGameDbName());
            appendText(doc, el, "user", s.getDbUser());
            appendText(doc, el, "password", s.getDbPassword());
            appendText(doc, el, "disabled_ssl", s.isDisabledSsl() ? "1" : "0");
            appendText(doc, el, "server_type", String.valueOf(s.getServerType().toValue()));
            appendText(doc, el, "client_path", s.getClientPath());
            root.appendChild(el);
        }

        File file = resolveConfigFile();
        file.getParentFile().mkdirs();

        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.transform(new DOMSource(doc), new StreamResult(file));
    }

    // ---- helpers ----

    private static File resolveConfigFile() {
        // Prefer the working directory (Gradle run / next to JAR)
        return new File(SERVERS_FILE);
    }

    private static String text(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        if (nl.getLength() == 0) return "";
        return nl.item(0).getTextContent().trim();
    }

    private static String textOrDefault(Element parent, String tag, String def) {
        String v = text(parent, tag);
        return v.isEmpty() ? def : v;
    }

    private static int parseInt(String s, int def) {
        if (s == null || s.isEmpty()) return def;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return def; }
    }

    private static void appendText(Document doc, Element parent, String tag, String value) {
        Element child = doc.createElement(tag);
        child.setTextContent(value != null ? value : "");
        parent.appendChild(child);
    }
}
