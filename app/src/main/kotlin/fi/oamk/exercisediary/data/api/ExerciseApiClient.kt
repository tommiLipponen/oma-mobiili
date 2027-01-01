package fi.oamk.exercisediary.data.api

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

object ExerciseApiClient {
  private const val BASE_URL = "https://exercisediarytomppa.azurewebsites.net/"

  val api: ExerciseApi by lazy {
    val json =
      Json {
        ignoreUnknownKeys = true
        explicitNulls = false
      }

    Retrofit.Builder()
      .baseUrl(BASE_URL)
      .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
      .build()
      .create(ExerciseApi::class.java)
  }
}
