package org.onebillion.onecourse.core.manager.unit;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.UnitEntity;
import org.onebillion.onecourse.core.database.mapper.UnitMapper;
import org.onebillion.onecourse.core.xml.OBXMLManager;
import org.onebillion.onecourse.core.xml.OBXMLNode;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

public class UnitManager {

    File masterList;
    ApplicationDatabase database;

    public UnitManager(ApplicationDatabase database, File parentDirectory) {
        this.masterList = new File(parentDirectory, "masterlists");
        this.database = database;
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
        ArrayList<UnitEntity> units = new ArrayList<>();
        for (OBXMLNode unit : playZoneUnitList) {
            UnitEntity dto = new UnitMapper(unit).map();
            units.add(dto);
        }
        doOnIOThread(() -> database.unitDAO().insertUnits(units));
    }

    private void loadLibrary() throws IOException, XmlPullParserException {
        File libraryDirectory = new File(masterList, "library_fa");
        ArrayList<OBXMLNode> libraryUnitList = processNode(new File(libraryDirectory, "units.xml"));
        ArrayList<UnitEntity> units = new ArrayList<>();
        for (OBXMLNode unit : libraryUnitList) {
            units.add(new UnitMapper(unit).map());
        }
        doOnIOThread(() -> database.unitDAO().insertUnits(units));
    }

    private void loadCommunity() throws IOException, XmlPullParserException {
        File communityDirectory = new File(masterList, "community_fa/lists");
        ArrayList<ArrayList<OBXMLNode>> studyUnitLists = new ArrayList<>();
        for (File file : communityDirectory.listFiles()) {
            studyUnitLists.add(processNode(file));
        }
        for (ArrayList<OBXMLNode> list:studyUnitLists){
            ArrayList<UnitEntity> units = new ArrayList<>();
            for (OBXMLNode unit : list) {
                units.add(new UnitMapper(unit).map());
            }
            doOnIOThread(() -> database.unitDAO().insertUnits(units));
        }
    }

    private ArrayList<OBXMLNode> processNode(File xmlFile) throws IOException, XmlPullParserException {
        InputStream targetStream = new FileInputStream(xmlFile);
        OBXMLManager obxmlManager = new OBXMLManager();
        List<OBXMLNode> nodes = obxmlManager.parseFile(targetStream);
        return getUnitsFromNode(nodes.get(0));
    }

    private ArrayList<OBXMLNode> getUnitsFromNode(OBXMLNode mother) {
        ArrayList<OBXMLNode> units = new ArrayList<>();
        for (OBXMLNode child : mother.children) units.addAll(child.children);
        return units;
    }


    private void doOnIOThread(Callable<List<Long>> callable){
        Observable
                .fromCallable(callable)
                .subscribeOn(Schedulers.io())
                .subscribe();
    }

}
