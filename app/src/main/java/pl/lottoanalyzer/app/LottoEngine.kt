package pl.lottoanalyzer.app

data class Draw(val date: String, val numbers: List<Int>)
data class RankedNumber(val number: Int, val count: Int)

object LottoEngine {
    fun parseCsv(text: String): List<Draw> {
        val out = mutableListOf<Draw>()
        text.lineSequence().drop(1).forEach { line ->
            val cells = line.split(Regex("[,;\\t]")).map { it.trim().trim('"') }
            if (cells.size >= 7) {
                val nums = cells.takeLast(6).mapNotNull { it.toIntOrNull() }
                if (nums.size == 6 && nums.distinct().size == 6 && nums.all { it in 1..49 }) {
                    out += Draw(cells.first(), nums.sorted())
                }
            }
        }
        return out.distinctBy { it.date to it.numbers }
    }
    fun frequencies(draws: List<Draw>): List<RankedNumber> {
        val counts = IntArray(50)
        draws.forEach { d -> d.numbers.forEach { counts[it]++ } }
        return (1..49).map { RankedNumber(it, counts[it]) }.sortedWith(compareByDescending<RankedNumber> { it.count }.thenBy { it.number })
    }
    fun topPairs(draws: List<Draw>, limit: Int = 10): List<Pair<String, Int>> {
        val counts = mutableMapOf<String, Int>()
        draws.forEach { d ->
            for (i in 0 until 6) for (j in i + 1 until 6) {
                val key = "${d.numbers[i]} + ${d.numbers[j]}"
                counts[key] = (counts[key] ?: 0) + 1
            }
        }
        return counts.entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }).take(limit).map { it.key to it.value }
    }
    fun randomSet(): List<Int> = (1..49).shuffled().take(6).sorted()
    fun weightedSet(draws: List<Draw>): List<Int> {
        if (draws.isEmpty()) return randomSet()
        val f = IntArray(50)
        draws.forEach { d -> d.numbers.forEach { f[it]++ } }
        val pool = (1..49).toMutableList()
        val selected = mutableListOf<Int>()
        repeat(6) {
            val total = pool.sumOf { f[it] + 1 }
            var roll = (0 until total).random()
            val chosen = pool.first { n -> roll -= (f[n] + 1); roll < 0 }
            selected += chosen
            pool.remove(chosen)
        }
        return selected.sorted()
    }
}
