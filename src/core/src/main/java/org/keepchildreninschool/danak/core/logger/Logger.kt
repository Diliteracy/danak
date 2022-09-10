package org.keepchildreninschool.danak.core.logger

interface Logger {
    fun reportError(message: String, throwable: Throwable)

    fun putErrorEnvironmentValue(key: String, value: String)
}