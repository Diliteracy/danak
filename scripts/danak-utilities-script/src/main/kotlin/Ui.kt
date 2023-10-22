import java.awt.Color
import java.awt.EventQueue
import java.io.File
import java.io.FileNotFoundException
import javax.swing.*
import javax.swing.filechooser.FileNameExtensionFilter
import javax.swing.text.DefaultCaret
import javax.swing.text.Style
import javax.swing.text.StyleConstants


object Ui {
    private val frame = JFrame("Danak Utility")
    private val output = JTextPane()

    fun initializeUi() {
        frame.setSize(600, 700)
        val scroller =
            JScrollPane(output, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED)
        val caret = output.caret as DefaultCaret
        caret.updatePolicy = DefaultCaret.ALWAYS_UPDATE
        scroller.setViewportView(output)
        frame.add(scroller)
        frame.isVisible = true

        output.isEditable = false
    }

    fun println(text: String) {
        val style: Style = output.addStyle("Style", null)
        val styledDocument = output.styledDocument
        styledDocument.insertString(styledDocument.length, text + System.lineSeparator(), style)
    }

    fun println(text: String, color: Color) {
        val style: Style = output.addStyle("Style", null)
        StyleConstants.setForeground(style, color)
        val styledDocument = output.styledDocument
        styledDocument.insertString(styledDocument.length, text + System.lineSeparator(), style)
    }

    fun showInputDialog(title: String, message: String): Any {
        return JOptionPane.showInputDialog(
            frame,
            message,
            title,
            JOptionPane.PLAIN_MESSAGE,
            null,
            null,
            ""
        )
    }

    @Throws(FileNotFoundException::class)
    fun showOpenFileDialog(
        title: String,
        isDir: Boolean?,
        filter: FileNameExtensionFilter?,
        baseDirectory: File = File(".")
    ): String? {
        var result: String? = null
        EventQueue.invokeAndWait {
            with(JFileChooser()) {
                currentDirectory = baseDirectory
                dialogTitle = title
                fileSelectionMode = when (isDir) {
                    true -> JFileChooser.DIRECTORIES_ONLY
                    false -> JFileChooser.FILES_ONLY
                    null -> JFileChooser.FILES_ONLY
                }
                fileFilter = filter
                isAcceptAllFileFilterUsed = false
                result = when (JFileChooser.APPROVE_OPTION) {
                    showOpenDialog(frame) -> selectedFile.toString()
                    else -> null
                }
            }
        }
        return result
    }
}