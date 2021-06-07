package com.example.demo.view

import javafx.beans.property.SimpleDoubleProperty
import javafx.beans.property.SimpleLongProperty
import javafx.beans.property.SimpleObjectProperty
import javafx.beans.property.SimpleStringProperty
import javafx.geometry.Insets
import javafx.geometry.Orientation
import javafx.geometry.Pos
import javafx.scene.control.Alert
import javafx.scene.layout.Priority
import tornadofx.*

class SensorData(v: Double, t: Long) {
    private val voltageProperty = SimpleDoubleProperty(v)
    var voltage by voltageProperty
    private val timeProperty = SimpleLongProperty(t)
    var time by timeProperty

    override fun toString(): String = "$voltage (time=$time)"
}

class ListSelectView : View("List Select App") {

    private val sensorReadings = mutableListOf(
        SensorData(0.0, 0L),
        SensorData(0.5, 1L),
        SensorData(1.0, 2L)
    ).observable()

    private val selectedReading = SimpleObjectProperty<SensorData>()

    private val newVoltage = SimpleStringProperty()
    private val newTime = SimpleStringProperty()

    override val root = vbox {
        vgrow = Priority.ALWAYS
        hbox {
            listview(sensorReadings) {
                bindSelected(selectedReading)
                cellFormat {
                    text = "${it.voltage}V (t=${it.time}ms)"  // the toString() doesn't have units
                }
                hgrow = Priority.ALWAYS
                vgrow = Priority.ALWAYS
            }
            listview(sensorReadings) {
                bindSelected(selectedReading)
                cellFormat {
                    text = "${it.voltage}V (t=${it.time}ms)"  // the toString() doesn't have units
                }
                hgrow = Priority.ALWAYS
                vgrow = Priority.ALWAYS
            }
            maxWidth = Double.POSITIVE_INFINITY
            spacing = 9.0
        }
        hbox {
            hgrow = Priority.ALWAYS
            label("New Voltage")
            textfield(newVoltage) {
                hgrow = Priority.ALWAYS
            }
            button("Add") {
                enableWhen { newVoltage.isNotEmpty.and(newTime.isNotEmpty) }
                action {
                    sensorReadings.add(SensorData(newVoltage.value.toDouble(), newTime.value.toLong()))
                }
            }
            alignment = Pos.CENTER_LEFT
            paddingAll = 10.0
            spacing = 4.0
        }
    }
}