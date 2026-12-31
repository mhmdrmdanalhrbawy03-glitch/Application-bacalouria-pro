package com.example

import com.example.data.AdhkarData
import com.example.prayer.PrayerSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class AdhkarAndNotificationTest {

    @Test
    fun `all adhkar categories contain at least one item and unique ids`() {
        val ids = AdhkarData.all.map { it.id }
        assertEquals("Duplicate dhikr IDs found", ids.size, ids.toSet().size)

        AdhkarData.categories.forEach { cat ->
            val count = AdhkarData.all.count { it.category == cat }
            assertTrue("Category '$cat' should have items", count > 0)
        }
        assertTrue("Evening adhkar should include Ayat al-Kursi and Muawidhat",
            AdhkarData.all.count { it.category == "أذكار المساء" } >= 10
        )
    }

    @Test
    fun `quiet hours handles midnight wrap-around accurately`() {
        val settings = PrayerSettings(
            quietHoursEnabled = true,
            quietStartHour = 23,
            quietEndHour = 5
        )
        assertTrue(settings.isHourQuiet(23))
        assertTrue(settings.isHourQuiet(0))
        assertTrue(settings.isHourQuiet(4))
        assertFalse(settings.isHourQuiet(5))
        assertFalse(settings.isHourQuiet(12))
        assertFalse(settings.isHourQuiet(22))

        val disabled = settings.copy(quietHoursEnabled = false)
        assertFalse(disabled.isHourQuiet(2))
    }

    @Test
    fun `nextNonQuietMillis advances past quiet window`() {
        val settings = PrayerSettings(
            quietHoursEnabled = true,
            quietStartHour = 23,
            quietEndHour = 5
        )
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val next = Calendar.getInstance().apply {
            timeInMillis = settings.nextNonQuietMillis(cal.timeInMillis)
        }
        assertEquals(5, next.get(Calendar.HOUR_OF_DAY))
        assertEquals(5, next.get(Calendar.MINUTE))
        assertTrue(next.timeInMillis > cal.timeInMillis)
    }
}
