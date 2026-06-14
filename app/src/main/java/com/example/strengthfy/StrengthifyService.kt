package com.example.strengthfy

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.strengthfy.data.ExerciseState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class StrengthifyService : Service() {


    var serviceJob = Job()
    val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)


    lateinit var voiceCommand: VoiceCommand
    lateinit var deviceVibrator: DeviceVibrator

    companion object {
        val isServiceRunning = MutableStateFlow(false)
        val currentRepsCount = MutableStateFlow(0)
        val exerciseState = MutableStateFlow(ExerciseState.READY)
        private val TAG = "StrengthifyService"
        const val CHANNEL_ID = "StrengthifyChannel"
        const val NOTIFICATION_ID = 49
        const val CHANNEL_NAME = "Strengthify"

        const val START_DELAY = "initial_delay"
        const val POSITIVE_DELAY = "positive_delay"
        const val NEGATIVE_DELAY = "negative_delay"
        const val BOTTOM_HOLD_DELAY = "bottom_hold_delay"

        fun StartService(
            context: Context,
            startDelay: Long,
            positiveDelay: Long,
            negativeDelay: Long,
            bottomHoldDelay: Long
        ) {
            val intent = Intent(context, StrengthifyService::class.java).apply {
                putExtra(START_DELAY, startDelay)
                putExtra(POSITIVE_DELAY, positiveDelay)
                putExtra(NEGATIVE_DELAY, negativeDelay)
                putExtra(BOTTOM_HOLD_DELAY, bottomHoldDelay)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun StopService(context: Context) {
            isServiceRunning.value = false
            val intent = Intent(context, StrengthifyService::class.java)
            context.stopService(intent)
        }


    }

    override fun onCreate() {
        super.onCreate()
        voiceCommand = VoiceCommand(this)
        deviceVibrator = DeviceVibrator(this)
        createNotificationChannel()

    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        isServiceRunning.value = true

        val startDelay = intent?.getLongExtra(START_DELAY, 2000L) ?: 2000L
        val positiveDelay = intent?.getLongExtra(POSITIVE_DELAY, 2000L) ?: 2000L
        val negativeDelay = intent?.getLongExtra(NEGATIVE_DELAY, 2000L) ?: 2000L
        val bottomHoldDelay = intent?.getLongExtra(BOTTOM_HOLD_DELAY, 1000L) ?: 1000L

        Log.d(TAG, "Service Started with parameters:")
        Log.d(TAG, " -> Start Delay: $startDelay ms")
        Log.d(TAG, " -> Positive Delay: $positiveDelay ms")
        Log.d(TAG, " -> Negative Delay: $negativeDelay ms")
        Log.d(TAG, " -> Bottom Hold Delay: $bottomHoldDelay ms")

        val Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.exercise_png)
            .setContentTitle("Strengthify")
            .setContentText("Vibration And Haptic service is running")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setSilent(true)
            .build()

        startForeground(NOTIFICATION_ID, Notification)

        serviceScope.launch {
            runWorkout(startDelay, positiveDelay, negativeDelay, bottomHoldDelay)

        }

        return START_STICKY
    }


    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        serviceJob.cancel()
        deviceVibrator.cancel()
        super.onDestroy()
    }


    private suspend fun runWorkout(start: Long, pos: Long, neg: Long, hold: Long) {
        if (start > 0) delay(start)
        var count = 1

        while (true) {


            voiceCommand.triggerVoice("Go Up")
            exerciseState.value = ExerciseState.UP
            Log.d(TAG, "Go Up $pos sec")
            deviceVibrator.Samplevibration()
            delay(pos)

            voiceCommand.triggerVoice("Go Down")
            exerciseState.value = ExerciseState.DOWN
            Log.d(TAG, "Go Down $neg sec")
            deviceVibrator.Samplevibration()
            delay(neg)

            // HOLD PHASE
            if (hold > 0) {
                exerciseState.value = ExerciseState.HOLD
                if (hold > 1000) {
                    voiceCommand.triggerVoice("Hold for ${hold / 1000.0} seconds")
                }
                Log.d(TAG, "hold ${hold / 1000.0} sec")
                delay(hold)
            }

            currentRepsCount.value = count++
        }
    }

    fun createNotificationChannel() {
        val nChannel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        )

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(nChannel)

    }

}