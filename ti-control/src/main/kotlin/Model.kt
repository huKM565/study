package ru.hukm

import kotlin.math.abs
import kotlin.math.log2

const val phrase = "Нужны дела, а не слова."
const val example = "При передаче текста часто встречающиеся буквы выгодно обозначать короткими кодами. Редкие буквы получают более длинные коды. Это позволяет сократить длину сообщения без потери данных."

val alphabet = linkedMapOf('A' to 28, 'B' to 16, 'C' to 15, 'D' to 13, 'E' to 11, 'F' to 10, 'G' to 4, 'H' to 3)

class Node(
    val freq: Int,
    val symbol: Char? = null,
    val one: Node? = null,
    val zero: Node? = null,
)

class Result(
    val text: String,
    val freq: Map<Char, Int>,
    val entropy: Double,
    val shannon: Map<Char, String>,
    val huffman: Map<Char, String>,
    val root: Node,
) {
    val total = freq.values.sum()
    val shannonBits = encode(text, shannon)
    val huffmanBits = encode(text, huffman)

    fun average(codes: Map<Char, String>): Double {
        var bits = 0
        for ((symbol, count) in freq) {
            bits += count * codes.getValue(symbol).length
        }
        return bits.toDouble() / total
    }
}

fun countFreq(text: String): Map<Char, Int> {
    val counts = mutableMapOf<Char, Int>()
    for (symbol in text) {
        counts[symbol] = (counts[symbol] ?: 0) + 1
    }
    return counts
}

fun buildTree(freq: Map<Char, Int>): Node {
    val nodes = mutableListOf<Node>()
    for ((symbol, count) in freq) {
        nodes.add(Node(count, symbol))
    }
    while (nodes.size > 1) {
        nodes.sortByDescending { it.freq }
        val zero = nodes.removeLast()
        val one = nodes.removeLast()
        nodes.add(Node(one.freq + zero.freq, one = one, zero = zero))
    }
    return nodes.first()
}

fun collectCodes(node: Node, prefix: String, codes: MutableMap<Char, String>) {
    if (node.symbol != null) {
        codes[node.symbol] = prefix.ifEmpty { "0" }
        return
    }
    node.one?.let { collectCodes(it, prefix + "1", codes) }
    node.zero?.let { collectCodes(it, prefix + "0", codes) }
}

fun splitGroup(group: List<Map.Entry<Char, Int>>, prefix: String, codes: MutableMap<Char, String>) {
    if (group.size == 1) {
        codes[group.first().key] = prefix.ifEmpty { "0" }
        return
    }
    val total = group.sumOf { it.value }
    var upper = 0
    var bestDifference = total
    var border = 1
    for (i in 1 until group.size) {
        upper += group[i - 1].value
        val lower = total - upper
        val difference = abs(upper - lower)
        if (difference < bestDifference) {
            border = i
            bestDifference = difference
        }
    }
    splitGroup(group.take(border), prefix + "1", codes)
    splitGroup(group.drop(border), prefix + "0", codes)
}

fun calculate(text: String, counts: Map<Char, Int> = countFreq(text)): Result {
    require(text.isNotEmpty()) { "Введите сообщение" }
    require(text.all { it in counts }) { "Для этого алфавита используйте латинские буквы A–H" }
    val freq = counts.entries.sortedByDescending { it.value }.associate { it.key to it.value }
    val total = freq.values.sum().toDouble()
    var entropy = 0.0
    for (count in freq.values) {
        val p = count / total
        entropy -= p * log2(p)
    }
    val shannon = mutableMapOf<Char, String>()
    val huffman = mutableMapOf<Char, String>()
    splitGroup(freq.entries.toList(), "", shannon)
    val root = buildTree(freq)
    collectCodes(root, "", huffman)
    return Result(text, freq, entropy, shannon, huffman, root)
}

fun encode(text: String, codes: Map<Char, String>): String {
    val bits = StringBuilder()
    for (symbol in text) bits.append(codes.getValue(symbol))
    return bits.toString()
}

fun decode(bits: String, codes: Map<Char, String>): String {
    val symbols = codes.entries.associate { it.value to it.key }
    val text = StringBuilder()
    var word = ""
    for (bit in bits) {
        require(bit == '0' || bit == '1') { "Допустимы только 0 и 1" }
        word += bit
        val symbol = symbols[word]
        if (symbol != null) {
            text.append(symbol)
            word = ""
        }
    }
    require(word.isEmpty()) { "Неполная кодовая комбинация в конце строки" }
    return text.toString()
}
