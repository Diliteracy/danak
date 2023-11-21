package org.danakapp.danak.feature.media_manager.domin.usecase

import kotlinx.coroutines.flow.channelFlow
import org.danakapp.danak.feature.media_manager.domin.repository.MediaManagerRepository
import java.io.File
import javax.inject.Inject

class DeleteMediaItem  @Inject constructor(
    private val mediaManagerRepository: MediaManagerRepository
) {

    operator fun invoke(file:File) = channelFlow {
        if (mediaManagerRepository.deleteFile(file)) {
            val list = mediaManagerRepository.getAllMediaInDirectory()
            send(if (list.isNotEmpty()) GetMediaList.State.Success(list) else GetMediaList.State.EmptyList)
        } else
            send(GetMediaList.State.Error("مشکلی در حذف فایل پیش امد."))

    }
}