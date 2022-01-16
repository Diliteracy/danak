package org.onebillion.onecourse.core.manager.download.helpers;

import android.content.Context;
import android.net.Uri;

import org.apache.commons.io.FileUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.onebillion.onecourse.core.manager.download.connections.AssetConnectionResult;
import org.onebillion.onecourse.core.manager.download.connections.IAssetConnection;
import org.onebillion.onecourse.core.manager.download.dbstorage.entities.AssetItem;
import org.onebillion.onecourse.core.manager.download.extensions.InputStreamExtensions;
import org.onebillion.onecourse.core.manager.download.types.FluentResult;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ServerFilesHelper {
    public static String downloadTextFile(IAssetConnection connection, String filePath) {
        try {
            AssetConnectionResult connectionResult = connection.connect(filePath);
            String content = InputStreamExtensions.toString(connectionResult.stream, true);
            connectionResult.disconnect();
            return content;
        } catch (Exception e) {
            return null;
        }
    }

    public static String downloadTextFile(IAssetConnection connection, String filePath, int tryCount) {
        int counter = 0;
        while (counter < tryCount) {
            String res = downloadTextFile(connection, filePath);
            counter++;
            if (res == null) {
                continue;
            }
            return res;
        }
        return null;
    }

    public static FluentResult<List<AssetItem>> loadManifest(IAssetConnection connection,
            int versionCode, String filePath, int tryCount) {
        FluentResult<List<AssetItem>> res = new FluentResult<>();

        // download json file
        String json = downloadTextFile(connection, filePath, tryCount);
        if (json == null) {
            return res.addError("خطا هنگام دانلود لیست فایل ها: " + filePath);
        }

        // parse json file
        try {
            List<AssetItem> items = new ArrayList<>();
            JSONObject root = new JSONObject(json);

            // mohammad: removedFiles will cause crash
//            if (root.has("removedFiles")) {
//                JSONArray removedFiles = root.getJSONArray("removedFiles");
//                for (int i = 0; i < removedFiles.length(); i++) {
//                    items.add(
//                            new AssetItem()
//                                    .setVersion(versionCode)
//                                    .setType("remove")
//                                    .setDone(false)
//                                    .setFile(removedFiles.getString(i))
//                    );
//                }
//            }
            if (root.has("batches")) {
                JSONArray batches = root.getJSONArray("batches");
                for (int i = 0; i < batches.length(); i++) {
                    JSONObject x = batches.getJSONObject(i);
                    String zipFile = x.getString("zip");
                    items.add(
                            new AssetItem()
                                    .setVersion(versionCode)
                                    .setType("download")
                                    .setDone(false)
                                    .setFile(zipFile)
                    );
                }
            }
            res.setValue(items);
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return res.addError("خطا در نگارش لیست فایل ها:‌ " + filePath);
        }
    }

    public static FluentResult<List<AssetItem>> loadManifest(int versionCode, String filePath) {
        FluentResult<List<AssetItem>> res = new FluentResult<>();

        String json = null;
        try {
            json = FileUtils.readFileToString(new File(filePath), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // parse json file
        try {
            List<AssetItem> items = new ArrayList<>();
            JSONObject root = new JSONObject(json);

            // mohammad: removedFiles will cause crash
//            if (root.has("removedFiles")) {
//                JSONArray removedFiles = root.getJSONArray("removedFiles");
//                for (int i = 0; i < removedFiles.length(); i++) {
//                    items.add(
//                            new AssetItem()
//                                    .setVersion(versionCode)
//                                    .setType("remove")
//                                    .setDone(false)
//                                    .setFile(removedFiles.getString(i))
//                    );
//                }
//            }
            if (root.has("batches")) {
                JSONArray batches = root.getJSONArray("batches");
                for (int i = 0; i < batches.length(); i++) {
                    JSONObject x = batches.getJSONObject(i);
                    String zipFile = x.getString("zip");
                    items.add(
                            new AssetItem()
                                    .setVersion(versionCode)
                                    .setType("download")
                                    .setDone(false)
                                    .setFile(zipFile)
                    );
                }
            }
            res.setValue(items);
            return res;
        } catch (Exception e) {
            e.printStackTrace();
            return res.addError("خطا در نگارش لیست فایل ها:‌ " + filePath);
        }
    }
}
