package fi.oamk.exercisediary.data.api

import fi.oamk.exercisediary.data.model.ExerciseDto
import retrofit2.Response
import retrofit2.http.GET

interface ExerciseApi {
  @GET("api/harjoitteet")
  suspend fun getExercises(): Response<List<ExerciseDto>>
}
