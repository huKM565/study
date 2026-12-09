package ru.hukm

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.round
import kotlin.math.sin

const val EXTRA_SAMPLES_PER_SIDE = 1000

class Signal(
    val amplitude1: Double,
    val amplitude2: Double,
    val frequency1: Double,
    val frequency2: Double,
    val initialPhase1: Double,
    val initialPhase2: Double,
) {
    val maxFrequency = max(frequency1, frequency2)

    fun voltage(time: Double): Double {
        val phase1 = 2 * PI * frequency1 * time + initialPhase1
        val phase2 = 2 * PI * frequency2 * time + initialPhase2

        val firstWave = amplitude1 * cos(phase1)
        val secondWave = amplitude2 * cos(phase2)

        return firstWave + secondWave
    }
}

class Point(val time: Double, val voltage: Double)

class Conversion(
    val samplingFrequency: Double,
    val samplingPeriod: Double,
    val originalPoints: List<Point>,
    val samplePoints: List<Point>,
    val restoredPoints: List<Point>,
    val maximumError: Double,
    val totalSamples: Int,
)

fun parseNumber(text: String): Double? {
    val normalizedText = text.trim().replace(',', '.')
    val number = normalizedText.toDoubleOrNull()
    if (number == null || !number.isFinite()) {
        return null
    }
    return number
}

fun sinc(argument: Double): Double {
    if (argument == 0.0) {
        return 1.0
    }
    return sin(argument) / argument
}

fun createSamples(signal: Signal, samplingPeriod: Double, duration: Double): List<Point> {
    val lastVisibleIndex = floor(duration / samplingPeriod).toInt()
    val firstIndex = -EXTRA_SAMPLES_PER_SIDE
    val lastIndex = lastVisibleIndex + EXTRA_SAMPLES_PER_SIDE
    val samples = mutableListOf<Point>()

    for (sampleIndex in firstIndex..lastIndex) {
        val time = sampleIndex * samplingPeriod
        val voltage = signal.voltage(time)
        samples.add(Point(time, voltage))
    }
    return samples
}

fun createOriginalPoints(signal: Signal, duration: Double, graphSteps: Int): List<Point> {
    val timeStep = duration / graphSteps
    val points = mutableListOf<Point>()

    for (index in 0..graphSteps) {
        val time = index * timeStep
        val voltage = signal.voltage(time)
        points.add(Point(time, voltage))
    }
    return points
}

fun restoreVoltage(time: Double, samples: List<Point>, samplingFrequency: Double): Double {
    var restoredVoltage = 0.0

    for (sample in samples) {
        val timeDifference = time - sample.time
        val argument = PI * samplingFrequency * timeDifference
        val coefficient = sinc(argument)
        val contribution = sample.voltage * coefficient

        restoredVoltage += contribution
    }
    return restoredVoltage
}

fun findMaximumError(originalPoints: List<Point>, restoredPoints: List<Point>): Double {
    var maximumError = 0.0

    for (index in originalPoints.indices) {
        val originalVoltage = originalPoints[index].voltage
        val restoredVoltage = restoredPoints[index].voltage
        val error = abs(originalVoltage - restoredVoltage)
        maximumError = maxOf(maximumError, error)
    }
    return maximumError
}

fun convert(
    signal: Signal,
    samplingFrequency: Double,
    duration: Double,
    graphSteps: Int = 1000,
): Conversion {
    val samplingPeriod = 1 / samplingFrequency
    val allSamples = createSamples(signal, samplingPeriod, duration)
    val originalPoints = createOriginalPoints(signal, duration, graphSteps)
    val restoredPoints = mutableListOf<Point>()
    val visibleSamples = mutableListOf<Point>()

    for (point in originalPoints) {
        val voltage = restoreVoltage(point.time, allSamples, samplingFrequency)
        restoredPoints.add(Point(point.time, voltage))
    }

    for (sample in allSamples) {
        if (sample.time >= 0.0 && sample.time <= duration) {
            visibleSamples.add(sample)
        }
    }

    val maximumError = findMaximumError(originalPoints, restoredPoints)

    return Conversion(
        samplingFrequency = samplingFrequency,
        samplingPeriod = samplingPeriod,
        originalPoints = originalPoints,
        samplePoints = visibleSamples,
        restoredPoints = restoredPoints,
        maximumError = maximumError,
        totalSamples = allSamples.size,
    )
}

