package org.onebillion.onecourse.core.manager.unit;

import org.onebillion.onecourse.core.xml.OBXMLManager;
import org.onebillion.onecourse.core.xml.OBXMLNode;
import org.xmlpull.v1.XmlPullParserException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UnitManager {

    File masterList;

    public UnitManager(File parentDirectory) {
        this.masterList = new File(parentDirectory, "masterlists");
    }

    public void loadUnits() {
        try {
            loadCommunity();
            loadLibrary();
            loadPlayZone();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadPlayZone() throws IOException, XmlPullParserException {
        File playZoneDirectory = new File(masterList, "playzone_fa");
        ArrayList<OBXMLNode> playZoneUnitList = processNode(new File(playZoneDirectory, "units.xml"));
        playZoneUnitList.toString();
    }

    private void loadLibrary() throws IOException, XmlPullParserException {
        File libraryDirectory = new File(masterList, "library_fa");
        ArrayList<OBXMLNode> libraryUnitList = processNode(new File(libraryDirectory, "units.xml"));
        libraryUnitList.toString();
    }

    private void loadCommunity() throws IOException, XmlPullParserException {
        File communityDirectory = new File(masterList, "community_fa/lists");
        ArrayList<ArrayList<OBXMLNode>> studyUnitLists = new ArrayList<>();
        for (File file : communityDirectory.listFiles()) {
            studyUnitLists.add(processNode(file));
        }
        studyUnitLists.toString();
    }

    private ArrayList<OBXMLNode> processNode(File xmlFile) throws IOException, XmlPullParserException {
        InputStream targetStream = new FileInputStream(xmlFile);
        OBXMLManager obxmlManager = new OBXMLManager();
        List<OBXMLNode> nodes = obxmlManager.parseFile(targetStream);
        return getUnitsFromNode(nodes.get(0));
    }

    private ArrayList<OBXMLNode> getUnitsFromNode(OBXMLNode mother) {
        ArrayList<OBXMLNode> units = new ArrayList<>();
        for (OBXMLNode node : mother.children) units.addAll(node.children);
        return units;
    }

}
