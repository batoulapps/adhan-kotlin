package com.batoulapps.adhan2

import com.batoulapps.adhan2.CalculationMethod.MOON_SIGHTING_COMMITTEE
import com.batoulapps.adhan2.CalculationMethod.MUSLIM_WORLD_LEAGUE
import com.batoulapps.adhan2.CalculationMethod.NORTH_AMERICA
import com.batoulapps.adhan2.HighLatitudeRule.MIDDLE_OF_THE_NIGHT
import com.batoulapps.adhan2.HighLatitudeRule.SEVENTH_OF_THE_NIGHT
import com.batoulapps.adhan2.data.CalendarUtil.add
import com.batoulapps.adhan2.data.CalendarUtil.roundedMinute
import com.batoulapps.adhan2.data.CalendarUtil.toUtcInstant
import com.batoulapps.adhan2.data.DateComponents
import com.batoulapps.adhan2.internal.TestUtils.pad
import com.batoulapps.adhan2.model.Rounding
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class SunnahTimesTest {

  @Test
  fun testSunnahTimesNY() {
    val params = NORTH_AMERICA.parameters
    val coordinates = Coordinates(35.7750, -78.6336)

    val zoneId = "America/New_York"
    val todayComponents = DateComponents(2015, 7, 12)
    val todayPrayers = PrayerTimes(coordinates, todayComponents, params)
    assertEquals("7/12/15, 8:32 PM", stringifyAtTimezone(todayPrayers.maghrib, zoneId))

    val tomorrowComponents = DateComponents(2015, 7, 13)
    val tomorrowPrayers = PrayerTimes(coordinates, tomorrowComponents, params)
    assertEquals("7/13/15, 4:43 AM", stringifyAtTimezone(tomorrowPrayers.fajr, zoneId))

    /*
         Night: 8:32 PM to 4:43 AM
         Duration: 8 hours, 11 minutes
         Middle = 8:32 PM + 4 hours, 5.5 minutes = 12:37:30 AM which rounds to 12:38 AM
         Last Third = 8:32 PM + 5 hours, 27.3 minutes = 1:59:20 AM which rounds to 1:59 AM
     */
    val sunnahTimes = SunnahTimes(todayPrayers)
    assertEquals("7/13/15, 12:38 AM", stringifyAtTimezone(sunnahTimes.middleOfTheNight, zoneId))
    assertEquals("7/13/15, 1:59 AM", stringifyAtTimezone(sunnahTimes.lastThirdOfTheNight, zoneId))
  }

  @Test
  fun testSunnahTimesLondon() {
    val params = MOON_SIGHTING_COMMITTEE.parameters
    val coordinates = Coordinates(51.5074, -0.1278)

    val zoneId = "Europe/London"
    val todayComponents = DateComponents(2016, 12, 31)
    val todayPrayers = PrayerTimes(coordinates, todayComponents, params)
    assertEquals("12/31/16, 4:04 PM", stringifyAtTimezone(todayPrayers.maghrib, zoneId))

    val tomorrowComponents = DateComponents(2017, 1, 1)
    val tomorrowPrayers = PrayerTimes(coordinates, tomorrowComponents, params)
    assertEquals("1/1/17, 6:25 AM", stringifyAtTimezone(tomorrowPrayers.fajr, zoneId))

    /*
         Night: 4:04 PM to 6:25 AM
         Duration: 14 hours, 21 minutes
         Middle = 4:04 PM + 7 hours, 10.5 minutes = 11:14:30 PM which rounds to 11:15 PM
         Last Third = 4:04 PM + 9 hours, 34 minutes = 1:38 AM
     */
    val sunnahTimes = SunnahTimes(todayPrayers)
    assertEquals("12/31/16, 11:15 PM", stringifyAtTimezone(sunnahTimes.middleOfTheNight, zoneId))
    assertEquals("1/1/17, 1:38 AM", stringifyAtTimezone(sunnahTimes.lastThirdOfTheNight, zoneId))
  }

  @Test
  fun testSunnahTimesOslo() {
    val params = MUSLIM_WORLD_LEAGUE.parameters.copy(highLatitudeRule = MIDDLE_OF_THE_NIGHT)
    val coordinates = Coordinates(59.9094, 10.7349)

    val zoneId = "Europe/Oslo"
    val todayComponents = DateComponents(2016, 7, 1)
    val todayPrayers = PrayerTimes(coordinates, todayComponents, params)
    assertEquals("7/1/16, 10:41 PM", stringifyAtTimezone(todayPrayers.maghrib, zoneId))

    val tomorrowComponents = DateComponents(2016, 7, 2)
    val tomorrowPrayers = PrayerTimes(coordinates, tomorrowComponents, params)
    assertEquals("7/2/16, 1:20 AM", stringifyAtTimezone(tomorrowPrayers.fajr, zoneId))

    /*
         Night: 10:41 PM to 1:20 AM
         Duration: 2 hours, 39 minutes
         Middle = 10:41 PM + 1 hours, 19.5 minutes = 12:00:30 AM which rounds to 12:01 AM
         Last Third = 10:41 PM + 1 hours, 46 minutes = 12:27 AM
        */
    val sunnahTimes = SunnahTimes(todayPrayers)
    assertEquals("7/2/16, 12:01 AM", stringifyAtTimezone(sunnahTimes.middleOfTheNight, zoneId))
    assertEquals("7/2/16, 12:27 AM", stringifyAtTimezone(sunnahTimes.lastThirdOfTheNight, zoneId))
  }

  @Test
  fun testSunnahTimesDST1() {
    val params = NORTH_AMERICA.parameters
    val coordinates = Coordinates(37.7749, -122.4194)

    val zoneId = "America/Los_Angeles"
    val todayComponents = DateComponents(2017, 3, 11)
    val todayPrayers = PrayerTimes(coordinates, todayComponents, params)
    assertEquals("3/11/17, 5:14 AM", stringifyAtTimezone(todayPrayers.fajr, zoneId))
    assertEquals("3/11/17, 6:13 PM", stringifyAtTimezone(todayPrayers.maghrib, zoneId))

    val tomorrowComponents = DateComponents(2017, 3, 12)
    val tomorrowPrayers = PrayerTimes(coordinates, tomorrowComponents, params)
    assertEquals("3/12/17, 6:13 AM", stringifyAtTimezone(tomorrowPrayers.fajr, zoneId))
    assertEquals("3/12/17, 7:14 PM", stringifyAtTimezone(tomorrowPrayers.maghrib, zoneId))

    /*
         Night: 6:13 PM PST to 6:13 AM PDT
         Duration: 11 hours (1 hour is skipped due to DST)
         Middle = 6:13 PM + 5 hours, 30 minutes = 11:43 PM
         Last Third = 6:13 PM + 7 hours, 20 minutes = 1:33 AM
     */
    val sunnahTimes = SunnahTimes(todayPrayers)
    assertEquals("3/11/17, 11:43 PM", stringifyAtTimezone(sunnahTimes.middleOfTheNight, zoneId))
    assertEquals("3/12/17, 1:33 AM", stringifyAtTimezone(sunnahTimes.lastThirdOfTheNight, zoneId))
  }

  @Test
  fun testSunnahTimesDST2() {
    val params = MUSLIM_WORLD_LEAGUE.parameters.copy(highLatitudeRule = SEVENTH_OF_THE_NIGHT)
    val coordinates = Coordinates(48.8566, 2.3522)

    val zoneId = "Europe/Paris"
    val todayComponents = DateComponents(2015, 10, 24)
    val todayPrayers = PrayerTimes(coordinates, todayComponents, params)
    assertEquals("10/24/15, 6:38 AM", stringifyAtTimezone(todayPrayers.fajr, zoneId))
    assertEquals("10/24/15, 6:45 PM", stringifyAtTimezone(todayPrayers.maghrib, zoneId))

    val tomorrowComponents = DateComponents(2015, 10, 25)
    val tomorrowPrayers = PrayerTimes(coordinates, tomorrowComponents, params)
    assertEquals("10/25/15, 5:40 AM", stringifyAtTimezone(tomorrowPrayers.fajr, zoneId))
    assertEquals("10/25/15, 5:43 PM", stringifyAtTimezone(tomorrowPrayers.maghrib, zoneId))

    /*
	     Night: 6:45 PM CEST to 5:40 AM CET
         Duration: 11 hours 55 minutes (1 extra hour is added due to DST)
         Middle = 6:45 PM + 5 hours, 57.5 minutes = 12:42:30 AM which rounds to 12:43 AM
         Last Third = 6:45 PM + 7 hours, 56 minutes, 40 seconds = 2:41:40 AM which rounds to 2:42 AM
        */
    val sunnahTimes = SunnahTimes(todayPrayers)
    assertEquals("10/25/15, 12:43 AM", stringifyAtTimezone(sunnahTimes.middleOfTheNight, zoneId))
    assertEquals("10/25/15, 2:42 AM", stringifyAtTimezone(sunnahTimes.lastThirdOfTheNight, zoneId))
  }

  @Test
  fun testSunnahTimesHonorRounding() {
    val coordinates = Coordinates(35.7750, -78.6336)
    val todayComponents = DateComponents(2015, 7, 12)
    val tomorrowComponents = DateComponents(2015, 7, 13)

    // Mirrors the unrounded computation in SunnahTimes.
    fun exactSunnahTimes(params: CalculationParameters): Triple<PrayerTimes, LocalDateTime, LocalDateTime> {
      val todayPrayers = PrayerTimes(coordinates, todayComponents, params)
      val tomorrowPrayers = PrayerTimes(coordinates, tomorrowComponents, params)
      val nightDurationInSeconds =
        (tomorrowPrayers.fajr.toEpochMilliseconds() - todayPrayers.maghrib.toEpochMilliseconds()) / 1000
      return Triple(
        todayPrayers,
        add(todayPrayers.maghrib, (nightDurationInSeconds / 2.0).toInt(), DateTimeUnit.SECOND),
        add(todayPrayers.maghrib, (nightDurationInSeconds * (2.0 / 3.0)).toInt(), DateTimeUnit.SECOND)
      )
    }

    // With rounding disabled, the sunnah times must not be rounded to the nearest minute.
    val noneParams = NORTH_AMERICA.parameters.copy(rounding = Rounding.NONE)
    val (nonePrayers, noneMiddle, noneLastThird) = exactSunnahTimes(noneParams)
    val noneSunnah = SunnahTimes(nonePrayers)
    assertEquals(roundedMinute(noneMiddle, Rounding.NONE).toUtcInstant(), noneSunnah.middleOfTheNight)
    assertEquals(roundedMinute(noneLastThird, Rounding.NONE).toUtcInstant(), noneSunnah.lastThirdOfTheNight)

    // With rounding up, the sunnah times are rounded up just like the prayer times.
    val upParams = NORTH_AMERICA.parameters.copy(rounding = Rounding.UP)
    val (upPrayers, upMiddle, upLastThird) = exactSunnahTimes(upParams)
    val upSunnah = SunnahTimes(upPrayers)
    assertEquals(roundedMinute(upMiddle, Rounding.UP).toUtcInstant(), upSunnah.middleOfTheNight)
    assertEquals(roundedMinute(upLastThird, Rounding.UP).toUtcInstant(), upSunnah.lastThirdOfTheNight)

    // The exact last third falls 20 seconds past the minute on this date,
    // so rounding up and rounding to the nearest minute disagree.
    assertNotEquals(roundedMinute(upLastThird, Rounding.NEAREST).toUtcInstant(), upSunnah.lastThirdOfTheNight)
  }

  @Test
  fun testTimeZoneCarriedIntoSunnahTimes() {
    // Nuku'alofa, Tonga keeps UTC+13 at 175°W
    val tonga = UtcOffset(hours = 13).asTimeZone()
    val coordinates = Coordinates(-21.1368, -175.2011, tonga)
    val prayerTimes = PrayerTimes(coordinates, DateComponents(2027, 11, 12), MUSLIM_WORLD_LEAGUE.parameters)
    val sunnahTimes = SunnahTimes(prayerTimes)
    assertEquals(LocalDateTime(2027, 11, 12, 23, 45), sunnahTimes.middleOfTheNight.toLocalDateTime(tonga))
  }

  @Test
  fun testSunnahTimesPositiveNightAtHighLatitude() {
    val (today, tomorrow) = highLatitudePrayers(0)
    val sunnahTimes = SunnahTimes(today)

    assertTrue(today.maghrib < sunnahTimes.middleOfTheNight)
    assertTrue(sunnahTimes.middleOfTheNight < sunnahTimes.lastThirdOfTheNight)
    assertTrue(sunnahTimes.lastThirdOfTheNight < tomorrow.fajr)
  }

  @Test
  fun testSunnahTimesShortPositiveNight() {
    val (today, tomorrow) = adjustedHighLatitudeNight(1)
    val sunnahTimes = SunnahTimes(today)

    // Both computed instants round to Fajr, but the input night is positive.
    assertEquals(tomorrow.fajr, sunnahTimes.middleOfTheNight)
    assertEquals(tomorrow.fajr, sunnahTimes.lastThirdOfTheNight)
  }

  @Test
  fun testSunnahTimesRejectEqualEndpoints() {
    val (today, _) = adjustedHighLatitudeNight(0)

    assertFailsWith<IllegalStateException> { SunnahTimes(today) }
  }

  @Test
  fun testSunnahTimesRejectReversedEndpoints() {
    val (today, _) = adjustedHighLatitudeNight(-6)

    assertFailsWith<IllegalStateException> { SunnahTimes(today) }
  }

  private fun highLatitudePrayers(adjustment: Int): Pair<PrayerTimes, PrayerTimes> {
    val coordinates = Coordinates(66.0, 0.0, TimeZone.UTC)
    val params = MUSLIM_WORLD_LEAGUE.parameters.copy(
      highLatitudeRule = SEVENTH_OF_THE_NIGHT,
      rounding = Rounding.NEAREST,
      prayerAdjustments = PrayerAdjustments(maghrib = adjustment, isha = adjustment)
    )
    return Pair(
      PrayerTimes(coordinates, DateComponents(2027, 6, 9), params),
      PrayerTimes(coordinates, DateComponents(2027, 6, 10), params)
    )
  }

  private fun adjustedHighLatitudeNight(minutesUntilFajr: Int): Pair<PrayerTimes, PrayerTimes> {
    val (today, tomorrow) = highLatitudePrayers(0)
    val nightMinutes = (tomorrow.fajr - today.maghrib).inWholeMinutes.toInt()
    assertTrue(nightMinutes > 1)

    // Move both evening prayers equally so their relative order is unchanged.
    val adjusted = highLatitudePrayers(nightMinutes - minutesUntilFajr)
    assertEquals(minutesUntilFajr.minutes, adjusted.second.fajr - adjusted.first.maghrib)
    return adjusted
  }

  private fun stringifyAtTimezone(time: Instant, zoneId: String): String {
    val timeZone = TimeZone.of(zoneId)
    val localDateTime = time.toLocalDateTime(timeZone)

    // hour is 0-23
    val initialHour = localDateTime.hour
    val hour = when {
      initialHour == 0 -> 12
      initialHour > 12 -> initialHour - 12
      else -> initialHour
    }
    val minutes = pad(localDateTime.minute)
    val amPM = if (localDateTime.hour >= 12) "PM" else "AM"
    val year = pad(localDateTime.year % 2000)
    return "${localDateTime.month.number}/${localDateTime.day}/$year, $hour:$minutes $amPM"
  }
}
