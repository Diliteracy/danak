package scripts.unit.model

import kotlinx.serialization.Serializable

@Serializable
data class UnitModel(
    val id: String,
    val target: String,
    val config: String,
    val params: String,
    val targetDuration: String,
    val passThreshold: String,
    val lang: String,
    val icon: String,
    val awardStar: String,
    val showBack: String,
    val catAudio: String,
    val ubIndex: String
)