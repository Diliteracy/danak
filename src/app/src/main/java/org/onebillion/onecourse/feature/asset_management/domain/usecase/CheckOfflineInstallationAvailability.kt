package org.onebillion.onecourse.feature.asset_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.asset_management.domain.model.AssetsDeliveryType
import org.onebillion.onecourse.feature.asset_management.domain.repository.AssetManagementRepository
import org.onebillion.onecourse.feature.battery.domain.model.BatteryStatus
import org.onebillion.onecourse.feature.battery.domain.repository.BatteryRepository
import javax.annotation.meta.When
import javax.inject.Inject

class CheckOfflineInstallationAvailability @Inject constructor(
    private val assetManagementRepository: AssetManagementRepository
) {
    operator fun invoke(): Resource<Boolean> {
        return try {
            Resource.Success(assetManagementRepository.isOfflineInstallationAvailable())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_offline_installation_availability))
        }
    }
}