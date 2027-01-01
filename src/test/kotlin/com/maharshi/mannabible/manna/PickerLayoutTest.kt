package com.maharshi.mannabible.manna

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PickerLayoutTest {
    @Test
    fun `compact portrait below 600dp uses the two step picker`() {
        assertFalse(useThreeColumnPicker(widthDp = 599f, isLandscape = false))
    }

    @Test
    fun `expanded width or landscape uses the three column picker`() {
        assertTrue(useThreeColumnPicker(widthDp = 600f, isLandscape = false))
        assertTrue(useThreeColumnPicker(widthDp = 320f, isLandscape = true))
    }
}
