package org.onebillion.onecourse.core.manager.unit.features.startup

import androidx.lifecycle.MutableLiveData
import androidx.work.WorkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import org.danakapp.danak.core.Resource
import org.danakapp.danak.feature.about_us.domain.usecase.ShouldShowAboutUs
import org.danakapp.danak.feature.asset_management.domain.usecase.CheckAssetsAvailability
import org.danakapp.danak.feature.list_management.domain.usecase.GetActiveStudyList
import org.danakapp.danak.feature.list_management.domain.usecase.IsActiveListCompleted
import org.danakapp.danak.feature.night.domain.usecase.IsCurrentTimeInNightHours
import org.danakapp.danak.feature.startup.domain.usecase.ShouldAskForNewUpdate
import org.danakapp.danak.feature.startup.domain.usecase.ShouldUpdateListsAndUnitsInDatabase
import org.danakapp.danak.feature.startup.presentation.StartupViewModel
import org.danakapp.danak.feature.study.domain.usecase.CheckIfStudyWorkDayIsComplete
import org.danakapp.danak.feature.user_management.domain.usecase.GetActiveUser
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class StartUpTest {
    @Mock
    lateinit var getActiveStudyList: GetActiveStudyList

    @Mock
    lateinit var getActiveUser: GetActiveUser

    @Mock
    private lateinit var viewModelScope: CoroutineScope

    @Mock
    private lateinit var _uiEvents: MutableLiveData<StartupViewModel.StartupUiEvents>

    @Mock
    private lateinit var workManager: WorkManager

    @Mock
    private lateinit var shouldAskForNewUpdate: ShouldAskForNewUpdate

    @Mock
    lateinit var viewModel: StartupViewModel

    @Mock
    lateinit var checkIfStudyWorkDayIsComplete: CheckIfStudyWorkDayIsComplete

    @Mock
    lateinit var isCurrentTimeInNightHours: IsCurrentTimeInNightHours

    @Mock
    lateinit var shouldShowAboutUs: ShouldShowAboutUs

    @Mock
    lateinit var checkAssetsAvailability: CheckAssetsAvailability

    @Mock
    lateinit var isActiveListCompleted: IsActiveListCompleted

    @Mock
    lateinit var shouldUpdateListsAndUnitsInDatabase: ShouldUpdateListsAndUnitsInDatabase


    @Before
    fun setUp() {
        viewModel = StartupViewModel(
            getActiveStudyList,
            getActiveUser,
            checkIfStudyWorkDayIsComplete,
            isCurrentTimeInNightHours,
            shouldShowAboutUs,
            checkAssetsAvailability,
            isActiveListCompleted,
            shouldUpdateListsAndUnitsInDatabase,
            shouldAskForNewUpdate,
            workManager
        )
    }

    @Test
    fun `test the project for receiving the unit test`() {
        assertEquals(
            viewModel.getTestState(),
            StartupViewModel.StartupUiEvents.NewUpdateIsAvailable
        )

    }

//    @Test
//    fun `retrieveSessionData should send NewUpdateIsAvailable event when new update is available`() {
//        // Arrange
//        Mockito.`when`(shouldAskForNewUpdate(BuildConfig.VERSION_CODE)).thenReturn(ShouldAskForNewUpdate.State.ShouldAskForNewUpdate)
//        // Act
//        viewModel.retrieveSessionData(false)
//        // Assert
//        val event = viewModel.uiEvents.first()
//        assertTrue(event , StartupUiEvents.NewUpdateIsAvailable)
//    }
//
//    @Test
//    fun `retrieveSessionData - new update available`() = runBlocking {
//        Mockito.`when`(shouldAskForNewUpdate(BuildConfig.VERSION_CODE)).thenReturn(
//            ShouldAskForNewUpdate.State.ShouldAskForNewUpdate
//        )
//        viewModel.retrieveSessionData(false)
//        Mockito.verify(_uiEvents).send(StartupViewModel.StartupUiEvents.NewUpdateIsAvailable)
//    }
//
//    @Test
//    fun `retrieveSessionData - assets not available`() = runBlocking {
//        Mockito.`when`(shouldAskForNewUpdate(BuildConfig.VERSION_CODE))
//            .thenReturn(ShouldAskForNewUpdate.State.ShouldNotAskForNewUpdate)
//        Mockito.`when`(checkAssetsAvailability()).thenReturn(Resource.Error())
//        viewModel.retrieveSessionData(false)
//        Mockito.verify(_uiEvents).send(StartupViewModel.StartupUiEvents.AssetsNotComplete(any()))
//    }
}