package id.my.sageri.dzikrtally.recorder

import androidx.annotation.StringRes
import id.my.sageri.dzikrtally.R
import kotlin.random.Random

internal const val PINCHES = 25
internal const val NORMAL_MS = 120_000L

/** Lama lingkaran menyala. */
internal const val CUE_MS = 600L

enum class Gesture { SINGLE, DOUBLE, NONE }

/** Sesi rekam. [id] menjadi nama berkas, jadi jangan diubah setelah ada rekaman. */
enum class Recording(
    val id: String,
    val gesture: Gesture,
    /** true: pinch mengikuti tanda di layar, jadi waktunya diketahui. */
    val cued: Boolean,
    @StringRes val title: Int,
    @StringRes val hint: Int,
) {
    SINGLE_1("single_1", Gesture.SINGLE, true, R.string.rec_single_1, R.string.rec_hint_cued),
    SINGLE_2("single_2", Gesture.SINGLE, true, R.string.rec_single_2, R.string.rec_hint_cued),
    SINGLE_3("single_3", Gesture.SINGLE, true, R.string.rec_single_3, R.string.rec_hint_cued),
    SINGLE_4("single_4", Gesture.SINGLE, false, R.string.rec_single_4, R.string.rec_hint_own),
    DOUBLE_1("double_1", Gesture.DOUBLE, true, R.string.rec_double_1, R.string.rec_hint_cued_double),
    DOUBLE_2("double_2", Gesture.DOUBLE, true, R.string.rec_double_2, R.string.rec_hint_cued_double),
    DOUBLE_3("double_3", Gesture.DOUBLE, true, R.string.rec_double_3, R.string.rec_hint_cued_double),
    DOUBLE_4("double_4", Gesture.DOUBLE, false, R.string.rec_double_4, R.string.rec_hint_own_double),
    STILL("biasa_1_diam", Gesture.NONE, false, R.string.rec_still, R.string.rec_hint_still),
    WALK("biasa_2_jalan", Gesture.NONE, false, R.string.rec_walk, R.string.rec_hint_walk),
    TYPE("biasa_3_ketik", Gesture.NONE, false, R.string.rec_type, R.string.rec_hint_type),
    TOUCH("biasa_4_layar", Gesture.NONE, false, R.string.rec_touch, R.string.rec_hint_touch),
    HANDS("biasa_5_tangan", Gesture.NONE, false, R.string.rec_hands, R.string.rec_hint_hands),
    ;

    /** Jeda antartanda sengaja tidak tetap, supaya pinch tidak mendahului tandanya. */
    fun cueGaps(random: Random): List<Long> {
        val gaps = if (gesture == Gesture.DOUBLE) 2_200L..3_000L else 1_700L..2_500L
        return List(PINCHES) { random.nextLong(gaps.first, gaps.last + 1) }
    }
}
