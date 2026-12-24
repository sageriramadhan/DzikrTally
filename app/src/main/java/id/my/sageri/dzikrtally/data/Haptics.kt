package id.my.sageri.dzikrtally.data

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import id.my.sageri.dzikrtally.domain.Buzz

/** Tingkat Sedang. Pilihan tingkat lain menyusul bersama Pengaturan. */
class Haptics(context: Context) {
    private val vibrator = context.getSystemService(Vibrator::class.java)

    fun play(buzz: Buzz) {
        val effect = when (buzz) {
            Buzz.MULTIPLE -> VibrationEffect.createOneShot(150, 160)
            Buzz.TARGET -> VibrationEffect.createOneShot(800, 160)
            Buzz.ASK -> VibrationEffect.createWaveform(
                longArrayOf(0, 200, 200, 200, 200, 200), intArrayOf(0, 160, 0, 160, 0, 160), -1,
            )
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
}
