package ru.hukm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModelTest {
    @Test
    fun variant9() {
        val text = "В лес ведёт не одна дорога."
        val result = encode(text)
        assertEquals(mapOf('В' to 1, ' ' to 5, 'л' to 1, 'е' to 3, 'с' to 1,
            'в' to 1, 'д' to 3, 'ё' to 1, 'т' to 1, 'н' to 2, 'о' to 3,
            'а' to 2, 'р' to 1, 'г' to 1, '.' to 1), result.freq)
        assertEquals(100, result.encoded.length)
        val root = assertNotNull(result.root)
        assertEquals(text.length, root.freq)
        for ((symbol, code) in result.codes) {
            var node = root
            for (bit in code) {
                node = assertNotNull(if (bit == '0') node.left else node.right)
            }
            assertEquals(symbol, node.symbol)
            assertNull(node.left)
            assertNull(node.right)
        }
        assertTrue(result.encoded.all { it == '0' || it == '1' })
        for ((symbol, code) in result.codes) {
            assertTrue(code.isNotEmpty())
            for ((other, otherCode) in result.codes) {
                if (symbol != other) assertFalse(otherCode.startsWith(code))
            }
        }
        var buffer = ""
        var restored = ""
        val alphabet = result.codes.entries.associate { it.value to it.key }
        for (bit in result.encoded) {
            buffer += bit
            val symbol = alphabet[buffer]
            if (symbol != null) {
                restored += symbol
                buffer = ""
            }
        }
        assertEquals("", buffer)
        assertEquals(text, restored)
    }

    @Test
    fun oneSymbol() {
        val result = encode("аааа")
        assertEquals(mapOf('а' to 4), result.freq)
        assertEquals(mapOf('а' to "0"), result.codes)
        assertEquals("0000", result.encoded)
        val root = assertNotNull(result.root)
        assertEquals('а', root.symbol)
        assertEquals(4, root.freq)
    }

    @Test
    fun emptyMessage() {
        val result = encode("")
        assertTrue(result.freq.isEmpty())
        assertTrue(result.codes.isEmpty())
        assertEquals("", result.encoded)
        assertNull(result.root)
    }
}
