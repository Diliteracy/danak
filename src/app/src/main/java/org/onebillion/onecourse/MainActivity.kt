package org.onebillion.onecourse

import android.content.res.Configuration
import android.graphics.Typeface
import android.media.AudioManager
import android.os.AsyncTask
import android.os.Bundle
import android.os.Looper
import android.util.DisplayMetrics
import android.util.LayoutDirection
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.HandlerCompat
import dagger.hilt.android.AndroidEntryPoint
import org.keepchildreninschool.core.FileUtils
import org.keepchildreninschool.core.cache.PreferencesManager
import org.keepchildreninschool.core.download.AssetManager
import org.keepchildreninschool.core.download.IAssetManager
import org.onebillion.media.OBAudioManager
import org.onebillion.utils.ConfigManager
import org.onebillion.utils.OBLogger
import org.onebillion.utils.OBSystemsManager
import org.onebillion.utils.OBUtils
import java.util.*
import java.util.concurrent.Executors
import java.util.concurrent.ThreadPoolExecutor

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    // joker: executors for async operations in favor of AsyncTask
    private val executorService = Executors.newFixedThreadPool(32)
    private val mainThreadHandler = HandlerCompat.createAsync(Looper.getMainLooper())

    // joker: provide IAssetManager
    private var assetManager: IAssetManager? = null
        get() {
            if (field == null) {
                field = try {
                    AssetManager(
                        mainActivity,
                        mainThreadHandler,
                        executorService,
                        BuildConfig.ASSETS_SERVER,
                        BuildConfig.VERSION_CODE,
                        BuildConfig.ASSETS_TYPE,
                        supportFragmentManager
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                    return null
                }
            }
            return field
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        // joker moved this to here to prevent nullpointer exception in OBSQLiteHelper.java constructor
        mainActivity = this

        super.onCreate(savedInstanceState)
        setTheme(R.style.AppTheme)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.activity_main)

        // Hide Status Bar
        val decorView = window.decorView
        val uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN
        decorView.systemUiVisibility = uiOptions
        OBSystemsManager.printBuildVersion(BuildConfig.VERSION_NAME)

        setupWindowVisibilityFlags()

        OBUtils.createInstance(
            assetManager,
            contentResolver,
            Typeface.createFromAsset(
                mainActivity!!.assets,
                "onebillionreader-Regular.otf"
            ),
            resources
        )
        FileUtils.createInstance(this)
        PreferencesManager.createInstance(this)
        OBLogger.log("MainActivity.onCreate")

        OBSystemsManager.init(
            this,
            BuildConfig.VERSION_NAME
        )
        volumeControlStream = AudioManager.STREAM_MUSIC

        try {
            OBAudioManager()
            setUpConfig()

            (AsyncTask.THREAD_POOL_EXECUTOR as ThreadPoolExecutor).corePoolSize = 20
            OBLogger.log("onCreate ended")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onPause() {
        super.onPause()
        OBSystemsManager.sharedManager.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        OBSystemsManager.sharedManager.onDestroy()
    }

    override fun onResume() {
        OBSystemsManager.sharedManager.onResume()
        super.onResume()
        // set locale to english after resume
        OBUtils.runOnMainThread {
            val config = baseContext.resources.configuration
            if (config.layoutDirection == LayoutDirection.RTL) {
                setActivityLanguage()
            }
        }
        setupWindowVisibilityFlags()
    }

    override fun onStart() {
        super.onStart()
        OBSystemsManager.sharedManager.onStart()
        OBSystemsManager.sharedManager.runChecks()
    }

    override fun onStop() {
        OBSystemsManager.sharedManager.onStop()
        super.onStop()
    }

    override fun onBackPressed() {
        moveTaskToBack(true)
    }

    private fun setupWindowVisibilityFlags() {
        val flags = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        val decorView = window.decorView
        decorView.setOnSystemUiVisibilityChangeListener { visibility: Int ->
            if (visibility and View.SYSTEM_UI_FLAG_FULLSCREEN == 0) {
                decorView.systemUiVisibility = flags
            }
        }
        decorView.systemUiVisibility = flags

        // disable the lock screen when the app is running
        window.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
    }

    // TODO: remove this after asset manager changed
//    private fun setUpData() {
//        //  joker: asset handling
//
//        // callback
//        val completion = RunLambda {
//            if (PreferencesManager.getInstance()
//                    .unitExtraDataManager.shouldUpdateUnitsInDb()
//            ) {
//                OBUtils.runOnMainThread {
//                    unitManagerLoading = ProgressDialog.show(
//                        this, "", "در حال تکمیل فرایند نصب. لطفا شکیبا باشید...", true
//                    )
//                }
//                val database = ApplicationDatabase.getInstance(this)
//                var assetPath = filesDir
//                assetPath = File(assetPath, "assets")
//                val manager = UnitManager(database, assetPath)
//                manager.updateListsAndUnits()
//                PreferencesManager.getInstance().unitExtraDataManager.setShouldUpdateUnitsInDb(false)
//                OBUtils.runOnMainThread { unitManagerLoading!!.dismiss() }
//            }
//            OBUtils.runOnMainThread {
//                val config = baseContext.resources.configuration
//                if (config.layoutDirection == LayoutDirection.RTL) {
//                    setActivityLanguage()
//                }
//            }
//        }
//
//        // check assets and download missing assets
//        assetManager!!.run {
//            try {
//                completion.run()
//            } catch (e: Exception) {
//                YandexMetrica.reportError(
//                    (if (e.message != null) e.message else "Error in setUpData()")!!,
//                    e.cause
//                )
//
//                // any exception in the process of populating database could cause a crash on next
//                // launches so we must redo the process to ensure that it was successful
//                PreferencesManager.getInstance().unitExtraDataManager.setShouldUpdateUnitsInDb(true)
//            }
//        }
//    }

    private fun setUpConfig() {
        val metrics = DisplayMetrics()
        windowManager.defaultDisplay.getRealMetrics(metrics)
        val w = metrics.widthPixels
        val h = metrics.heightPixels
        ConfigManager.getInstance().updateGraphicScale(w.toFloat(), h.toFloat())
        ConfigManager.getInstance().updateConfigPaths(
            ConfigManager.getInstance().appMainFolder, true
        )
    }

    private fun setActivityLanguage() {
        val locale = Locale("en_US")
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    companion object {
        @JvmField
        var mainActivity: MainActivity? = null // TODO: remove this
    }
}