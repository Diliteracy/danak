package scripts.word

class XmlLineMaker(private val csvLines: List<String>) {
    fun makeLine(line: String): String {
        return try {
            line.split(',')
                .filter(String::isNotEmpty)
                .map(String::trim)
                .joinToString(separator = ",") { replaceEquivalent("fc_$it") }
        } catch (e: Exception) {
            return e.toString()
        }
    }

    private fun replaceEquivalent(word: String): String {
        return try {
            csvLines
                .filter { it.split(",")[0] == word }
                .map { it.split(",")[3] }
                .map { it.replace(" ", "_") }
                .map { it.replace("\u200C", "_") }
                .map { "fc_n_$it" }
                .first()
        } catch (e: Exception) {
            println(word + e)
            throw e
        }
    }

}