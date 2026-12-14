package ru.hukm

import kotlin.test.*

class ModelTest {
    @Test fun variant9() {
        val r = integrate(defaultX, defaultY)
        assertEquals(0.01770488, r.cotes, 1e-12)
        assertEquals(0.01766424, r.left, 1e-12)
        assertEquals(r.cotes, r.trapezoids, 1e-12)
        assertEquals(r.cotes, r.simpson, 1e-12)
    }

    @Test fun fourthPower() {
        val x = listOf(0.0, 1.0, 2.0, 3.0, 4.0)
        val r = integrate(x, x.map { it * it * it * it })
        assertEquals(204.8, r.cotes, 1e-10)
        assertEquals(98.0, r.left)
        assertEquals(226.0, r.trapezoids)
        assertEquals(616.0 / 3, r.simpson, 1e-10)
        assertFailsWith<IllegalArgumentException> { integrate(x.dropLast(1) + 5.0, x) }
    }
}
