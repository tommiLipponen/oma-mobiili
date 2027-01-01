package fi.oamk.exercisediary.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.oamk.exercisediary.R

@Composable
fun ExerciseFilters(
  state: HomeUiState,
  onSportSelected: (String?) -> Unit,
  onLocationSelected: (String?) -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilterMenu(
      label = stringResource(R.string.filter_sport),
      options = state.sportOptions,
      selection = state.selectedSport,
      onSelected = onSportSelected,
    )
    FilterMenu(
      label = stringResource(R.string.filter_location),
      options = state.locationOptions,
      selection = state.selectedLocation,
      onSelected = onLocationSelected,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text =
          stringResource(
            R.string.exercise_count,
            state.filteredExercises.size,
            state.exercises.size,
          ),
      )
      TextButton(onClick = onClear) {
        Text(stringResource(R.string.clear_filters))
      }
    }
  }
}

@Composable
private fun FilterMenu(
  label: String,
  options: List<String>,
  selection: String?,
  onSelected: (String?) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  Box {
    OutlinedButton(
      modifier = Modifier.fillMaxWidth(),
      onClick = { expanded = true },
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("$label: ${selection ?: stringResource(R.string.filter_all)}")
        Icon(
          imageVector = Icons.Default.ArrowDropDown,
          contentDescription = stringResource(R.string.open_filter),
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      DropdownMenuItem(
        text = { Text(stringResource(R.string.filter_all)) },
        onClick = {
          onSelected(null)
          expanded = false
        },
      )
      options.forEach { option ->
        DropdownMenuItem(
          text = { Text(option) },
          onClick = {
            onSelected(option)
            expanded = false
          },
        )
      }
    }
  }
}
