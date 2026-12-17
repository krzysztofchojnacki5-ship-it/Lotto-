package pl.lottoanalyzer.app

data class Draw(val date: String, val numbers: List<Int>)
data class RankedNumber(val number: Int, val count: Int)

object LottoEngine {
    fun parseCsv(text: String): List<Draw> {
        val lines = text.removePrefix("\uFEFF").lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return emptyList()

        val header = lines.first().lowercase()
        val mbnetFormat = header.contains("liczby") && header.contains("numer") && header.contains("data")
        val dataLines = if (mbnetFormat) lines.drop(1) else lines.drop(1)
        val out = mutableListOf<Draw>()

        dataLines.forEach { line ->
            val draw = if (mbnetFormat) {
                // MBNet: numer;data;godzina;liczby;dodatkowe;mnoznik;premia
                val cells = line.split(';').map { it.trim().trim('"') }
                if (cells.size < 4) null else {
                    val nums = cells[3].split(',').mapNotNull { it.trim().toIntOrNull() }
                    if (isValidDraw(nums)) Draw(cells[1].ifBlank { cells[0] }, nums.sorted()) else null
                }
            } else {
                val cells = line.split(Regex("[,;\\t]")).map { it.trim().trim('"') }
                val candidates = cells.mapNotNull { it.toIntOrNull() }
                val nums = candidates.takeLast(6)
                if (isValidDraw(nums)) Draw(cells.firstOrNull().orEmpty(), nums.sorted()) else null
            }
            if (draw != null) out += draw
        }
        return out.distinctBy { it.date to it.numbers }
    }

    private fun isValidDraw(numbers: List<Int>): Boolean =
        numbers.size == 6 && numbers.distinct().size == 6 && numbers.all { it in 1..49 }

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
