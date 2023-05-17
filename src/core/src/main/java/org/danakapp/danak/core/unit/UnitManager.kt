package org.danakapp.danak.core.unit

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.apache.commons.io.FileUtils
import org.apache.commons.io.FilenameUtils
import org.danakapp.danak.core.database.ApplicationDatabase
import org.danakapp.danak.core.database.entity.*
import java.io.File
import java.nio.charset.StandardCharsets

class UnitManager(
    private val database: ApplicationDatabase,
    private val masterlistsDirectory: File
) {
    private val playZonePrefix = "playzone_fa"
    private val libraryPrefix = "library_fa"
    private val studyPrefix = "community_fa"
    private val unitsPrefix = "units"

    suspend fun updateListsAndUnits() {
        loadUnits()
        updateLists()
    }

    private suspend fun loadUnits() {
        val unitsDirectory = File(masterlistsDirectory, unitsPrefix)
        val allFiles = FileUtils
            .listFiles(unitsDirectory, arrayOf("json"), true)
        val gson = Gson()
        for (jsonFile in allFiles) {
            val json = FileUtils.readFileToString(jsonFile, StandardCharsets.UTF_8)
            val type = object : TypeToken<List<UnitEntity?>?>() {}.type
            val units = gson.fromJson<List<UnitEntity?>>(json, type)
            database.unitDAO().insertUnits(units)
        }
    }

    private suspend fun updateLists() {
        updateListsInDirectory(studyPrefix, ListTypeEntity.STUDY)
        updateListsInDirectory(libraryPrefix, ListTypeEntity.LIBRARY)
        updateListsInDirectory(playZonePrefix, ListTypeEntity.PLAY_ZONE)
    }

    private suspend fun updateListsInDirectory(folderPrefix: String, type: ListTypeEntity) {
        val listDirectory = File(masterlistsDirectory, "$folderPrefix/lists")
        val allFiles = FileUtils
            .listFiles(listDirectory, arrayOf("json"), false)
        val gson = Gson()
        for (jsonFile in allFiles) {
            val json = FileUtils.readFileToString(jsonFile, StandardCharsets.UTF_8)
            val jsonListEntity = gson.fromJson(json, JsonListEntity::class.java)
            val jsonFileName = FilenameUtils.getBaseName(jsonFile.name)
            val xmlFileName = "$jsonFileName.xml"

            // update ListEntity if find it in database
            var listId = database.listDAO().getListIdByName(xmlFileName) // e.g. danak1.xml
            if (listId != null) {
                updateList(listId, jsonListEntity, type, jsonFileName)
                continue
            }
            listId = database.listDAO().getListIdByName(jsonListEntity.name) // e.g. داناک ۱
            if (listId != null) {
                updateList(listId, jsonListEntity, type, jsonFileName)
                continue
            }
            listId = database.listDAO().getListIdByName(jsonFileName) // e.g. danak1
            if (listId != null) {
                updateList(listId, jsonListEntity, type, jsonFileName)
                continue
            }
            // for backward compatibility Todo: remove if it's not needed anymore
            if (jsonFileName == "danak4") {
                listId = database.listDAO().getListIdByName("داناک ۴")
                if (listId != null) {
                    updateList(listId, jsonListEntity, type, jsonFileName)
                    continue
                }
            }

            // list not found in database. add it
            loadList(jsonListEntity, type, jsonFileName)
        }
    }

    private suspend fun loadList(
        jsonListEntity: JsonListEntity,
        type: ListTypeEntity,
        jsonFileName: String
    ) {
        val listEntity = ListEntity(
            jsonFileName, jsonListEntity.token.toString(),
            type,
            jsonListEntity.name,
            jsonListEntity.order,
            jsonListEntity.presenterName,
            jsonListEntity.sessionUnitCount
        )
        val listId = database.listDAO().insert(listEntity)
        val unitListEntities: MutableList<UnitListEntity?> = ArrayList()
        var level = 1
        var step = 1
        for (i in jsonListEntity.units.indices) {
            for (j in jsonListEntity.units[i].indices) {
                val unitId = jsonListEntity.units[i][j]
                unitListEntities.add(UnitListEntity(listId!!, unitId, step.toLong(), level))
                step += 1
            }
            level += 1
        }
        database.unitListDAO().insertUnitLists(unitListEntities)
    }

    private suspend fun updateList(
        listId: Long,
        jsonListEntity: JsonListEntity,
        type: ListTypeEntity,
        jsonFileName: String
    ) {
        val listEntity = ListEntity(
            jsonFileName, jsonListEntity.token.toString(),
            type,
            jsonListEntity.name,
            jsonListEntity.order,
            jsonListEntity.presenterName,
            jsonListEntity.sessionUnitCount
        )
        listEntity.setId(listId)
        database.listDAO().update(listEntity)

        // update UnitListEntities
        val unitListEntities: MutableList<UnitListEntity?> = ArrayList()
        var level = 1
        var step = 1
        for (i in jsonListEntity.units.indices) {
            for (j in jsonListEntity.units[i].indices) {
                val unitId = jsonListEntity.units[i][j]
                val unitListEntity = database.unitListDAO().getUnitList(listId, step)
                if (unitListEntity == null) {
                    unitListEntities.add(UnitListEntity(listId, unitId, step.toLong(), level))
                } else {
                    unitListEntity.setUnitId(unitId)
                    unitListEntity.setLevel(level)
                    unitListEntities.add(unitListEntity)
                }
                step += 1
            }
            level += 1
        }
        // insert new unitlists and update old ones
        database.unitListDAO().insertUnitLists(unitListEntities)

        // remove unitlists which their step is bigger than the last step in json list
        database.unitListDAO().removeRedundantUnitLists(listId, step)
    }
}