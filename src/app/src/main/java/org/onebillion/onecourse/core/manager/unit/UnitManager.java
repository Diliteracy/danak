package org.onebillion.onecourse.core.manager.unit;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.*;
import org.onebillion.onecourse.core.database.mapper.UnitMapper;
import org.onebillion.onecourse.core.xml.OBXMLManager;
import org.onebillion.onecourse.core.xml.OBXMLNode;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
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

    public Map<Long, ListStatusEntity> getStudyListsWithProgress(Long userId) {
        List<Long> listIDs = doOnIOThread(() -> database.unitListDAO().getStudyLists()).blockingGet();
        List<OccurrenceEntity> occurrences = doOnIOThread(() -> database.userActivityDAO().getHowManyOfEachListExistInUserActivity(userId)).blockingGet();
        HashMap<Long, ListStatusEntity> result = new HashMap<>();
        for (OccurrenceEntity occurrence : occurrences) {
            long unitCount = doOnIOThread(() -> database.unitListDAO().getUnitDistinctCountByListId(occurrence.listId)).blockingGet();
            result.put(occurrence.listId, getStatusWithUnitCountOccurrence(unitCount, occurrence.occurrence));
        }
        for (Long listId : listIDs)
            if (!result.containsKey(listId)) result.put(listId, ListStatusEntity.NOT_YET_STARTED);
        for (Long key:result.keySet()){
            if (!listIDs.contains(key))
                result.remove(key);
        }
        return result;
    }


    private ListStatusEntity getStatusWithUnitCountOccurrence(long unitCount, int occurrence) {
        if (unitCount == occurrence) return ListStatusEntity.COMPLETED;
        return ListStatusEntity.STARTED;
    }

    private void loadList(String folderPrefix, ListTypeEntity type) throws IOException, XmlPullParserException {
        File listDirectory = new File(masterList, folderPrefix + "/lists");
        ArrayList<OBXMLNode> fileLists = extractFileListFromFile(listDirectory);
        for (int i = 0, fileListsSize = fileLists.size(); i < fileListsSize; i++) {
            OBXMLNode motherNode = fileLists.get(i);
            ListEntity listEntity = new ListEntity(listDirectory.listFiles()[i].getName(), motherNode.attributes.get("token"), type);
            long listId = doOnIOThread(() -> database.listDAO().insert(listEntity)).blockingGet();
            List<UnitEntity> maybeUnitIds = new ArrayList<>();
            ArrayList<OBXMLNode> list = getUnitsFromNode(motherNode);
            for (OBXMLNode unit : list) {
                maybeUnitIds.add(new UnitMapper(unit).map());
            }
            addStuffToDB(listId, maybeUnitIds);
        }
    }

    private void addStuffToDB(Long listId, List<UnitEntity> unitEntities) {
        Completable.fromRunnable(() -> database.unitDAO().insertUnits(unitEntities)).subscribeOn(Schedulers.io()).subscribe();
        List<UnitListEntity> unitListEntities = new ArrayList<>();
        for (int i = 0, unitEntitiesSize = unitEntities.size(); i < unitEntitiesSize; i++) {
            unitListEntities.add(new UnitListEntity(listId, unitEntities.get(i).id, i + 1));
        }
        doOnIOThread(() -> database.unitListDAO().insertUnitLists(unitListEntities)).subscribe();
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
