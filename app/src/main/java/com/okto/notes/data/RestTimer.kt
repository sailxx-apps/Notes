package com.okto.notes.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.okto.notes.MainActivity

class RestTimer(private val context: Context) {
    private val prefs = context.getSharedPreferences("rest_timer", Context.MODE_PRIVATE)
    private val alarm = context.getSystemService(AlarmManager::class.java)
    private fun pending() = PendingIntent.getBroadcast(context, 491, Intent(context, RestAlarmReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    fun endTime() = prefs.getLong("end", 0L)
    fun start(seconds: Int): Long {
        val end = System.currentTimeMillis() + seconds.coerceAtLeast(1) * 1000L
        prefs.edit().putLong("end", end).apply()
        val pi = pending()
        try {
            if (Build.VERSION.SDK_INT < 31 || alarm.canScheduleExactAlarms()) alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, end, pi)
            else alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, end, pi)
        } catch (_: SecurityException) { alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, end, pi) }
        return end
    }
    fun cancel() { alarm.cancel(pending()); prefs.edit().remove("end").apply() }
}

class RestAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val ru = SettingsStore(context).load().lang == Lang.RU
        val channel = "workout_rest"
        manager.createNotificationChannel(NotificationChannel(channel, if (ru) "Отдых между подходами" else "Rest between sets", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(context, 492, Intent(context, MainActivity::class.java).putExtra("open_workouts", true).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = android.app.Notification.Builder(context, channel)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if (ru) "Отдых закончился" else "Rest is over")
            .setContentText(if (ru) "Можно переходить к следующему подходу." else "Ready for your next set.")
            .setContentIntent(open).setAutoCancel(true).build()
        try { manager.notify(493, notification) } catch (_: SecurityException) { }
        context.getSharedPreferences("rest_timer", Context.MODE_PRIVATE).edit().remove("end").apply()
    }
}
