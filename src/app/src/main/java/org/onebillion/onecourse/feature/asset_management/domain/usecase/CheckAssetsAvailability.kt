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

class CheckAssetsAvailability @Inject constructor(
    private val assetManagementRepository: AssetManagementRepository
) {
    operator fun invoke(): Resource<Boolean> {
        try {
            // if dev variant is currently being used then assume all assets are already available.
            if (assetManagementRepository.getAssetsDeliveryType() == AssetsDeliveryType.DEV)
                return Resource.Success(true)

            return Resource.Success(assetManagementRepository.isAssetsAvailableOnDevice())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_check_assets_availability))
        }
    }
}