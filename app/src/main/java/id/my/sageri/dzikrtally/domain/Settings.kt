package id.my.sageri.dzikrtally.domain

enum class Vibration { OFF, LIGHT, MEDIUM, STRONG }

enum class Accent { EMERALD, BLUE, PURPLE, GOLD, WHITE }

enum class TextScale { SMALL, MEDIUM, LARGE }

data class Settings(
    val vibration: Vibration = Vibration.MEDIUM,
    /** Getar di setiap kelipatan angka ini. */
    val multiple: Int = 33,
    /** Nama dzikir baru tampil sebentar, tanpa getaran. */
    val changeCue: Boolean = true,
    val idleSeconds: Int = 60,
    /** Waktu sampai mode redup, untuk bacaan pendek dan dzikir bebas. */
    val dimShortMs: Int = 1_500,
    val dimLongMs: Int = 1_500,
    val accent: Accent = Accent.EMERALD,
    val arabicSize: TextScale = TextScale.MEDIUM,
    val latinSize: TextScale = TextScale.MEDIUM,
    val meaningSize: TextScale = TextScale.MEDIUM,
) {
    companion object {
        val MULTIPLES = listOf(11, 33, 99, 100)
        val MULTIPLE_RANGE = 1..999
        val IDLE_SECONDS = listOf(30, 60)
        val DIM_MS = listOf(1_500, 2_500, 4_000, 6_000, 10_000)
    }
}
