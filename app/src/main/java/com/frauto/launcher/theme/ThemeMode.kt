package com.frauto.launcher.theme

/**
 * How the launcher picks between its DAY and NIGHT palettes.
 *
 * Colours live in `res/values/colors.xml` (day) and `res/values-night/colors.xml` (night);
 * every screen only references the semantic `fr_*` colour names, so a new palette is a
 * resource change, not a code change.
 */
enum class ThemeMode {
    /** Night between [DayNightSchedule.NIGHT_START_HOUR] and [DayNightSchedule.DAY_START_HOUR]. */
    AUTO_TIME,

    /** Follow Android's own dark-theme setting. */
    SYSTEM,

    /** Always the day palette. */
    DAY,

    /** Always the night palette. */
    NIGHT;

    companion object {
        val DEFAULT = AUTO_TIME

        fun fromName(name: String?): ThemeMode =
            values().firstOrNull { it.name == name } ?: DEFAULT
    }
}
