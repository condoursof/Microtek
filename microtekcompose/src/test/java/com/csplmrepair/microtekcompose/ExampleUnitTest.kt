package com.csplmrepair.microtekcompose

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun myFirstTestCase() {
        val value = 2+2
        assertEquals(4, value)
    }

    @Test
    fun myFirstTestCase2() {
        val value = 2+2+2
        assertEquals(7, value)
    }

    @Test
    fun myFirstTestCase3() {
        val value = 2+2+2+2
        assertEquals(8, value)
    }
}