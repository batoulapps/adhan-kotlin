package com.batoulapps.adhan2

import com.batoulapps.adhan2.data.CalendarUtil.add
import com.batoulapps.adhan2.data.CalendarUtil.roundedMinute
import com.batoulapps.adhan2.data.CalendarUtil.toUtcInstant
import kotlinx.datetime.DateTimeUnit
import kotlin.time.Instant

/**
 * Calculates the midpoint and start of the last third between Maghrib and the following Fajr.
 * @throws IllegalStateException if the following day's prayer times cannot be computed or
 * Fajr is not later than Maghrib.
 */
class SunnahTimes(prayerTimes: PrayerTimes) {
  /* The midpoint between Maghrib and Fajr */
  val middleOfTheNight: Instant

  /* The beginning of the last third of the period between Maghrib and Fajr,
     a recommended time to perform Qiyam */
  val lastThirdOfTheNight: Instant

  init {
    val tomorrowPrayerTimes = PrayerTimes.computeForDay(
      prayerTimes.solarDay.next(), prayerTimes.coordinates, prayerTimes.calculationParameters
    )

    check(tomorrowPrayerTimes.fajr > prayerTimes.maghrib) {
      "The following Fajr must be later than Maghrib"
    }

    val nightDurationInSeconds =
      (tomorrowPrayerTimes.fajr.toEpochMilliseconds() -
          prayerTimes.maghrib.toEpochMilliseconds()) / 1000
    val rounding = prayerTimes.calculationParameters.rounding
    middleOfTheNight = roundedMinute(
      add(prayerTimes.maghrib, (nightDurationInSeconds / 2.0).toInt(), DateTimeUnit.SECOND),
      rounding
    ).toUtcInstant()
    lastThirdOfTheNight = roundedMinute(
      add(
        prayerTimes.maghrib,
        (nightDurationInSeconds * (2.0 / 3.0)).toInt(),
        DateTimeUnit.SECOND
      ),
      rounding
    ).toUtcInstant()
  }
}
