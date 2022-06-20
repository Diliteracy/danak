package org.onebillion.onecourse;

import android.Manifest;
import android.app.ActivityManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.renderscript.RenderScript;
import android.util.DisplayMetrics;
import android.util.LayoutDirection;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.os.HandlerCompat;

import com.yandex.metrica.YandexMetrica;

import org.keepchildreninschool.core.FileUtils;
import org.keepchildreninschool.core.cache.PreferencesManager;
import org.keepchildreninschool.core.database.ApplicationDatabase;
import org.keepchildreninschool.core.download.AssetManager;
import org.keepchildreninschool.core.download.IAssetManager;
import org.onebillion.controller.OBMainViewController;
import org.onebillion.controller.OBSectionController;
import org.onebillion.media.OBAudioManager;
import org.onebillion.onecourse.core.manager.unit.UnitManager;
import org.onebillion.onecourse.mainui.controller.SessionController;
import org.onebillion.opengl.OBGLView;
import org.onebillion.opengl.OBRenderer;
import org.onebillion.receiver.OBBatteryReceiver;
import org.onebillion.utils.ConfigManager;
import org.onebillion.utils.OBLogger;
import org.onebillion.utils.OBSystemsManager;
import org.onebillion.utils.OBUtils;

import java.io.File;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.locks.ReentrantLock;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * MainActivity
 * Core of the Application.
 * Initialises OPENGL, Settings, wakes up receivers
 * Attaches OBMainViewController to the views.
 *
 * @see OBMainViewController
 */

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {
    public static MainActivity mainActivity; // TODO: remove this

    private static final int REQUEST_ALL = 4;
    private static final String[] PERMISSION_ALL = {
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.CHANGE_WIFI_STATE,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CAMERA,
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.ACCESS_WIFI_STATE
    };

    // joker: executors for async operations in favor of AsyncTask
    private final ExecutorService executorService = Executors.newFixedThreadPool(32);
    private final Handler mainThreadHandler = HandlerCompat.createAsync(Looper.getMainLooper());

    // joker: provide IAssetManager
    private IAssetManager assetManager;
    private ProgressDialog unitManagerLoading;

    private OBMainViewController mainViewController;
    private OBGLView glSurfaceView;
    private OBRenderer renderer;
    private ReentrantLock suspendLock = new ReentrantLock();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // joker moved this to here to prevent nullpointer exception in OBSQLiteHelper.java constructor
        mainActivity = this;

        OBUtils.createInstance(
                getAssetManager(),
                getContentResolver(),
                Typeface.createFromAsset(MainActivity.mainActivity.getAssets(),
                        "onebillionreader-Regular.otf"),
                getResources()
        );
        FileUtils.createInstance(this);
        PreferencesManager.createInstance(this);

        OBLogger.log("MainActivity.onCreate");

        this.requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        OBSystemsManager.init(this,
                new OBBatteryReceiver(this::onBatteryStatusReceived),
                BuildConfig.VERSION_NAME);

        setVolumeControlStream(AudioManager.STREAM_MUSIC);

        // Hide Status Bar
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);

        OBSystemsManager.printBuildVersion(BuildConfig.VERSION_NAME);

