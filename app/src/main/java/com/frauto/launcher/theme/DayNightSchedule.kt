package com.frauto.launcher.theme

/**
 * Pure (Android-free) day/night decision logic, so it can be unit tested.
 */
object DayNightSchedule {

    const val NIGHT_START_HOUR = 19
    const val DAY_START_HOUR = 7

    /** True when [hour] (0–23) falls inside the night window. Handles windows that wrap midnight. */
    fun isNightHour(
        hour: Int,
        nightStart: Int = NIGHT_START_HOUR,
        dayStart: Int = DAY_START_HOUR,
    ): Boolean {
        require(hour in 0..23) { "hour must be 0..23, was $hour" }
        return if (nightStart > dayStart) {
            hour >= nightStart || hour < dayStart
        } else {
            hour in nightStart until dayStart
        }
    }

    /**
     * Resolves a [ThemeMode] to a concrete palette.
     * @return true = night, false = day, null = let the system decide.
     */
    fun resolveNight(mode: ThemeMode, hour: Int): Boolean? = when (mode) {
        ThemeMode.AUTO_TIME -> isNightHour(hour)
        ThemeMode.SYSTEM -> null
        ThemeMode.DAY -> false
        ThemeMode.NIGHT -> true
    }
}
