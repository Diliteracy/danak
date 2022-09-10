package org.keepchildreninschool.danak.feature.asset_management.domain.usecase

import android.text.TextUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.asset_management.domain.model.AssetsInstallationStatus
import org.keepchildreninschool.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class InstallAssetsOffline @Inject constructor(
    private val logger: Logger,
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
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(Resource.Error(StringResource(R.string.error_install_assets)))
        }
    }
}