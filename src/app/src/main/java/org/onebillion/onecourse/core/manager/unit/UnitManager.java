package org.onebillion.onecourse.core.manager.unit;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.ListEntity;
import org.onebillion.onecourse.core.database.entity.ListTypeEntity;
import org.onebillion.onecourse.core.database.entity.UnitEntity;
import org.onebillion.onecourse.core.database.entity.UnitListEntity;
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
import java.util.Objects;
import java.util.concurrent.Callable;

public class UnitManager {

    public static final String PLAY_ZONE_PREFIX = "playzone_fa";
    public static final String LIBRARY_PREFIX = "library_fa";
    public static final String STUDY_PREFIX = "community_fa";
    File masterList;
    ApplicationDatabase database;

    public UnitManager(ApplicationDatabase database, File parentDirectory) {
        this.masterList = new File(parentDirectory, "masterlists");
        this.database = database;
    }

    public void loadUnits() {
        try {
            loadList(STUDY_PREFIX, ListTypeEntity.STUDY);
            loadList(LIBRARY_PREFIX, ListTypeEntity.LIBRARY);
            loadList(PLAY_ZONE_PREFIX, ListTypeEntity.PLAY_ZONE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void loadList(String folderPrefix, ListTypeEntity type) throws IOException, XmlPullParserException {
        File listDirectory = new File(masterList, folderPrefix + "/lists");
        ArrayList<OBXMLNode> fileLists = extractFileListFromFile(listDirectory);
        for (int i = 0, fileListsSize = fileLists.size(); i < fileListsSize; i++) {
            OBXMLNode fileList = fileLists.get(i);
            for (OBXMLNode motherNode : fileLists) {
                ListEntity listEntity = new ListEntity(listDirectory.listFiles()[i].getName(), fileList.attributes.get("token"), type);
                List<UnitEntity> maybeUnitIds = new ArrayList<>();
                ArrayList<OBXMLNode> list = getUnitsFromNode(motherNode);
                for (int j = 0; j < list.size(); j++) {
                    OBXMLNode unit = list.get(j);
                    maybeUnitIds.add(new UnitMapper(unit).map());
                }
                addStuffToDB(listEntity, maybeUnitIds);
            }
        }
    }

    private void addStuffToDB(ListEntity maybeListId, List<UnitEntity> maybeUnitIds) {
        doOnIOThread(() ->
                database.listDAO().insert(maybeListId)
        ).subscribe(listId -> {
            for (int i = 0, maybeUnitIdsSize = maybeUnitIds.size(); i < maybeUnitIdsSize; i++) {
                UnitEntity unit = maybeUnitIds.get(i);
                final int step = i;
                doOnIOThread((Callable<Void>) () -> {
                    database.unitDAO().insertUnit(unit);
                    return null;
                }).subscribe(unitId -> database.unitListDAO().insert(new UnitListEntity(listId, unit.id, step)),Throwable::printStackTrace);

            }
        },Throwable::printStackTrace);
    }

    private ArrayList<OBXMLNode> extractFileListFromFile(File listDirectory) throws IOException, XmlPullParserException {
        ArrayList<OBXMLNode> result = new ArrayList<>();
        for (File file : Objects.requireNonNull(listDirectory.listFiles())) result.add(processNode(file));
        return result;
    }

    private OBXMLNode processNode(File xmlFile) throws IOException, XmlPullParserException {
        InputStream targetStream = new FileInputStream(xmlFile);
        OBXMLManager obxmlManager = new OBXMLManager();
        List<OBXMLNode> nodes = obxmlManager.parseFile(targetStream);
        return nodes.get(0);
    }


    private ArrayList<OBXMLNode> getUnitsFromNode(OBXMLNode mother) {
        ArrayList<OBXMLNode> units = new ArrayList<>();
        for (OBXMLNode child : mother.children) units.addAll(child.children);
        return units;
    }


    private <T> Single<T> doOnIOThread(Callable<T> callable) {
        return Single.fromCallable(callable).subscribeOn(Schedulers.io());
    }

}
