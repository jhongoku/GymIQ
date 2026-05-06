package com.example.mygymbroapp

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.*
import androidx.core.app.NotificationCompat

class RestTimerService : Service() {

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_SECONDS = "EXTRA_SECONDS"
        const val CHANNEL_ID = "rest_timer_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_TIMER_FINISHED = "com.example.mygymbroapp.TIMER_FINISHED"
        const val ACTION_TIMER_TICK = "com.example.mygymbroapp.TIMER_TICK"
        const val EXTRA_TIME_LEFT = "EXTRA_TIME_LEFT"
    }

    private var countdownTimer: CountDownTimer? = null
    private var toneGenerator: ToneGenerator? = null
    private var vibrator: Vibrator? = null
    private var isAlarmRunning = false
    private var mediaPlayer: android.media.MediaPlayer? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        try {
            vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } catch (e: Exception) {
            vibrator = null
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val seconds = intent.getIntExtra(EXTRA_SECONDS, 60)
                startForeground(NOTIFICATION_ID, buildNotification("Descansando...", seconds))
                startTimer(seconds)
            }
            ACTION_STOP -> {
                vibrator?.cancel()
                try { mediaPlayer?.stop() } catch (e: Exception) { }
                try { mediaPlayer?.release() } catch (e: Exception) { }
                mediaPlayer = null
                stopAlarm()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTimer(seconds: Int) {
        countdownTimer?.cancel()
        isAlarmRunning = false

        countdownTimer = object : CountDownTimer(seconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = (millisUntilFinished / 1000).toInt()
                val minutes = secondsLeft / 60
                val secs = secondsLeft % 60
                val timeText = "$minutes:${secs.toString().padStart(2, '0')}"
                updateNotification("Descanso: $timeText", secondsLeft)

                val tickIntent = Intent(ACTION_TIMER_TICK).apply {
                    putExtra(EXTRA_TIME_LEFT, secondsLeft)
                    setPackage(packageName)
                }
                sendBroadcast(tickIntent)
            }

            override fun onFinish() {
                updateNotification("¡Tiempo! Listo para continuar 💪", 0)

                val finishIntent = Intent(ACTION_TIMER_FINISHED).apply {
                    setPackage(packageName)
                }
                sendBroadcast(finishIntent)

                startAlarm()
            }
        }.start()
    }

    private fun startAlarm() {
        isAlarmRunning = true

        try {
            vibrator?.let { vib ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val pattern = longArrayOf(0, 500, 500)
                    val vibrationEffect = VibrationEffect.createWaveform(pattern, 0)
                    vib.vibrate(vibrationEffect)
                } else {
                    @Suppress("DEPRECATION")
                    val pattern = longArrayOf(0, 500, 500)
                    vib.vibrate(pattern, 0)
                }
            }
        } catch (e: Exception) { }

        Thread {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 80)
                while (isAlarmRunning) {
                    try {
                        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 600)
                        Thread.sleep(1200)
                    } catch (e: InterruptedException) {
                        break
                    } catch (e: Exception) {
                        break
                    }
                }
            } catch (e: Exception) { }
        }.start()
    }

    private fun stopAlarm() {
        isAlarmRunning = false

        try {
            vibrator?.cancel()
        } catch (e: Exception) { }

        try {
            toneGenerator?.stopTone()
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) { }

        countdownTimer?.cancel()
    }

    private fun buildNotification(text: String, secondsLeft: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("GymIQ — Temporizador de descanso")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
    }

    private fun updateNotification(text: String, secondsLeft: Int) {
        try {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(NOTIFICATION_ID, buildNotification(text, secondsLeft))
        } catch (e: Exception) { }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Temporizador de descanso",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones del temporizador de descanso de GymIQ"
                setSound(null, null)
                enableVibration(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        stopAlarm()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null
}
