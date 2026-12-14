package ru.hukm

import kotlin.test.*

class ModelTest {
    @Test fun bothSystems() {
        val reference = listOf(
            listOf(-4.39837039, 4.09977078, 4.46309247, -0.90049925),
            listOf(0.90041484, 3.09945552, 2.80164286)
        )
        for (i in 0..1) {
            val result = solve(i == 1, 0.001)
            assertEquals(listOf(16, 10)[i], result.steps.size)
            val last = result.steps.last()
            assertTrue(last.bound <= 0.001)
            assertTrue(result.residual < 0.001)
            assertTrue(result.q < 1.0)
            for (j in last.x.indices) assertEquals(reference[i][j], last.x[j], last.bound)
        }
    }

    @Test fun precision() {
        assertFailsWith<IllegalArgumentException> { solve(true, 0.0) }
        assertTrue(solve(false, 1e-8).steps.last().bound <= 1e-8)
    }
}
