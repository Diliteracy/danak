package org.danakapp.danak.core.logger

/**
 * The Logger interface defines methods for reporting errors and events.
 */
interface Logger {

    /**
     * Reports an error.
     *
     * @param message   The error message.
     * @param throwable The Throwable object representing the error.
     */
    fun reportError(message: String, throwable: Throwable)


    /**
     * Adds an environment value for error reporting.
     *
     * @param key   The key of the environment value.
     * @param value The value of the environment value.
     */
    fun putErrorEnvironmentValue(key: String, value: String)

    /**
     * Reports an event.
     *
     * @param eventName  The name of the event.
     * @param attributes The attributes associated with the event.
     */
    fun reportEvent(eventName: String, attributes: Map<String, Any>)
}