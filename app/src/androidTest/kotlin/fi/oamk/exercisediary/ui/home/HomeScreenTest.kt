package fi.oamk.exercisediary.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import fi.oamk.exercisediary.data.model.Exercise
import fi.oamk.exercisediary.data.model.ExerciseLocation
import fi.oamk.exercisediary.data.model.ExerciseType
import fi.oamk.exercisediary.ui.theme.OmaMobiiliTheme
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun loadedExercise_isDisplayed() {
    val exercise =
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
      )

    composeTestRule.setContent {
      OmaMobiiliTheme {
        HomeContent(
          uiState = HomeUiState(exercises = listOf(exercise), isLoading = false),
          onExerciseClick = {},
          onInfoClick = {},
          onRefresh = {},
          onRetry = {},
          onSportSelected = {},
          onLocationSelected = {},
          onClearFilters = {},
        )
      }
    }

    composeTestRule.onNodeWithText("Running").assertIsDisplayed()
    composeTestRule.onNodeWithText("Track, Oulu").assertIsDisplayed()
  }
}
