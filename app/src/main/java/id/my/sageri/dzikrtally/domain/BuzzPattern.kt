package id.my.sageri.dzikrtally.domain

/** Lama nyala dan jeda bergantian dalam ms, dimulai dari nyala. [strength] 1 sampai 255. */
class BuzzPattern(val timings: LongArray, val strength: Int) {
    val durationMs get() = timings.sum()
}

private const val ASK_COUNT = 3
private const val ASK_GAP_MS = 200L
private const val RATTLE_MS = 20L

/**
 * Tingkat dibedakan lewat lama dan pola. Motor Galaxy Watch7 mengabaikan [BuzzPattern.strength]:
 * diukur dengan akselerometer, 80, 160, dan 255 menghasilkan getaran yang sama. Null jika getaran dimatikan.
 */
fun buzzPattern(buzz: Buzz, level: Vibration): BuzzPattern? {
    val strength = when (level) {
        Vibration.OFF -> return null
        Vibration.LIGHT -> 160
        Vibration.MEDIUM -> 200
        Vibration.STRONG -> 255
    }
    val pulse = pulse(
        when (buzz) {
            Buzz.MULTIPLE -> if (level == Vibration.LIGHT) 40 else if (level == Vibration.MEDIUM) 150 else 300
            Buzz.TARGET -> if (level == Vibration.LIGHT) 400 else 800
            Buzz.ASK -> if (level == Vibration.LIGHT) 60 else 200
            // Pilihan Geri. Jauh lebih pendek dari getar kelipatan, supaya keduanya tidak tertukar.
            Buzz.PINCH -> if (level == Vibration.LIGHT) 5 else if (level == Vibration.MEDIUM) 10 else 15
        },
        rattle = level == Vibration.STRONG && buzz != Buzz.PINCH,
    )
    val timings = if (buzz == Buzz.ASK) (1 until ASK_COUNT).fold(pulse) { all, _ -> all + ASK_GAP_MS + pulse } else pulse
    return BuzzPattern(timings.toLongArray(), strength)
}

/** Kuat memakai nyala-putus cepat, yang terukur lebih kuat daripada getaran rata. Selalu diakhiri nyala. */
private fun pulse(ms: Long, rattle: Boolean) =
    if (rattle) List((ms / RATTLE_MS).toInt() / 2 * 2 - 1) { RATTLE_MS } else listOf(ms)
