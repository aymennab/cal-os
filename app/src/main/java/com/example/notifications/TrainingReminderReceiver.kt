package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.db.CalisthenicsDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.analytics.AnalyticsEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.DayStatus
import com.example.domain.util.DateUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TrainingReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val pendingResult = goAsync()
    val dayIso = intent.getIntExtra(ReminderScheduler.EXTRA_DAY_ISO, 7)
    val isPreSession = intent.getBooleanExtra(ReminderScheduler.EXTRA_IS_PRE_SESSION, false)
    val langCode = intent.getStringExtra(ReminderScheduler.EXTRA_LANG)

    CoroutineScope(Dispatchers.IO).launch {
      try {
        val prefs = UserPreferencesRepository(context)
        val settings = prefs.getSettingsOnce()
        if (!settings.remindersEnabled) return@launch

        val language = langCode?.let { AppLanguage.fromCode(it) } ?: settings.language
        val db = CalisthenicsDatabase.build(context)
        val today = DateUtil.todayEpochDay()
        val activeProgram = db.programDao().getActiveProgramOnce()
        val slots = activeProgram?.let { db.programDao().getScheduleSlotsForProgramOnce(it.id) }.orEmpty()
        val exceptions = activeProgram?.let { db.programDao().getScheduleExceptionsForProgramOnce(it.id) }.orEmpty()
        val workoutsById = activeProgram?.let {
          db.programDao().getWorkoutsForProgramOnce(it.id).associateBy { w -> w.id }
        }.orEmpty()
        val sessions = db.sessionDao().getAllSessionsOnce()
        val overview = AnalyticsEngine.resolveDayOverview(
          epochDay = today,
          todayEpochDay = today,
          activeProgram = activeProgram,
          slots = slots,
          exceptions = exceptions,
          workoutsById = workoutsById,
          completedSessions = sessions,
          language = language
        )

        if (overview.status == DayStatus.COMPLETED) {
          // Already trained today, reschedule next week without nagging
          ReminderScheduler.rescheduleAll(context, settings)
          return@launch
        }

        val (title, body) = when (overview.status) {
          DayStatus.PLANNED, DayStatus.RESCHEDULED -> {
            val wName = overview.workoutName ?: if (language == AppLanguage.ARABIC) "تمرين اليوم" else "Today's Workout"
            if (language == AppLanguage.ARABIC) {
              val prefix = if (isPreSession) "قريباً:" else "موعد التدريب:"
              "$prefix $wName" to "جهّز مساحتك وابدأ الإحماء متى ما كنت مستعداً."
            } else {
              val prefix = if (isPreSession) "Upcoming:" else "Training Time:"
              "$prefix $wName" to "Prepare your space and start warming up when ready."
            }
          }
          else -> {
            if (isPreSession) {
              ReminderScheduler.rescheduleAll(context, settings)
              return@launch
            }
            if (language == AppLanguage.ARABIC) {
              "يوم راحة واستشفاء" to "يمكنك تسجيل حالة التعافي اليومية أو ممارسة إطالة خفيفة."
            } else {
              "Rest & Recovery Day" to "Log your daily recovery check-in or enjoy light mobility."
            }
          }
        }

        val notificationId = 5000 + dayIso + (if (isPreSession) 100 else 0)
        ReminderScheduler.showNotificationNow(context, notificationId, title, body)
        ReminderScheduler.rescheduleAll(context, settings)
      } finally {
        pendingResult.finish()
      }
    }
  }
}
