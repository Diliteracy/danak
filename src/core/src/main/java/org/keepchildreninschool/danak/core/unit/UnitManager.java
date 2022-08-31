package org.keepchildreninschool.danak.core.unit;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.keepchildreninschool.danak.core.RxThreadUtils;
import org.keepchildreninschool.danak.core.database.ApplicationDatabase;
import org.keepchildreninschool.danak.core.database.entity.JsonListEntity;
import org.keepchildreninschool.danak.core.database.entity.ListEntity;
import org.keepchildreninschool.danak.core.database.entity.ListStatusEntity;
import org.keepchildreninschool.danak.core.database.entity.ListTypeEntity;
import org.keepchildreninschool.danak.core.database.entity.OccurrenceEntity;
import org.keepchildreninschool.danak.core.database.entity.UnitEntity;
import org.keepchildreninschool.danak.core.database.entity.UnitListEntity;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class UnitManager {

    public static final String PLAY_ZONE_PREFIX = "playzone_fa";
    public static final String LIBRARY_PREFIX = "library_fa";
    public static final String STUDY_PREFIX = "community_fa";
    public static final String UNITS_PREFIX = "units";

    File masterList;
    ApplicationDatabase database;


    public UnitManager(ApplicationDatabase database, File parentDirectory) {
        this.masterList = new File(parentDirectory, "masterlists");
        this.database = database;
    }

    public void updateListsAndUnits() throws IOException {
        loadUnits();
        updateLists();
    }

    public Map<Long, ListStatusEntity> getStudyListsWithProgress(Long userId) {
        List<Long> listIDs = RxThreadUtils.getSingleOnIoThread(() -> database.unitListDAO().getStudyLists()).blockingGet();
        List<OccurrenceEntity> occurrences = RxThreadUtils.getSingleOnIoThread(() -> database.userActivityDAO().getHowManyOfEachListExistInUserActivity(userId)).blockingGet();
        HashMap<Long, ListStatusEntity> result = new HashMap<>();
        for (OccurrenceEntity occurrence : occurrences) {
            long unitCount = RxThreadUtils.getSingleOnIoThread(() -> database.unitListDAO().getUnitDistinctCountByListId(occurrence.listId)).blockingGet();
            result.put(occurrence.listId, getStatusWithUnitCountOccurrence(unitCount, occurrence.occurrence));
        }
        for (Long listId : listIDs)
            if (!result.containsKey(listId))
                result.put(listId, ListStatusEntity.NOT_YET_STARTED);
        for (Iterator<Long> keys = result.keySet().iterator(); keys.hasNext(); ) {
            Long key = keys.next();
            if (!listIDs.contains(key)) result.remove(key);
        }
        return result;
    }

    private void loadUnits() throws IOException {
        File unitsDirectory = new File(masterList, UNITS_PREFIX);
        Collection<File> allFiles = FileUtils
                .listFiles(unitsDirectory, new String[]{"json"}, true);
        Gson gson = new Gson();
        for (File jsonFile : allFiles) {
            String json = FileUtils.readFileToString(jsonFile, StandardCharsets.UTF_8);
            Type type = new TypeToken<List<UnitEntity>>() {
            }.getType();
            List<UnitEntity> units = gson.fromJson(json, type);
            RxThreadUtils.doOnIoThread(() -> database.unitDAO().insertUnits(units));
        }
    }

    private void updateLists() throws IOException {
        updateListsInDirectory(STUDY_PREFIX, ListTypeEntity.STUDY);
        updateListsInDirectory(LIBRARY_PREFIX, ListTypeEntity.LIBRARY);
        updateListsInDirectory(PLAY_ZONE_PREFIX, ListTypeEntity.PLAY_ZONE);
    }

    private void updateListsInDirectory(String folderPrefix, ListTypeEntity type) throws IOException {
        File listDirectory = new File(masterList, folderPrefix + "/lists");
        Collection<File> allFiles = FileUtils
                .listFiles(listDirectory, new String[]{"json"}, false);
        Gson gson = new Gson();
        for (File jsonFile : allFiles) {
            String json = FileUtils.readFileToString(jsonFile, StandardCharsets.UTF_8);
            JsonListEntity jsonListEntity = gson.fromJson(json, JsonListEntity.class);
            String jsonFileName = FilenameUtils.getBaseName(jsonFile.getName());
            String xmlFileName = jsonFileName + ".xml";

            // update ListEntity if find it in database
            long listId = RxThreadUtils.doOnIoThread(() ->
                    database.listDAO().getListIdByName(xmlFileName)); // e.g. danak1.xml
            if (listId != 0) {
                updateList(listId, jsonListEntity, type, jsonFileName);
                continue;
            }
            listId = RxThreadUtils.doOnIoThread(() ->
                    database.listDAO().getListIdByName(jsonListEntity.getName())); // e.g. داناک ۱
            if (listId != 0) {
                updateList(listId, jsonListEntity, type, jsonFileName);
                continue;
            }
            listId = RxThreadUtils.doOnIoThread(() ->
                    database.listDAO().getListIdByName(jsonFileName)); // e.g. danak1
            if (listId != 0) {
                updateList(listId, jsonListEntity, type, jsonFileName);
                continue;
            }
            // for backward compatibility Todo: remove if it's not needed anymore
            if (jsonFileName.equals("danak4")) {
                listId = RxThreadUtils.doOnIoThread(() ->
                        database.listDAO().getListIdByName("داناک ۴"));
                if (listId != 0) {
                    updateList(listId, jsonListEntity, type, jsonFileName);
                    continue;
                }
            }

            // list not found in database. add it
            loadList(jsonListEntity, type, jsonFileName);
        }
    }

    private void loadList(JsonListEntity jsonListEntity, ListTypeEntity type, String jsonFileName) {
        ListEntity listEntity = new ListEntity(
                jsonFileName,
                String.valueOf(jsonListEntity.getToken()),
                type,
                jsonListEntity.getName(),
                jsonListEntity.getOrder(),
                jsonListEntity.getPresenterName(),
                jsonListEntity.getSessionUnitCount()
        );

        long listId = RxThreadUtils.doOnIoThread(() -> database.listDAO().insert(listEntity));

        List<UnitListEntity> unitListEntities = new ArrayList<>();
        int level = 1;
        int step = 1;
        for (int i = 0; i < jsonListEntity.getUnits().size(); i++) {
            for (int j = 0; j < jsonListEntity.getUnits().get(i).size(); j++) {
                String unitId = jsonListEntity.getUnits().get(i).get(j);
                unitListEntities.add(new UnitListEntity(listId, unitId, step, level));
                step += 1;
            }
            level += 1;
        }
        RxThreadUtils.doOnIoThread(() -> database.unitListDAO().insertUnitLists(unitListEntities));
    }

    private void updateList(
            long listId,
            JsonListEntity jsonListEntity,
            ListTypeEntity type,
            String jsonFileName
    ) {
        ListEntity listEntity = new ListEntity(
                jsonFileName,
                String.valueOf(jsonListEntity.getToken()),
                type,
                jsonListEntity.getName(),
                jsonListEntity.getOrder(),
                jsonListEntity.getPresenterName(),
                jsonListEntity.getSessionUnitCount()
        );
        listEntity.setId(listId);
        RxThreadUtils.doOnIoThread(() -> database.listDAO().update(listEntity));

        // update UnitListEntities
        List<UnitListEntity> unitListEntities = new ArrayList<>();
        int level = 1;
        int step = 1;
        for (int i = 0; i < jsonListEntity.getUnits().size(); i++) {
            for (int j = 0; j < jsonListEntity.getUnits().get(i).size(); j++) {
                String unitId = jsonListEntity.getUnits().get(i).get(j);
                int finalStep = step;
                UnitListEntity unitListEntity = RxThreadUtils.doOnIoThread(() ->
                        database.unitListDAO().getUnitList(listId, finalStep), true);
                if (unitListEntity == null) {
                    unitListEntities.add(new UnitListEntity(listId, unitId, step, level));
                } else {
                    unitListEntity.setUnitId(unitId);
                    unitListEntity.setLevel(level);
                    unitListEntities.add(unitListEntity);
                }
                step += 1;
            }
            level += 1;
        }
        // insert new unitlists and update old ones
        RxThreadUtils.doOnIoThread(() -> database.unitListDAO().insertUnitLists(unitListEntities));

        // remove unitlists which their step is bigger than the last step in json list
        int finalStep1 = step;
        RxThreadUtils.doOnIoThread(() -> database.unitListDAO().removeRedundantUnitLists(listId, finalStep1));
    }

    private ListStatusEntity getStatusWithUnitCountOccurrence(long unitCount, int occurrence) {
        if (unitCount == occurrence) return ListStatusEntity.COMPLETED;
        return ListStatusEntity.STARTED;
    }
}
