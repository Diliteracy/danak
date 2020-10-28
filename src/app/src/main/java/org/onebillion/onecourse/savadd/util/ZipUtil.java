package org.onebillion.onecourse.savadd.util;

import org.onebillion.onecourse.savadd.types.Runnable2;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * Saeid Farahi: a zip utility
 */
public final class ZipUtil {
    public static class UnzipData {
        public final String zipFileName;
        public final String entryName;
        public final long totalEntries;
        public final long unzippedEntries;
        public final boolean done;

        public UnzipData(String zipFileName, String entryName, long totalEntries, long unzippedEntries, boolean done) {
            this.zipFileName = zipFileName;
            this.entryName = entryName;
            this.totalEntries = totalEntries;
            this.unzippedEntries = unzippedEntries;
            this.done = done;
        }

        public int getPercentage() {
            if (done) {
                return 100;
            }
            return (int) (100 * unzippedEntries / totalEntries);
        }
    }

    public static void unzipAsync(File zipFile, File targetDirectory, Runnable2<UnzipData> progress) throws IOException {
        ZipFile zf = new ZipFile(zipFile);
        int totalEntries = zf.size();
        try {
            zf.close();
        } catch (Exception e) {
        }
        // start unzipping
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            long unzippedEntries = 0;
            String zipFileName = zipFile.getName();

            // send initial data
            progress.run(new UnzipData(zipFileName, null, totalEntries, unzippedEntries, false));

            // unzip
            ZipEntry ze;
            while ((ze = zis.getNextEntry()) != null) {
                unzippedEntries++;
                String entryName = ze.getName();
                File file = new File(targetDirectory, entryName);
                File dir = ze.isDirectory() ? file : file.getParentFile();
                dir.mkdirs();
                if (!ze.isDirectory()) {
                    byte[] buffer = new byte[8192];
                    int count;
                    try (FileOutputStream fout = new FileOutputStream(file)) {
                        while ((count = zis.read(buffer)) != -1)
                            fout.write(buffer, 0, count);
                    }
                    buffer = null;
                }

                // send progress data
                progress.run(new UnzipData(zipFileName, entryName, totalEntries, unzippedEntries, false));
            }

            // send final data
            progress.run(new UnzipData(zipFileName, null, totalEntries, unzippedEntries, true));
        }
    }

    public static void unzip(File zipFile, File targetDirectory) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry ze;
            int count;
            while ((ze = zis.getNextEntry()) != null) {
                File file = new File(targetDirectory, ze.getName());
                File dir = ze.isDirectory() ? file : file.getParentFile();
                dir.mkdirs();
                if (ze.isDirectory()) {
                    continue;
                }
                byte[] buffer = new byte[8192];
                try (FileOutputStream fout = new FileOutputStream(file)) {
                    while ((count = zis.read(buffer)) != -1)
                        fout.write(buffer, 0, count);
                }
                buffer = null;
            }
        }
    }
}
