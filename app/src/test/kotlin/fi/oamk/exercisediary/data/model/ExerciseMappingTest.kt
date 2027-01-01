package fi.oamk.exercisediary.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExerciseMappingTest {
  @Test
  fun toDomain_mapsNestedTypesAndNullableMetrics() {
    val dto =
      ExerciseDto(
        exerciseId = "exercise-1",
        startTime = "2026-01-01T10:00:00",
        endTime = "2026-01-01T11:00:00",
        duration = 60,
        bmpCount = null,
        caloriesBurned = 500,
        notes = "Easy session",
        startpointLat = null,
        startpointLong = null,
        endpointLat = null,
        endpointLong = null,
        metersTraveled = 5000,
        exerciseType =
          ExerciseTypeDto(
            exerciseTypeId = "type-1",
            exerciseName = "Running",
          ),
        location =
          LocationDto(
            locationId = "location-1",
            city = "Oulu",
            place = "Track",
          ),
      )

    val exercise = dto.toDomain()

    assertEquals("exercise-1", exercise.id)
    assertEquals("Running", exercise.exerciseType.name)
    assertEquals("Oulu", exercise.location.city)
    assertEquals(60, exercise.durationMinutes)
    assertNull(exercise.averageHeartRate)
  }
}
