package com.batoulapps.adhan2

import com.batoulapps.adhan2.data.DateComponents
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class DateLineJumpTest {
  private val params = CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters

  @Test
  fun skippedDateGivesTheNextDate() {
    val apia = TimeZone.of("Pacific/Apia")
    val c = Coordinates(-13.83, -171.76, apia)
    val skipped = PrayerTimes(c, DateComponents(2011, 12, 30), params)
    val next = PrayerTimes(c, DateComponents(2011, 12, 31), params)
    assertEquals(next.dhuhr, skipped.dhuhr)
    assertEquals(LocalDateTime(2011, 12, 31, 13, 31), skipped.dhuhr.toLocalDateTime(apia))
  }

  @Test
  fun dayBeforeSkippedDate() {
    val apia = TimeZone.of("Pacific/Apia")
    val p = PrayerTimes(Coordinates(-13.83, -171.76, apia), DateComponents(2011, 12, 29), params)
    assertEquals(LocalDateTime(2011, 12, 31, 2, 27), SunnahTimes(p).lastThirdOfTheNight.toLocalDateTime(apia))
  }

  @Test
  fun repeatedDate() {
    val kwajalein = TimeZone.of("Pacific/Kwajalein")
    val p = PrayerTimes(Coordinates(9.09, 167.33, kwajalein), DateComponents(1969, 9, 30), params)
    assertEquals(LocalDateTime(1969, 9, 30, 11, 42), p.dhuhr.toLocalDateTime(kwajalein))
    assertEquals(LocalDateTime(1969, 9, 30, 1, 54), SunnahTimes(p).lastThirdOfTheNight.toLocalDateTime(kwajalein))
  }
}
