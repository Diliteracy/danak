package org.onebillion.onecourse.mainui;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ConfigurationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.PointF;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.net.Uri;
import android.opengl.GLSurfaceView;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.LayoutDirection;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.os.HandlerCompat;
import androidx.fragment.app.DialogFragment;

import org.apache.commons.io.FileUtils;
import org.onebillion.onecourse.BuildConfig;
import org.onebillion.onecourse.R;
import org.onebillion.onecourse.controls.OBControl;
import org.onebillion.onecourse.controls.OBGroup;
import org.onebillion.onecourse.glstuff.OBGLView;
import org.onebillion.onecourse.glstuff.OBRenderer;
import org.onebillion.onecourse.savadd.assetmgmt.AssetManager;
import org.onebillion.onecourse.savadd.assetmgmt.IAssetManager;
import org.onebillion.onecourse.savadd.assetmgmt.dbstorage.AssetService;
import org.onebillion.onecourse.savadd.assetmgmt.ui.ChooseListDialog;
import org.onebillion.onecourse.utils.OBAnalyticsManager;
import org.onebillion.onecourse.utils.OBAudioManager;
import org.onebillion.onecourse.utils.OBConfigManager;
import org.onebillion.onecourse.utils.OBFatController;
import org.onebillion.onecourse.utils.OBImageManager;
import org.onebillion.onecourse.utils.OBLocationManager;
import org.onebillion.onecourse.utils.OBPreferenceManager;
import org.onebillion.onecourse.utils.OBSystemsManager;
import org.onebillion.onecourse.utils.OBUtils;
import org.onebillion.onecourse.utils.OB_Maths;
import org.onebillion.onecourse.utils.OCM_FatController;

import java.io.File;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.locks.ReentrantLock;

import static android.R.attr.targetSdkVersion;

/**
 * MainActivity
 * Core of the Application.
 * Initialises OPENGL, Settings, wakes up receivers
 * Attaches OBMainViewController to the views.
 *
 * @see OBMainViewController
 */

// mohammad: AppCompatActivity has getSupportFragmentManager() method which is needed when using androidx fragments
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
            REQUEST_MICROPHONE = 2,
            REQUEST_CAMERA = 3,
            REQUEST_ALL = 4,
            REQUEST_FIRST_SETUP_DATE_TIME = 5,
            REQUEST_FIRST_SETUP_PERMISSIONS = 6,
            REQUEST_FIRST_SETUP_ADMINISTRATOR_PRIVILEGES = 7,
            REQUEST_FIRST_SETUP_PROVISION_MANAGED_PROFILE = 8,
            REQUEST_FIRST_SETUP_WIFI_BT_SCANNING = 9;
    //
    public static String TAG = "onecourse";
    //
    public static OBConfigManager configManager;
    public static OBSystemsManager systemsManager;
    public static OBAnalyticsManager analyticsManager;
    public static OBLocationManager locationManager;
    public static MainActivity mainActivity;
    public static OBMainViewController mainViewController;
    public static Typeface standardTypeFace, writingTypeFace;

    private static String[] PERMISSIONS_STORAGE = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    private static String[] PERMISSIONS_MICROPHONE = {
            Manifest.permission.RECORD_AUDIO
    };

    private static String[] PERMISSIONS_CAMERA = {
            Manifest.permission.CAMERA
    };

    private static String[] PERMISSION_ALL = {
            // mohammad: Location permissions used only in analytics managers so
            // we don't need them for now.
//            Manifest.permission.ACCESS_COARSE_LOCATION,
//            Manifest.permission.ACCESS_FINE_LOCATION,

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

    //public List<OBUser> users;
    public OBFatController fatController;
    public OBGLView glSurfaceView;
    public OBRenderer renderer;
    public ReentrantLock suspendLock = new ReentrantLock();
    float sfxMasterVolume = 1.0f;
    Map<String, Float> sfxVolumes = new HashMap<>();
    private int b;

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
        int skincol = OBConfigManager.sharedManager.getSkinColour(0);
        arm.substituteFillForAllMembers("skin.*", skincol);
        arm.setRasterScale(OBConfigManager.sharedManager.getGraphicScale());
        //arm.borderColour = 0xff000000;
        //arm.borderWidth = 1;
        return arm;
    }

    //    joker: set language
    private void setActivityLanguage(String culture) {
        Locale locale = new Locale(culture);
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
            setActivityLanguage("en_US");
            restartApplication();
//            recreate();
        }
    }

    //    joker: is it first time that application is run
    public static boolean firstTime;

    //    joker
    private void showRestartMessage() {
        AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(this);
        final String msg = "به منظور جلوگیری از مشکلات اجرایی برنامه، لطفا زبان گوشی خود را به انگلیسی تغییر دهید و برنامه را مجددا اجرا نمایید";
        final String msg2 = "لطفا به منظور جلوگیری از مشکلات در نمایش، برنامه را کاملا ببندید و اجرا نمایید";
        dlgBuilder.setMessage(msg);
        dlgBuilder.setTitle("توجه!");
        DialogInterface.OnClickListener onClickListener = new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
            }
        };
        dlgBuilder.setPositiveButton("انجام می دهم", onClickListener);
        dlgBuilder.create().show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // joker moved this to here to prevent nullpointer exception in OBSQLiteHelper.java constructor
        mainActivity = this;

