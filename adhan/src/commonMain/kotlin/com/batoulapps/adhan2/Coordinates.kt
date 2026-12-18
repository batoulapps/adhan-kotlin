package com.batoulapps.adhan2

import kotlinx.datetime.TimeZone

/**
 * Coordinates representing a particular place
 *
 * @property latitude degrees, between -90 and 90
 * @property longitude finite degrees, normalized to the range -180 to 180
 * @property timeZone the location's own time zone, not the device's. Needed for places
 * near the International Date Line, which otherwise may get the previous or next day's times.
 */
class Coordinates(
  val latitude: Double,
  longitude: Double,
  val timeZone: TimeZone?
) {

  constructor(latitude: Double, longitude: Double) : this(latitude, longitude, null)

  val longitude: Double

  init {
    require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90 degrees" }
    require(longitude.isFinite()) { "Longitude must be finite" }

    // Keep the sign at 180° so local mean time distinguishes UTC+12 from UTC-12.
    val remainder = longitude % 360.0
    this.longitude = when {
      remainder > 180.0 -> remainder - 360.0
      remainder < -180.0 -> remainder + 360.0
      remainder == 0.0 -> 0.0
      else -> remainder
    }
  }
}
