package com.animexdevil.kaizen.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.animexdevil.kaizen.MainActivity
import com.animexdevil.kaizen.data.preferences.NudgePreferences
import com.animexdevil.kaizen.domain.usage.FocusSession
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Ongoing user-visible countdown. The OS chronometer counts down without per-second notification posts. */
class FocusTimerService : Service() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface EntryPointApi { fun nudgePreferences(): NudgePreferences }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val requestedStart = intent?.getLongExtra(EXTRA_START_TIME, 0L) ?: 0L
        val requestedEnd = intent?.getLongExtra(EXTRA_END_TIME, 0L) ?: 0L
        if (intent?.action != ACTION_STOP && requestedEnd > 0L) {
            // Called synchronously from onStartCommand, before any disk reads or coroutine work.
            startForeground(NOTIFICATION_ID, notification(requestedStart, requestedEnd))
        }
        when (intent?.action) {
            ACTION_STOP -> {
                stopSession()
                return START_NOT_STICKY
            }
            ACTION_START, null -> {
                scope.launch {
                    val prefs = preferences()
                    val session = prefs.focusSession.first()
                    if (session == null || !session.isActive(System.currentTimeMillis())) {
                        prefs.clearExpiredFocusSession()
                        stopSelf(startId)
                        return@launch
                    }
                    scheduleExpiry(this@FocusTimerService, session.endTimeMillis)
                    val waitMs = (session.endTimeMillis - System.currentTimeMillis()).coerceAtLeast(0L)
                    delay(waitMs)
                    prefs.endFocusSession()
                    cancelExpiry(this@FocusTimerService)
                    stopSelf(startId)
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun stopSession() {
        scope.launch {
            preferences().endFocusSession()
            cancelExpiry(this@FocusTimerService)
            stopSelf()
        }
    }

    private fun preferences(): NudgePreferences = EntryPointAccessors.fromApplication(
        applicationContext, EntryPointApi::class.java
    ).nudgePreferences()

    private fun notification(startTime: Long, endTime: Long): Notification {
        val now = System.currentTimeMillis()
        val remaining = (endTime - now).coerceAtLeast(0L)
        val duration = (endTime - startTime).coerceAtLeast(1L).coerceAtMost(FocusSession.MAX_MINUTES * 60_000L)
        val open = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(com.animexdevil.kaizen.R.drawable.ic_stat_focus)
            .setContentTitle("Kaizen focus session")
            .setContentText("Focus time remaining")
            .setWhen(endTime)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setProgress(duration.toInt(), (duration - remaining).coerceIn(0L, duration).toInt(), false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(open)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Focus timer", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Shows the remaining time in an active focus session"
                }
            )
        }
    }

    companion object {
        const val ACTION_START = "com.animexdevil.kaizen.action.FOCUS_START"
        const val ACTION_STOP = "com.animexdevil.kaizen.action.FOCUS_STOP"
        const val EXTRA_START_TIME = "start_time"
        const val EXTRA_END_TIME = "end_time"
        private const val CHANNEL_ID = "kaizen_focus_timer"
        private const val NOTIFICATION_ID = 72

        fun start(context: Context, startTimeMillis: Long, endTimeMillis: Long) {
            val intent = Intent(context, FocusTimerService::class.java)
                .setAction(ACTION_START)
                .putExtra(EXTRA_START_TIME, startTimeMillis)
                .putExtra(EXTRA_END_TIME, endTimeMillis)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_STOP))
        }

        fun scheduleExpiry(context: Context, endTimeMillis: Long) {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            val pending = expiryPendingIntent(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endTimeMillis, pending)
            } else {
                // Exact-alarm access is user-granted on recent Android; this fallback is deliberately
                // inexact, while accessibility checks the persisted deadline on the next app event.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endTimeMillis, pending)
            }
        }

        fun cancelExpiry(context: Context) {
            context.getSystemService(AlarmManager::class.java).cancel(expiryPendingIntent(context))
        }

        private fun expiryPendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context, 72, Intent(context, FocusTimerAlarmReceiver::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class FocusTimerAlarmReceiver : BroadcastReceiver() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface EntryPointApi { fun nudgePreferences(): NudgePreferences }

    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = EntryPointAccessors.fromApplication(context.applicationContext, EntryPointApi::class.java).nudgePreferences()
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val session = prefs.focusSession.first()
                if (session == null || !session.isActive(System.currentTimeMillis())) {
                    prefs.clearExpiredFocusSession()
                    context.stopService(Intent(context, FocusTimerService::class.java))
                } else {
                    FocusTimerService.scheduleExpiry(context, session.endTimeMillis)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
