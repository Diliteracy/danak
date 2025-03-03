package org.danakapp.danak.feature.night.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import org.danakapp.danak.R
import org.danakapp.danak.core.logger.AppMetricaTelemetryManager
import org.danakapp.danak.core.logger.TelemetryManager
import org.danakapp.danak.core.time.LocalNightTimeManager
import org.danakapp.danak.core.time.NightTimeManager
import org.danakapp.danak.feature.study.presentation.StudyFragmentDirections
import org.danakapp.danak.util.navigateSafely
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.DisallowHourMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject


/**
 * This class represents a fragment for displaying night-related information.
 *
 * It extends the [Fragment] class and is annotated with [@AndroidEntryPoint] for dependency injection.
 *
 * @see Fragment
 * @see AndroidEntryPoint
 */
@AndroidEntryPoint
class NightFragment : Fragment(), NightTimeManager by LocalNightTimeManager(),
    TelemetryManager by AppMetricaTelemetryManager() {
    private val args: NightFragmentArgs by navArgs()
    private val menu = DisallowHourMenu()

    @Inject
    lateinit var suspendLock: ReentrantLock

    @Inject
    lateinit var glSurfaceView: OBGLView

    @Inject
    lateinit var mainViewController: OBMainViewController

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        OBMainViewController.setInstance(mainViewController)
        return glSurfaceView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        registerNightTimeManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            onDay = {
                findNavController().popBackStack(
                    R.id.startupFragment, false
                )
            }
        )
        registerTelemetryManager(
            context = requireActivity(),
            lifecycleOwner = viewLifecycleOwner,
            screenName = javaClass.simpleName,
            sessionData = args.sessionData
        )

        mainViewController.setOnPrepareListener {
            menu.open(
                0,
                "presenterName=${args.sessionData.activeList!!.presenterName}"
            )
            mainViewController.setBottomLeftLabelVisibility(false)
        }
        mainViewController.setOnSectionStartListener {
            menu.secretDialog.setOnSecretAreaClickListener {
                findNavController().navigateSafely(
                    StudyFragmentDirections.actionGlobalSettingsFragment(
                        args.sessionData,
                        arrayOf(ConfigManager.getInstance().exitNightModePassword),
                        true
                    )
                )
            }
            menu.sayItsGettingLate()
        }
    }

    override fun onPause() {
        super.onPause()

        mainViewController.onPause()
        glSurfaceView.onPause()
        suspendLock.lock()
    }

    override fun onResume() {
        super.onResume()

        mainViewController.onResume()
        glSurfaceView.onResume()
        try {
            suspendLock.unlock()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}