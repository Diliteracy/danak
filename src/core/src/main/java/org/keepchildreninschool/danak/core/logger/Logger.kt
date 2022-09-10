package org.keepchildreninschool.danak.core.logger

interface Logger {
    fun reportError(message: String, throwable: Throwable)

    fun putErrorEnvironmentValue(key: String, value: String)

    fun reportEvent(eventName: String, attributes: Map<String, Any>)
}