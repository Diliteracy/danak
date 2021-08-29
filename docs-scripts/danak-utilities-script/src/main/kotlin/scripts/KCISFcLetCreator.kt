package scripts

import io.FileRW
import io.OpenFileDialog
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import javax.swing.filechooser.FileNameExtensionFilter

class KCISFcLetCreator : Executable {
    override fun entryPoint() {

        val q = "\""
        var fileName : String?
        val pathToCSV = OpenFileDialog(
        ).checkAndOpen(OpenFileDialog.DefAddressEnum.CSV, "Please select CSV", isDir = false,
                FileNameExtensionFilter("CSV FILES", "csv"))

        val dir = OpenFileDialog().open(
                "Select a Directory",
                true, null
        )

        for (line in FileRW(pathToCSV!!).readFileAsLines()) {
            var txt = ""
            var timingsText = ""
            val str = line.split(",")
            var a = str[2]
            fileName = str[3]
            a = a.trim()
            val b = a.split(" ")
            for (i in b) {

                txt += "<timing id= $q${b.indexOf(i)}$q start=0 end=0 text=$q$i$q/>\n"
                timingsText += i + " - "
            }
            timingsText = timingsText.dropLast(2)
            timingsText = q + timingsText + q

            timingsText = "<timings text=$timingsText>"
            var etpaTxt  : String?
            etpaTxt = "<xml>\n" +
                    "<creator name=\"program\">KCIS-fc-let-creator</creator>\n" +
                    timingsText + "\n" +
                    txt +
                    "</timings>\n" +
                    "</xml>"

            val myfile = File(dir + "/fc_let_n_$fileName.etpa")
            myfile.writeText(etpaTxt)

        }

    }
}
