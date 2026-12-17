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
        if (item > a[i]) {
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
                counter.comparisons++
                if (a[other] < a[index] || a[other] == a[index] && other < index) {
                    rank++
                }
            }
            target[index] = rank
        }
        before += bucket.size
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
