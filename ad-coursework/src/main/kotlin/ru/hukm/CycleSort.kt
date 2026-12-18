package ru.hukm

class SortStats(
    var comparisons: Long = 0L,
    var writes: Long = 0L
)

fun cycleSort(a: DoubleArray): SortStats {
    val stats = SortStats()
    for (cycleStart in 0 until a.size - 1) {
        var item = a[cycleStart]
        var pos = findPos(a, cycleStart, item, stats)
        if (pos == cycleStart) {
            continue
        }
        pos = skipEqual(a, pos, item, stats)
        var temp = a[pos]
        a[pos] = item
        item = temp
        stats.writes++
        while (pos != cycleStart) {
            pos = findPos(a, cycleStart, item, stats)
            pos = skipEqual(a, pos, item, stats)
            temp = a[pos]
            a[pos] = item
            item = temp
            stats.writes++
        }
    }
    return stats
}

private fun findPos(a: DoubleArray, cycleStart: Int, item: Double, stats: SortStats): Int {
    var pos = cycleStart
    for (i in cycleStart + 1 until a.size) {
        stats.comparisons++
        if (item > a[i]) {
            pos++
        }
    }
    return pos
}

private fun skipEqual(a: DoubleArray, startPos: Int, item: Double, stats: SortStats): Int {
    var pos = startPos
    stats.comparisons++
    while (a[pos] == item) {
        pos++
        stats.comparisons++
    }
    return pos
}

fun cycleSortRanked(a: DoubleArray): SortStats {
    val stats = SortStats()
    val order = ArrayList<Int>(a.size)
    val buffer = ArrayList<Int>(a.size)
    for (i in a.indices) {
        order.add(i)
        buffer.add(0)
    }
    if (a.size > 1) {
        mergeSortIndices(a, order, buffer, 0, a.size - 1, stats)
    }
    val target = IntArray(a.size)
    for (rank in order.indices) {
        target[order[rank]] = rank
    }
    placeCycles(a, target, stats)
    return stats
}

private fun mergeSortIndices(
    a: DoubleArray,
    order: ArrayList<Int>,
    buffer: ArrayList<Int>,
    left: Int,
    right: Int,
    stats: SortStats
) {
    if (left >= right) return
    val mid = (left + right) / 2
    mergeSortIndices(a, order, buffer, left, mid, stats)
    mergeSortIndices(a, order, buffer, mid + 1, right, stats)
    mergeIndices(a, order, buffer, left, mid, right, stats)
}

private fun mergeIndices(
    a: DoubleArray,
    order: ArrayList<Int>,
    buffer: ArrayList<Int>,
    left: Int,
    mid: Int,
    right: Int,
    stats: SortStats
) {
    var i = left
    var j = mid + 1
    var k = left
    while (i <= mid && j <= right) {
        stats.comparisons++
        if (a[order[i]] <= a[order[j]]) {
            buffer[k++] = order[i++]
        } else {
            buffer[k++] = order[j++]
        }
    }
    while (i <= mid) {
        buffer[k++] = order[i++]
    }
    while (j <= right) {
        buffer[k++] = order[j++]
    }
    for (p in left..right) {
        order[p] = buffer[p]
    }
}

fun cycleSortLogistic(a: DoubleArray, mean: Double, scale: Double): SortStats {
    val stats = SortStats()
    val n = a.size
    val buckets = Array(n) { mutableListOf<Int>() }
    for (i in 0 until n) {
        val prob = logisticCdf(a[i], mean, scale)
        var b = (prob * n).toInt()
        if (b >= n) b = n - 1
        buckets[b].add(i)
    }
    val target = IntArray(n)
    var before = 0
    for (b in 0 until n) {
        val bucket = buckets[b]
        for (index in bucket) {
            var rank = before
            for (other in bucket) {
                if (other == index) continue
                stats.comparisons++
                if (a[other] < a[index] || a[other] == a[index] && other < index) {
                    rank++
                }
            }
            target[index] = rank
        }
        before += bucket.size
    }
    placeCycles(a, target, stats)
    return stats
}

private fun placeCycles(a: DoubleArray, target: IntArray, stats: SortStats) {
    for (cycleStart in a.indices) {
        if (target[cycleStart] == cycleStart) {
            continue
        }
        var item = a[cycleStart]
        var pos = target[cycleStart]
        while (pos != cycleStart) {
            val temp = a[pos]
            val nextPos = target[pos]
            a[pos] = item
            target[pos] = pos
            stats.writes++
            item = temp
            pos = nextPos
        }
        a[cycleStart] = item
        target[cycleStart] = cycleStart
        stats.writes++
    }
}
