package com.frauto.launcher.projection

import android.content.Context
import android.widget.Toast
import com.frauto.launcher.R
import com.frauto.launcher.util.AppFinder
import com.frauto.launcher.util.launchSafely

/**
 * Apple CarPlay / Android Auto shortcuts.
 *
 * CarPlay and Android Auto are licensed only to car and head-unit makers, so a launcher
 * cannot provide them itself. Aftermarket head units ship a "phone-link" app that does
 * (ZLink, AutoKit/Carlinkit, TLink, EasyConnection, ...). These buttons find and open it.
 */
object PhoneProjection {

    enum class Kind { CARPLAY, ANDROID_AUTO }

    /**
     * Phone-link apps seen on aftermarket head units. Best-effort list: the name
     * matching below is the main mechanism, since vendors rename these apps often.
     */
    private val KNOWN_PACKAGES = listOf(
        "com.zjinnova.zlink",          // ZLink
        "cn.manstep.phonemirrorBox",   // AutoKit (Carlinkit dongles)
    )

    /** The phone-side Android Auto app is not a receiver; opening it on a head unit is useless. */
    private val EXCLUDED = setOf("com.google.android.projection.gearhead")

    private val CARPLAY = Regex("""car[\s-]*play""", RegexOption.IGNORE_CASE)
    private val ANDROID_AUTO = Regex("""android[\s-]*auto""", RegexOption.IGNORE_CASE)
    private val PHONE_LINK = Regex(
        """\b(z[\s-]*link|t[\s-]*link|auto[\s-]*kit|car[\s-]*link(it)?|phone[\s-]*link|easy[\s-]*conn(ection)?|smart[\s-]*link)\b""",
        RegexOption.IGNORE_CASE,
    )

    /** Name patterns in priority order: the specific one first, then generic phone-link apps. */
    fun patternsFor(kind: Kind): List<Regex> = when (kind) {
        Kind.CARPLAY -> listOf(CARPLAY, PHONE_LINK)
        Kind.ANDROID_AUTO -> listOf(ANDROID_AUTO, PHONE_LINK)
    }

    fun open(context: Context, kind: Kind) {
        // Prefer an app named for this kind; fall back to known packages / generic phone-link apps.
        val intent = AppFinder.find(context, emptyList(), listOf(patternsFor(kind).first()), EXCLUDED)
            ?: AppFinder.find(context, KNOWN_PACKAGES, patternsFor(kind).drop(1), EXCLUDED)
        if (intent == null) {
            Toast.makeText(context, R.string.projection_not_found, Toast.LENGTH_LONG).show()
            return
        }
        context.launchSafely(intent)
    }
}
