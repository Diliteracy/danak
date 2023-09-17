package org.danakapp.danak.core.asset

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Streaming
import retrofit2.http.Url

/**
 * The DownloadService interface provides methods for downloading files.
 */
interface DownloadService {
    @Streaming
    @GET
    suspend fun downloadFile(@Url url: String): ResponseBody
}