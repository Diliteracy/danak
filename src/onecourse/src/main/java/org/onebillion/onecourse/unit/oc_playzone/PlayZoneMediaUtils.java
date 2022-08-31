package org.onebillion.onecourse.unit.oc_playzone;

import static org.keepchildreninschool.danak.core.cache.PlayZoneMediaManager.MEDIA_DOODLE;
import static org.keepchildreninschool.danak.core.cache.PlayZoneMediaManager.MEDIA_VIDEO;

import android.annotation.SuppressLint;
import android.opengl.GLSurfaceView;

import org.keepchildreninschool.danak.core.FileUtils;
import org.onebillion.controller.OBMainViewController;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PlayZoneMediaUtils {

    public static List<String> mediasNamesForNewFile(int type) {
        @SuppressLint("SimpleDateFormat") String dateString =
                new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss").format(new Date());

        String prefix = "thumb";
        String extension1 = "jpg";
        String extension2 = null;
        if (type == MEDIA_VIDEO) {
            prefix = "video";
            extension2 = "mp4";
        } else if (type == MEDIA_DOODLE) {
            prefix = "doodle";
            extension2 = "png";
        }
        List<String> paths = new ArrayList<>();
        String currentFileName = String.format("%s_%s", prefix, dateString);
        paths.add(String.format("thumb_%s.%s", currentFileName, extension1));
        if (extension2 != null)
            paths.add(String.format("%s.%s", currentFileName, extension2));
        return paths;
    }

    public static void deleteMediaFile(int typeId, String mediaFileName, String thumbnailFileName) {
        if (thumbnailFileName != null) {
            File file = new File(FileUtils.getInstance().pathToMedia(thumbnailFileName));
            file.delete();
        }

        if (typeId == MEDIA_VIDEO || typeId == MEDIA_DOODLE) {
            File file = new File(FileUtils.getInstance().pathToMedia(mediaFileName));
            file.delete();
        }
    }

    public static int[] thumbnailSize() {
        GLSurfaceView gls = OBMainViewController.getInstance().glView();
        return new int[]{(int) (gls.getRight() * 0.15), (int) (gls.getBottom() * 0.15)};
    }
}
