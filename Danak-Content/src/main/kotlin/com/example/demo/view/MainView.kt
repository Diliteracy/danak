package com.example.demo.view

import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import javafx.geometry.Pos
import javafx.scene.control.cell.TextFieldListCell
import javafx.scene.layout.Priority
import me.xdrop.fuzzywuzzy.FuzzySearch
import service.io.resource.Resource
import service.io.resource.file.FileResource
import tornadofx.*


class ListSelectView : View("List Select App") {

    private val wordList = mutableListOf<String>().asObservable()

    private val wordFilter = SimpleStringProperty()

    private val filteredList =
        SortedFilteredList(wordList).apply { filterWhen(wordFilter) { prop, item -> fuzzyMatching(prop, item) } }

    private fun fuzzyMatching(prop: String?, item: String): Boolean {
        if (prop.isNullOrEmpty()) return true
        if (item.contains(prop)) return true
        if (FuzzySearch.ratio(prop, item) > 60) return true
        return false
    }


    private val selectedWords = mutableListOf<String>().asObservable()
    private val selectedLines = mutableListOf<String>().asObservable()

    private val selectedReading = SimpleObjectProperty<String>()
    private val resource: Resource = FileResource()

    init {
        wordList.addAll(resource.getResourceLinesAsList("src/main/resources/words.txt"))
    }

    private var selectedWordsList: javafx.scene.control.ListView<String>? = null
    private var selectedLinesList: javafx.scene.control.ListView<String>? = null
    override val root = vbox {
        paddingAll = 10.0
        vgrow = Priority.ALWAYS
        hbox {
            listview(filteredList) {
                bindSelected(selectedReading)
                onDoubleClick { selectedWords.addAll(selectedItem) }
                hgrow = Priority.ALWAYS
                vgrow = Priority.ALWAYS
            }
            listview(selectedWords) {
                bindSelected(selectedReading)
                hgrow = Priority.ALWAYS
                vgrow = Priority.ALWAYS
                selectedWordsList = this
            }
            maxWidth = Double.POSITIVE_INFINITY
            spacing = 9.0
        }
        spacing = 9.0
        listview(selectedLines) {
            bindSelected(selectedReading)
            isEditable = true
            cellFactory = TextFieldListCell.forListView()
            hgrow = Priority.ALWAYS
            vgrow = Priority.ALWAYS
            selectedLinesList = this
        }
        hbox {
            hgrow = Priority.ALWAYS
            label("Search word")
            textfield(wordFilter) {
                hgrow = Priority.ALWAYS
            }
            button("Export") {
                action { resource.writeList("src/main/resources/export.txt", selectedLines) }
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
                action { selectedLinesList?.selectedItem?.let { selectedLines.remove(it) } }
            }
            button("Delete Word") {
                action { selectedWordsList?.selectedItem?.let { selectedWords.remove(it) } }
            }
            alignment = Pos.CENTER_LEFT
            spacing = 4.0
        }
    }
}