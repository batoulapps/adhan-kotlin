package com.batoulapps.adhan2.internal

import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.data.DateComponents
import com.batoulapps.adhan2.internal.Astronomical.altitudeOfCelestialBody
import com.batoulapps.adhan2.internal.Astronomical.approximateTransit
import com.batoulapps.adhan2.internal.Astronomical.correctedHourAngle
import com.batoulapps.adhan2.internal.Astronomical.correctedTransit
import com.batoulapps.adhan2.internal.Astronomical.interpolate
import com.batoulapps.adhan2.data.TimeComponents
import kotlinx.datetime.FixedOffsetTimeZone
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.tan

/**
 * The sun's transit, rising and setting for one solar day at a location. Times are in
 * hours from 0h UTC on [baseDate].
 *
 * Use [forDate] to get the solar day for a calendar date, and [next] for the day after.
 *
 * @param expectedTransit when this solar day's transit is expected. The transit nearest to
 * it is used.
 */
internal class SolarTime private constructor(
  private val expectedTransit: Instant,
  coordinates: Coordinates
) {
  val transit: Double
  val sunrise: Double
  val sunset: Double

  /** The UTC date that the hours in this class are measured from */
  val baseDate: DateComponents

  private val observer: Coordinates
  private val solar: SolarCoordinates
  private val prevSolar: SolarCoordinates
  private val nextSolar: SolarCoordinates
  private val approximateTransit: Double

  init {
    val utc = expectedTransit.toLocalDateTime(TimeZone.UTC)
    baseDate = DateComponents(utc.year, utc.month.number, utc.day)
    val julianDate = CalendricalHelper.julianDay(utc.year, utc.month.number, utc.day)
    prevSolar = SolarCoordinates(julianDate - 1)
    solar = SolarCoordinates(julianDate)
    nextSolar = SolarCoordinates(julianDate + 1)
    val expectedTransitHours = utc.time.toNanosecondOfDay() / 3_600e9
    fun transitHours(m0: Double) = correctedTransit(
      m0, coordinates.longitude,
      solar.apparentSiderealTime, solar.rightAscension, prevSolar.rightAscension,
      nextSolar.rightAscension
    )
    fun hoursFromExpectedTransit(m0: Double) = abs(transitHours(m0) - expectedTransitHours)

    // Meeus' approximate transit can be off by a few seconds, so correct the transits on
    // both sides of the expected time and keep the closer one
    val approximateTransitBefore = approximateTransit(
      coordinates.longitude, solar.apparentSiderealTime, solar.rightAscension,
      expectedTransitHours / 24
    ).let { if (it * 24 > expectedTransitHours) it - 1 else it }
    val approximateTransitAfter = approximateTransitBefore + 1
    approximateTransit = minOf(
      approximateTransitBefore, approximateTransitAfter, compareBy(::hoursFromExpectedTransit)
    )
    val solarAltitude = -50.0 / 60.0
    observer = coordinates
    transit = transitHours(approximateTransit)
    sunrise = correctedHourAngle(
      approximateTransit, solarAltitude,
      coordinates, false, solar.apparentSiderealTime, solar.rightAscension,
      prevSolar.rightAscension, nextSolar.rightAscension, solar.declination,
      prevSolar.declination, nextSolar.declination
    )
    sunset = correctedHourAngle(
      approximateTransit, solarAltitude,
      coordinates, true, solar.apparentSiderealTime, solar.rightAscension,
      prevSolar.rightAscension, nextSolar.rightAscension, solar.declination,
      prevSolar.declination, nextSolar.declination
    )
  }

  /**
   * The following solar day. A solar day is within about 30 seconds of 24 hours, so the
   * transit nearest this one plus 24 hours is always the next one.
   */
  fun next(): SolarTime {
    val transitInstant = LocalDate(baseDate.year, baseDate.month, baseDate.day)
      .atStartOfDayIn(TimeZone.UTC) + (transit * 3_600_000).roundToLong().milliseconds
    return SolarTime(transitInstant + 1.days, observer)
  }

  /** The local date of this solar day, used for seasonal adjustments */
  val localDate: LocalDate get() = expectedTransit.toLocalDateTime(zone(observer)).date

  /** Converts hours from this class to a UTC date and time */
  fun dateTime(hours: Double): LocalDateTime? =
    TimeComponents.fromDouble(hours)?.dateComponents(baseDate)

  fun timeForSolarAngle(angle: Double, afterTransit: Boolean): Double {
    return correctedHourAngle(
      approximateTransit, angle, coordinates = observer,
      afterTransit, solar.apparentSiderealTime, solar.rightAscension,
      prevSolar.rightAscension, nextSolar.rightAscension, solar.declination,
      prevSolar.declination, nextSolar.declination
    )
  }

  // hours from transit
  fun afternoon(shadowLength: ShadowLength): Double {
    // The noon shadow is cast when the sun is at transit, so use the
    // declination interpolated to transit rather than the one at 0h UT.
    // Transit can be up to a day away from 0h UT depending on longitude.
    val noonDeclination = interpolate(
      solar.declination, prevSolar.declination, nextSolar.declination, transit / 24
    )
    val tangent: Double = abs(observer.latitude - noonDeclination)
    val inverse: Double =
      shadowLength.shadowLength + tan(tangent.toRadians())
    val angle: Double = atan(1.0 / inverse).toDegrees()

    // A valid afternoon time requires that the sun's disc is fully above
    // the horizon. The hourAngle calculation is based on the midpoint of
    // the sun's disc.
    val solarAngularDiameter = 32.0 / 60.0
    if (angle <= solarAngularDiameter / 2) {
      return Double.NaN
    }

    val maxAltitude = altitudeOfCelestialBody(observer.latitude, noonDeclination, 0.0)

    // Confirm the sun's maximum altitude on this day actually reaches the computed angle.
    if (maxAltitude < angle) {
      return Double.NaN
    }

    // Confirm the resulting time is after solar transit (noon) to ensure this is afternoon.
    val result = timeForSolarAngle(angle, true)
    if (result <= transit) {
      return Double.NaN
    }

    return result
  }

  companion object {
    /**
     * The solar day for [date] at the location. This is the only place a calendar date
     * is used: it becomes local noon in the location's time zone, through the calendar
     * library. A date the time zone skipped moves to the next date, and a repeated date
     * gives its first occurrence.
     */
    fun forDate(date: DateComponents, coordinates: Coordinates): SolarTime {
      val localNoon = LocalDateTime(date.year, date.month, date.day, 12, 0)
      return SolarTime(localNoon.toInstant(zone(coordinates)), coordinates)
    }

    /**
     * Without a time zone the location keeps local mean time, which is what the
     * longitude alone implies.
     */
    private fun zone(coordinates: Coordinates): TimeZone = coordinates.timeZone
      ?: FixedOffsetTimeZone(UtcOffset(seconds = (coordinates.longitude * 240).roundToInt()))
  }
}
