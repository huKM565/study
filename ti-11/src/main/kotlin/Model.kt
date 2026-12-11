package ru.hukm

import java.nio.charset.Charset
import kotlin.random.Random

val MESSAGE_CHARSET: Charset = Charset.forName("windows-1251")

class HammingBlock(
    val label: String,
    val dataBits: IntArray,
    val encodedBits: IntArray,
    val receivedBits: IntArray,
    val injectedErrorPosition: Int = 0,
)

class HammingEncoding(
    val originalByteCount: Int,
    val blocks: List<HammingBlock>,
    val erroredMessage: String = "",
)

class BlockCorrection(
    val recalculatedBits: IntArray,
    val detectedErrorPosition: Int,
    val mismatchedParityPositions: List<Int>,
    val restoredDataBits: IntArray,
)

class HammingDecoding(
    val corrections: List<BlockCorrection>,
    val restoredMessage: String,
)

class HammingAttempt(
    val encoding: HammingEncoding? = null,
    val errorMessage: String = "",
)

fun isPowerOfTwo(position: Int): Boolean {
    if (position <= 0) {
        return false
    }
    var power = 1
    while (power < position) {
        power *= 2
    }
    return power == position
}

fun byteToBits(byteValue: Int): IntArray {
    val unsignedValue = byteValue and 0xFF
    val bits = IntArray(8)
    for (bitIndex in 0 until 8) {
        val shift = 7 - bitIndex
        bits[bitIndex] = (unsignedValue shr shift) and 1
    }
    return bits
}

fun bitsToByte(bits: IntArray, startIndex: Int): Byte {
    var value = 0
    for (bitIndex in 0 until 8) {
        value = (value shl 1) or bits[startIndex + bitIndex]
    }
    return value.toByte()
}

fun bitsToString(bits: IntArray): String {
    val builder = StringBuilder(bits.size)
    for (bit in bits) {
        builder.append(if (bit == 1) '1' else '0')
    }
    return builder.toString()
}

fun insertParityPlaceholders(dataBits: IntArray): IntArray {
    val result = mutableListOf<Int>()
    var dataIndex = 0
    var position = 1

    while (dataIndex < dataBits.size) {
        if (isPowerOfTwo(position)) {
            result.add(0)
        } else {
            result.add(dataBits[dataIndex])
            dataIndex++
        }
        position++
    }

    return result.toIntArray()
}

fun computeParityValue(bits: IntArray, parityPosition: Int): Int {
    var onesCount = 0
    var blockStart = parityPosition

    while (blockStart <= bits.size) {
        val blockEnd = minOf(blockStart + parityPosition - 1, bits.size)
        for (position in blockStart..blockEnd) {
            if (position != parityPosition && bits[position - 1] == 1) {
                onesCount++
            }
        }
        blockStart += parityPosition * 2
    }

    return onesCount % 2
}

fun calculateParityBits(sourceBits: IntArray): IntArray {
    val result = sourceBits.copyOf()
    var parityPosition = 1

    while (parityPosition <= result.size) {
        result[parityPosition - 1] = 0
        parityPosition *= 2
    }

    parityPosition = 1
    while (parityPosition <= result.size) {
        result[parityPosition - 1] = computeParityValue(result, parityPosition)
        parityPosition *= 2
    }

    return result
}

fun encodeBlock(dataBits: IntArray): IntArray {
    val withPlaceholders = insertParityPlaceholders(dataBits)
    return calculateParityBits(withPlaceholders)
}

fun extractDataBits(codeBits: IntArray): IntArray {
    val dataBits = mutableListOf<Int>()
    for (position in 1..codeBits.size) {
        if (!isPowerOfTwo(position)) {
            dataBits.add(codeBits[position - 1])
        }
    }
    return dataBits.toIntArray()
}

fun flipBit(bits: IntArray, position: Int): IntArray {
    val copy = bits.copyOf()
    val index = position - 1
    copy[index] = if (copy[index] == 0) 1 else 0
    return copy
}

fun detectAndFixError(receivedBits: IntArray): BlockCorrection {
    val recalculatedBits = calculateParityBits(receivedBits)
    val mismatchedParityPositions = mutableListOf<Int>()
    var errorPosition = 0

    var parityPosition = 1
    while (parityPosition <= receivedBits.size) {
        if (recalculatedBits[parityPosition - 1] != receivedBits[parityPosition - 1]) {
            mismatchedParityPositions.add(parityPosition)
            errorPosition += parityPosition
        }
        parityPosition *= 2
    }

    val correctedBits = if (errorPosition in 1..receivedBits.size) {
        flipBit(receivedBits, errorPosition)
    } else {
        receivedBits.copyOf()
    }

    val restoredDataBits = extractDataBits(correctedBits)

    return BlockCorrection(
        recalculatedBits = recalculatedBits,
        detectedErrorPosition = errorPosition,
        mismatchedParityPositions = mismatchedParityPositions,
        restoredDataBits = restoredDataBits,
    )
}

