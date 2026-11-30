package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.ExperienceLevel
import com.example.domain.model.LayoutDirectionMode
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.domain.model.WeekdayReminderConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calisthenics_os_prefs")

@JsonClass(generateAdapter = true)
data class WeekdayReminderDto(
  val dayIso: Int,
  val enabled: Boolean,
  val hour: Int,
  val minute: Int
)

class UserPreferencesRepository(private val context: Context) {

  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val reminderListType = Types.newParameterizedType(List::class.java, WeekdayReminderDto::class.java)
  private val reminderAdapter = moshi.adapter<List<WeekdayReminderDto>>(reminderListType)

  private object Keys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val LANGUAGE = stringPreferencesKey("language")
    val LAYOUT_DIRECTION = stringPreferencesKey("layout_direction")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val USE_METRIC = booleanPreferencesKey("use_metric")
    val EXPERIENCE = stringPreferencesKey("experience")
    val DEFAULT_REST_SEC = intPreferencesKey("default_rest_sec")
    val PREFERRED_HOUR = intPreferencesKey("preferred_hour")
    val PREFERRED_MINUTE = intPreferencesKey("preferred_minute")
    val WEEK_START_DAY = intPreferencesKey("week_start_day")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
    val PRE_SESSION_MINUTES = intPreferencesKey("pre_session_minutes")
    val WEEKDAY_REMINDERS_JSON = stringPreferencesKey("weekday_reminders_json")
    val ACTIVE_SESSION_ID = stringPreferencesKey("active_session_id")
    val DB_SEEDED = booleanPreferencesKey("db_seeded")
  }

  val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
    val weekdayJson = prefs[Keys.WEEKDAY_REMINDERS_JSON]
    val weekdayConfigs = parseWeekdayConfigs(weekdayJson)
    UserSettings(
      onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
      language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
      layoutDirectionMode = prefs[Keys.LAYOUT_DIRECTION]?.let {
        runCatching { LayoutDirectionMode.valueOf(it) }.getOrNull()
      } ?: LayoutDirectionMode.AUTO,
      themeMode = prefs[Keys.THEME_MODE]?.let {
        runCatching { ThemeMode.valueOf(it) }.getOrNull()
      } ?: ThemeMode.DARK,
      useMetricUnits = prefs[Keys.USE_METRIC] ?: true,
      trainingExperience = prefs[Keys.EXPERIENCE]?.let {
        runCatching { ExperienceLevel.valueOf(it) }.getOrNull()
      } ?: ExperienceLevel.BEGINNER,
      defaultRestSeconds = prefs[Keys.DEFAULT_REST_SEC] ?: 90,
      preferredTrainingHour = prefs[Keys.PREFERRED_HOUR] ?: 14,
      preferredTrainingMinute = prefs[Keys.PREFERRED_MINUTE] ?: 0,
      weekStartDay = AppDayOfWeek.fromIso(prefs[Keys.WEEK_START_DAY] ?: AppDayOfWeek.SUNDAY.isoValue),
      soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
      vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
      remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
      preSessionReminderMinutes = prefs[Keys.PRE_SESSION_MINUTES] ?: 15,
      weekdayReminders = weekdayConfigs,
      activeWorkoutSessionId = prefs[Keys.ACTIVE_SESSION_ID]?.takeIf { it.isNotBlank() }
    )
  }

  suspend fun getSettingsOnce(): UserSettings = settingsFlow.first()

  suspend fun isDatabaseSeeded(): Boolean =
    context.dataStore.data.first()[Keys.DB_SEEDED] ?: false

  suspend fun markDatabaseSeeded() {
    context.dataStore.edit { it[Keys.DB_SEEDED] = true }
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
    val current = getSettingsOnce()
    val updated = transform(current)
    saveSettings(updated)
  }

  suspend fun saveSettings(settings: UserSettings) {
    val dtos = settings.weekdayReminders.map {
      WeekdayReminderDto(it.dayIso, it.enabled, it.hour, it.minute)
    }
    context.dataStore.edit { prefs ->
      prefs[Keys.ONBOARDING_COMPLETED] = settings.onboardingCompleted
      prefs[Keys.LANGUAGE] = settings.language.code
      prefs[Keys.LAYOUT_DIRECTION] = settings.layoutDirectionMode.name
      prefs[Keys.THEME_MODE] = settings.themeMode.name
      prefs[Keys.USE_METRIC] = settings.useMetricUnits
      prefs[Keys.EXPERIENCE] = settings.trainingExperience.name
      prefs[Keys.DEFAULT_REST_SEC] = settings.defaultRestSeconds
      prefs[Keys.PREFERRED_HOUR] = settings.preferredTrainingHour
      prefs[Keys.PREFERRED_MINUTE] = settings.preferredTrainingMinute
      prefs[Keys.WEEK_START_DAY] = settings.weekStartDay.isoValue
      prefs[Keys.SOUND_ENABLED] = settings.soundEnabled
      prefs[Keys.VIBRATION_ENABLED] = settings.vibrationEnabled
      prefs[Keys.REMINDERS_ENABLED] = settings.remindersEnabled
      prefs[Keys.PRE_SESSION_MINUTES] = settings.preSessionReminderMinutes
      prefs[Keys.WEEKDAY_REMINDERS_JSON] = reminderAdapter.toJson(dtos)
      if (settings.activeWorkoutSessionId != null) {
        prefs[Keys.ACTIVE_SESSION_ID] = settings.activeWorkoutSessionId
      } else {
        prefs.remove(Keys.ACTIVE_SESSION_ID)
      }
    }
  }

  suspend fun setActiveWorkoutSessionId(sessionId: String?) {
    context.dataStore.edit { prefs ->
      if (sessionId.isNullOrBlank()) {
        prefs.remove(Keys.ACTIVE_SESSION_ID)
      } else {
        prefs[Keys.ACTIVE_SESSION_ID] = sessionId
      }
    }
  }

  private fun parseWeekdayConfigs(json: String?): List<WeekdayReminderConfig> {
    if (json.isNullOrBlank()) {
      return AppDayOfWeek.entries.map {
        WeekdayReminderConfig(it.isoValue, enabled = true, hour = 14, minute = 0)
      }
    }
    return runCatching {
      val parsed = reminderAdapter.fromJson(json).orEmpty()
      if (parsed.size == 7) {
        parsed.map { WeekdayReminderConfig(it.dayIso, it.enabled, it.hour, it.minute) }
      } else {
        AppDayOfWeek.entries.map { day ->
          parsed.firstOrNull { it.dayIso == day.isoValue }
            ?.let { WeekdayReminderConfig(it.dayIso, it.enabled, it.hour, it.minute) }
            ?: WeekdayReminderConfig(day.isoValue, enabled = true, hour = 14, minute = 0)
        }
      }
    }.getOrElse {
      AppDayOfWeek.entries.map {
        WeekdayReminderConfig(it.isoValue, enabled = true, hour = 14, minute = 0)
      }
    }
  }
}
