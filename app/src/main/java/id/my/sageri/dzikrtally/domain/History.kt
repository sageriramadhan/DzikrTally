package id.my.sageri.dzikrtally.domain

/** Jumlah hari yang disimpan, termasuk hari ini. */
const val HISTORY_DAYS = 14

/**
 * Hitungan per tanggal (epoch day) lalu per dzikir. Hanya menyimpan angka di atas 0.
 */
data class History(val days: Map<Long, Map<String, Int>> = emptyMap()) {

    fun add(day: Long, id: String) = with(day, id, countOf(day, id) + 1)

    /** Mengurangi hari ini, atau hari terakhir yang memuat dzikir ini jika hari ini masih 0. */
    fun subtract(today: Long, id: String): History {
        val day = if (countOf(today, id) > 0) today
        else days.filterValues { id in it }.keys.maxOrNull() ?: return this
        return with(day, id, countOf(day, id) - 1)
    }

    fun prune(today: Long): History {
        val oldest = today - HISTORY_DAYS + 1
        return if (days.keys.none { it < oldest }) this else History(days.filterKeys { it >= oldest })
    }

    fun total(day: Long) = days[day].orEmpty().values.sum()

    private fun countOf(day: Long, id: String) = days[day]?.get(id) ?: 0

    private fun with(day: Long, id: String, count: Int): History {
        val old = days[day].orEmpty()
        val new = if (count > 0) old + (id to count) else old - id
        return History(if (new.isEmpty()) days - day else days + (day to new))
    }
}