//        doGLStuff();

        setupWindowVisibilityFlags();

        setContentView(R.layout.activity_main);

        try {
            new OBAudioManager();

            setUpConfig();
//            if (isAllPermissionGranted()) {
//                setUpData();
//            }

            ((ThreadPoolExecutor) AsyncTask.THREAD_POOL_EXECUTOR).setCorePoolSize(20);
            OBLogger.log("onCreate ended");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mainViewController != null) {
            mainViewController.onPause();
        }
        if (renderer != null) {
            glSurfaceView.onPause();
        }

        suspendLock.lock();
        OBSystemsManager.sharedManager.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        OBSystemsManager.sharedManager.onDestroy();
    }

    @Override
    protected void onResume() {
        OBSystemsManager.sharedManager.onResume();
        super.onResume();
        // set locale to english after resume
        OBUtils.runOnMainThread(() -> {
            Configuration config = getBaseContext().getResources().getConfiguration();
            if (config.getLayoutDirection() == LayoutDirection.RTL) {
                setActivityLanguage();
            }
        });

        if (mainViewController != null)
            mainViewController.onResume();
        if (renderer != null) {
            glSurfaceView.onResume();
        }

        setupWindowVisibilityFlags();

        try {
            suspendLock.unlock();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    protected void onStart() {
        super.onStart();

        OBSystemsManager.sharedManager.onStart();

        OBSystemsManager.sharedManager.runChecks();
    }

    @Override
    protected void onStop() {
        OBSystemsManager.sharedManager.onStop();
        super.onStop();
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_ALL) {
            if (isAllPermissionGranted()) {
                // TODO
//                if (downloadFilesNeeded()) {
               // setUpData();
//                }
            }
        }
    }

    private boolean isAllPermissionGranted() {
        boolean allPermissionsOK = true;
        for (String permission : PERMISSION_ALL) {
            boolean permissionGranted = selfPermissionGranted(permission) == PackageManager.PERMISSION_GRANTED;
            OBLogger.log("MainActivity.Permission " + (permissionGranted ? "" : "NOT ") + "granted: " + permission);
            allPermissionsOK = allPermissionsOK && permissionGranted;
        }
        if (!allPermissionsOK)
            ActivityCompat.requestPermissions(this, PERMISSION_ALL, REQUEST_ALL);

        return allPermissionsOK;
    }

    private int selfPermissionGranted(String permission) {
        // For Android < Android M, self permissions are always granted.
        int result = PackageManager.PERMISSION_GRANTED;

        if (isSDKCompatible()) {
            return ActivityCompat.checkSelfPermission(MainActivity.mainActivity.getApplicationContext(), permission);
        }
        return result;
    }

    private boolean isSDKCompatible() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M;
    }

    private void onBatteryStatusReceived() {
        if (mainViewController != null)
            mainViewController.onBatteryStatusReceived();
    }

    private void setupWindowVisibilityFlags() {
        final int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;

        final View decorView = getWindow().getDecorView();
        decorView.setOnSystemUiVisibilityChangeListener(visibility -> {
            if ((visibility & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                decorView.setSystemUiVisibility(flags);
            }
        });

        decorView.setSystemUiVisibility(flags);

        // disable the lock screen when the app is running
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
    }

    private void setUpData() {
        //  joker: asset handling

        // callback
        OBUtils.RunLambda completion = () -> {
            if (PreferencesManager.getInstance()
                    .getUnitExtraDataManager().shouldUpdateUnitsInDb()) {

                OBUtils.runOnMainThread(() -> unitManagerLoading = ProgressDialog.show(
                        this, "", "در حال تکمیل فرایند نصب. لطفا شکیبا باشید...", true));

                ApplicationDatabase database = ApplicationDatabase.getInstance(this);
                File assetPath = getFilesDir();
                assetPath = new File(assetPath, "assets");
                UnitManager manager = new UnitManager(database, assetPath);
                manager.updateListsAndUnits();

                PreferencesManager.getInstance().getUnitExtraDataManager().setShouldUpdateUnitsInDb(false);

                OBUtils.runOnMainThread(() -> unitManagerLoading.dismiss());
            }

            OBUtils.runOnMainThread(() -> {
                Configuration config = getBaseContext().getResources().getConfiguration();
                if (config.getLayoutDirection() == LayoutDirection.RTL) {
                    setActivityLanguage();
                }
                loadMainViewController();
            });
        };

        // check assets and download missing assets
        getAssetManager().run(() -> {
            try {
                completion.run();
            } catch (Exception e) {
                YandexMetrica.reportError(
                        e.getMessage() != null ? e.getMessage() : "Error in setUpData()",
                        e.getCause());

                // any exception in the process of populating database could cause a crash on next
                // launches so we must redo the process to ensure that it was successful
                PreferencesManager.getInstance().getUnitExtraDataManager().setShouldUpdateUnitsInDb(true);
            }
        });
    }

    private void loadMainViewController() {
//        OBMainViewController.createInstance(
//                glSurfaceView,
//                renderer,
//                findViewById(android.R.id.content),
//                RenderScript.create(this),
//                (CameraManager) getSystemService(Context.CAMERA_SERVICE),
//                suspendLock,
//                new OBMainViewController.MainViewControllerStatusListener() {
//                    @Override
//                    public void onPrepared() {
//                        SessionController.getInstance().initialize();
//                    }
//
//                    @Override
//                    public void onSectionStarted(OBSectionController controller) {
//                        SessionController.getInstance().onSectionStarted(controller);
//                    }
//
//                    @Override
//                    public void onBackButtonClicked(OBSectionController previousSection,
//                                                    OBSectionController currentSection) {
//                        SessionController.getInstance()
//                                .onBackButtonClicked(previousSection, currentSection);
//                    }
//
//                    @Override
//                    public void onSectionPopped(OBSectionController currentController,
//                                                OBSectionController nextController) {
//                        SessionController.getInstance().onSectionPopped(nextController);
//                        SessionController.getInstance().onSectionExited(currentController);
//                    }
//
//                    @Override
//                    public void onSectionFin(OBSectionController controller) {
//                        SessionController.getInstance().unitCompleted(controller);
//                    }
//
//                    @Override
//                    public void onBackToPlayZoneMenu(String thumbnail) {
//                        SessionController.getInstance().onBackToPlayZoneMenu(thumbnail);
//                    }
//
//                    @Override
//                    public void onBatteryStatusReceived() {
//                        SessionController.getInstance().onBatteryStatusReceived();
//                    }
//                }
//        );
        mainViewController = OBMainViewController.getInstance();
    }

    private void doGLStuff() {
        glSurfaceView = new OBGLView(this);
        glSurfaceView.setPreserveEGLContextOnPause(true);
        // Check if the system supports OpenGL ES 2.0.
        final ActivityManager activityManager =
                (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);

        final ConfigurationInfo configurationInfo =
                activityManager.getDeviceConfigurationInfo();
        /*

        final boolean supportsEs2 = configurationInfo.reqGlEsVersion >= 0x20000;
         */
        // Even though the latest emulator supports OpenGL ES 2.0,
        // it has a bug where it doesn't set the reqGlEsVersion so
        // the above check doesn't work. The below will detect if the
        // app is running on an emulator, and assume that it supports
        // OpenGL ES 2.0.
        final boolean supportsEs2 =
                configurationInfo.reqGlEsVersion >= 0x20000
                        || Build.FINGERPRINT.startsWith("generic")
                        || Build.FINGERPRINT.startsWith("unknown")
                        || Build.MODEL.contains("google_sdk")
                        || Build.MODEL.contains("Emulator")
                        || Build.MODEL.contains("Android SDK built for x86");

        if (supportsEs2) {
            // Request an OpenGL ES 2.0 compatible context.
            glSurfaceView.setEGLContextClientVersion(2);

            // Assign our renderer.
            glSurfaceView.setRenderer(renderer = new OBRenderer());
        } else {
            Toast.makeText(this, "This device does not support OpenGL ES 2.0.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
    }

    private void setUpConfig() {
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        int w = metrics.widthPixels;
        int h = metrics.heightPixels;
        ConfigManager.getInstance().updateGraphicScale(w, h);

        ConfigManager.getInstance().updateConfigPaths(
                ConfigManager.getInstance().getAppMainFolder(), true);

    }

    private IAssetManager getAssetManager() {
        if (assetManager == null) {
            try {
                assetManager = new AssetManager(MainActivity.mainActivity, mainThreadHandler, executorService,
                        BuildConfig.ASSETS_SERVER, BuildConfig.VERSION_CODE, BuildConfig.ASSETS_TYPE,
                        getSupportFragmentManager());
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        return assetManager;
    }

    private void setActivityLanguage() {
        Locale locale = new Locale("en_US");
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        config.setLayoutDirection(locale);
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
    }
}

