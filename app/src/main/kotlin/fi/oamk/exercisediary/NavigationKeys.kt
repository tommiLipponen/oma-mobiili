package fi.oamk.exercisediary

import androidx.navigation3.runtime.NavKey
import fi.oamk.exercisediary.data.model.Exercise
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable data class ExerciseDetail(val exercise: Exercise) : NavKey

@Serializable data object Info : NavKey
