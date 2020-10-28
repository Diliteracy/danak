package org.onebillion.onecourse.utils;

import android.content.ContentValues;
import android.database.Cursor;
import android.util.ArrayMap;

import org.onebillion.onecourse.mainui.MainActivity;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by michal on 09/08/16.
 * MlUnit - Masterlist Unit
 * Units are grouped up into various masterlist like study, playzone, library
 * Each unit contains information required by the system to set it up, like what class to call
 * and what parameters to provide.
 */
public class OCM_MlUnit extends DBObject {
    public static final int TYPE_STANDARD = 0, TYPE_PLAYZONE_STUDY = 1, TYPE_PLAYZONE_FUN = 2, TYPE_DIAGNOSTIC = 5;
    public String key, icon, params, config, target, lang, unitid;
    public float passThreshold;
    public int masterlistid, catAudio, level, unitIndex, targetDuration, typeid, showBack, starOrder, extraunitid = 0;

    private static final String[] stringFields = {"key", "icon", "target", "params", "config", "lang", "unitid"};
    private static final String[] intFields = {"masterlistid", "level", "targetDuration", "unitIndex", "typeid", "showBack"};
    private static final String[] floatFields = {"passThreshold"};
    private static final Map<String, String> dbToXmlConvert;

    // mohammad
    public boolean isRemedial = false;
    public boolean isDone = false;
    // end

    static {
        dbToXmlConvert = new HashMap<String, String>();
        dbToXmlConvert.put("key", "id");
        dbToXmlConvert.put("typeid", "type");
    }

    public OCM_MlUnit() {
    }

    public OCM_MlUnit(String key, String icon, String params, String config, String target,
                      String lang, float passThreshold, int masterlistid, int level, String unitid,
                      int unitIndex, int targetDuration, int typeid, int showBack, int catAudio) {
        this.key = key;
        this.icon = icon;
        this.params = params;
        this.config = config;
        this.target = target;
        this.lang = lang;
        this.passThreshold = passThreshold;
        this.masterlistid = masterlistid;
        this.level = level;
        this.unitid = unitid;
        this.unitIndex = unitIndex;
        this.targetDuration = targetDuration;
        this.typeid = typeid;
        this.showBack = showBack;
        this.starOrder = unitIndex;
        this.catAudio = catAudio;
    }

    public OCM_MlUnit(OCM_MlUnit mlUnit) {
        this.key = mlUnit.key;
        this.icon = mlUnit.icon;
        this.params = mlUnit.params;
        this.config = mlUnit.config;
        this.target = mlUnit.target;
        this.lang = mlUnit.lang;
        this.passThreshold = mlUnit.passThreshold;
        this.masterlistid = mlUnit.masterlistid;
        this.level = mlUnit.level;
        this.unitid = mlUnit.unitid;
        this.unitIndex = mlUnit.unitIndex;
        this.targetDuration = mlUnit.targetDuration;
        this.typeid = mlUnit.typeid;
        this.showBack = mlUnit.showBack;
        this.starOrder = mlUnit.unitIndex;
        this.catAudio = mlUnit.catAudio;
    }

    //    public static int unitCountForMasterlist(DBSQL db, int masterlistid)
//    {
//        int result = 0;
//        Map<String,String> whereMap = new ArrayMap<>();
//        whereMap.put("masterlistid",String.valueOf(masterlistid));
//        Cursor cursor = db.doSelectOnTable(DBSQL.TABLE_UNITS, Arrays.asList("MAX(unitIndex) as unitindex"),whereMap);
//        if(cursor.moveToFirst())
//        {
//            result = cursor.getInt(cursor.getColumnIndex("unitindex"));
//        }
//        cursor.close();
//        //
//        return result;
//    }

    public static OCM_MlUnit mlUnitFromCursor(Cursor cursor) {
        OCM_MlUnit unit = new OCM_MlUnit();
        unit.cursorToObject(cursor, stringFields, intFields, null, floatFields);
        return unit;
    }

    public static OCM_MlUnit mlUnitFromXMLNode(OBXMLNode node) {
        OCM_MlUnit unit = new OCM_MlUnit();
        unit.xmlNodeToObject(node, stringFields, intFields, null, floatFields);
        return unit;
    }

//    public static boolean insertUnitFromXMLNodeintoDB(DBSQL db, OBXMLNode node, int masterlistid, int unitIndex, int level)
//    {
//        ContentValues contentValues = contentValuesForNode(node,stringFields,intFields,null,floatFields,dbToXmlConvert);
//        contentValues.put("masterlistid", masterlistid);
//        contentValues.put("unitIndex", unitIndex);
//        contentValues.put("level", level);
//        boolean result = db.doInsertOnTable(DBSQL.TABLE_UNITS,contentValues) > -1;
//        return result;
//    }

