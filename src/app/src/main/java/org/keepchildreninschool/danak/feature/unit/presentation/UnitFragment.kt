package org.keepchildreninschool.danak.feature.unit.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Constants
import org.keepchildreninschool.danak.core.logger.Logger
import org.onebillion.controller.OBMainViewController
import org.onebillion.opengl.OBGLView
import org.onebillion.utils.ConfigManager
import org.onebillion.utils.OBUtils
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject

@AndroidEntryPoint
class UnitFragment : Fragment() {
    private val viewModel: UnitViewModel by viewModels()
    private val args: UnitFragmentArgs by navArgs()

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
        lifecycleScope.launchWhenStarted {
            viewModel.unitUiEvents.collectLatest {
                when (it) {
                    is UnitViewModel.UnitUiEvents.ReadyToStartUnit -> {
                        ConfigManager.getInstance().updateConfigPaths(
                            it.unit.config, false, "fa"
                        )
                        mainViewController.pushViewControllerWithNameConfig(
                            it.unit.target, it.unit.config,
                            true, false, it.unit.params
                        )
                    }
                }
            }
        }

        mainViewController.setOnBackButtonClickListener { _, _ ->
            setFragmentResult(
                Constants.UNIT_REQUEST_KEY,
                bundleOf("backButtonClicked" to true)
            )
            lifecycleScope.launchWhenStarted {
                findNavController().navigateUp()
            }
        }

        mainViewController.setOnSectionFinListener {
            if (args.withStar) {
                try {
                    val starColor =
                        if (args.starColor == -1)
                            OBUtils.getInstance()
                                .colorFromRGBString(ConfigManager.getInstance().defaultStarColor)
                        else
                            args.starColor
                    it.displayAward2(starColor)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            setFragmentResult(Constants.UNIT_REQUEST_KEY, bundleOf("unitCompleted" to true))
            lifecycleScope.launchWhenStarted {
                findNavController().navigateUp()
            }
        }

        mainViewController.setOnSectionFinWithAdditionalDataListener { controller, additionalData ->
            if (args.withStar) {
                try {
                    val starColor =
                        if (args.starColor == -1)
                            OBUtils.getInstance()
                                .colorFromRGBString(ConfigManager.getInstance().defaultStarColor)
                        else
                            args.starColor
                    controller.displayAward2(starColor)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            additionalData.putBoolean("unitCompleted", true)
            setFragmentResult(Constants.UNIT_REQUEST_KEY, additionalData)
            lifecycleScope.launchWhenStarted {
                findNavController().navigateUp()
            }
        }

        mainViewController.setOnPrepareListener {
            mainViewController.showHideButtons(0)
            if (!args.isBackButtonVisible) {
                mainViewController.buttonFlags = OBMainViewController.SHOW_TOP_RIGHT_BUTTON
            }
            mainViewController.setTopLabel(getString(R.string.unit_information, args.unitId))

            viewModel.prepareUnit(args.unitId)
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

        logger.putErrorEnvironmentValue("Screen", javaClass.simpleName)
        logger.putErrorEnvironmentValue("Active User", args.sessionData.activeUser.toString())
        logger.putErrorEnvironmentValue("Active List", args.sessionData.activeList.toString())
        logger.putErrorEnvironmentValue("Unit", args.unitId)
        logger.putErrorEnvironmentValue("Unit OpenType", args.openType.name)

        mainViewController.onResume()
        glSurfaceView.onResume()
        try {
            suspendLock.unlock()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}