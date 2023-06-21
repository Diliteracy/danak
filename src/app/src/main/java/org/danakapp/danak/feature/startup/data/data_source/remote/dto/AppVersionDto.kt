package org.danakapp.danak.feature.startup.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import org.danakapp.danak.feature.startup.domain.model.AppVersion

@JsonClass(generateAdapter = true)
data class AppVersionDto(
    @Json(name = "version") val versionCode: Int,
    @Json(name = "tag") val versionName: String
)

fun AppVersionDto.toAppVersion() = AppVersion(
    versionCode = this.versionCode,
    VersionName = this.versionName
)
