package com.batoulapps.adhan2

import kotlin.math.abs

/**
 * Rules for dealing with Fajr and Isha at places with high latitudes
 */
enum class HighLatitudeRule {
  /**
   * Fajr will never be earlier than the middle of the night, and Isha will never be later than
   * the middle of the night.
   */
  MIDDLE_OF_THE_NIGHT,

  /**
   * Fajr will never be earlier than the beginning of the last seventh of the night, and Isha will
   * never be later than the end of hte first seventh of the night.
   */
  SEVENTH_OF_THE_NIGHT,

  /**
   * Similar to [HighLatitudeRule.SEVENTH_OF_THE_NIGHT], but instead of 1/7th, the faction
   * of the night used is fajrAngle / 60 and ishaAngle/60.
   */
  TWILIGHT_ANGLE;

  companion object {
    /**
     * Returns the recommended rule for the given location, based on its distance from the
     * equator in either hemisphere.
     */
    fun recommendedFor(coordinates: Coordinates): HighLatitudeRule {
      return if (abs(coordinates.latitude) > 48.0) {
        HighLatitudeRule.SEVENTH_OF_THE_NIGHT
      } else {
        HighLatitudeRule.MIDDLE_OF_THE_NIGHT
      }
    }
  }
}