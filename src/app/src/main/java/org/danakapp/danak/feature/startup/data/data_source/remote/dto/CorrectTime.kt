package org.danakapp.danak.feature.startup.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass


@JsonClass(generateAdapter = true)
data class CorrectTime(
    @Json(name = "abbreviation")
    val abbreviation: String? = null,
    @Json(name = "client_ip")
    val clientIp: String? = null,
    @Json(name = "datetime")
    val datetime: String? = null,
    @Json(name = "day_of_week")
    val dayOfWeek: Int? = null,
    @Json(name = "day_of_year")
    val dayOfYear: Int? = null,
    @Json(name = "dst")
    val dst: Boolean? = null,
    @Json(name = "dst_from")
    val dstFrom: Any? = null,
    @Json(name = "dst_offset")
    val dstOffset: Int? = null,
    @Json(name = "dst_until")
    val dstUntil: Any? = null,
    @Json(name = "raw_offset")
    val rawOffset: Int? = null,
    @Json(name = "timezone")
    val timezone: String? = null,
    @Json(name = "unixtime")
    val unixtime: Int? = null,
    @Json(name = "utc_datetime")
    val utcDatetime: String? = null,
    @Json(name = "utc_offset")
    val utcOffset: String? = null,
    @Json(name = "week_number")
    val weekNumber: Int? = null
)