fun roundToFourDecimals(number: Double): Double {
    return round(number * 10000) / 10000
}

class CalculationResult(
    val conversion: Conversion? = null,
    val message: String,
)

fun calculateConversion(
    amplitude1Text: String,
    amplitude2Text: String,
    frequency1Text: String,
    frequency2Text: String,
    phase1Text: String,
    phase2Text: String,
    reserveFactorText: String,
    durationText: String,
): CalculationResult {
    val amplitude1 = parseNumber(amplitude1Text)
    val amplitude2 = parseNumber(amplitude2Text)
    val frequency1 = parseNumber(frequency1Text)
    val frequency2 = parseNumber(frequency2Text)
    val phase1 = parseNumber(phase1Text)
    val phase2 = parseNumber(phase2Text)
    val reserveFactor = parseNumber(reserveFactorText)
    val durationMilliseconds = parseNumber(durationText)

    if (
        amplitude1 == null || amplitude2 == null ||
        frequency1 == null || frequency2 == null ||
        phase1 == null || phase2 == null ||
        reserveFactor == null || durationMilliseconds == null
    ) {
        return CalculationResult(message = "Введите целые или вещественные числа во все поля.")
    }

    if (
        amplitude1 <= 0 || amplitude2 <= 0 ||
        frequency1 <= 0 || frequency2 <= 0 ||
        reserveFactor <= 0 || durationMilliseconds <= 0
    ) {
        return CalculationResult(message = "Амплитуды, частоты, k и интервал должны быть больше нуля.")
    }

    val frequency1Hertz = frequency1 * 1000
    val frequency2Hertz = frequency2 * 1000
    val phase1Radians = phase1 * PI / 180
    val phase2Radians = phase2 * PI / 180
    val durationSeconds = durationMilliseconds / 1000

    val signal = Signal(
        amplitude1 = amplitude1,
        amplitude2 = amplitude2,
        frequency1 = frequency1Hertz,
        frequency2 = frequency2Hertz,
        initialPhase1 = phase1Radians,
        initialPhase2 = phase2Radians,
    )
    val samplingFrequency = reserveFactor * 2 * signal.maxFrequency
    val sampleIntervals = durationSeconds * samplingFrequency

    if (sampleIntervals > 2000) {
        return CalculationResult(message = "Слишком много отсчётов: уменьшите интервал или k.")
    }

    val result = convert(signal, samplingFrequency, durationSeconds)
    return CalculationResult(
        conversion = result,
        message = formatResults(signal, result),
    )
}

fun formatResults(signal: Signal, result: Conversion): String {
    val maxFrequencyKilohertz = roundToFourDecimals(signal.maxFrequency / 1000)
    val samplingFrequencyKilohertz = roundToFourDecimals(result.samplingFrequency / 1000)
    val samplingPeriodMicroseconds = roundToFourDecimals(result.samplingPeriod * 1e6)
    val errorText = "%.4f".format(result.maximumError)
    val errorWithComma = errorText.replace('.', ',')

    return """
        Fmax = $maxFrequencyKilohertz кГц; fд = $samplingFrequencyKilohertz кГц; Tд = $samplingPeriodMicroseconds мкс
        Отсчётов на графике: ${result.samplePoints.size}; всего для восстановления: ${result.totalSamples}
        Максимальная погрешность: $errorWithComma В
    """.trimIndent()
}

fun findPlotScale(result: Conversion): Double {
    var maximumVoltage = 0.001

    for (point in result.originalPoints) {
        maximumVoltage = maxOf(maximumVoltage, abs(point.voltage))
    }
    for (point in result.restoredPoints) {
        maximumVoltage = maxOf(maximumVoltage, abs(point.voltage))
    }
    return maximumVoltage * 1.1
}
