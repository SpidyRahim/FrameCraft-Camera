package com.framecraft.app

import com.framecraft.app.core.utils.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {
    @Test
    fun formatsFileSizesCorrectly() {
        assertEquals("0 KB", FormatUtils.formatFileSize(0L))
        assertEquals("512 KB", FormatUtils.formatFileSize(512L * 1024L))
        assertEquals("2.50 MB", FormatUtils.formatFileSize((2.5 * 1024 * 1024).toLong()))
    }

    @Test
    fun formatsExposureCompensation() {
        assertEquals("0.0 EV", FormatUtils.formatExposureCompensation(0f))
        assertEquals("+1.0 EV", FormatUtils.formatExposureCompensation(1f))
        assertEquals("-0.7 EV", FormatUtils.formatExposureCompensation(-0.7f))
    }

    @Test
    fun formatsExposureTimeFractions() {
        assertEquals("1/250s", FormatUtils.formatExposureTime("0.004"))
        assertEquals("2.0s", FormatUtils.formatExposureTime("2.0"))
    }
}
