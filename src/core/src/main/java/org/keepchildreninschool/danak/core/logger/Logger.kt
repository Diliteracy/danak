package org.keepchildreninschool.danak.core.logger

interface Logger {
    fun reportError(message: String, throwable: Throwable)
}