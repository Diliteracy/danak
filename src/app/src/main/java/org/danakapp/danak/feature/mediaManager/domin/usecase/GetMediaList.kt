package org.danakapp.danak.feature.mediaManager.domin.usecase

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


    sealed class State {
        data class Success(val files: List<File>?) : State()
        object EmptyList : State()
    }
}