package org.danakapp.danak.feature.media_manager.domin.usecase

import org.danakapp.danak.feature.media_manager.domin.repository.MediaManagerRepository
import java.io.File
import javax.inject.Inject

class MoveMediaItem @Inject constructor(
    private val mediaManagerRepository: MediaManagerRepository
) {
    operator fun invoke(file: File) =
        mediaManagerRepository.copyFile(file)
}