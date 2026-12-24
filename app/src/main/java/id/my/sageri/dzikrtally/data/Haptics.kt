package id.my.sageri.dzikrtally.data

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import id.my.sageri.dzikrtally.domain.Buzz
import id.my.sageri.dzikrtally.domain.Vibration

/** [onPlay] menerima lama getaran dalam ms, tepat sebelum jam bergetar. */
class Haptics(context: Context, private val onPlay: (Long) -> Unit, private val level: () -> Vibration) {
    private val vibrator = context.getSystemService(Vibrator::class.java)

    fun play(buzz: Buzz) {
        val strength = when (level()) {
            Vibration.OFF -> return
            Vibration.LIGHT -> 80
            Vibration.MEDIUM -> 160
            Vibration.STRONG -> 255
        }
        val effect = when (buzz) {
            Buzz.MULTIPLE -> VibrationEffect.createOneShot(MULTIPLE_MS, strength)
            Buzz.TARGET -> VibrationEffect.createOneShot(TARGET_MS, strength)
            Buzz.ASK -> pulses(strength, *LongArray(ASK_PARTS) { ASK_PART_MS })
        }
        onPlay(
            when (buzz) {
                Buzz.MULTIPLE -> MULTIPLE_MS
                Buzz.TARGET -> TARGET_MS
                Buzz.ASK -> ASK_PARTS * ASK_PART_MS
            },
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(
                effect,
                VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA),
            )
        } else {
            vibrator.vibrate(effect)
        }
    }

    /** Lama nyala dan jeda bergantian, dimulai dari nyala. */
    private fun pulses(strength: Int, vararg timings: Long) = VibrationEffect.createWaveform(
        timings, IntArray(timings.size) { if (it % 2 == 0) strength else 0 }, -1,
    )

    private companion object {
        const val MULTIPLE_MS = 150L
        const val TARGET_MS = 800L

        /** Tiga getaran dengan dua jeda. */
        const val ASK_PARTS = 5
        const val ASK_PART_MS = 200L
    }
}
