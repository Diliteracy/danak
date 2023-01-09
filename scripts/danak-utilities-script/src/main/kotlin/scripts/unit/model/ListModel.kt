package scripts.unit.model

import kotlinx.serialization.Serializable

@Serializable
data class ListModel(
    val name: String,
    val presenterName: String,
    val token: Int,
    val order: Int,
    val sessionUnitCount: Int,
    val units: List<List<String>>
)