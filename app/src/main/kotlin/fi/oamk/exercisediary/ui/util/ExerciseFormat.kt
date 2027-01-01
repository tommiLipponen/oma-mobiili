package fi.oamk.exercisediary.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import fi.oamk.exercisediary.R
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun formatDistance(meters: Int?): String =
  when {
    meters == null -> stringResource(R.string.not_available)
    meters >= 1_000 -> stringResource(R.string.distance_kilometers, meters / 1_000.0)
    else -> stringResource(R.string.distance_meters, meters)
  }

fun formatExerciseDate(value: String): String =
  formatExerciseTime(
    value,
    DateTimeFormatter.ofPattern("d.M.yyyy", Locale.forLanguageTag("fi-FI")),
  )

fun formatExerciseDateTime(value: String): String =
  formatExerciseTime(
    value,
    DateTimeFormatter.ofPattern("d.M.yyyy HH:mm", Locale.forLanguageTag("fi-FI")),
  )

private fun formatExerciseTime(
  value: String,
  formatter: DateTimeFormatter,
): String =
  runCatching {
    formatter.format(LocalDateTime.parse(value))
  }.getOrElse { value.replace('T', ' ') }
