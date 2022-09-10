package org.keepchildreninschool.danak.feature.telemetry.domain.usecase

import org.keepchildreninschool.danak.core.logger.Logger
import javax.inject.Inject

class SetErrorEnvironmentValues @Inject constructor(
    private val logger: Logger
) {
    operator fun invoke(environmentValues: HashMap<String, String>) {
        try {
            environmentValues.map {
                logger.putErrorEnvironmentValue(it.key, it.value)
            }
        } catch (e: Exception) {
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
        }
    }
}