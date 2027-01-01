package fi.oamk.exercisediary.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ExerciseDto(
  val exerciseId: String,
  val startTime: String,
  val endTime: String,
  val duration: Int?,
  val bmpCount: Int?,
  val caloriesBurned: Int?,
  val notes: String?,
  val startpointLat: Double?,
  val startpointLong: Double?,
  val endpointLat: Double?,
  val endpointLong: Double?,
  val metersTraveled: Int?,
  val exerciseType: ExerciseTypeDto,
  val location: LocationDto,
)

@Serializable
data class ExerciseTypeDto(
  val exerciseTypeId: String,
  val exerciseName: String,
)

@Serializable
data class LocationDto(
  val locationId: String,
  val city: String,
  val place: String,
)
