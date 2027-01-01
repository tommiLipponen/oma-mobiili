package fi.oamk.exercisediary.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fi.oamk.exercisediary.R
import fi.oamk.exercisediary.data.api.ExerciseApiClient
import fi.oamk.exercisediary.data.model.Exercise
import fi.oamk.exercisediary.data.repository.DefaultExerciseRepository

@Composable
fun HomeScreen(
  onExerciseClick: (Exercise) -> Unit,
  onInfoClick: () -> Unit,
  viewModel: HomeViewModel =
    viewModel {
      HomeViewModel(DefaultExerciseRepository(ExerciseApiClient.api))
    },
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  HomeContent(
    uiState = uiState,
    onExerciseClick = onExerciseClick,
    onInfoClick = onInfoClick,
    onRefresh = { viewModel.loadExercises(refreshing = true) },
    onRetry = { viewModel.loadExercises() },
    onSportSelected = viewModel::selectSport,
    onLocationSelected = viewModel::selectLocation,
    onClearFilters = viewModel::clearFilters,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeContent(
  uiState: HomeUiState,
  onExerciseClick: (Exercise) -> Unit,
  onInfoClick: () -> Unit,
  onRefresh: () -> Unit,
  onRetry: () -> Unit,
  onSportSelected: (String?) -> Unit,
  onLocationSelected: (String?) -> Unit,
  onClearFilters: () -> Unit,
) {
  Scaffold(
    topBar = {
      CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        actions = {
          IconButton(onClick = onRefresh) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = stringResource(R.string.refresh_exercises),
            )
          }
          IconButton(onClick = onInfoClick) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = stringResource(R.string.open_info),
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
      )
    },
  ) { innerPadding ->
    when {
      uiState.isLoading && uiState.exercises.isEmpty() -> {
        LoadingContent(Modifier.padding(innerPadding))
      }

      uiState.error != null && uiState.exercises.isEmpty() -> {
        ErrorContent(
          error = uiState.error,
          onRetry = onRetry,
          modifier = Modifier.padding(innerPadding),
        )
      }

      else -> {
        PullToRefreshBox(
          isRefreshing = uiState.isRefreshing,
          onRefresh = onRefresh,
          modifier =
            Modifier
              .padding(innerPadding)
              .fillMaxSize(),
        ) {
          ExerciseList(
            uiState = uiState,
            onExerciseClick = onExerciseClick,
            onSportSelected = onSportSelected,
            onLocationSelected = onLocationSelected,
            onClearFilters = onClearFilters,
          )
        }
      }
    }
  }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    CircularProgressIndicator()
    Text(
      text = stringResource(R.string.loading_exercises),
      modifier = Modifier.padding(top = 12.dp),
    )
  }
}

@Composable
private fun ErrorContent(
  error: HomeError,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxSize()
        .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = errorMessage(error),
      textAlign = TextAlign.Center,
      color = MaterialTheme.colorScheme.error,
    )
    Button(
      onClick = onRetry,
      modifier = Modifier.padding(top = 16.dp),
    ) {
      Text(stringResource(R.string.retry))
    }
  }
}

@Composable
private fun ExerciseList(
  uiState: HomeUiState,
  onExerciseClick: (Exercise) -> Unit,
  onSportSelected: (String?) -> Unit,
  onLocationSelected: (String?) -> Unit,
  onClearFilters: () -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "filters") {
      ExerciseFilters(
        state = uiState,
        onSportSelected = onSportSelected,
        onLocationSelected = onLocationSelected,
        onClear = onClearFilters,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      )
    }

    uiState.error?.let { error ->
      item(key = "refresh_error") {
        Text(
          text = errorMessage(error),
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
          color = MaterialTheme.colorScheme.error,
          textAlign = TextAlign.Center,
        )
      }
    }

    if (uiState.filteredExercises.isEmpty()) {
      item(key = "empty") {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(32.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.no_exercises_for_filters),
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      items(
        items = uiState.filteredExercises,
        key = { it.id },
      ) { exercise ->
        ExerciseCard(
          exercise = exercise,
          onClick = { onExerciseClick(exercise) },
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    }

    item(key = "bottom_space") {
      Box(modifier = Modifier.padding(8.dp))
    }
  }
}

@Composable
private fun errorMessage(error: HomeError): String =
  when (error.type) {
    HomeErrorType.Network -> stringResource(R.string.error_network)
    HomeErrorType.Http ->
      stringResource(R.string.error_http, error.statusCode ?: 0)
    HomeErrorType.Empty -> stringResource(R.string.error_empty)
    HomeErrorType.Unknown -> stringResource(R.string.error_unknown)
  }
