package org.danakapp.danak.util

import org.danakapp.danak.core.logger.Logger

class TestLogger : Logger {
    private val environmentValues = mutableMapOf<String, String>()

    override fun reportError(message: String, throwable: Throwable) {
        println("Error: $message")
        println(throwable)
        if (environmentValues.isNotEmpty()) {
            println("Environment Values: $environmentValues")
        }
    }

    override fun putEnvironmentValue(key: String, value: String) {
        environmentValues[key] = value
    }

    override fun reportEvent(eventName: String, attributes: Map<String, Any>) {
        println("Event: $eventName with attributes: $attributes")
        if (environmentValues.isNotEmpty()) {
            println("Environment Values: $environmentValues")
        }
    }
}