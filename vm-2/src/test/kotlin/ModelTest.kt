package ru.hukm

import kotlin.test.*

class ModelTest {
    @Test fun variant9() {
        val result = interpolate(listOf(8.0, 9.0, 13.0), 9.5)
        assertEquals(1.7177285188524865, result.exact, 1e-13)
        assertEquals(1.7183360320777137, result.value, 1e-13)
        assertEquals(0.00115311775283213, result.bound, 1e-13)
        assertTrue(result.error < result.bound)
    }

    @Test fun nodesAndBounds() {
        val nodes = listOf(8.0, 9.0, 13.0)
        for (i in 0..100) {
            val result = interpolate(nodes, 8.0 + i / 20.0)
            assertTrue(result.error <= result.bound + 1e-14)
        }
        for (x in nodes) assertEquals(0.0, interpolate(nodes, x).error, 1e-14)
        assertFailsWith<IllegalArgumentException> { interpolate(listOf(8.0, 8.0, 13.0), 9.5) }
    }
}
