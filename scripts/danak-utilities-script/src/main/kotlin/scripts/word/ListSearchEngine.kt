package scripts.word

import io.FileRW
import io.OpenFileDialog
import scripts.Executable
import scripts.unit.model.UnitModel
import java.io.File
import java.io.FileWriter
import java.nio.charset.Charset
import java.util.*
import javax.swing.filechooser.FileNameExtensionFilter

class ListSearchEngine : Executable {
    override fun entryPoint() {
        val pathToSourceCSV = OpenFileDialog(
        ).checkAndOpen(
            OpenFileDialog.DefAddressEnum.CSV, "Please select the [SOURCE] CSV", isDir = false,
            FileNameExtensionFilter("CSV FILES", "csv")
        )
        val pathToTargetCSV = OpenFileDialog(
        ).checkAndOpen(
            OpenFileDialog.DefAddressEnum.CSV, "Please select the [TARGET] CSV", isDir = false,
            FileNameExtensionFilter("CSV FILES", "csv")
        )

        val sourceLines = FileRW(pathToSourceCSV!!).readFileAsLines()
        val targetLines = FileRW(pathToTargetCSV!!).readFileAsLines()

        val pathToResultFile = OpenFileDialog(
        ).checkAndOpen(
            OpenFileDialog.DefAddressEnum.CSV, "Please select the result file", isDir = false,
            FileNameExtensionFilter("TEXT FILES", "txt")
        )
        val outputFile = File("$pathToResultFile.txt")

        for (i in 1 until sourceLines.size) {
            val sourceLine = sourceLines[i]
            val sourceModel = UnitModel.fromOneCourseCSVLine(sourceLine)
            if (sourceModel.target.isEmpty()) continue
            val similarityScores = mutableMapOf<UnitModel, Double>()

            for (j in 1 until targetLines.size) {
                val targetLine = targetLines[j]
                val targetModel = UnitModel.fromCSVLine(targetLine)

                // Calculate similarity between sourceModel and targetModel
                val similarityScore = calculateSimilarity(sourceModel, targetModel)

                similarityScores[targetModel] = similarityScore
            }

            // Sort similarityScores by descending order of similarity score
            val sortedSimilarityScores = similarityScores.toList().sortedByDescending { it.second }

            // Output the top five most similar items
            FileWriter(outputFile, true).use { fileWriter ->
                fileWriter.buffered().use { out ->
                    out.write("[[[line number=${i + 1} source]]]\t$sourceModel\n")
                    sortedSimilarityScores.take(10).forEach {(model, score) ->
                        out.write("[[[line number=${i + 1} score=${score}]]]\t$model\n")
                    }
                    out.newLine()
                    out.newLine()
                    out.newLine()
                }
            }
        }


    }


    private fun calculateSimilarity(sourceModel: UnitModel, targetModel: UnitModel): Double {
        // Weight for params similarity
        val paramsWeight = 0.5

        // Calculate similarity for target and config fields
        val targetConfigSimilarity = if (sourceModel.target == targetModel.target && sourceModel.config == targetModel.config) 1.0 else 0.0

        // Calculate similarity for params field
        val paramsSimilarity = calculateParamsSimilarity(sourceModel.params, targetModel.params)

        // Combine similarity scores with weights
        val totalSimilarity = targetConfigSimilarity + (paramsSimilarity * paramsWeight)

        return totalSimilarity
    }

    private fun calculateParamsSimilarity(params1: String, params2: String): Double {
        // Split the strings into segments using the '/' delimiter
        val segments1 = params1.split('/')
        val segments2 = params2.split('/')

        // Calculate the number of segments in each string
        val numSegments = maxOf(segments1.size, segments2.size)

        // Calculate similarity score for each corresponding segment and sum them up
        var totalSimilarity = 0.0
        for (i in 0 until numSegments) {
            val segment1 = if (i < segments1.size) segments1[i] else ""
            val segment2 = if (i < segments2.size) segments2[i] else ""

            // Calculate similarity score for the current segment
            val segmentSimilarity = calculateSegmentSimilarity(segment1, segment2)

            // Add segment similarity score to the total
            totalSimilarity += segmentSimilarity
        }

        // Normalize total similarity score by dividing by the number of segments
        return totalSimilarity / numSegments
    }

    // Function to calculate similarity score for two segments
    private fun calculateSegmentSimilarity(segment1: String, segment2: String): Double {
        val maxLength = maxOf(segment1.length, segment2.length)
        var similaritySum = 0.0

        // Calculate similarity character by character for the segments
        for (i in 0 until maxLength) {
            val char1 = if (i < segment1.length) segment1[i] else '\u0000' // '\u0000' represents null character
            val char2 = if (i < segment2.length) segment2[i] else '\u0000'

            if (char1 == char2) {
                similaritySum += 1.0 // Increase similarity score for matching characters
            }
        }

        // Normalize similarity score by dividing by maximum possible similarity
        return similaritySum / maxLength
    }
}
