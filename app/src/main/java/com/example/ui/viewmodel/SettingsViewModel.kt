package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupRestoreSummary
import com.example.data.local.entity.CustomEquipmentEntity
import com.example.data.repository.CalisthenicsRepository
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.LayoutDirectionMode
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
  val settings: UserSettings = UserSettings(),
  val equipmentItems: List<CustomEquipmentEntity> = emptyList(),
  val statusMessage: String? = null,
  val restoreSummary: BackupRestoreSummary? = null,
  val errorMessage: String? = null
)

class SettingsViewModel(
  private val repository: CalisthenicsRepository,
  private val appContext: Context
) : ViewModel() {

  private val statusMessageFlow = MutableStateFlow<String?>(null)
  private val restoreSummaryFlow = MutableStateFlow<BackupRestoreSummary?>(null)
  private val errorMessageFlow = MutableStateFlow<String?>(null)

  val uiState: StateFlow<SettingsUiState> = combine(
    repository.settingsFlow,
    repository.allEquipmentFlow,
    statusMessageFlow,
    restoreSummaryFlow,
    errorMessageFlow
  ) { settings, equipment, status, summary, error ->
    SettingsUiState(settings, equipment, status, summary, error)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

  fun clearMessages() {
    statusMessageFlow.value = null
    restoreSummaryFlow.value = null
    errorMessageFlow.value = null
  }

  fun setLanguage(language: AppLanguage) {
    updateAndReschedule { it.copy(language = language) }
  }

  fun setLayoutDirection(mode: LayoutDirectionMode) {
    updateAndReschedule { it.copy(layoutDirectionMode = mode) }
  }

  fun setThemeMode(mode: ThemeMode) {
    updateAndReschedule { it.copy(themeMode = mode) }
  }

  fun setMetricUnits(metric: Boolean) {
    updateAndReschedule { it.copy(useMetricUnits = metric) }
  }

  fun setDefaultRestSeconds(seconds: Int) {
    updateAndReschedule { it.copy(defaultRestSeconds = seconds.coerceIn(15, 600)) }
  }

  fun setWeekStartDay(day: AppDayOfWeek) {
    updateAndReschedule { it.copy(weekStartDay = day) }
  }

  fun setSoundEnabled(enabled: Boolean) {
    updateAndReschedule { it.copy(soundEnabled = enabled) }
  }

  fun setVibrationEnabled(enabled: Boolean) {
    updateAndReschedule { it.copy(vibrationEnabled = enabled) }
  }

  fun setRemindersEnabled(enabled: Boolean) {
    updateAndReschedule { it.copy(remindersEnabled = enabled) }
  }

  fun setPreSessionMinutes(minutes: Int) {
    updateAndReschedule { it.copy(preSessionReminderMinutes = minutes.coerceIn(0, 120)) }
  }

  fun setDefaultReminderTime(hour: Int, minute: Int) {
    updateAndReschedule { current ->
      current.copy(
        preferredTrainingHour = hour.coerceIn(0, 23),
        preferredTrainingMinute = minute.coerceIn(0, 59),
        weekdayReminders = current.weekdayReminders.map {
          it.copy(hour = hour.coerceIn(0, 23), minute = minute.coerceIn(0, 59))
        }
      )
    }
  }

  fun updateWeekdayReminder(dayIso: Int, enabled: Boolean, hour: Int, minute: Int) {
    updateAndReschedule { current ->
      current.copy(
        weekdayReminders = current.weekdayReminders.map {
          if (it.dayIso == dayIso) it.copy(enabled = enabled, hour = hour.coerceIn(0, 23), minute = minute.coerceIn(0, 59))
          else it
        }
      )
    }
  }

  fun sendTestNotification() {
    ReminderScheduler.sendTestNotification(appContext, uiState.value.settings.language)
  }

  fun toggleEquipment(id: String, available: Boolean) {
    viewModelScope.launch { repository.toggleEquipmentAvailability(id, available) }
  }

  fun addCustomEquipment(nameEn: String, nameAr: String) {
    viewModelScope.launch { repository.addCustomEquipment(nameEn, nameAr) }
  }

  fun deleteCustomEquipment(id: String) {
    viewModelScope.launch { repository.deleteCustomEquipment(id) }
  }

  suspend fun buildBackupJson(): String = repository.exportBackupJson()

  fun notifyExportSuccess(message: String) {
    statusMessageFlow.value = message
  }

  fun restoreBackupJson(json: String) {
    viewModelScope.launch {
      val result = repository.restoreBackupJson(json)
      result.onSuccess { summary ->
        restoreSummaryFlow.value = summary
        ReminderScheduler.rescheduleAll(appContext, uiState.value.settings)
      }.onFailure { err ->
        errorMessageFlow.value = err.message ?: "Invalid backup file."
      }
    }
  }

  fun resetAllData(successMessage: String) {
    viewModelScope.launch {
      repository.resetUserData()
      statusMessageFlow.value = successMessage
    }
  }

  private fun updateAndReschedule(transform: (UserSettings) -> UserSettings) {
    viewModelScope.launch {
      repository.updateSettings(transform)
      val updated = transform(uiState.value.settings)
      ReminderScheduler.rescheduleAll(appContext, updated)
    }
  }

  class Factory(
    private val repository: CalisthenicsRepository,
    private val appContext: Context
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      SettingsViewModel(repository, appContext) as T
  }
}
