package org.danakapp.danak.feature.media_management.domin.usecase

import org.danakapp.danak.feature.media_management.domin.repository.MediaManagerRepository
import java.io.File
import javax.inject.Inject

class MoveMediaItem @Inject constructor(
    private val mediaManagerRepository: MediaManagerRepository
) {
    operator fun invoke(file: File) =
        mediaManagerRepository.copyFile(file)
}