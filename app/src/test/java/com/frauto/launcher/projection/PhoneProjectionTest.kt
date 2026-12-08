package com.frauto.launcher.projection

import com.frauto.launcher.projection.PhoneProjection.Kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhoneProjectionTest {

    /** Index of the first pattern that matches, i.e. the priority the app would get. */
    private fun priority(kind: Kind, label: String): Int? =
        PhoneProjection.patternsFor(kind).indexOfFirst { it.containsMatchIn(label) }.takeIf { it >= 0 }

    @Test
    fun carPlay_prefersAppsNamedCarPlay() {
        assertEquals(0, priority(Kind.CARPLAY, "CarPlay"))
        assertEquals(0, priority(Kind.CARPLAY, "Apple Car Play"))
        assertEquals(1, priority(Kind.CARPLAY, "ZLink"))
        assertEquals(1, priority(Kind.CARPLAY, "AutoKit"))
        assertEquals(1, priority(Kind.CARPLAY, "Carlinkit"))
    }

    @Test
    fun androidAuto_prefersAppsNamedAndroidAuto() {
        assertEquals(0, priority(Kind.ANDROID_AUTO, "Android Auto"))
        assertEquals(0, priority(Kind.ANDROID_AUTO, "AndroidAuto Wireless"))
        assertEquals(1, priority(Kind.ANDROID_AUTO, "Z-Link"))
        assertEquals(1, priority(Kind.ANDROID_AUTO, "EasyConnection"))
        assertEquals(1, priority(Kind.ANDROID_AUTO, "TLink"))
    }

    @Test
    fun unrelatedApps_doNotMatch() {
        listOf("Maps", "Music", "Radio", "Settings", "Car Settings", "Linkedin").forEach {
            assertNull(it, priority(Kind.CARPLAY, it))
            assertNull(it, priority(Kind.ANDROID_AUTO, it))
        }
    }
}
