package ru.hukm

class SortStats(val comparisons: Long, val writes: Long)

private class Counter {
    var comparisons = 0L
    var writes = 0L
}

fun cycleSort(a: DoubleArray): SortStats {
    val counter = Counter()
    for (cycleStart in 0 until a.size - 1) {
        var item = a[cycleStart]
        var pos = findPosition(a, cycleStart, item, counter)
        if (pos == cycleStart) {
            continue
        }
        pos = skipEqual(a, pos, item, counter)
        var temp = a[pos]
        a[pos] = item
        item = temp
        counter.writes++
        while (pos != cycleStart) {
            pos = findPosition(a, cycleStart, item, counter)
            pos = skipEqual(a, pos, item, counter)
            temp = a[pos]
            a[pos] = item
            item = temp
            counter.writes++
        }
    }
    return SortStats(counter.comparisons, counter.writes)
}

private fun findPosition(a: DoubleArray, cycleStart: Int, item: Double, counter: Counter): Int {
    var pos = cycleStart
    for (i in cycleStart + 1 until a.size) {
        counter.comparisons++
        if (a[i] < item) {
            pos++
        }
    }
    return pos
}

private fun skipEqual(a: DoubleArray, startPos: Int, item: Double, counter: Counter): Int {
    var pos = startPos
    counter.comparisons++
    while (a[pos] == item) {
        pos++
        counter.comparisons++
    }
    return pos
}

fun cycleSortRanked(a: DoubleArray): SortStats {
    val counter = Counter()
    val order = ArrayList<Int>(a.size)
    for (i in a.indices) {
        order.add(i)
    }
    order.sortWith { i, j ->
        counter.comparisons++
        a[i].compareTo(a[j])
    }
    val target = IntArray(a.size)
    for (rank in order.indices) {
        target[order[rank]] = rank
    }
    placeCycles(a, target, counter)
    return SortStats(counter.comparisons, counter.writes)
}

fun cycleSortLogistic(a: DoubleArray, mean: Double, scale: Double): SortStats {
    val counter = Counter()
    val n = a.size
    val bucketCount = maxOf(1, n / 8)
    val buckets = Array(bucketCount) { mutableListOf<Int>() }
    for (i in 0 until n) {
        val prob = logisticCdf(a[i], mean, scale)
        var b = (prob * bucketCount).toInt()
        if (b >= bucketCount) b = bucketCount - 1
        buckets[b].add(i)
    }
    val target = IntArray(n)
    var rank = 0
    for (b in 0 until bucketCount) {
        val bucket = buckets[b]
        bucket.sortWith { i, j ->
            counter.comparisons++
            a[i].compareTo(a[j])
        }
        for (index in bucket) {
            target[index] = rank
            rank++
        }
    }
    placeCycles(a, target, counter)
    return SortStats(counter.comparisons, counter.writes)
}

private fun placeCycles(a: DoubleArray, target: IntArray, counter: Counter) {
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
            counter.writes++
            item = temp
            pos = nextPos
        }
        a[cycleStart] = item
        target[cycleStart] = cycleStart
        counter.writes++
    }
}
