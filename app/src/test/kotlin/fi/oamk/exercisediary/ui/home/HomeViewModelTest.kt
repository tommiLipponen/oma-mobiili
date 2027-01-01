package fi.oamk.exercisediary.ui.home

import fi.oamk.exercisediary.data.model.Exercise
import fi.oamk.exercisediary.data.model.ExerciseLocation
import fi.oamk.exercisediary.data.model.ExerciseType
import fi.oamk.exercisediary.data.repository.ExerciseLoadException
import fi.oamk.exercisediary.data.repository.ExerciseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
  private val dispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun filtersExercisesBySportAndLocation() =
    runTest {
      val viewModel = HomeViewModel(FakeExerciseRepository(exercises))
      dispatcher.scheduler.advanceUntilIdle()

      viewModel.selectSport("Running")
      viewModel.selectLocation("Track, Oulu")
      dispatcher.scheduler.advanceUntilIdle()

      assertEquals(1, viewModel.uiState.value.filteredExercises.size)
      assertEquals("exercise-1", viewModel.uiState.value.filteredExercises.single().id)

      viewModel.clearFilters()
      assertEquals(2, viewModel.uiState.value.filteredExercises.size)
    }

  @Test
  fun mapsNetworkFailureToErrorState() =
    runTest {
      val viewModel =
        HomeViewModel(FakeExerciseRepository(error = ExerciseLoadException.Network(java.io.IOException())))
      dispatcher.scheduler.advanceUntilIdle()

      assertEquals(HomeErrorType.Network, viewModel.uiState.value.error?.type)
      assertFalse(viewModel.uiState.value.isLoading)
    }
}

private val exercises =
  listOf(
    Exercise(
      id = "exercise-1",
      startTime = "2026-01-01T10:00:00",
      endTime = "2026-01-01T11:00:00",
      durationMinutes = 60,
      averageHeartRate = 140,
      caloriesBurned = 500,
      notes = "Easy session",
      metersTraveled = 5000,
      exerciseType = ExerciseType("type-1", "Running"),
      location = ExerciseLocation("location-1", "Oulu", "Track"),
    ),
    Exercise(
      id = "exercise-2",
      startTime = "2026-01-02T10:00:00",
      endTime = "2026-01-02T11:00:00",
      durationMinutes = 45,
      averageHeartRate = 130,
      caloriesBurned = 350,
      notes = "Interval session",
      metersTraveled = 2500,
      exerciseType = ExerciseType("type-2", "Swimming"),
      location = ExerciseLocation("location-2", "Oulu", "Pool"),
    ),
  )

private class FakeExerciseRepository(
  private val exercises: List<Exercise> = emptyList(),
  private val error: Exception? = null,
) : ExerciseRepository {
  override suspend fun getExercises(): List<Exercise> {
    error?.let { throw it }
    return exercises
  }
}
