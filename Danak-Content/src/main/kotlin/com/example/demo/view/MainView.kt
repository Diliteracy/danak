package com.example.demo.view

import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import javafx.geometry.Pos
import javafx.scene.layout.Priority
import tornadofx.*


class ListSelectView : View("List Select App") {

    private val wordList = mutableListOf(
        "word1",
        "word2",
        "word3"
    ).asObservable()

    private val selectedList = mutableListOf(
        "word1",
    ).asObservable()
    private val selectedLine = mutableListOf(
        "word1,word23,word121,word156",
    ).asObservable()

    private val selectedReading = SimpleObjectProperty<String>()

    private val newVoltage = SimpleStringProperty()
    private val newTime = SimpleStringProperty()

    override val root = vbox {
        paddingAll = 10.0
        vgrow = Priority.ALWAYS
        hbox {
            listview(wordList) {
                bindSelected(selectedReading)
                cellFormat {
                    text = it  // the toString() doesn't have units
                }
                hgrow = Priority.ALWAYS
                vgrow = Priority.ALWAYS
            }
            listview(selectedList) {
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
        listview(selectedLine) {
            bindSelected(selectedReading)
            cellFormat {
                text = it  // the toString() doesn't have units
            }
            hgrow = Priority.ALWAYS
            vgrow = Priority.ALWAYS
        }
        hbox {
            hgrow = Priority.ALWAYS
            label("Search word")
            textfield(newVoltage) {
                hgrow = Priority.ALWAYS
            }
            button("Export") {
//                enableWhen { newVoltage.isNotEmpty.and(newTime.isNotEmpty) }
//                action {
//                    sensorReadings.add(SensorData(newVoltage.value.toDouble(), newTime.value.toLong()))
//                }
            }
            button("Add Line") {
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