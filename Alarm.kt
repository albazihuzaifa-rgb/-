package com.albazi.prayerclock

import android.app.*
import android.content.*
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.*
import java.util.*

object PrayerAlarmScheduler {
    fun scheduleToday(context: Context, lat: Double, lon: Double, enabled: Set<String>) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val times = PrayerCalculator.calculate(LocalDate.now(), lat, lon)
        times.asMap().filterKeys { it in enabled }.forEach { (name, hour) ->
            if (!hour.isFinite()) return@forEach
            val minutes = ((hour * 60).toInt() % 1440 + 1440) % 1440
            val trigger = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
                .plusSeconds(minutes * 60L).toEpochMilli()
            if (trigger <= System.currentTimeMillis()) return@forEach
            val intent = Intent(context, PrayerAlarmReceiver::class.java).putExtra("prayer", name)
            val pi = PendingIntent.getBroadcast(context, name.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            if (Build.VERSION.SDK_INT >= 23) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            else manager.setExact(AlarmManager.RTC_WAKEUP, trigger, pi)
        }
    }
}
class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra("prayer") ?: "Prayer"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = "prayer_adhan"
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(channel, "Prayer alerts", NotificationManager.IMPORTANCE_HIGH))
        }
        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$name time has entered")
            .setContentText("It is time for $name prayer.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(sound)
            .setAutoCancel(true).build()
        nm.notify(name.hashCode(), notification)
    }
}
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Re-scheduling requires saved location and per-prayer preferences.
        // The app's current starter version uses the default location until settings persistence is added.
        PrayerAlarmScheduler.scheduleToday(context, 34.62, 71.97, setOf("Fajr","Dhuhr","Asr","Maghrib","Isha"))
    }
}
