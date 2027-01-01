package fi.oamk.exercisediary.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Exercise(
  val id: String,
  val startTime: String,
  val endTime: String,
  val durationMinutes: Int?,
  val averageHeartRate: Int?,
  val caloriesBurned: Int?,
  val notes: String?,
  val metersTraveled: Int?,
  val exerciseType: ExerciseType,
  val location: ExerciseLocation,
)

@Serializable
data class ExerciseType(
  val id: String,
  val name: String,
)

@Serializable
data class ExerciseLocation(
  val id: String,
  val city: String,
  val place: String,
)

fun ExerciseDto.toDomain(): Exercise =
  Exercise(
    id = exerciseId,
    startTime = startTime,
    endTime = endTime,
    durationMinutes = duration,
    averageHeartRate = bmpCount,
    caloriesBurned = caloriesBurned,
    notes = notes,
    metersTraveled = metersTraveled,
    exerciseType =
      ExerciseType(
        id = exerciseType.exerciseTypeId,
        name = exerciseType.exerciseName,
      ),
    location =
      ExerciseLocation(
        id = location.locationId,
        city = location.city,
        place = location.place,
      ),
  )
