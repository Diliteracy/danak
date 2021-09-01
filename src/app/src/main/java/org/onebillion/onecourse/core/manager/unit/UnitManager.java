package org.onebillion.onecourse.core.manager.unit;

import android.util.Log;

import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.ListEntity;
import org.onebillion.onecourse.core.database.entity.ListStatusEntity;
import org.onebillion.onecourse.core.database.entity.ListTypeEntity;
import org.onebillion.onecourse.core.database.entity.OccurrenceEntity;
import org.onebillion.onecourse.core.database.entity.UnitEntity;
import org.onebillion.onecourse.core.database.entity.UnitListEntity;
import org.onebillion.onecourse.core.database.entity.UnitWithUnitListEntity;
import org.onebillion.onecourse.core.database.entity.UnitsWithLevelEntity;
import org.onebillion.onecourse.core.database.mapper.UnitMapper;
import org.onebillion.onecourse.core.xml.OBXMLManager;
import org.onebillion.onecourse.core.xml.OBXMLNode;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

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

    public void loadOrUpdateUnits() throws IOException, XmlPullParserException {
        //insertNameAndOrder();
        if (unitsAreEmpty()) loadUnits();
        else updateUnits();
    }

    private boolean unitsAreEmpty() {
        long countUnits = doOnIOThread(() -> database.unitDAO().countUnits()).blockingGet();
        return countUnits == 0;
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

    public void updateUnits() {
        try {
//            Completable.fromRunnable(() -> database.unitDAO().deleteAllUnits()).subscribeOn(Schedulers.io()).blockingSubscribe();
            updateList(STUDY_PREFIX, ListTypeEntity.STUDY);
            updateList(LIBRARY_PREFIX, ListTypeEntity.LIBRARY);
            updateList(PLAY_ZONE_PREFIX, ListTypeEntity.PLAY_ZONE);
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
        for (Long key : result.keySet()) {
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
        ArrayList<OBXMLNode> xmlFiles = extractXmlFilesFromListDirectory(listDirectory);
        for (int i = 0, fileListsSize = xmlFiles.size(); i < fileListsSize; i++) {
            OBXMLNode motherNode = xmlFiles.get(i);
            insertXMLNode(type, listDirectory, i, motherNode);
        }
    }

    private void insertXMLNode(ListTypeEntity type, File listDirectory, int i, OBXMLNode motherNode) {
        ListEntity listEntity = extractListEntityFromMotherNode(type, listDirectory, i, motherNode);
        long listId = doOnIOThread(() -> database.listDAO().insert(listEntity)).blockingGet();
        ArrayList<UnitsWithLevelEntity> unitWithLevelList = getUnitsFromNode(motherNode);
        addUnitsWithListToDB(makeFlatUnitListWithUnit(listId, unitWithLevelList));
    }

    private void updateList(String folderPrefix, ListTypeEntity type) throws IOException, XmlPullParserException {
        File listDirectory = new File(masterList, folderPrefix + "/lists");
        ArrayList<OBXMLNode> xmlFiles = extractXmlFilesFromListDirectory(listDirectory);
        for (int i = 0, fileListsSize = xmlFiles.size(); i < fileListsSize; i++) {
            OBXMLNode motherNode = xmlFiles.get(i);
            ListEntity listEntity = extractListEntityFromMotherNode(type, listDirectory, i, motherNode);
            long listId = doOnIOThread(() -> checkNotNull(listEntity)).blockingGet();
            if (listId == 0) {
                insertXMLNode(type, listDirectory, i, motherNode);
                continue;
            }
            List<UnitListEntity> databaseItems = doOnIOThread(() -> database.unitListDAO().getUnitsByListId(listId)).blockingGet();
            ArrayList<UnitsWithLevelEntity> unitWithLevelList = getUnitsFromNode(motherNode);
            UnitWithUnitListEntity unitWithUnitListEntities = makeFlatUnitListWithUnit(listId, unitWithLevelList);
            List<UnitListEntity> xmlItems = unitWithUnitListEntities.getUnitListEntity();
            List<UnitListEntity> itemsToUpdate = new ArrayList<>();
            for (int j = 0, databaseUnitListsSize = databaseItems.size(); j < databaseUnitListsSize; j++) {
                UnitListEntity databaseItem = databaseItems.get(j);
                if (j >= xmlItems.size())
                    continue;
                UnitListEntity xmlItem = xmlItems.get(j);
                if (!xmlItem.unitId.equals(databaseItem.unitId)) {
                    xmlItem.id = databaseItem.id;
                    itemsToUpdate.add(xmlItem);
                }
            }

            if (!itemsToUpdate.isEmpty())
                doOnIOThread(() -> database.unitListDAO().insertUnitLists(itemsToUpdate)).subscribe();
            Completable.fromRunnable(() -> database.unitDAO().insertUnits(unitWithUnitListEntities.getUnitEntity())).subscribeOn(Schedulers.io()).blockingSubscribe();
        }

    }

    // TODO: rewrite this
    private long checkNotNull(ListEntity listEntity) {
        Long id = database.listDAO().getListIdByName(listEntity.name);
        return id == null ? 0 : id;
    }

    private ListEntity extractListEntityFromMotherNode(ListTypeEntity type, File listDirectory, int i, OBXMLNode motherNode) {
        return new ListEntity(Objects.requireNonNull(listDirectory.listFiles())[i].getName(),
                motherNode.attributes.get("token"),
                type, motherNode.attributes.get("name"),
                Integer.parseInt(motherNode.attributes.get("order")));
    }

    private UnitWithUnitListEntity makeFlatUnitListWithUnit(Long listId, ArrayList<UnitsWithLevelEntity> unitWithLevelList) {
        ArrayList<UnitListEntity> unitListEntities = new ArrayList<>();
        ArrayList<UnitEntity> unitEntities = new ArrayList<>();
        int step = 0;
        for (UnitsWithLevelEntity unitsWithLevel : unitWithLevelList) {
            for (UnitEntity unit : unitsWithLevel.getUnits()) {
                unitEntities.add(unit);
                unitListEntities.add(new UnitListEntity(listId, unit.id, ++step, unitsWithLevel.getLevel()));
            }
        }
        return new UnitWithUnitListEntity(unitEntities, unitListEntities);
    }

    private void addUnitsWithListToDB(UnitWithUnitListEntity unitWithUnitListEntities) {
        Completable.fromRunnable(() -> database.unitDAO().insertUnits(unitWithUnitListEntities.getUnitEntity())).subscribeOn(Schedulers.io()).subscribe();
        doOnIOThread(() -> database.unitListDAO().insertUnitLists(unitWithUnitListEntities.getUnitListEntity())).subscribe();
    }

    private ArrayList<OBXMLNode> extractXmlFilesFromListDirectory(File listDirectory) throws IOException, XmlPullParserException {
        ArrayList<OBXMLNode> result = new ArrayList<>();
        for (File file : Objects.requireNonNull(listDirectory.listFiles()))
            result.add(processNode(file));
        return result;
    }

    private OBXMLNode processNode(File xmlFile) throws IOException, XmlPullParserException {
        InputStream targetStream = new FileInputStream(xmlFile);
        OBXMLManager obxmlManager = new OBXMLManager();
        List<OBXMLNode> nodes = obxmlManager.parseFile(targetStream);
        return nodes.get(0);
    }

    private ArrayList<UnitsWithLevelEntity> getUnitsFromNode(OBXMLNode mother) {
        ArrayList<UnitsWithLevelEntity> result = new ArrayList<>();
        for (OBXMLNode child : mother.children) {
            ArrayList<UnitEntity> unitList = new ArrayList<>();
            for (OBXMLNode unit : child.children) {
                unitList.add(new UnitMapper(unit).map());
            }
            result.add(new UnitsWithLevelEntity(
                    new ArrayList<>(unitList),
                    Integer.parseInt(child.attributes.get("id"))
            ));
        }
        return result;
    }

    private <T> Single<T> doOnIOThread(Callable<T> callable) {
        return Single.fromCallable(callable).subscribeOn(Schedulers.io()).doOnError(e -> Log.e("UnitManager", e.getMessage()));
    }

    private void insertNameAndOrder() throws IOException, XmlPullParserException {

        List<ListEntity> playZoneLists = doOnIOThread(() -> database.listDAO().getPlayZoneLists()).blockingGet();
        File listDirectoryPlay = new File(masterList, PLAY_ZONE_PREFIX + "/lists");
        ArrayList<OBXMLNode> xmlFilesPlay = extractXmlFilesFromListDirectory(listDirectoryPlay);
        for (int i = 0; i < playZoneLists.size(); i++) {
            OBXMLNode motherNode = xmlFilesPlay.get(i);
            playZoneLists.get(i).setPersianName(motherNode.attributes.get("name"));
            playZoneLists.get(i).setOrder(Integer.parseInt(motherNode.attributes.get("order")));
            playZoneLists.get(i).setName(motherNode.nodeName);
        }


        List<ListEntity> libraryLists = doOnIOThread(() -> database.listDAO().getLibraryLists()).blockingGet();
        File listDirectoryLibrary = new File(masterList, LIBRARY_PREFIX + "/lists");
        ArrayList<OBXMLNode> xmlFilesLibrary = extractXmlFilesFromListDirectory(listDirectoryLibrary);
        for (int i = 0; i < libraryLists.size(); i++) {
            OBXMLNode motherNode = xmlFilesLibrary.get(i);
            libraryLists.get(i).setPersianName(motherNode.attributes.get("name"));
            libraryLists.get(i).setOrder(Integer.parseInt(motherNode.attributes.get("order")));
            libraryLists.get(i).setName(motherNode.nodeName);

        }


        File listDirectory = new File(masterList, STUDY_PREFIX + "/lists");
        ArrayList<OBXMLNode> xmlFiles = extractXmlFilesFromListDirectory(listDirectory);
        List<ListEntity> studyLists = doOnIOThread(() -> database.listDAO().getStudyList()).blockingGet();
        for (int i = 0; i < libraryLists.size(); i++) {
            OBXMLNode motherNode = xmlFiles.get(i);
            studyLists.get(i).setPersianName(motherNode.attributes.get("name"));
            studyLists.get(i).setOrder(Integer.parseInt(motherNode.attributes.get("order")));
            studyLists.get(i).setName(motherNode.nodeName);

        }
    }

}
