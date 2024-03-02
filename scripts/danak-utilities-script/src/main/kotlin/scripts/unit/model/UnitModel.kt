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
){
    companion object {
        fun fromCSVLine(line: String): UnitModel {
            val cells = line.split("|||")
            return UnitModel(
                cells[0],
                cells[1],
                cells[2],
                cells[3],
                cells[4],
                cells[5],
                cells[6],
                cells[7],
                cells[8],
                cells[9],
                cells[10],
                cells[11],
            )
        }

        fun fromOneCourseCSVLine(line: String): UnitModel {
            val cells = line.split("|||")
            return UnitModel(
                cells[1],
                cells[2],
                cells[3],
                cells[4],
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                ""
            )
        }
    }
}
