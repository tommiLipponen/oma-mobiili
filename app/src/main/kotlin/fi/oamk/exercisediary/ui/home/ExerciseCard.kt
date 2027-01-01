package fi.oamk.exercisediary.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fi.oamk.exercisediary.R
import fi.oamk.exercisediary.data.model.Exercise
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ExerciseCard(
  exercise: Exercise,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    onClick = onClick,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = exercise.exerciseType.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${exercise.location.place}, ${exercise.location.city}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = formatExerciseDate(exercise.startTime),
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
        )
      }

      HorizontalDivider()
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        ExerciseMetric(
          label = stringResource(R.string.duration_label),
          value =
            exercise.durationMinutes
              ?.let { stringResource(R.string.duration_value, it) }
              ?: stringResource(R.string.not_available),
        )
        ExerciseMetric(
          label = stringResource(R.string.distance_label),
          value = formatDistance(exercise.metersTraveled),
        )
        ExerciseMetric(
          label = stringResource(R.string.calories_label),
          value =
            exercise.caloriesBurned
              ?.let { stringResource(R.string.calories_value, it) }
              ?: stringResource(R.string.not_available),
        )
      }
      HorizontalDivider()
      Text(
        text = exercise.notes?.takeIf { it.isNotBlank() } ?: stringResource(R.string.no_notes),
        style = MaterialTheme.typography.bodyMedium,
      )
      Text(
        text =
          exercise.averageHeartRate
            ?.let { stringResource(R.string.average_heart_rate, it) }
            ?: stringResource(R.string.average_heart_rate_unavailable),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ExerciseMetric(
  label: String,
  value: String,
) {
  Column {
    Text(
      text = value,
      fontWeight = FontWeight.SemiBold,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun formatDistance(meters: Int?): String =
  when {
    meters == null -> stringResource(R.string.not_available)
    meters >= 1_000 -> stringResource(R.string.distance_kilometers, meters / 1_000.0)
    else -> stringResource(R.string.distance_meters, meters)
  }

private fun formatExerciseDate(value: String): String =
  runCatching {
    val date = LocalDateTime.parse(value)
    DateTimeFormatter.ofPattern("d.M.yyyy", Locale.forLanguageTag("fi-FI")).format(date)
  }.getOrElse { value.substringBefore('T') }
