package id.my.sageri.dzikrtally.data

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import id.my.sageri.dzikrtally.domain.Buzz
import id.my.sageri.dzikrtally.domain.Vibration
import id.my.sageri.dzikrtally.domain.buzzPattern

/** [onPlay] menerima lama getaran dalam ms, tepat sebelum jam bergetar. */
class Haptics(context: Context, private val onPlay: (Long) -> Unit, private val level: (Buzz) -> Vibration) {
    private val vibrator = context.getSystemService(Vibrator::class.java)

    fun play(buzz: Buzz) {
        val pattern = buzzPattern(buzz, level(buzz)) ?: return
        val strengths = IntArray(pattern.timings.size) { if (it % 2 == 0) pattern.strength else 0 }
        val effect = VibrationEffect.createWaveform(pattern.timings, strengths, -1)
        onPlay(pattern.durationMs)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(
                effect,
                VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA),
            )
        } else {
            vibrator.vibrate(effect)
        }
    }
}
