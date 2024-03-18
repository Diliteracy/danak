package org.danakapp.danak.util

import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.feature.media_management.domin.usecase.FileState

fun mapperCopyFileStateToFileState(copyFileState: AssetUtils.CopyFileState): FileState {
    return when (copyFileState) {
        is AssetUtils.CopyFileState.Copied -> FileState.Copied
        is AssetUtils.CopyFileState.Error -> FileState.Error
        is AssetUtils.CopyFileState.PermissionDenied -> FileState.PermissionDenied
    }
}