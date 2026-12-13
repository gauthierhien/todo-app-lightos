package com.gauthierhien.todo

import kotlin.test.Test
import kotlin.test.assertEquals

class SmokeTest {
    @Test
    fun dataDirIsOneSegment() {
        assertEquals(false, TodoEntryPoint.DATA_DIR.contains('/'))
    }
}
