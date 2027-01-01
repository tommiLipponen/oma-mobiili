package fi.oamk.exercisediary

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import fi.oamk.exercisediary.ui.detail.ExerciseDetailScreen
import fi.oamk.exercisediary.ui.home.HomeScreen
import fi.oamk.exercisediary.ui.info.InfoScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          HomeScreen(
            onExerciseClick = { backStack.add(ExerciseDetail(it)) },
            onInfoClick = { backStack.add(Info) },
          )
        }
        entry<ExerciseDetail> { detail ->
          ExerciseDetailScreen(
            exercise = detail.exercise,
            onBack = { backStack.removeLastOrNull() },
          )
        }
        entry<Info> {
          InfoScreen(onBack = { backStack.removeLastOrNull() })
        }
      },
  )
}