    public static OCM_MlUnit mlUnitforUnitID(long unitid) {

        OCM_MlUnit unit = null;
//        DBSQL db = null;
//        try
//        {
//            db = new DBSQL(false);
//            unit = mlUnitforUnitIDFromDB(db,unitid);
//        }
//        catch(Exception e)
//        {
//            MainActivity.log("OCM_MlUnit: database access error: " + e.getMessage());
//        }
//        finally
//        {
//            if(db != null)
//                db.close();
//        }

        return unit;
    }

    public static OCM_MlUnit mlUnitforMasterlistID(int masterlistid, int unitIndex) {

        OCM_MlUnit unit = null;
//        DBSQL db = null;
//        try
//        {
//            db = new DBSQL(false);
//            unit = mlUnitforMasterlistIDFromDB(db,masterlistid, unitIndex);
//        }
//        catch(Exception e)
//        {
//            MainActivity.log("OCM_MlUnit: database access error: " + e.getMessage());
//        }
//        finally
//        {
//            if(db != null)
//                db.close();
//        }

        return unit;
    }

//    public static  OCM_MlUnit mlUnitforUnitIDFromDB(DBSQL db, long unitid)
//    {
//        OCM_MlUnit unit = null;
//        Map<String,String> whereMap = new ArrayMap<>();
//        whereMap.put("unitid",String.valueOf(unitid));
//        Cursor cursor = db.doSelectOnTable(DBSQL.TABLE_UNITS,allFieldNames(stringFields,intFields,null,floatFields),whereMap);
//        if(cursor.moveToFirst())
//        {
//            unit = mlUnitFromCursor(cursor);
//        }
//        cursor.close();
//        return unit;
//    }

//    public static  OCM_MlUnit mlUnitforMasterlistIDFromDB(DBSQL db, int masterlistid, int unitIndex)
//    {
//        OCM_MlUnit unit = null;
//        Map<String,String> whereMap = new ArrayMap<>();
//        whereMap.put("masterlistid",String.valueOf(masterlistid));
//        whereMap.put("unitIndex",String.valueOf(unitIndex));
//        Cursor cursor = db.doSelectOnTable(DBSQL.TABLE_UNITS,allFieldNames(stringFields,intFields,null,floatFields),whereMap);
//        if(cursor.moveToFirst())
//        {
//            unit = mlUnitFromCursor(cursor);
//        }
//        cursor.close();
//        return unit;
//    }

//    public static OCM_MlUnit nextMlUnitFromDB(DBSQL db, int masterlistid, int unitIndex)
//    {
//        OCM_MlUnit unit = null;
//        Cursor cursor = db.prepareRawQuery(String.format("SELECT * FROM %s "+
//                        "WHERE masterlistid = ? AND unitIndex > ? " +
//                        "ORDER BY unitIndex ASC LIMIT 1"
//                ,DBSQL.TABLE_UNITS),Arrays.asList(String.valueOf(masterlistid),String.valueOf(unitIndex)));
//        if(cursor.moveToFirst())
//        {
//            unit = mlUnitFromCursor(cursor);
//        }
//        cursor.close();
//        return unit;
//    }

    public String pathToIcon(boolean small) {
        String imgName = String.format(small ? "%s_small" : "%s", this.icon);
        String folder = "";
        switch (this.masterlistid) {
            case 1:
                folder = "community_fa";
                break;
            case 2:
                folder = "playzone_fa";
                break;
            case 3:
                folder = "library_fa";
                break;
        }
//        DBSQL db = null;
//        try
//        {
//            db = new DBSQL(false);
//            Map<String,String> whereMap = new ArrayMap<>();
//            whereMap.put("masterlistid",String.valueOf(this.masterlistid));
//            Cursor cursor = db.doSelectOnTable(DBSQL.TABLE_MASTERLISTS,Arrays.asList("folder"),whereMap);
//            if(cursor.moveToFirst())
//            {
//                int index = cursor.getColumnIndex("folder");
//                if(!cursor.isNull(index))
//                    folder = cursor.getString(index);
//            }
//            cursor.close();
//        }
//        catch(Exception e)
//        {
//            MainActivity.log("OCM_MlUnit: database access error: " + e.getMessage());
//        }
//        finally
//        {
//            if(db != null)
//                db.close();
//        }
        String fullPath = String.format("masterlists/%s/icons/%s.%s", folder, imgName, "png");
        if (OBUtils.fileExistsAtPath(fullPath)) {
            return fullPath;
        }
        return null;
    }

}
