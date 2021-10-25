package scripts.list

import kotlinx.serialization.Serializable

@Serializable
data class ListModel(
    val name: String,
    val presenterName: String,
    val token: Int,
    val order: Int,
    val units: List<List<String>>
)