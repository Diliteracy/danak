package scripts

import io.OpenFileDialog
import utils.SystemUtils
import java.io.File
import javax.swing.filechooser.FileNameExtensionFilter

class VideoThumbnailHelper : Executable  {

   // private var contentDirectory: String? = null

    override fun entryPoint() {

        val img = OpenFileDialog().open(
                "Select a Directory",
                true, null
        )

        val vid = OpenFileDialog(
        ).open("Please select a video", isDir = false,
                FileNameExtensionFilter("mp4 FILES", "mp4"))

        val a: String? = vid?.substringAfterLast("/")
        val b: String? = a?.dropLast(4)


        SystemUtils().runCommand(
                "ffmpeg -itsoffset -0 -i $vid -vcodec mjpeg -vframes 1 -an -f rawvideo -s 640x360 $img/$b.jpg"
        )

    }


}