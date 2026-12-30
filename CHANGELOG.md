# Changelog

## development
- add `MALAYSIA`, `MALAYSIA_KELANTAN` and `INDONESIA` calculation methods
- add optional `maghribAngle` to `CalculationParameters`
- normalize finite longitudes in `Coordinates` while preserving the sign at ±180°
- fix `HighLatitudeRule.recommendedFor` to recommend `SEVENTH_OF_THE_NIGHT` for southern latitudes beyond 48°
- add optional time zone to `Coordinates` for locations near the international date line
- `SolarTime` is now internal

## version 0.0.7
- fix for an edge case around international date line (thanks @z3bi)
- update Kotlin to 2.4.0
- update dependencies to their latest versions
- note: next version will likely remove macOSX64 and watchOSX64 targets.

## version 0.0.6
- update Kotlin to 2.2.20
- update kotlinx-datetime (thanks @fathonyfath)
- support wasm target
- use vanniktech Gradle Maven Publish Plugin

## version 0.0.5
- update Kotlin to 1.9.22
- new target: Linux arm64
- support Turkish Diyanet method
- support Shafaq parameter
- support rounding, and update Singapore method to use up rounding
- update test data to [d418fb3](https://github.com/batoulapps/adhan-testdata/commit/d418fb37b3d011af5594e344c06c0e5616db2a5c).
- add a plethora of tests

## version 0.0.4
- support macOS arm64, Linux X64, Windows X64, JS, and watchOS 
- update to Kotlin 1.7.10
- update kotlinx-datetime to 0.4.0

## version 0.0.3
- update to Kotlin 1.6.10
- support for Apple Silicon simulators

## version 0.0.2
- update to Kotlin 1.5.21
- rename package to com.batoulapps.adhan2 to allow coexisting with adhan

## version 0.0.1
- initial release using KMP
