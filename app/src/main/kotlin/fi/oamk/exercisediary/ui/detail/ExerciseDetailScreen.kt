package fi.oamk.exercisediary.ui.detail

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fi.oamk.exercisediary.R
import fi.oamk.exercisediary.data.model.Exercise
import fi.oamk.exercisediary.ui.util.formatDistance
import fi.oamk.exercisediary.ui.util.formatExerciseDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
  exercise: Exercise,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val duration =
    exercise.durationMinutes
      ?.let { stringResource(R.string.duration_value, it) }
      ?: stringResource(R.string.not_available)
  val calories =
    exercise.caloriesBurned
      ?.let { stringResource(R.string.calories_value, it) }
      ?: stringResource(R.string.not_available)
  val heartRate =
    exercise.averageHeartRate
      ?.let { stringResource(R.string.heart_rate_value, it) }
      ?: stringResource(R.string.not_available)
  val distance = formatDistance(exercise.metersTraveled)
  val notes =
    exercise.notes?.takeIf { it.isNotBlank() } ?: stringResource(R.string.no_notes)
  val shareTitle = stringResource(R.string.share_exercise_chooser)
  val shareText =
    stringResource(
      R.string.share_exercise_text,
      exercise.exerciseType.name,
      formatExerciseDateTime(exercise.startTime),
      exercise.location.place,
      exercise.location.city,
      duration,
      distance,
      calories,
      heartRate,
      notes,
    )

  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.exercise_details_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.navigate_back),
            )
          }
        },
        actions = {
          IconButton(
            onClick = {
              val intent =
                Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_TEXT, shareText)
                }
              context.startActivity(Intent.createChooser(intent, shareTitle))
            },
          ) {
            Icon(
              imageVector = Icons.Default.Share,
              contentDescription = stringResource(R.string.share_exercise),
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .padding(innerPadding)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = exercise.exerciseType.name,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "${exercise.location.place}, ${exercise.location.city}",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      DetailCard(
        title = stringResource(R.string.time_details),
        rows =
          listOf(
            stringResource(R.string.start_time) to formatExerciseDateTime(exercise.startTime),
            stringResource(R.string.end_time) to formatExerciseDateTime(exercise.endTime),
            stringResource(R.string.duration_label) to duration,
          ),
      )
      DetailCard(
        title = stringResource(R.string.performance_details),
        rows =
          listOf(
            stringResource(R.string.distance_label) to distance,
            stringResource(R.string.calories_label) to calories,
            stringResource(R.string.heart_rate_label) to heartRate,
          ),
      )
      DetailCard(
        title = stringResource(R.string.notes_label),
        rows = listOf(notes to ""),
      )
    }
  }
}

@Composable
private fun DetailCard(
  title: String,
  rows: List<Pair<String, String>>,
) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      rows.forEach { (label, value) ->
        if (value.isBlank()) {
          Text(label)
        } else {
          DetailRow(label, value)
        }
      }
    }
  }
}

@Composable
private fun DetailRow(
  label: String,
  value: String,
) {
  Text(
    text = "$label: $value",
    style = MaterialTheme.typography.bodyLarge,
  )
}
