package id.my.sageri.dzikrtally.data

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import id.my.sageri.dzikrtally.domain.Buzz
import id.my.sageri.dzikrtally.domain.Vibration

class Haptics(context: Context, private val level: () -> Vibration) {
    private val vibrator = context.getSystemService(Vibrator::class.java)

    fun play(buzz: Buzz) {
        val strength = when (level()) {
            Vibration.OFF -> return
            Vibration.LIGHT -> 80
            Vibration.MEDIUM -> 160
            Vibration.STRONG -> 255
        }
        val effect = when (buzz) {
            Buzz.MULTIPLE -> VibrationEffect.createOneShot(150, strength)
            Buzz.TARGET -> VibrationEffect.createOneShot(800, strength)
            Buzz.ASK -> pulses(strength, 200, 200, 200, 200, 200)
            Buzz.CHANGE -> pulses(strength, 60, 90, 60)
        }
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
}
