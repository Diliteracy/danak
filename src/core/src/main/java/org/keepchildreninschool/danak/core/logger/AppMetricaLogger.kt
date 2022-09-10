package org.keepchildreninschool.danak.core.logger

import com.yandex.metrica.YandexMetrica
import javax.inject.Inject

class AppMetricaLogger @Inject constructor() : Logger {
    override fun reportError(message: String, throwable: Throwable) {
        YandexMetrica.reportError(throwable.localizedMessage ?: this.javaClass.simpleName, throwable)
    }

    override fun putErrorEnvironmentValue(key: String, value: String) {
        YandexMetrica.putErrorEnvironmentValue(key, value)
    }

    override fun reportEvent(eventName: String, attributes: Map<String, Any>) {
        YandexMetrica.reportEvent(eventName, attributes)
    }
}