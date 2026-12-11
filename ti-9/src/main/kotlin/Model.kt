package ru.hukm

class LzToken(
    val offset: Int,
    val length: Int,
    val nextSymbol: Char,
    val dictionary: String,
    val fragment: String,
)

class LzResult(
    val tokens: List<LzToken>,
    val encodedText: String,
    val decodedText: String,
)

class EncodingAttempt(
    val result: LzResult? = null,
    val errorMessage: String = "",
)

fun findBestMatch(
    text: String,
    position: Int,
    dictStart: Int,
    maxMatchLength: Int,
): Pair<Int, Int> {
    var bestOffset = 0
    var bestLength = 0

    for (candidateStart in dictStart until position) {
        var matchLength = 0
        while (
            matchLength < maxMatchLength &&
            candidateStart + matchLength < position &&
            text[candidateStart + matchLength] == text[position + matchLength]
        ) {
            matchLength++
        }

        if (matchLength > bestLength) {
            bestLength = matchLength
            bestOffset = position - candidateStart
        }
    }

    return Pair(bestOffset, bestLength)
}

fun formatSymbol(symbol: Char): String {
    return when (symbol) {
        ' ' -> "пробел"
        '\n' -> "перенос"
        '\t' -> "таб"
        else -> symbol.toString()
    }
}

fun formatTokens(tokens: List<LzToken>): String {
    val parts = mutableListOf<String>()
    for (token in tokens) {
        val symbolText = if (token.nextSymbol == ' ') "' '" else token.nextSymbol.toString()
        parts.add("(${token.offset}, ${token.length}, $symbolText)")
    }
    return parts.joinToString(" ")
}

fun encode(
    text: String,
    dictionarySize: Int = 64,
    bufferSize: Int = 16,
): LzResult {
    if (text.isEmpty()) {
        return LzResult(
            tokens = emptyList(),
            encodedText = "",
            decodedText = "",
        )
    }

    val tokens = mutableListOf<LzToken>()
    var position = 0

    while (position < text.length) {
        val dictStart = maxOf(0, position - dictionarySize)
        val bufferEnd = minOf(text.length, position + bufferSize)
        val dictionary = text.substring(dictStart, position)
        val buffer = text.substring(position, bufferEnd)
        val maxMatchLength = minOf(buffer.length - 1, text.length - position - 1)

        val bestMatch = findBestMatch(text, position, dictStart, maxMatchLength)
        val offset = bestMatch.first
        val length = bestMatch.second
        val nextSymbol = text[position + length]
        val fragment = text.substring(position, position + length + 1)

        val token = LzToken(
            offset = offset,
            length = length,
            nextSymbol = nextSymbol,
            dictionary = dictionary,
            fragment = fragment,
        )
        tokens.add(token)

        position += length + 1
    }

    val encodedText = formatTokens(tokens)
    val decodedText = decode(tokens)

    return LzResult(
        tokens = tokens,
        encodedText = encodedText,
        decodedText = decodedText,
    )
}

fun decode(tokens: List<LzToken>): String {
    val output = StringBuilder()

    for (token in tokens) {
        if (token.length > 0) {
            val copyStart = output.length - token.offset
            for (index in 0 until token.length) {
                val copiedSymbol = output[copyStart + index]
                output.append(copiedSymbol)
            }
        }
        output.append(token.nextSymbol)
    }

    return output.toString()
}

fun encodeFromInput(
    text: String,
    dictionarySizeText: String,
    bufferSizeText: String,
): EncodingAttempt {
    if (text.isEmpty()) {
        return EncodingAttempt(errorMessage = "Введите исходное сообщение.")
    }

    val dictionarySize = dictionarySizeText.trim().toIntOrNull()
    val bufferSize = bufferSizeText.trim().toIntOrNull()

    if (dictionarySize == null || dictionarySize <= 0) {
        return EncodingAttempt(errorMessage = "Размер словаря должен быть целым числом больше 0.")
    }
    if (bufferSize == null || bufferSize <= 0) {
        return EncodingAttempt(errorMessage = "Размер буфера должен быть целым числом больше 0.")
    }

    val result = encode(text, dictionarySize, bufferSize)
    return EncodingAttempt(result = result)
}
