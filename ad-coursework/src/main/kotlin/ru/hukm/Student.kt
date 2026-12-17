package ru.hukm

fun student95(degreesOfFreedom: Int): Double = when (degreesOfFreedom) {
    8 -> 2.306004135204
    9 -> 2.262157162798
    10 -> 2.228138851986
    11 -> 2.200985160092
    12 -> 2.178812829667
    13 -> 2.160368656463
    else -> error("Число степеней свободы должно быть от 8 до 13.")
}
