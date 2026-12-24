package id.my.sageri.dzikrtally.domain

/**
 * Geseran teks mode redup dalam px kanvas 432, supaya piksel yang sama tidak menyala terus.
 * Posisinya ditentukan oleh waktu, jadi tidak mengulang dari awal setiap kali layar meredup.
 */
object BurnIn {
    const val INTERVAL_MS = 20_000L

    val SHIFTS = listOf(0 to 0, 6 to -4, -4 to 6, -8 to -6, 4 to 8, 8 to 2, -6 to 0, 0 to -8)

    fun shiftAt(nowMs: Long): Pair<Int, Int> = SHIFTS[(nowMs / INTERVAL_MS % SHIFTS.size).toInt()]

    fun untilNext(nowMs: Long): Long = INTERVAL_MS - nowMs % INTERVAL_MS
}
