package org.danakapp.danak.feature.media_management.domin.usecase

import kotlinx.coroutines.flow.channelFlow
import org.danakapp.danak.feature.media_management.domin.repository.MediaManagerRepository
import java.io.File
import javax.inject.Inject

class DeleteMediaItem  @Inject constructor(
    private val mediaManagerRepository: MediaManagerRepository
) {

    operator fun invoke(file:File) = channelFlow {
        if (mediaManagerRepository.deleteFile(file)) {
            val list = mediaManagerRepository.getAllMediaInDirectory()
            send(if (list.isNotEmpty()) State.Success(list) else GetMediaList.State.EmptyList)
        } else
            send(State.Error("مشکلی در حذف فایل پیش امد."))

    }

    sealed class State {
        data class Success(val files: List<File>?) : State()
        data class Error(val error: String) : State()
    }
}
