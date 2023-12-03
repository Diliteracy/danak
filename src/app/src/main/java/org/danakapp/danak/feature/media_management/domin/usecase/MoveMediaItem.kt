package org.danakapp.danak.feature.media_management.domin.usecase

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import okhttp3.internal.notify
import org.danakapp.danak.feature.media_management.domin.repository.MediaManagerRepository
import java.io.File
import javax.inject.Inject

/**
MoveMediaItem is a class that injects a MediaManagerRepository and has an invoke function that takes a File as a parameter.

@param mediaManagerRepository the MediaManagerRepository to use for copying the file
@constructor creates a new MoveMediaItem instance with the specified MediaManagerRepository
@throws IllegalArgumentException if the mediaManagerRepository parameter is null
 **/

class MoveMediaItem @Inject constructor(
    private val mediaManagerRepository: MediaManagerRepository
) {
    operator fun invoke(file: File) = channelFlow {
        send(FileState.Loading)
        delay(100)
        send(mediaManagerRepository.copyFile(file))
    }
}


sealed class FileState {
    object Copied : FileState()
    object Loading : FileState()
    object Error : FileState()
    object PermissionDenied : FileState()
}