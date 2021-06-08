package com.example.demo.view

import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import javafx.geometry.Pos
import javafx.scene.layout.Priority
import tornadofx.*


class ListSelectView : View("List Select App") {

    private var wordList = listOf(
        "gIpdF",
        "8dvr5j",
        "9pO9V",
        "m2xRbN",
        "hqvKkBG",
        "naijlW",
        "Hjx",
        "RsxCn",
        "vzkG",
        "5tuY",
        "S8Y",
        "DY06Cf",
        "wEspt3c",
        "O86G4C",
        "57C",
        "P60tHv0",
        "FYe",
        "yEBR4",
        "lemgf",
        "cD49w",
        "x4Blb4s",
        "gIpdF",
        "8dvr5j",
        "9pO9V",
        "m2xRbN",
        "hqvKkBG",
        "naijlW",
        "Hjx",
        "RsxCn",
        "vzkG",
        "5tuY",
        "S8Y",
        "DY06Cf",
        "wEspt3c",
        "O86G4C",
        "57C",
        "P60tHv0",
        "FYe",
        "yEBR4",
        "lemgf",
        "cD49w",
        "x4Blb4s",
        "gIpdF",
        "8dvr5j",
        "9pO9V",
        "m2xRbN",
        "hqvKkBG",
        "naijlW",
        "Hjx",
        "RsxCn",
        "vzkG",
        "5tuY",
        "S8Y",
        "DY06Cf",
        "wEspt3c",
        "O86G4C",
        "57C",
        "P60tHv0",
        "FYe",
        "yEBR4",
        "lemgf",
        "cD49w",
        "x4Blb4s",
        "SQZWwucj"
    ).asObservable()

    private val wordFilter = SimpleStringProperty()

    private val filteredList =
        SortedFilteredList(wordList).apply { filterWhen(wordFilter) { prop, item -> item.contains(prop) } }
    private val selectedWords = mutableListOf<String>().asObservable()
    private val selectedLines = mutableListOf<String>().asObservable()

    private val selectedReading = SimpleObjectProperty<String>()


    override val root = vbox {
        paddingAll = 10.0
        vgrow = Priority.ALWAYS
        hbox {
            listview(filteredList) {
                bindSelected(selectedReading)
                onDoubleClick { selectedWords.addAll(selectedItem) }
                cellFormat {
                    text = it  // the toString() doesn't have units
                }
                hgrow = Priority.ALWAYS
                vgrow = Priority.ALWAYS
            }
            listview(selectedWords) {
                bindSelected(selectedReading)
                cellFormat {
                    text = it  // the toString() doesn't have units
                }
                hgrow = Priority.ALWAYS
                vgrow = Priority.ALWAYS
            }
            maxWidth = Double.POSITIVE_INFINITY
            spacing = 9.0
        }
        spacing = 9.0
        listview(selectedLines) {
            bindSelected(selectedReading)
            onLeftClick {
                selectedItem?.split(",")?.onEach { it.trim() }?.let {
                    selectedWords.clear()
                    selectedWords.addAll(it)
                }
            }
            cellFormat {
                text = it  // the toString() doesn't have units
            }
            hgrow = Priority.ALWAYS
            vgrow = Priority.ALWAYS
        }
        hbox {
            hgrow = Priority.ALWAYS
            label("Search word")
            textfield(wordFilter) {
                hgrow = Priority.ALWAYS
            }
            button("Export") {
//
//                action {
//                    sensorReadings.add(SensorData(newVoltage.value.toDouble(), newTime.value.toLong()))
//                }
            }
            button("Add Line") {
                action {
                    if (selectedWords.isNotEmpty()) {
                        selectedLines.add(selectedWords.joinToString())
                        selectedWords.clear()
                    }
                }
            }
            button("Delete Line") {
            }
            button("Delete Word") {
            }
            alignment = Pos.CENTER_LEFT
            spacing = 4.0
        }
    }
}