package ru.hukm

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ModelTest {
    private fun variant9(): Signal {
        return Signal(9.0, 5.0, 5000.0, 9000.0, 10 * PI / 180, 40 * PI / 180)
    }

    @Test
    fun parsesIntegersAndDecimals() {
        assertEquals(1.25, parseNumber("1,25"))
        assertEquals(1.25, parseNumber(" 1.25 "))
        assertEquals(9.0, parseNumber("9"))
        assertEquals(-2.0, parseNumber("-2"))
        assertEquals(0.0, parseNumber("0"))
    }

    @Test
    fun rejectsInvalidNumbers() {
        val invalidInputs = listOf("", "abc", "5/4", " 1 / 4 ", "1/0", "1/2/3", "NaN", "Infinity", "-Infinity", "1e309", "1/Infinity", "NaN/2", "1e308/1e-308")
        for (input in invalidInputs) {
            assertNull(parseNumber(input), input)
        }
    }

    @Test
    fun restoresVariant9WithReserve() {
        val result = convert(variant9(), 22500.0, 0.001)
        assertEquals(22500.0, result.samplingFrequency)
        assertEquals(0.0000444444444444, result.samplingPeriod, 1e-15)
        assertEquals(23, result.samplePoints.size)
        assertEquals(2023, result.totalSamples)
        assertEquals(1001, result.originalPoints.size)
        assertEquals(1001, result.restoredPoints.size)
        assertEquals(12.6934919927, result.samplePoints.first().voltage, 1e-9)
        assertEquals(0.000462456, result.maximumError, 1e-8)
    }

    @Test
    fun countsSamplesOnLongerInterval() {
        val result = convert(variant9(), 22500.0, 0.01)
        assertEquals(226, result.samplePoints.size)
        assertEquals(2226, result.totalSamples)
    }

    @Test
    fun losesBoundaryComponentAtNyquistRate() {
        val result = convert(variant9(), 18000.0, 0.001)
        assertEquals(3.233790169, result.maximumError, 1e-7)
    }

    @Test
    fun aliasesWhenSamplingRateIsTooLow() {
        val result = convert(variant9(), 14400.0, 0.001)
        assertEquals(9.565794745, result.maximumError, 1e-7)
    }
}
