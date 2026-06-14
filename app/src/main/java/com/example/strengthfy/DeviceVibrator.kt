package com.example.strengthfy

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.delay

class DeviceVibrator(context: Context){

    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager =
            context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()


    fun Samplevibration() {
        val pattern = longArrayOf(0, 150, 100, 150)
        var count = 1
//        while (count <= 12){
//            delay(3000)
//           count++
//            Log.d("CheckCnt", "$count")
//        }
        executeVibration(pattern)

    }



    private fun executeVibration(pattern: LongArray) {
        val v = vibrator ?: return

        if (!v.hasVibrator()) return
        val timings = longArrayOf(0, 300, 50, 300, 50, 300)
        // Amplitudes: Max (255) for all bursts
        val amplitudes = intArrayOf(0, 255, 0, 255, 0, 255)
        val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
        @Suppress("DEPRECATION")
        v.vibrate(effect, audioAttributes)
    }


    fun cancel(){
        vibrator.cancel()
    }

}