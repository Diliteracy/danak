package com.example.demo.view


import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import javafx.geometry.Pos
import javafx.scene.control.TabPane
import javafx.scene.control.cell.TextFieldListCell
import javafx.scene.layout.Priority
import javafx.scene.paint.Color
import me.xdrop.fuzzywuzzy.FuzzySearch
import service.io.FileDialog
import service.io.resource.Resource
import service.io.resource.file.FileResource
import tornadofx.*
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.system.exitProcess


class ListSelectView : View("کمک کننده به تیم محتوا") {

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

        wordList.addAll(wordList)
    }

    private var selectedWordsList: javafx.scene.control.ListView<String>? = null
    private var selectedLinesList: javafx.scene.control.ListView<String>? = null

    override val root = tabpane {

        tab("انتخاب کلمات") {
            tabClosingPolicy = TabPane.TabClosingPolicy.UNAVAILABLE
            vbox {
                menubar {
                    menu("فایل") {
                        item("خروجی") {

                            action {
                                val path = FileDialog().save("لطفا یک نام مناسب وارد کنید", isDir = false,
                                        FileNameExtensionFilter("TEXT FILes", "txt"))
                                val selectedLinesFc = mutableListOf<String>().asObservable()
                                var finaLine = ""

                                for (item in selectedLines) {
                                    val s = ","
                                    val w = item.trim()
                                    val text = w.split(s)

                                    for (item2 in text) {
                                        val c = "fc_n_"
                                        val mw = item2.trim()
                                        finaLine += "$c$mw" + ","
                                    }
                                    finaLine = finaLine.dropLast(1)
                                    selectedLinesFc.add(finaLine)
                                }

                                resource.writeList(path.toString(), selectedLinesFc)
                                selectedLines.clear()
                            }
                        }
                        item("ورودی") {
                            action {
                                val path = FileDialog().open("لطفا یک فایل انتخاب کنید", isDir = false,
                                        FileNameExtensionFilter("CSV FILes", "csv"))
                                wordList.clear()
                                val tempList = mutableListOf<String>().asObservable()
                                tempList.addAll(resource.getResourceLinesAsList(path.toString()))

                                for (item in tempList) {
                                    val s = ","
                                    val w = item.trim()
                                    val text = w.split(s)
                                    var myWord = text[3]

                                    myWord = myWord.replace("‌", "_")
                                    myWord = myWord.replace(" ", "_")

                                    wordList.add(myWord.trim())


                                }
                            }
                        }
                        item("خروج") {
                            action {
                                exitProcess(0)
                            }
                        }
                    }
                }

                vbox {
                    paddingAll = 10.0
                    vgrow = Priority.ALWAYS

                    hbox {
                        vbox {
                            hgrow = Priority.ALWAYS

                            label("کلمات انتخاب شده")
                            alignment = Pos.TOP_RIGHT
                            spacing = 9.0
                            listview(selectedWords) {
                                bindSelected(selectedReading)
                                hgrow = Priority.ALWAYS
                                vgrow = Priority.ALWAYS
                                selectedWordsList = this
                            }
                        }
                        vbox {
                            hgrow = Priority.ALWAYS

                            label("همه کلمات")
                            alignment = Pos.TOP_RIGHT
                            spacing = 9.0
                            listview(filteredList) {
                                bindSelected(selectedReading)
                                onDoubleClick { selectedWords.addAll(selectedItem) }
                                hgrow = Priority.ALWAYS
                                vgrow = Priority.ALWAYS
                            }
                        }
                        alignment = Pos.CENTER
                        spacing = 9.0
                    }
                    spacing = 9.0
                    label("خطوط انتخاب شده")
                    alignment = Pos.TOP_RIGHT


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

                        button("حذف کلمه") {
                            action { selectedWordsList?.selectedItem?.let { selectedWords.remove(it) } }
                        }
                        button("حذف خط") {
                            action { selectedLinesList?.selectedItem?.let { selectedLines.remove(it) } }
                        }
                        button("اضافه کردن خط") {
                            action {
                                if (selectedWords.isNotEmpty()) {
                                    selectedLines.add(selectedWords.joinToString())
                                    selectedWords.clear()
                                }
                            }
                        }

                        textfield(wordFilter) {
                            hgrow = Priority.NEVER
                        }
                        label("جستجوی کلمه")
                        alignment = Pos.CENTER_LEFT
                        spacing = 9.0
                    }
                }
            }
        }
        tab("دمو") {
            tabClosingPolicy = TabPane.TabClosingPolicy.UNAVAILABLE
            hbox {


                alignment = Pos.CENTER
                button("APK") {

                    style {
                        backgroundColor += Color.GREEN
                        prefWidth = 100.px
                        prefHeight = 50.px
                        paddingAll = 20.0
                        textFill = Color.WHITE
                        useMaxWidth = true

                    }

                }
            }
        }
    }
}
