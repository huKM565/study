package ru.hukm

class HuffmanResult(
    val freq: Map<Char, Int>,
    val codes: Map<Char, String>,
    val encoded: String,
    val root: Node?,
)

class Node(
    val freq: Int,
    val symbol: Char? = null,
    val left: Node? = null,
    val right: Node? = null,
)

fun countFreq(text: String): Map<Char, Int> {
    val freq = mutableMapOf<Char, Int>()

    for (symbol in text) {
        val previousCount = freq[symbol] ?: 0
        freq[symbol] = previousCount + 1
    }
    return freq
}

fun buildTree(freq: Map<Char, Int>): Node? {
    val nodes = mutableListOf<Node>()
    for ((symbol, symbolFreq) in freq) {
        nodes.add(Node(symbolFreq, symbol))
    }

    if (nodes.isEmpty()) {
        return null
    }

    while (nodes.size > 1) {
        nodes.sortBy { node -> node.freq }

        val leftNode = nodes.removeAt(0)
        val rightNode = nodes.removeAt(0)
        val combinedFreq = leftNode.freq + rightNode.freq
        val parent = Node(
            freq = combinedFreq,
            left = leftNode,
            right = rightNode,
        )
        nodes.add(parent)
    }
    return nodes.first()
}

fun collectCodes(node: Node?, prefix: String, codes: MutableMap<Char, String>) {
    if (node == null) {
        return
    }

    val symbol = node.symbol
    if (symbol != null) {
        if (prefix.isEmpty()) {
            codes[symbol] = "0"
        } else {
            codes[symbol] = prefix
        }
        return
    }

    val leftPrefix = prefix + "0"
    val rightPrefix = prefix + "1"
    collectCodes(node.left, leftPrefix, codes)
    collectCodes(node.right, rightPrefix, codes)
}

fun encodeMessage(text: String, codes: Map<Char, String>): String {
    val encodedMessage = StringBuilder()

    for (symbol in text) {
        val code = codes.getValue(symbol)
        encodedMessage.append(code)
    }
    return encodedMessage.toString()
}

fun encode(text: String): HuffmanResult {
    val freq = countFreq(text)
    val root = buildTree(freq)
    val codes = mutableMapOf<Char, String>()

    collectCodes(root, "", codes)
    val encodedMessage = encodeMessage(text, codes)

    return HuffmanResult(
        freq = freq,
        codes = codes,
        encoded = encodedMessage,
        root = root,
    )
}
