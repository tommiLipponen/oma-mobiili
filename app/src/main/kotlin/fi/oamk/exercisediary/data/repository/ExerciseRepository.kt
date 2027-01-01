package fi.oamk.exercisediary.data.repository

import fi.oamk.exercisediary.data.api.ExerciseApi
import fi.oamk.exercisediary.data.model.Exercise
import fi.oamk.exercisediary.data.model.toDomain
import java.io.IOException

interface ExerciseRepository {
  suspend fun getExercises(): List<Exercise>
}

class DefaultExerciseRepository(
  private val api: ExerciseApi,
) : ExerciseRepository {
  override suspend fun getExercises(): List<Exercise> {
    val response =
      try {
        api.getExercises()
      } catch (exception: IOException) {
        throw ExerciseLoadException.Network(exception)
      }

    if (!response.isSuccessful) {
      throw ExerciseLoadException.Http(response.code())
    }

    return response.body()
      ?.map { it.toDomain() }
      ?.takeIf { it.isNotEmpty() }
      ?: throw ExerciseLoadException.EmptyResponse
  }
}

sealed class ExerciseLoadException : Exception() {
  data class Network(override val cause: IOException) : ExerciseLoadException()

  data class Http(val statusCode: Int) : ExerciseLoadException()

  data object EmptyResponse : ExerciseLoadException()
}
