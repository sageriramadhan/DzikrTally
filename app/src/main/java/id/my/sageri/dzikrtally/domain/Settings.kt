package id.my.sageri.dzikrtally.domain

enum class Vibration { OFF, LIGHT, MEDIUM, STRONG }

enum class Accent { EMERALD, BLUE, PURPLE, GOLD, WHITE }

enum class TextScale { SMALL, MEDIUM, LARGE }

data class Settings(
    val vibration: Vibration = Vibration.MEDIUM,
    /** Getar di setiap kelipatan angka ini. */
    val multiple: Int = 33,
    /** Getar khusus dan nama dzikir baru yang tampil sebentar. */
    val changeCue: Boolean = true,
    val idleSeconds: Int = 60,
    val accent: Accent = Accent.EMERALD,
    val arabicSize: TextScale = TextScale.MEDIUM,
    val latinSize: TextScale = TextScale.MEDIUM,
    val meaningSize: TextScale = TextScale.MEDIUM,
) {
    companion object {
        val MULTIPLES = listOf(11, 33, 99, 100)
        val MULTIPLE_RANGE = 1..999
        val IDLE_SECONDS = listOf(30, 60)
    }
}
