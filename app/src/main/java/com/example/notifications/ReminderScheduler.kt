package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.UserSettings
import java.util.Calendar

object ReminderScheduler {
  const val CHANNEL_ID = "calisthenics_training_reminders"
  const val EXTRA_DAY_ISO = "extra_day_iso"
  const val EXTRA_IS_PRE_SESSION = "extra_is_pre_session"
  const val EXTRA_LANG = "extra_lang"

  private const val BASE_REQUEST_CODE = 4200
  private const val PRE_SESSION_OFFSET_CODE = 100

  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val channel = NotificationChannel(
        CHANNEL_ID,
        context.getString(R.string.notification_channel_name),
        NotificationManager.IMPORTANCE_DEFAULT
      ).apply {
        description = context.getString(R.string.notification_channel_description)
      }
      manager.createNotificationChannel(channel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun rescheduleAll(context: Context, settings: UserSettings) {
    ensureNotificationChannel(context)
    cancelAll(context)
    if (!settings.remindersEnabled) return

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

    for (config in settings.weekdayReminders) {
      if (!config.enabled) continue

      val triggerMain = nextTriggerMillis(config.dayIso, config.hour, config.minute, minusMinutes = 0)
      scheduleSingleAlarm(
        context = context,
        alarmManager = alarmManager,
        requestCode = BASE_REQUEST_CODE + config.dayIso,
        triggerAtMillis = triggerMain,
        dayIso = config.dayIso,
        isPreSession = false,
        languageCode = settings.language.code
      )

      if (settings.preSessionReminderMinutes > 0) {
        val triggerPre = nextTriggerMillis(
          config.dayIso,
          config.hour,
          config.minute,
          minusMinutes = settings.preSessionReminderMinutes
        )
        scheduleSingleAlarm(
          context = context,
          alarmManager = alarmManager,
          requestCode = BASE_REQUEST_CODE + PRE_SESSION_OFFSET_CODE + config.dayIso,
          triggerAtMillis = triggerPre,
          dayIso = config.dayIso,
          isPreSession = true,
          languageCode = settings.language.code
        )
      }
    }
  }

  fun cancelAll(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    for (day in AppDayOfWeek.entries) {
      val mainPi = buildPendingIntent(context, BASE_REQUEST_CODE + day.isoValue, day.isoValue, false, "ar", PendingIntent.FLAG_NO_CREATE)
      if (mainPi != null) alarmManager.cancel(mainPi)

      val prePi = buildPendingIntent(context, BASE_REQUEST_CODE + PRE_SESSION_OFFSET_CODE + day.isoValue, day.isoValue, true, "ar", PendingIntent.FLAG_NO_CREATE)
      if (prePi != null) alarmManager.cancel(prePi)
    }
  }

  private fun scheduleSingleAlarm(
    context: Context,
    alarmManager: AlarmManager,
    requestCode: Int,
    triggerAtMillis: Long,
    dayIso: Int,
    isPreSession: Boolean,
    languageCode: String
  ) {
    val pi = buildPendingIntent(
      context,
      requestCode,
      dayIso,
      isPreSession,
      languageCode,
      PendingIntent.FLAG_UPDATE_CURRENT
    ) ?: return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    } else {
      alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }
  }

  private fun buildPendingIntent(
    context: Context,
    requestCode: Int,
    dayIso: Int,
    isPreSession: Boolean,
    languageCode: String,
    flags: Int
  ): PendingIntent? {
    val intent = Intent(context, TrainingReminderReceiver::class.java).apply {
      putExtra(EXTRA_DAY_ISO, dayIso)
      putExtra(EXTRA_IS_PRE_SESSION, isPreSession)
      putExtra(EXTRA_LANG, languageCode)
    }
    val immutableFlags = flags or PendingIntent.FLAG_IMMUTABLE
    return PendingIntent.getBroadcast(context, requestCode, intent, immutableFlags)
  }

  fun showNotificationNow(
    context: Context,
    notificationId: Int,
    title: String,
    body: String
  ) {
    ensureNotificationChannel(context)
    if (!hasNotificationPermission(context)) return

    val openAppIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val openPendingIntent = PendingIntent.getActivity(
      context,
      9001,
      openAppIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher_round)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setContentIntent(openPendingIntent)
      .setAutoCancel(true)
      .build()

    try {
      NotificationManagerCompat.from(context).notify(notificationId, notification)
    } catch (_: SecurityException) {
      // Permission revoked at runtime
    }
  }

  fun sendTestNotification(context: Context, language: AppLanguage) {
    val (title, body) = if (language == AppLanguage.ARABIC) {
      "تذكير التدريب • Calisthenics OS" to "حان وقت مراجعة جلستك التدريبية أو تسجيل يوم الراحة."
    } else {
      "Training Reminder • Calisthenics OS" to "Time to check today's calisthenics session or recovery check-in."
    }
    showNotificationNow(context, 9999, title, body)
  }

  fun nextTriggerMillis(
    targetDayIso: Int,
    hour: Int,
    minute: Int,
    minusMinutes: Int = 0,
    nowMillis: Long = System.currentTimeMillis()
  ): Long {
    val targetCalDay = when (targetDayIso) {
      1 -> Calendar.MONDAY
      2 -> Calendar.TUESDAY
      3 -> Calendar.WEDNESDAY
      4 -> Calendar.THURSDAY
      5 -> Calendar.FRIDAY
      6 -> Calendar.SATURDAY
      else -> Calendar.SUNDAY
    }
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      add(Calendar.MINUTE, -minusMinutes)
    }
    val currentCalDay = cal.get(Calendar.DAY_OF_WEEK)
    var dayDiff = (targetCalDay - currentCalDay + 7) % 7
    cal.add(Calendar.DAY_OF_YEAR, dayDiff)
    if (cal.timeInMillis <= nowMillis + 1_000L) {
      cal.add(Calendar.DAY_OF_YEAR, 7)
    }
    return cal.timeInMillis
  }
}
