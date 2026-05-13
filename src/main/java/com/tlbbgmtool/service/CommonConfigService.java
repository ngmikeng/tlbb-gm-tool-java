package com.tlbbgmtool.service;

import com.tlbbgmtool.common.SharedData;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;

/**
 * Reads config/common.xml and populates {@link SharedData} lookup maps.
 *
 * <p>Attribute names are pre-translated to English in the bundled resource file.
 */
public class CommonConfigService {

    private CommonConfigService() {}

    /**
     * Loads common.xml from the classpath resource {@code /config/common.xml}.
     *
     * @throws Exception if the file cannot be parsed
     */
    public static void loadConfig() throws Exception {
        try (InputStream is = CommonConfigService.class.getResourceAsStream("/config/common.xml")) {
            if (is == null) {
                throw new IllegalStateException("Resource /config/common.xml not found on classpath.");
            }
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // Disable external entity processing to prevent XXE
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            // Load menpai (factions)
            SharedData.menpaiMap.clear();
            NodeList menpaiItems = doc.getElementsByTagName("menpai").item(0)
                    instanceof Element menpaiEl
                    ? menpaiEl.getElementsByTagName("item")
                    : doc.getElementsByTagName("item");
            parseMapFromSection(doc, "menpai", SharedData.menpaiMap);
            parseMapFromSection(doc, "attr1", SharedData.attr0Map);
            parseMapFromSection(doc, "attr2", SharedData.attr1Map);
        }
    }

    private static void parseMapFromSection(Document doc, String sectionTag,
                                            java.util.Map<Integer, String> map) {
        map.clear();
        NodeList sections = doc.getElementsByTagName(sectionTag);
        if (sections.getLength() == 0) return;
        Element section = (Element) sections.item(0);
        NodeList items = section.getElementsByTagName("item");
        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);
            String valueStr = item.getAttribute("value");
            String text = item.getTextContent().trim();
            if (!valueStr.isEmpty()) {
                try {
                    map.put(Integer.parseInt(valueStr), text);
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }
}
