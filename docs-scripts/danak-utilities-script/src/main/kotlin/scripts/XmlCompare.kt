package scripts

import io.FileRW
import io.OpenFileDialog
import javax.swing.filechooser.FileNameExtensionFilter


class XmlCompare : Executable {
    override fun entryPoint() {
        val firstXmlPath = OpenFileDialog(
            title = "Please select the first XML",
            filter = FileNameExtensionFilter("First XML", "xml"),
            isDir = false
        ).open()
        val secondXmlPath = OpenFileDialog(
            title = "Please select the second XML",
            filter = FileNameExtensionFilter("Second XML", "xml"),
            isDir = false
        ).open()
        val lazyError = { throw IllegalStateException("You need to select a path for xml") }
        requireNotNull(firstXmlPath, lazyError)
        requireNotNull(secondXmlPath, lazyError)
        val command = arrayOf("diff", "--brief", "-I", "'REGEXPATTERN'", firstXmlPath, secondXmlPath)
        val p = Runtime.getRuntime().exec(command)
        val changeList = beginCompare(firstXmlPath, secondXmlPath)
    }

    private fun beginCompare(firstXmlPath: String, secondXmlPath: String): List<String> {
        val rawFirstFileLines = FileRW(firstXmlPath).readFileAsLines()
        val rawSecondFileLines = FileRW(secondXmlPath).readFileAsLines()
        val (firstIds, secondIds) = getIdsFromFiles(rawFirstFileLines, rawSecondFileLines)
        val deletedIds = findDifference(firstIds, secondIds)
        val addedIds = findDifference(secondIds, firstIds)
        TODO("Not yet implemented")
    }

    private fun getIdsFromFiles(firstLines: List<String>, secondLines: List<String>): Pair<List<String>, List<String>> {
        val firstIds = firstLines.mapNotNull(this::findIdFromLine)
        val secondIds = secondLines.mapNotNull(this::findIdFromLine)
        return Pair(firstIds, secondIds)
    }

    private fun findIdFromLine(line: String) =
        with(line.trim()) {
            if (startsWith("<unit")) substring(10, 13)
            else null
        }

    private fun findDifference(firstIds: List<String>, secondIds: List<String>): List<String> {
        val iterator = firstIds.listIterator()
        val result= mutableListOf<String>()
        var offset = 0
        var counter = 0
        while (iterator.hasNext()) {
            if (firstIds[counter]!=secondIds[counter-offset]) {
                result.add(firstIds[counter])
                offset++
            }
            counter++
            iterator.next()
        }
        return result
    }

    private fun findAddedIds(firstIds: List<String>, secondIds: List<String>): List<String> {
        TODO()
    }

    private fun findModifiedIds(firstIds: List<String>, secondIds: List<String>): List<String> {
        TODO("Not yet implemented")
    }
}