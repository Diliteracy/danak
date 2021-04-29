package org.onebillion.onecourse.mainui.activity;

import android.Manifest;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ConfigurationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.PointF;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.LayoutDirection;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.os.HandlerCompat;

import org.onebillion.onecourse.BuildConfig;
import org.onebillion.onecourse.R;
import org.onebillion.onecourse.core.cache.PreferencesManager;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.UnitListEntity;
import org.onebillion.onecourse.core.database.entity.UserActivityEntity;
import org.onebillion.onecourse.core.database.entity.UserEntity;
import org.onebillion.onecourse.core.database.old.DBSQL;
import org.onebillion.onecourse.core.manager.download.AssetManager;
import org.onebillion.onecourse.core.manager.download.IAssetManager;
import org.onebillion.onecourse.core.manager.unit.UnitManager;
import org.onebillion.onecourse.core.media.OBAudioManager;
import org.onebillion.onecourse.core.media.OBImageManager;
import org.onebillion.onecourse.core.utils.OBSystemsManager;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OBMainViewController;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.opengl.OBGLView;
import org.onebillion.onecourse.opengl.OBRenderer;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.locks.ReentrantLock;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

import static android.R.attr.targetSdkVersion;

/**
 * MainActivity
 * Core of the Application.
 * Initialises OPENGL, Settings, wakes up receivers
 * Attaches OBMainViewController to the views.
 *
 * @see OBMainViewController
 */

public class MainActivity extends AppCompatActivity {
    // joker: executors for async operations in favor of AsyncTask
    ExecutorService executorService = Executors.newFixedThreadPool(32);
    Handler mainThreadHandler = HandlerCompat.createAsync(Looper.getMainLooper());

    // joker: provide IAssetManager
    private IAssetManager assetManager;

    public IAssetManager getAssetManager() {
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

    public static final int REQUEST_EXTERNAL_STORAGE = 1,
            REQUEST_ALL = 4;

    public static String TAG = "onecourse";

    public static MainActivity mainActivity;
    public static OBMainViewController mainViewController;
    public static Typeface standardTypeFace;

    private static final String[] PERMISSION_ALL = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.CHANGE_WIFI_STATE,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CAMERA,
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE,
            Manifest.permission.ACCESS_WIFI_STATE
    };

    public OBGLView glSurfaceView;
    public OBRenderer renderer;
    public ReentrantLock suspendLock = new ReentrantLock();
    public float sfxMasterVolume = 1.0f;
    public Map<String, Float> sfxVolumes = new HashMap<>();

    public static OBGroup armPointer() {
        OBGroup arm = OBImageManager.sharedImageManager().vectorForName("arm_sleeve");
        OBControl anchor = arm.objectDict.get("anchor");
        if (anchor != null) {
            PointF pt = arm.convertPointFromControl(anchor.position(), anchor.parent);
            PointF rpt = OB_Maths.relativePointInRectForLocation(pt, arm.bounds());
            arm.anchorPoint = rpt;
        } else
            arm.anchorPoint = new PointF(0.64f, 0);
        //
        int skincol = KCIS_ConfigManager.getInstance().getSkinColour(0);
        arm.substituteFillForAllMembers("skin.*", skincol);
        arm.setRasterScale(KCIS_ConfigManager.getInstance().getInternalGraphicScale());
        return arm;
    }

    //    joker: set language
    private void setActivityLanguage() {
        Locale locale = new Locale("en_US");
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        config.setLayoutDirection(locale);
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
    }

