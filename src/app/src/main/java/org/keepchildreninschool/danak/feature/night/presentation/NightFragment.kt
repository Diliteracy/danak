package org.keepchildreninschool.danak.feature.night.presentation

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.study.presentation.StudyFragmentDirections
import org.onebillion.controller.OBMainViewController
import org.onebillion.onecourse.menu.DisallowHourMenu
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

@AndroidEntryPoint
class NightFragment : Fragment() {
    private val viewModel: NightViewModel by activityViewModels()
    private val args: NightFragmentArgs by navArgs()
    private val menu = DisallowHourMenu()

    @Inject
    lateinit var logger: Logger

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
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiEvents.collectLatest {
                    when (it) {
                        NightViewModel.UiEvents.ItIsDayTime -> {
                            findNavController().popBackStack(
                                R.id.startupFragment, false
                            )
                        }
                        else -> {}
                    }
                }
            }
        }

        mainViewController.setOnPrepareListener {
            menu.open(
                0,
                "presenterName=${args.sessionData.activeList!!.presenterName}"
            )
            mainViewController.setBottomLeftLabelVisibility(false)
        }
        mainViewController.setOnSectionStartListener {
            menu.secretDialog.setOnSecretAreaClickListener {
                findNavController().navigate(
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
        requireActivity().unregisterReceiver(viewModel.timeReceiver)
    }

    override fun onResume() {
        super.onResume()

        logger.putErrorEnvironmentValue("Screen", javaClass.simpleName)
        logger.putErrorEnvironmentValue("Active User", args.sessionData.activeUser.toString())
        logger.putErrorEnvironmentValue("Active List", args.sessionData.activeList.toString())

        mainViewController.onResume()
        glSurfaceView.onResume()
        try {
            suspendLock.unlock()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        requireActivity().registerReceiver(
            viewModel.timeReceiver,
            IntentFilter(Intent.ACTION_TIME_TICK)
        )
    }
}