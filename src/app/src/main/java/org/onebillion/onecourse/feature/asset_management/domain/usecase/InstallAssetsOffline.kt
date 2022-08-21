package org.onebillion.onecourse.feature.asset_management.domain.usecase

import android.text.TextUtils
import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.asset_management.domain.model.AssetsInstallationStatus
import org.onebillion.onecourse.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class InstallAssetsOffline @Inject constructor(
    private val assetManagementRepository: AssetManagementRepository
) {
    operator fun invoke() = flow<Resource<AssetsInstallationStatus>> {
        try {
            assetManagementRepository.startOfflineInstallation().collect {
                when {
                    it.isAllItemsDone -> emit(Resource.Success(AssetsInstallationStatus()))
                    it.errors.size == 1 && it.errors[0] == "" -> emit(
                        Resource.Error(StringResource(R.string.error_install_assets))
                    )
                    it.errors.isNotEmpty() -> emit(
                        Resource.Error(
                            StringResource(
                                R.string.custom,
                                TextUtils.join("\n", it.errors)
                            )
                        )
                    )
                    it.isCurrentItemDone -> emit(
                        Resource.Loading(
                            AssetsInstallationStatus(
                                progress = 0,
                                totalItems = it.totalItems,
                                doneItems = it.doneItems
                            )
                        )
                    )
                    else -> emit(
                        Resource.Loading(
                            AssetsInstallationStatus(
                                progress = it.currentItemProgress,
                                totalItems = it.totalItems,
                                doneItems = it.doneItems
                            )
                        )
                    )
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(Resource.Error(StringResource(R.string.error_install_assets)))
        }
    }
}