package com.batoulapps.adhan2

import kotlinx.datetime.TimeZone

/**
 * Coordinates representing a particular place
 *
 * @property latitude degrees, between -90 and 90
 * @property longitude degrees, between -180 and 180
 * @property timeZone the location's own time zone, not the device's. Needed for places
 * near the International Date Line, which otherwise may get the previous or next day's times.
 */
class Coordinates(
  val latitude: Double,
  val longitude: Double,
  val timeZone: TimeZone?
) {

  constructor(latitude: Double, longitude: Double) : this(latitude, longitude, null)


  init {
    require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90 degrees" }
    require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180 degrees" }
  }
}