fun blocksDataToBytes(allDataBits: List<IntArray>, originalByteCount: Int): ByteArray {
    val bytes = ByteArray(originalByteCount)
    var byteIndex = 0

    for (dataBits in allDataBits) {
        var bitOffset = 0
        while (bitOffset + 8 <= dataBits.size && byteIndex < originalByteCount) {
            bytes[byteIndex] = bitsToByte(dataBits, bitOffset)
            byteIndex++
            bitOffset += 8
        }
    }

    return bytes
}

fun bytesToReadablePreview(bytes: ByteArray): String {
    val decoded = String(bytes, MESSAGE_CHARSET)
    val builder = StringBuilder(decoded.length)
    for (symbol in decoded) {
        if (symbol.code < 32 || symbol.code == 127) {
            builder.append('?')
        } else {
            builder.append(symbol)
        }
    }
    return builder.toString()
}

fun encodeMessage(text: String, wordSize: Int = 2): HammingEncoding {
    val messageBytes = text.toByteArray(MESSAGE_CHARSET)
    val blocks = mutableListOf<HammingBlock>()
    var offset = 0

    while (offset < messageBytes.size) {
        val chunkEnd = minOf(offset + wordSize, messageBytes.size)
        val chunkBytes = messageBytes.copyOfRange(offset, chunkEnd)
        val label = String(chunkBytes, MESSAGE_CHARSET)

        val paddedBits = IntArray(wordSize * 8)
        for (i in chunkBytes.indices) {
            val charBits = byteToBits(chunkBytes[i].toInt())
            for (bit in 0 until 8) {
                paddedBits[i * 8 + bit] = charBits[bit]
            }
        }

        val encodedBits = encodeBlock(paddedBits)
        blocks.add(
            HammingBlock(
                label = label,
                dataBits = paddedBits,
                encodedBits = encodedBits,
                receivedBits = encodedBits.copyOf(),
            ),
        )

        offset += wordSize
    }

    return HammingEncoding(
        originalByteCount = messageBytes.size,
        blocks = blocks,
    )
}

fun introduceRandomErrors(
    encoding: HammingEncoding,
    random: Random = Random.Default,
): HammingEncoding {
    val updatedBlocks = mutableListOf<HammingBlock>()
    val erroredDataList = mutableListOf<IntArray>()

    for (block in encoding.blocks) {
        val errorPosition = random.nextInt(1, block.encodedBits.size + 1)
        val corruptedBits = flipBit(block.encodedBits, errorPosition)
        erroredDataList.add(extractDataBits(corruptedBits))

        updatedBlocks.add(
            HammingBlock(
                label = block.label,
                dataBits = block.dataBits,
                encodedBits = block.encodedBits,
                receivedBits = corruptedBits,
                injectedErrorPosition = errorPosition,
            ),
        )
    }

    val erroredBytes = blocksDataToBytes(erroredDataList, encoding.originalByteCount)
    val erroredMessage = bytesToReadablePreview(erroredBytes)

    return HammingEncoding(
        originalByteCount = encoding.originalByteCount,
        blocks = updatedBlocks,
        erroredMessage = erroredMessage,
    )
}

fun decodeAndCorrect(encoding: HammingEncoding): HammingDecoding {
    val corrections = mutableListOf<BlockCorrection>()
    val restoredDataList = mutableListOf<IntArray>()

    for (block in encoding.blocks) {
        val correction = detectAndFixError(block.receivedBits)
        corrections.add(correction)
        restoredDataList.add(correction.restoredDataBits)
    }

    val restoredBytes = blocksDataToBytes(restoredDataList, encoding.originalByteCount)
    val restoredMessage = String(restoredBytes, MESSAGE_CHARSET)

    return HammingDecoding(
        corrections = corrections,
        restoredMessage = restoredMessage,
    )
}

fun encodeFromInput(text: String, wordSizeText: String): HammingAttempt {
    if (text.isEmpty()) {
        return HammingAttempt(errorMessage = "Введите исходное сообщение.")
    }

    val wordSize = wordSizeText.trim().toIntOrNull()
    if (wordSize == null || wordSize !in 1..8) {
        return HammingAttempt(errorMessage = "Длина слова должна быть целым числом от 1 до 8.")
    }

    val encoding = encodeMessage(text, wordSize)
    return HammingAttempt(encoding = encoding)
}
