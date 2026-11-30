package com.example

import android.app.Application
import android.content.Context
import com.example.data.backup.BackupManager
import com.example.data.local.db.CalisthenicsDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CalisthenicsRepository
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
  val appContext: Context = context.applicationContext
  val database: CalisthenicsDatabase = CalisthenicsDatabase.build(appContext)
  val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(appContext)
  val backupManager: BackupManager = BackupManager(database, preferencesRepository)
  val repository: CalisthenicsRepository = CalisthenicsRepository(
    db = database,
    prefs = preferencesRepository,
    backupManager = backupManager
  )
}

class CalisthenicsApp : Application() {
  lateinit var container: AppContainer
    private set

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
    ReminderScheduler.ensureNotificationChannel(this)
    appScope.launch {
      container.repository.ensureSeededIfNeeded()
      val settings = container.preferencesRepository.getSettingsOnce()
      ReminderScheduler.rescheduleAll(this@CalisthenicsApp, settings)
    }
  }
}
