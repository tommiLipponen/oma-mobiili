package fi.oamk.exercisediary.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fi.oamk.exercisediary.data.model.Exercise
import fi.oamk.exercisediary.data.repository.ExerciseLoadException
import fi.oamk.exercisediary.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
  private val repository: ExerciseRepository,
) : ViewModel() {
  private val mutableUiState = MutableStateFlow(HomeUiState())
  val uiState: StateFlow<HomeUiState> = mutableUiState.asStateFlow()

  init {
    loadExercises()
  }

  fun loadExercises(refreshing: Boolean = false) {
    viewModelScope.launch {
      mutableUiState.update {
        if (refreshing) {
          it.copy(isRefreshing = true, error = null)
        } else {
          it.copy(isLoading = true, error = null)
        }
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

        mutableUiState.update {
          it.copy(
            exercises = exercises,
            sportOptions = sportOptions,
            locationOptions = locationOptions,
          )
        }
      } catch (exception: ExerciseLoadException) {
        mutableUiState.update {
          it.copy(error = exception.toHomeError())
        }
      } catch (exception: Exception) {
        mutableUiState.update {
          it.copy(error = HomeError(HomeErrorType.Unknown))
        }
      } finally {
        mutableUiState.update {
          it.copy(isLoading = false, isRefreshing = false)
        }
      }
    }
  }

  fun selectSport(sport: String?) {
    mutableUiState.update { it.copy(selectedSport = sport) }
  }

  fun selectLocation(location: String?) {
    mutableUiState.update { it.copy(selectedLocation = location) }
  }

  fun clearFilters() {
    mutableUiState.update {
      it.copy(selectedSport = null, selectedLocation = null)
    }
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
