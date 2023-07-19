package org.danakapp.danak.core.logger

import com.yandex.metrica.YandexMetrica
import javax.inject.Inject

/**
 * The AppMetricaLogger class is an implementation of the Logger interface.
 * It provides methods to report errors and events using Yandex Metrica.
 */
class AppMetricaLogger @Inject constructor() : Logger {

    /**
     * Reports an error to Yandex Metrica.
     *
     * @param message   The error message.
     * @param throwable The Throwable object representing the error.
     */
    override fun reportError(message: String, throwable: Throwable) {
        YandexMetrica.reportError(
            throwable.localizedMessage ?: this.javaClass.simpleName,
            throwable
        )
    }

    /**
     * Adds an environment value for error reporting to Yandex Metrica.
     *
     * @param key   The key of the environment value.
     * @param value The value of the environment value.
     */
    override fun putErrorEnvironmentValue(key: String, value: String) {
        YandexMetrica.putErrorEnvironmentValue(key, value)
    }

    /**
     * Reports an event to Yandex Metrica.
     *
     * @param eventName  The name of the event.
     * @param attributes The attributes associated with the event.
     */
    override fun reportEvent(eventName: String, attributes: Map<String, Any>) {
        YandexMetrica.reportEvent(eventName, attributes)
    }
}