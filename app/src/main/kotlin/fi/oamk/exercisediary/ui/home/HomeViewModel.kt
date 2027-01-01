package fi.oamk.exercisediary.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fi.oamk.exercisediary.data.model.Exercise
import fi.oamk.exercisediary.data.repository.ExerciseLoadException
import fi.oamk.exercisediary.data.repository.ExerciseRepository
import kotlinx.coroutines.launch

class HomeViewModel(
  private val repository: ExerciseRepository,
) : ViewModel() {
  var uiState by mutableStateOf(HomeUiState())
    private set

  init {
    loadExercises()
  }

  fun loadExercises(refreshing: Boolean = false) {
    viewModelScope.launch {
      uiState =
        if (refreshing) {
          uiState.copy(isRefreshing = true, error = null)
        } else {
          uiState.copy(isLoading = true, error = null)
        }

      try {
        val exercises = repository.getExercises()
        val sportOptions =
          exercises
            .map { it.exerciseType.name }
            .distinct()
            .sortedWith(String.CASE_INSENSITIVE_ORDER)
        val locationOptions =
          exercises
            .map { it.location.displayName }
            .distinct()
            .sortedWith(String.CASE_INSENSITIVE_ORDER)

        uiState =
          uiState.copy(
            exercises = exercises,
            sportOptions = sportOptions,
            locationOptions = locationOptions,
          )
      } catch (exception: ExerciseLoadException) {
        uiState = uiState.copy(error = exception.toHomeError())
      } catch (exception: Exception) {
        uiState = uiState.copy(error = HomeError(HomeErrorType.Unknown))
      } finally {
        uiState = uiState.copy(isLoading = false, isRefreshing = false)
      }
    }
  }

  fun selectSport(sport: String?) {
    uiState = uiState.copy(selectedSport = sport)
  }

  fun selectLocation(location: String?) {
    uiState = uiState.copy(selectedLocation = location)
  }

  fun selectExercise(exercise: Exercise) {
    uiState = uiState.copy(selectedExercise = exercise)
  }

  fun clearFilters() {
    uiState = uiState.copy(selectedSport = null, selectedLocation = null)
  }
}

data class HomeUiState(
  val exercises: List<Exercise> = emptyList(),
  val sportOptions: List<String> = emptyList(),
  val locationOptions: List<String> = emptyList(),
  val selectedSport: String? = null,
  val selectedLocation: String? = null,
  val isLoading: Boolean = true,
  val isRefreshing: Boolean = false,
  val error: HomeError? = null,
  val selectedExercise: Exercise? = null,
) {
  val filteredExercises: List<Exercise>
    get() =
      exercises.filter { exercise ->
        (selectedSport == null || exercise.exerciseType.name == selectedSport) &&
          (selectedLocation == null || exercise.location.displayName == selectedLocation)
      }
}

data class HomeError(
  val type: HomeErrorType,
  val statusCode: Int? = null,
)

enum class HomeErrorType {
  Network,
  Http,
  Empty,
  Unknown,
}

private val fi.oamk.exercisediary.data.model.ExerciseLocation.displayName: String
  get() = "$place, $city".trim()

private fun ExerciseLoadException.toHomeError(): HomeError =
  when (this) {
    is ExerciseLoadException.Network -> HomeError(HomeErrorType.Network)
    is ExerciseLoadException.Http -> HomeError(HomeErrorType.Http, statusCode)
    ExerciseLoadException.EmptyResponse -> HomeError(HomeErrorType.Empty)
  }
