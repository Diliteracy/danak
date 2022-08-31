package org.keepchildreninschool.danak.feature.play_zone.domain.model

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.onebillion.utils.OBUtils

abstract class PlayZoneMedia {
    abstract val type: String
    abstract val thumbnail: String
    abstract val borderColor: Int
    abstract fun toHashMap(): HashMap<String, String>
}

data class Doodle(
    override val type: String,
    override val thumbnail: String,
    override val borderColor: Int,
    val theme: String,
    val doodle: String
) : PlayZoneMedia() {
    override fun toHashMap(): HashMap<String, String> = hashMapOf(
        "type" to this.type,
        "thumbnail" to this.thumbnail,
        "theme" to this.theme,
        "doodle" to this.doodle
    )
}

data class TypeWrite(
    override val type: String,
    override val thumbnail: String,
    override val borderColor: Int,
    val theme: String,
    val font: String,
    val text: String
) : PlayZoneMedia() {
    override fun toHashMap(): HashMap<String, String> = hashMapOf(
        "type" to this.type,
        "thumbnail" to this.thumbnail,
        "theme" to this.theme,
        "font" to this.font,
        "text" to this.text
    )
}

data class Video(
    override val type: String,
    override val thumbnail: String,
    override val borderColor: Int,
    val video: String,
    val mirrored: String
) : PlayZoneMedia() {
    override fun toHashMap(): HashMap<String, String> = hashMapOf(
        "type" to this.type,
        "thumbnail" to this.thumbnail,
        "video" to this.video,
        "mirrored" to this.mirrored
    )
}

fun toDoodleMedia(hashMap: HashMap<String, String>) = Doodle(
    hashMap["type"]!!,
    hashMap["thumbnail"]!!,
    OBUtils.getInstance().colorFromRGBString(hashMap["borderColor"]!!),
    hashMap["theme"]!!,
    hashMap["doodle"]!!
)

fun toTypeWriteMedia(hashMap: HashMap<String, String>) = TypeWrite(
    hashMap["type"]!!,
    hashMap["thumbnail"]!!,
    OBUtils.getInstance().colorFromRGBString(hashMap["borderColor"]!!),
    hashMap["theme"]!!,
    hashMap["font"]!!,
    hashMap["text"]!!
)

fun toVideoMedia(hashMap: HashMap<String, String>) = Video(
    hashMap["type"]!!,
    hashMap["thumbnail"]!!,
    OBUtils.getInstance().colorFromRGBString(hashMap["borderColor"]!!),
    hashMap["video"]!!,
    hashMap["mirrored"]!!
)

fun mediaStringToHashMap(mediaString: String): HashMap<String, String> {
    return Gson().fromJson(
        mediaString,
        object : TypeToken<HashMap<String, String>>() {}.type
    )
}