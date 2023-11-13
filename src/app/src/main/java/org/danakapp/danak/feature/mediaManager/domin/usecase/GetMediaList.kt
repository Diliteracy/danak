package org.danakapp.danak.feature.mediaManager.domin.usecase

import android.util.Log
import kotlinx.coroutines.flow.channelFlow
import org.danakapp.danak.feature.mediaManager.domin.repository.MediaManagerRepository
import java.io.File
import java.util.logging.Logger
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

    fun moveFile(file: File) {
     val a =   mediaManagerRepository.moveFile(file)
        Log.e("TAG", "moveFile: $a" )
    }


    sealed class State {
        data class Success(val files: List<File>?) : State()
        data class Error(val error: String) : State()
        object EmptyList : State()
    }
}