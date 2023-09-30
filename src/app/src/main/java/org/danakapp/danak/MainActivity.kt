package org.danakapp.danak

import android.Manifest
import android.content.res.Configuration
import android.media.AudioManager
import android.os.AsyncTask
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.LayoutDirection
import android.util.Log
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import org.danakapp.danak.core.cache.PreferencesManager
import org.danakapp.danak.util.hasNotificationPermissionGranted
import org.danakapp.danak.util.showNotification
import org.onebillion.media.OBAudioManager
import org.onebillion.utils.ConfigManager
import org.onebillion.utils.OBLogger
import org.onebillion.utils.OBSystemsManager
import org.onebillion.utils.OBUtils
import java.util.*
import java.util.concurrent.ThreadPoolExecutor

/**
 * The MainActivity class is the main entry point for the Android application.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>
    override fun onCreate(savedInstanceState: Bundle?) {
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

        PreferencesManager.createInstance(this)
        OBLogger.log("MainActivity.onCreate")

        OBSystemsManager.init(
            this,
            BuildConfig.VERSION_NAME
        )
        volumeControlStream = AudioManager.STREAM_MUSIC


        requestPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                if (it)
                // permission granted
                else
                //  permission denied

                    Log.e("TAG", "onCreate: $it")
            }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            checkPermissionForNotification(this)




        try {
            OBAudioManager()
            setUpConfig()

            (AsyncTask.THREAD_POOL_EXECUTOR as ThreadPoolExecutor).corePoolSize = 20
            OBLogger.log("onCreate ended")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun checkPermissionForNotification(activity: MainActivity) {
        if (activity.hasNotificationPermissionGranted())
            showNotification(
                activity = this,
                title = "test title",
                content = "test content",
                description = "notification Description"
            )
        else requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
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
}