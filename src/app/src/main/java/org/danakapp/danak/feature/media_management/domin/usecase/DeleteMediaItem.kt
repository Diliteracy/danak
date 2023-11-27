package org.danakapp.danak.feature.media_management.domin.usecase

import kotlinx.coroutines.flow.channelFlow
import org.danakapp.danak.feature.media_management.domin.repository.MediaManagerRepository
import java.io.File
import javax.inject.Inject

/**
DeleteMediaItem is a class that injects a MediaManagerRepository and has an invoke function that takes a File and a Long as parameters.
The invoke function deletes the file using the MediaManagerRepository and updates the user's play zone media list accordingly.

@param mediaManagerRepository the MediaManagerRepository to use for deleting the file
@constructor creates a new DeleteMediaItem instance with the specified MediaManagerRepository
@throws IllegalArgumentException if the mediaManagerRepository parameter is null
 **/
class DeleteMediaItem @Inject constructor(
    private val mediaManagerRepository: MediaManagerRepository
) {

    operator fun invoke(
        file: File,
        userId: Long
    ) = channelFlow {
        if (mediaManagerRepository.deleteFile(file, userId)) {
            val list = mediaManagerRepository.getAllMediaInDirectory()
            send(State.Success(list))
        } else
            send(State.Error("مشکلی در حذف فایل پیش امد."))

    }

    sealed class State {
        data class Success(val files: List<File>?) : State()
        data class Error(val error: String) : State()
    }
}