//        joker
        firstTime = !OBSystemsManager.isFirstSetupComplete();


        MainActivity.log("MainActivity.onCreate");
        //
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        systemsManager = new OBSystemsManager(this);
        //
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread paramThread, Throwable paramThrowable) {
                MainActivity.log("Details of unhandled exception:");
                //
                paramThrowable.printStackTrace();
                //
                if (OBConfigManager.sharedManager.shouldAppRestartAfterCrash()) {
                    MainActivity.log("Caught unhandled exception. Restarting App");
                    // TODO: restart?
                } else {
                    Toast.makeText(MainActivity.mainActivity, "Application has crashed due to uncaught exception", Toast.LENGTH_LONG).show();
                }
                OBSystemsManager.sharedManager.shutdownProcedures();
                System.exit(0);
            }
        });
        //
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        //
        // Hide Status Bar
        if (Build.VERSION.SDK_INT < 16) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        } else {
            View decorView = getWindow().getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN;
            decorView.setSystemUiVisibility(uiOptions);
        }
        //getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        //
        configManager = new OBConfigManager();
        //
        analyticsManager = new OBAnalyticsManager(this);
        locationManager = new OBLocationManager(this);
        //
        // this flag disables screenshots
        if (!OBConfigManager.sharedManager.isDebugEnabled()) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
        //
        if (OBConfigManager.sharedManager.shouldPinApplication()) {
            OBSystemsManager.disableStatusBar();
        }
        //
        OBSystemsManager.printBuildVersion();
        //
        doGLStuff();
        //
        setupWindowVisibilityFlags();
        //
        //users = new ArrayList<OBUser>();
        setContentView(R.layout.activity_main);
        //ViewGroup rootView = (ViewGroup) findViewById(android.R.id.content);
        //rootView.addView(glSurfaceView,new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        //        setContentView(glSurfaceView);


        if (!firstTime) {
            setToLTRAndRestart();
        }

        try {
            new OBAudioManager();
            //
            setUpConfig();
            checkForFirstSetupAndRun();
            //
            ((ThreadPoolExecutor) AsyncTask.THREAD_POOL_EXECUTOR).setCorePoolSize(20);
            log("onCreate ended");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        // mohammad: this super call is needed when using AppCompatActivity
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_FIRST_SETUP_DATE_TIME) {
            OBPreferenceManager.setPreference("dateTimeSetupComplete", true);
            checkForFirstSetupAndRun();
        } else if (requestCode == REQUEST_FIRST_SETUP_PERMISSIONS) {
            checkForFirstSetupAndRun();
        } else if (requestCode == REQUEST_FIRST_SETUP_ADMINISTRATOR_PRIVILEGES) {
            if (resultCode == Activity.RESULT_OK) {
                checkForFirstSetupAndRun();
            } else {
                MainActivity.log("Requesting Administrator privileges cancelled or failed");
                OBSystemsManager.sharedManager.killAllServices();
                OBSystemsManager.sharedManager.shutdownProcedures();
                finish();
            }
        } else if (requestCode == REQUEST_FIRST_SETUP_PROVISION_MANAGED_PROFILE) {
            if (resultCode == Activity.RESULT_OK) {
                checkForFirstSetupAndRun();
            } else {
                MainActivity.log("Requesting Provision Manager profile cancelled or failed");
                OBSystemsManager.sharedManager.killAllServices();
                OBSystemsManager.sharedManager.shutdownProcedures();
                finish();
            }
        } else if (requestCode == REQUEST_FIRST_SETUP_WIFI_BT_SCANNING) {
            if (resultCode == Activity.RESULT_OK) {
                checkForFirstSetupAndRun();
            } else {
                MainActivity.log("Requesting Wifi and Bluetooth scanning to be disabled cancelled or failed");
                OBSystemsManager.sharedManager.killAllServices();
                OBSystemsManager.sharedManager.shutdownProcedures();
                finish();
            }
        }
    }


    public void setupWindowVisibilityFlags() {
        final int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        //
        final View decorView = getWindow().getDecorView();
        decorView.setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() {

            @Override
            public void onSystemUiVisibilityChange(int visibility) {
                if ((visibility & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                    decorView.setSystemUiVisibility(flags);
                }
            }
        });
        //
        decorView.setSystemUiVisibility(flags);
        //
        // disable the lock screen when the app is running
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
    }


    public void checkForFirstSetupAndRun() {
        OBUtils.runOnMainThread(new OBUtils.RunLambda() {
            @Override
            public void run() throws Exception {
                boolean permissionsGranted = isAllPermissionGranted();
                if (!permissionsGranted) {
                    return;
                }
                //
                boolean writeSettingsPermission = OBSystemsManager.sharedManager.hasWriteSettingsPermission();
                if (OBConfigManager.sharedManager.isBrightnessManagerEnabled() && !writeSettingsPermission) {
                    /* joker: Ensure brightness_manager_enabled is set to false in plist settings.
                    because we have commented out WRITE_SETTINGS permission in manifest*/
                    Toast.makeText(MainActivity.mainActivity, "Please allow this app to write settings before going back.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivityForResult(intent, REQUEST_FIRST_SETUP_PERMISSIONS);
                    return;
                }
                //
                MainActivity.log("MainActivity.checkForFirstSetupAndRun. will NOT show date and time settings");
                OBPreferenceManager.setPreference("dateTimeSetupComplete", true);
                //
                if (OBConfigManager.sharedManager.isEnablingAdministratorServicesRequired()) {
                    boolean hasAdministratorPrivileges = OBSystemsManager.sharedManager.hasAdministratorPrivileges();
                    if (!hasAdministratorPrivileges) {
                        MainActivity.log("MainActivity.App does not have administrator privileges. Requesting");
                        //
                        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                        final PackageManager packageManager = MainActivity.mainActivity.getPackageManager();
                        final List<ResolveInfo> resolveInfos = packageManager.queryIntentActivities(intent, 0);
                        if (resolveInfos != null && !resolveInfos.isEmpty()) {
                            try {
                                final ResolveInfo resolveInfo = resolveInfos.get(0);
                                intent = new Intent();
                                intent.setComponent(new ComponentName(resolveInfo.activityInfo.packageName, resolveInfo.activityInfo.name));
                                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, OBSystemsManager.sharedManager.AdministratorReceiver());
                                startActivityForResult(intent, MainActivity.REQUEST_FIRST_SETUP_ADMINISTRATOR_PRIVILEGES);
                                return;
                            } catch (final Exception e) {
                                e.printStackTrace();
                            }
                        }
                        return;
                    }
                }
                if (OBConfigManager.sharedManager.isRequestingDeviceOwnerRequired()) {
                    //
                    boolean isDeviceOwner = OBSystemsManager.sharedManager.isDeviceOwner();
                    if (!isDeviceOwner) {
                        OBSystemsManager.sharedManager.requestDeviceOwner();
                    }
                }

                // mohammad
                SharedPreferences sharedPreferences = getSharedPreferences("isFirstRun", MODE_PRIVATE);
                boolean isFirstRun = sharedPreferences.getBoolean("isFirstRun", true);
                // end

                //
                log("First Setup complete. Loading Main View Controller");
                //
                OBPreferenceManager.setPreference("firstSetupComplete", true);
                //
                OBSystemsManager.sharedManager.unzipAssetsIfFound(() -> {

                    //  joker: asset handling ///////////////////////

                    // callback
                    OBUtils.RunLambda completion = () -> {
                        if (isFirstRun) {
                            sharedPreferences.edit().putBoolean("isFirstRun", false).apply();
                            // mohammad: show choose list dialog
                            ChooseListDialog chooseListDialog = ChooseListDialog.getInstance();
                            chooseListDialog.show(getSupportFragmentManager(), "chooselistdialog");

                            boolean isAppUpdated =
                                    new AssetService(MainActivity.this)
                                            .getLastBundle().getVersion() < BuildConfig.VERSION_CODE;

                            if (isAppUpdated) {
                                chooseListDialog.setOnDanakYekClickListener(v -> finishChooseListDialog());
                                chooseListDialog.setOnDanakDoClickListener(v -> startList(2));
                            } else {
                                chooseListDialog.setOnDanakYekClickListener(v -> startList(1));
                                chooseListDialog.setOnDanakDoClickListener(v -> startList(2));
                            }
                        } else {
                            OBConfigManager.sharedManager.updateConfigPaths(OBConfigManager.sharedManager.getMainFolder(), true);
                            runChecksAndLoadMainViewController();
                        }
                    };

                    // check assets and download missing assets
                    getAssetManager().run(() -> OBUtils.runOnMainThread(completion));

                    ////////////////////////////////////////////////

                });
            }
        });
    }

    // mohammad
    private void startList(int listNumber) {
        // copy list to units.xml
        String fileName = "danak" + listNumber + ".xml";
        try {
            File root = getFilesDir();
            File assetsRoot = new File(root, "assets");
            File list = new File(assetsRoot, "masterlists/community_fa/lists/" + fileName);
            File dest = new File(assetsRoot, "masterlists/community_fa/units.xml");
            FileUtils.copyFile(list, dest);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // reset database with new list
        ((OCM_FatController) fatController).initDB();

        // close dialog
        finishChooseListDialog();
    }

    // mohammad
    private void finishChooseListDialog() {
        ChooseListDialog.getInstance().dismiss();

        OBConfigManager.sharedManager.updateConfigPaths(OBConfigManager.sharedManager.getMainFolder(), true);
        runChecksAndLoadMainViewController();
    }

    public void runChecksAndLoadMainViewController() {
        OBUtils.runOnMainThread(new OBUtils.RunLambda() {
            @Override
            public void run() throws Exception {
                if (firstTime) {
                    setToLTRAndRestart();
                }
            }
        });
        MainActivity.log("MainActivity.startup block. memory dump");
        OBSystemsManager.sharedManager.printMemoryStatus("Before mainViewController");
        //
        MainActivity.log("MainActivity.startup block. creating mainViewControlller");
        mainViewController = new OBMainViewController(MainActivity.mainActivity);
    }


    // This bypasses the power button (long press), preventing shutdown
    public void onWindowFocusChanged(boolean hasFocus) {
//        if (!hasFocus)
//        {
//            // Close every kind of system dialog
//            Intent closeDialog = new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
//            sendBroadcast(closeDialog);
//        }
//        else
//        {
        super.onWindowFocusChanged(hasFocus);
//        }
    }


    public void onBackPressed() {
        // do nothing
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
                        || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1
                        && (Build.FINGERPRINT.startsWith("generic")
                        || Build.FINGERPRINT.startsWith("unknown")
                        || Build.MODEL.contains("google_sdk")
                        || Build.MODEL.contains("Emulator")
                        || Build.MODEL.contains("Android SDK built for x86")));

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
        //
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
    }

    OBSectionController topController() {
        List l = mainViewController.viewControllers;
        return (OBSectionController) l.get(l.size() - 1);
    }

    public void setUpConfig() throws Exception {
        OBSystemsManager.sharedManager.printMemoryStatus("setupconfig");
        //
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        int w = metrics.widthPixels;
        int h = metrics.heightPixels;
        OBConfigManager.sharedManager.updateGraphicScale(w, h);
        //
        OBConfigManager.sharedManager.updateConfigPaths(OBConfigManager.sharedManager.getMainFolder(), true);
        //
        String fatControllerClassName = OBConfigManager.sharedManager.getFatControllerClassName();
        Class aClass = Class.forName("org.onebillion.onecourse.utils." + fatControllerClassName);
        Constructor<?> cons = aClass.getConstructor();
        fatController = (OBFatController) cons.newInstance();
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
        //
        OBAnalyticsManager.sharedManager.deviceScreenTurnedOff();
        //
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
        setActivityLanguage("en_US");
        //
        if (mainViewController != null)
            mainViewController.onResume();
        if (renderer != null) {
            glSurfaceView.onResume();
        }
        //
        setupWindowVisibilityFlags();
        //
        OBAnalyticsManager.sharedManager.deviceScreenTurnedOn();
        //
        try {
            suspendLock.unlock();
        } catch (Exception e) {

        }

    }

    @Override
    protected void onStart() {
        super.onStart();
        analyticsManager.onStart();
        //
        OBSystemsManager.sharedManager.onStart();
        //
        OBSystemsManager.sharedManager.runChecks();
    }


    @Override
    protected void onStop() {
        systemsManager.sharedManager.onStop();
        analyticsManager.onStop();
        super.onStop();
    }

    public void onAlarmReceived(Intent intent) {
        if (mainViewController != null)
            mainViewController.onAlarmReceived(intent);
    }

    public void onBatteryStatusReceived(float level, boolean charging) {
        if (mainViewController != null)
            mainViewController.onBatteryStatusReceived(level, charging);
    }


    public boolean isStoragePermissionGranted() {
        Boolean writePermission = selfPermissionGranted(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        Boolean readPermission = selfPermissionGranted(android.Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        //
        boolean result = writePermission && readPermission;
        if (!result)
            ActivityCompat.requestPermissions(this, PERMISSIONS_STORAGE, REQUEST_EXTERNAL_STORAGE);
        //
        return result;
    }


    public boolean isMicrophonePermissionGranted() {
        boolean micPermission = selfPermissionGranted(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        //
        if (!micPermission)
            ActivityCompat.requestPermissions(this, PERMISSIONS_MICROPHONE, REQUEST_MICROPHONE);
        //
        return micPermission;
    }


    public boolean isCameraPermissionGranted() {
        boolean micPermission = selfPermissionGranted(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
        //
        if (!micPermission)
            ActivityCompat.requestPermissions(this, PERMISSIONS_CAMERA, REQUEST_CAMERA);
        //
        return micPermission;
    }


    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        if (requestCode == REQUEST_EXTERNAL_STORAGE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            log("received permission to access external storage. attempting to download again");
            runChecksAndLoadMainViewController();
        } else if (requestCode == REQUEST_ALL) {
            checkForFirstSetupAndRun();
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
        //
        return allPermissionsOK;

    }


    public void addToPreferences(String key, String value) {
        SharedPreferences sharedPreferences = getSharedPreferences("preferences", Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putString(key, value);
        edit.apply();
        //
        log("Preferences SET [" + key + "] --> " + value);
    }


    public String getPreferences(String key) {
        SharedPreferences sharedPreferences = getSharedPreferences("preferences", Context.MODE_PRIVATE);
        String result = sharedPreferences.getString(key, null);
        //
        log("Preferences GET [" + key + "] --> " + result);
        //
        return result;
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


    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (!OBSystemsManager.sharedManager.settingsContentObserver.allowsLowerVolume())
                return true;
        }
        return super.onKeyDown(keyCode, event);
    }


    public int selfPermissionGranted(String permission) {
        // For Android < Android M, self permissions are always granted.
        int result = PackageManager.PERMISSION_GRANTED;
        ;
        //
        if (isSDKCompatible()) {
            return ActivityCompat.checkSelfPermission(MainActivity.mainActivity.getApplicationContext(), permission);
        }
        return result;
    }


    public static boolean isSDKCompatible() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && targetSdkVersion >= Build.VERSION_CODES.M;
    }

    public void restartApplication() {
        OBSystemsManager.sharedManager.unpinApplication();
        //
        OBUtils.runOnMainThread(new OBUtils.RunLambda() {
            @Override
            public void run() throws Exception {
                Intent i = getBaseContext().getPackageManager().getLaunchIntentForPackage(getBaseContext().getPackageName());
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                finish();
                startActivity(i);
            }
        });

    }

}

