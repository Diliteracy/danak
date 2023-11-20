package org.danakapp.danak.feature.mediaManager.domin.usecase

import kotlinx.coroutines.flow.channelFlow
import org.danakapp.danak.feature.mediaManager.domin.repository.MediaManagerRepository
import java.io.File
import javax.inject.Inject


class GetMediaList @Inject constructor(
    private val mediaManagerRepository: MediaManagerRepository
) {

    operator fun invoke() = channelFlow {

        val list = mediaManagerRepository.getAllMediaInDirectory()
        send(if (list.isNotEmpty()) State.Success(list) else State.EmptyList)

    }

    fun deleteFile(file: File) = channelFlow {
        if (mediaManagerRepository.deleteFile(file)) {
            val list = mediaManagerRepository.getAllMediaInDirectory()
            send(if (list.isNotEmpty()) State.Success(list) else State.EmptyList)
        } else
            send(State.Error("مشکلی در حذف فایل پیش امد."))


    }

    fun copyFile(file: File) =
    mediaManagerRepository.copyFile(file)




    sealed class State {
        data class Success(val files: List<File>?) : State()
        data class Error(val error: String) : State()
        object EmptyList : State()
    }

}