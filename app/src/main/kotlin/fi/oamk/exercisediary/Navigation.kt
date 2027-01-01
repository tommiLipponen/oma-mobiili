package fi.oamk.exercisediary

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import fi.oamk.exercisediary.data.api.ExerciseApiClient
import fi.oamk.exercisediary.data.repository.DefaultExerciseRepository
import fi.oamk.exercisediary.ui.detail.ExerciseDetailScreen
import fi.oamk.exercisediary.ui.home.HomeScreen
import fi.oamk.exercisediary.ui.home.HomeViewModel
import fi.oamk.exercisediary.ui.info.InfoScreen

object Routes {
  const val HOME = "home"
  const val EXERCISE_DETAIL = "exercise_detail"
  const val INFO = "info"
}

@Composable
fun MainNavigation() {
  val navController = rememberNavController()
  val homeViewModel: HomeViewModel =
    viewModel {
      HomeViewModel(DefaultExerciseRepository(ExerciseApiClient.api))
    }

  NavHost(
    navController = navController,
    startDestination = Routes.HOME,
  ) {
    composable(Routes.HOME) {
      HomeScreen(
        viewModel = homeViewModel,
        onExerciseClick = { exercise ->
          homeViewModel.selectExercise(exercise)
          navController.navigate(Routes.EXERCISE_DETAIL)
        },
        onInfoClick = { navController.navigate(Routes.INFO) },
      )
    }
    composable(Routes.EXERCISE_DETAIL) {
      homeViewModel.uiState.selectedExercise?.let { exercise ->
        ExerciseDetailScreen(
          exercise = exercise,
          onBack = { navController.popBackStack() },
        )
      }
    }
    composable(Routes.INFO) {
      InfoScreen(onBack = { navController.popBackStack() })
    }
  }
}