    //    joker: set to Left-To-Right
    private void setToLTRAndRestart() {
        Configuration config = getBaseContext().getResources().getConfiguration();
        if (config.getLayoutDirection() == LayoutDirection.RTL) {
            setActivityLanguage();
            restartApplication();
//            recreate();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // joker moved this to here to prevent nullpointer exception in OBSQLiteHelper.java constructor
        mainActivity = this;

        MainActivity.log("MainActivity.onCreate");

        this.requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        OBSystemsManager.init(this);
        //
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread paramThread, Throwable paramThrowable) {
                MainActivity.log("Details of unhandled exception:");

                paramThrowable.printStackTrace();

//                if (KCIS_ConfigManager.getInstance().shouldAppRestartAfterCrash()) {
//                    MainActivity.log("Caught unhandled exception. Restarting App");
//                    // TODO: restart?
//                } else {
//                    Toast.makeText(MainActivity.mainActivity, "Application has crashed due to uncaught exception", Toast.LENGTH_LONG).show();
//                }
                OBSystemsManager.sharedManager.shutdownProcedures();
                System.exit(0);
            }
        });

        setVolumeControlStream(AudioManager.STREAM_MUSIC);

        // Hide Status Bar
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);

        // this flag disables screenshots
        if (!KCIS_ConfigManager.getInstance().isDebugEnabled()) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }

        OBSystemsManager.printBuildVersion();

        doGLStuff();

        setupWindowVisibilityFlags();

        setContentView(R.layout.activity_main);

        try {
            new OBAudioManager();

            setUpConfig();
            if (isAllPermissionGranted()) {
                // TODO
//                if (downloadFilesNeeded()) {
                    setUpData();
//                }

                OBUtils.runOnMainThread(this::setToLTRAndRestart);
                loadMainViewController();
            }

            ((ThreadPoolExecutor) AsyncTask.THREAD_POOL_EXECUTOR).setCorePoolSize(20);
            log("onCreate ended");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setupWindowVisibilityFlags() {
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

    public void setUpData() {
        // TODO
//        assetManager.downloadNewFiles();
//        unitManager.loadUnitsIntoDataBase();


        // TODO: clean up
        OBUtils.runOnMainThread(() -> {

            OBSystemsManager.sharedManager.unzipAssetsIfFound(() -> {

                //  joker: asset handling ///////////////////////

                // callback
                OBUtils.RunLambda completion = () -> {
                    // TODO fix path
//                    if (new PreferencesManager(this)
//                            .getUnitExtraDataManager().shouldUpdateUnitsInDb()) {
                    if (true) {
                        List<File> paths = KCIS_ConfigManager.getInstance().getExternalAssetsSearchPaths();
                        ApplicationDatabase database = ApplicationDatabase.getInstance(this);
                        UnitManager manager = new UnitManager(database, paths.get(0).exists() ? paths.get(0) : paths.get(1));
                        manager.loadUnits();

                        doOnIOThread(() -> {
                            DBSQL db = null;
                            int lastVersionUnitStep = -1;
                            String key = "";
                            try {
                                db = new DBSQL(false);
                                db.beginTransaction();
                                Cursor cursor1 = db.select("SELECT MAX(unitid) FROM unitinstances");
                                if (cursor1.moveToFirst())
                                    lastVersionUnitStep = cursor1.getInt(0);
                                Cursor cursor2 = db.select("SELECT key FROM units WHERE unitid = 1");
                                if (cursor2.moveToFirst())
                                    key = cursor2.getString(0);
                            } catch (Exception e) {
                                e.printStackTrace();
                            } finally {
                                if(db != null)
                                    db.commitTransaction();
                            }

                            if (lastVersionUnitStep != -1 && !key.equals("")) {
                                String listName = key.startsWith("1.1.1") ? "danak1.xml" : "danak2.xml";
                                long listId = database.listDAO().getListIdByName(listName);
                                UnitListEntity unitListEntity = database.unitListDAO()
                                        .getUnitList(listId, lastVersionUnitStep);
                                long currentUserId = new PreferencesManager(this)
                                        .getUnitExtraDataManager().getCurrentUser();
                                if (currentUserId == -1) {
                                    // TODO: user menu?
                                    currentUserId = doOnIOThread(() -> database.userDAO()
                                            .createUser(new UserEntity("danak", "user")));
                                    new PreferencesManager(this).getUnitExtraDataManager()
                                            .setCurrentUser(currentUserId);
                                }
                                database.userActivityDAO().setUserActivity(
                                        new UserActivityEntity(currentUserId,
                                                unitListEntity.getId(),
                                                System.currentTimeMillis(), false));
                            }
                        });
                    }
                };

                // check assets and download missing assets
                getAssetManager().run(() -> OBUtils.runOnMainThread(completion));

                ////////////////////////////////////////////////

            });
        });


    }

    public void loadMainViewController() {
        mainViewController = new OBMainViewController(MainActivity.mainActivity);
    }

    public void doGLStuff() {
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

    public void setUpConfig() {
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        int w = metrics.widthPixels;
        int h = metrics.heightPixels;
        KCIS_ConfigManager.getInstance().updateGraphicScale(w, h);

        KCIS_ConfigManager.getInstance().updateConfigPaths(
                KCIS_ConfigManager.getInstance().getAppMainFolder(), true);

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
        setActivityLanguage();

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

    public void onBatteryStatusReceived() {
        if (mainViewController != null)
            mainViewController.onBatteryStatusReceived();
    }

    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_ALL) {
            if (isAllPermissionGranted()) {
                // TODO
//                if (downloadFilesNeeded()) {
                setUpData();
//                }
                OBUtils.runOnMainThread(this::setToLTRAndRestart);
                loadMainViewController();
            }
        }
    }

    public boolean isAllPermissionGranted() {
        return isAllPermissionGranted(true);
    }

    public boolean isAllPermissionGranted(boolean requestIfNotGranted) {
        boolean allPermissionsOK = true;
        for (String permission : PERMISSION_ALL) {
            boolean permissionGranted = selfPermissionGranted(permission) == PackageManager.PERMISSION_GRANTED;
            MainActivity.log("MainActivity.Permission " + (permissionGranted ? "" : "NOT ") + "granted: " + permission);
            allPermissionsOK = allPermissionsOK && permissionGranted;
        }
        if (!allPermissionsOK && requestIfNotGranted)
            ActivityCompat.requestPermissions(this, PERMISSION_ALL, REQUEST_ALL);

        return allPermissionsOK;
    }

    public static void log(String message) {
        if (message == null) return;
        Log.v(TAG, message);
    }

    public static void log(String format, Object... args) {
        try {
            log(String.format(format, args));
        } catch (Exception e) {
            MainActivity.log("Exception caught in log with format: %s", format);
            e.printStackTrace();
        }
    }

    public int selfPermissionGranted(String permission) {
        // For Android < Android M, self permissions are always granted.
        int result = PackageManager.PERMISSION_GRANTED;

        if (isSDKCompatible()) {
            return ActivityCompat.checkSelfPermission(MainActivity.mainActivity.getApplicationContext(), permission);
        }
        return result;
    }

    public static boolean isSDKCompatible() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && targetSdkVersion >= Build.VERSION_CODES.M;
    }

    public void restartApplication() {
        OBUtils.runOnMainThread(() -> {
            Intent i = getBaseContext().getPackageManager().getLaunchIntentForPackage(getBaseContext().getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            finish();
            startActivity(i);
        });
    }

    private <T> T doOnIOThread(Callable<T> callable) {
        return Single.fromCallable(callable).subscribeOn(Schedulers.io()).blockingGet();
    }

    private void doOnIOThread(Runnable runnable) {
        Observable.fromRunnable(runnable).subscribeOn(Schedulers.io()).blockingSubscribe();
    }
}

