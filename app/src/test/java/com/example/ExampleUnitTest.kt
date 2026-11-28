package com.example

import com.example.model.ModoFuerteTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun preWarningTimeCalculatesOneMinuteEarlier() {
        assertEquals(17 to 59, ModoFuerteTimeFormatter.calculatePreWarningTime(18, 0))
        assertEquals(23 to 59, ModoFuerteTimeFormatter.calculatePreWarningTime(0, 0))
        assertEquals(8 to 14, ModoFuerteTimeFormatter.calculatePreWarningTime(8, 15))
    }

    @Test
    fun countdownFormattingDisplaysExpectedTime() {
        assertEquals("01:00", ModoFuerteTimeFormatter.formatCountdown(60))
        assertEquals("00:05", ModoFuerteTimeFormatter.formatCountdown(5))
        assertEquals("00:00", ModoFuerteTimeFormatter.formatCountdown(0))
        assertEquals("1:00:00", ModoFuerteTimeFormatter.formatCountdown(3600))
    }
}
