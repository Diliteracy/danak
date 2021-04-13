package org.onebillion.onecourse.core.manager.unit;

import org.onebillion.onecourse.core.xml.OBXMLManager;
import org.onebillion.onecourse.core.xml.OBXMLNode;
import org.xmlpull.v1.XmlPullParserException;

import java.io.*;
import java.nio.file.Paths;
import java.util.List;

public class UnitManager {

    public void loadUnits(File filesDir) {
        try {
            loadCommunity(filesDir);
        } catch (FileNotFoundException ignored) {
        } catch (XmlPullParserException | IOException e) {
            e.printStackTrace();
        }
    }

    private void loadCommunity(File filesDir) throws IOException, XmlPullParserException {
        File parentDirectory = new File(filesDir,"assets/masterlists/community_fa/lists");
        File xmlFile = new File(parentDirectory,"danak1.xml");
        InputStream targetStream = new FileInputStream(xmlFile);
        OBXMLManager obxmlManager = new OBXMLManager();
        List<OBXMLNode> nodes = obxmlManager.parseFile(targetStream);
        nodes.toString();
    }
}
