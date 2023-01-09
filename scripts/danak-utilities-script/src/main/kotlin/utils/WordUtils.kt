package utils

object WordUtils {
    fun extractWordOutOfLine(inp: String): List<String> {
        val listResult = ArrayList<String>()
        val matches = Regex("fc_n_[\\u0600-\\u065F\\u066A-\\u06EF\\u06FA-\\u06FF \\u200C_]*").findAll(inp)
        matches.iterator().forEach { listResult.add(it.value) }
        listResult.removeIf { t -> t == "fc_" }
        return listResult
    }
}