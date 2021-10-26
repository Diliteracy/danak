package org.onebillion.onecourse.core.manager.unit;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.apache.commons.io.FileUtils;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.JsonListEntity;
import org.onebillion.onecourse.core.database.entity.ListEntity;
import org.onebillion.onecourse.core.database.entity.ListStatusEntity;
import org.onebillion.onecourse.core.database.entity.ListTypeEntity;
import org.onebillion.onecourse.core.database.entity.OccurrenceEntity;
import org.onebillion.onecourse.core.database.entity.UnitEntity;
import org.onebillion.onecourse.core.database.entity.UnitListEntity;
import org.onebillion.onecourse.core.database.entity.UnitWithUnitListEntity;
import org.onebillion.onecourse.core.database.entity.UnitsWithLevelEntity;
import org.onebillion.onecourse.core.database.mapper.UnitMapper;
import org.onebillion.onecourse.core.thread.RxThreadUtils;
import org.onebillion.onecourse.core.xml.OBXMLManager;
import org.onebillion.onecourse.core.xml.OBXMLNode;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import static org.onebillion.onecourse.core.thread.RxThreadUtils.doOnIoThread;
import static org.onebillion.onecourse.core.thread.RxThreadUtils.getSingleOnIoThread;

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

    public void updateListsAndUnits() {
        loadUnits();
        updateLists();
    }

    public Map<Long, ListStatusEntity> getStudyListsWithProgress(Long userId) {
        List<Long> listIDs = getSingleOnIoThread(() -> database.unitListDAO().getStudyLists()).blockingGet();
        List<OccurrenceEntity> occurrences = getSingleOnIoThread(() -> database.userActivityDAO().getHowManyOfEachListExistInUserActivity(userId)).blockingGet();
        HashMap<Long, ListStatusEntity> result = new HashMap<>();
        for (OccurrenceEntity occurrence : occurrences) {
            long unitCount = getSingleOnIoThread(() -> database.unitListDAO().getUnitDistinctCountByListId(occurrence.listId)).blockingGet();
            result.put(occurrence.listId, getStatusWithUnitCountOccurrence(unitCount, occurrence.occurrence));
        }
        for (Long listId : listIDs)
            if (!result.containsKey(listId))
                result.put(listId, ListStatusEntity.NOT_YET_STARTED);
        for (Long key : result.keySet()) {
            if (!listIDs.contains(key))
                result.remove(key);
        }
        return result;
    }

    private void loadUnits() {
        try {
            File unitsDirectory = new File(masterList, UNITS_PREFIX);
            Collection<File> allFiles = FileUtils
                    .listFiles(unitsDirectory, new String[]{"json"}, true);
            Gson gson = new Gson();
            for (File jsonFile : allFiles) {
                String json = FileUtils.readFileToString(jsonFile, StandardCharsets.UTF_8);
                Type type = new TypeToken<List<UnitEntity>>() {}.getType();
                List<UnitEntity> units = gson.fromJson(json, type);
                doOnIoThread(() -> database.unitDAO().insertUnits(units));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateLists() {
        try {
            updateListsInDirectory(STUDY_PREFIX, ListTypeEntity.STUDY);
            updateListsInDirectory(LIBRARY_PREFIX, ListTypeEntity.LIBRARY);
            updateListsInDirectory(PLAY_ZONE_PREFIX, ListTypeEntity.PLAY_ZONE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateListsInDirectory(String folderPrefix, ListTypeEntity type) throws IOException {
        File listDirectory = new File(masterList, folderPrefix + "/lists");
        Collection<File> allFiles = FileUtils
                .listFiles(listDirectory, new String[]{"json"}, false);
        Gson gson = new Gson();
        for (File jsonFile : allFiles) {
            String json = FileUtils.readFileToString(jsonFile, StandardCharsets.UTF_8);
            JsonListEntity jsonListEntity = gson.fromJson(json, JsonListEntity.class);

            // update ListEntity
            long listId = doOnIoThread(() ->
                    database.listDAO().getListIdByName(jsonListEntity.getName()));
            if (listId == 0) {
                loadList(jsonListEntity, type);
                continue;
            }

            updateList(listId, jsonListEntity, type);
        }
    }

    private void loadList(JsonListEntity jsonListEntity, ListTypeEntity type) {
        ListEntity listEntity = new ListEntity(jsonListEntity.getName(),
                String.valueOf(jsonListEntity.getToken()),
                type,
                jsonListEntity.getName(),
                jsonListEntity.getOrder());

        long listId = doOnIoThread(() -> database.listDAO().insert(listEntity));

        List<UnitListEntity> unitListEntities = new ArrayList<>();
        int level = 1;
        int step = 1;
        for (int i = 0 ; i < jsonListEntity.getUnits().size() ; i++) {
            for (int j = 0 ; j < jsonListEntity.getUnits().get(i).size() ; j++) {
                String unitId = jsonListEntity.getUnits().get(i).get(j);
                unitListEntities.add(new UnitListEntity(listId, unitId, step, level));
                step += 1;
            }
            level += 1;
        }
        doOnIoThread(() -> database.unitListDAO().insertUnitLists(unitListEntities));
    }

    private void updateList(long listId, JsonListEntity jsonListEntity, ListTypeEntity type) {
        ListEntity listEntity = new ListEntity(jsonListEntity.getName(),
                String.valueOf(jsonListEntity.getToken()),
                type,
                jsonListEntity.getName(),
                jsonListEntity.getOrder());
        listEntity.setId(listId);
        doOnIoThread(() -> database.listDAO().update(listEntity));

        // update UnitListEntities
        List<UnitListEntity> unitListEntities = new ArrayList<>();
        int level = 1;
        int step = 1;
        for (int i = 0 ; i < jsonListEntity.getUnits().size() ; i++) {
            for (int j = 0 ; j < jsonListEntity.getUnits().get(i).size() ; j++) {
                String unitId = jsonListEntity.getUnits().get(i).get(j);
                int finalStep = step;
                UnitListEntity unitListEntity = doOnIoThread(() ->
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
        doOnIoThread(() -> database.unitListDAO().insertUnitLists(unitListEntities));
    }

    private ListStatusEntity getStatusWithUnitCountOccurrence(long unitCount, int occurrence) {
        if (unitCount == occurrence) return ListStatusEntity.COMPLETED;
        return ListStatusEntity.STARTED;
    }
}
