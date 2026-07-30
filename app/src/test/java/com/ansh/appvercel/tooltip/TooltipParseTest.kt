package com.ansh.appvercel.tooltip

import org.junit.Assert.assertEquals
import org.junit.Test

class TooltipParseTest {

    @Test
    fun mapsTextAlignValues() {
        assertEquals("Left", textAlignOf("left").toString())
        assertEquals("Center", textAlignOf("center").toString())
        assertEquals("Right", textAlignOf("right").toString())
        assertEquals("Left", textAlignOf("").toString())
    }
}
