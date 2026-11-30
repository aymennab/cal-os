package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.AppLanguage
import com.example.domain.model.LayoutDirectionMode
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExercisesScreen
import com.example.ui.screens.LiveWorkoutScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.theme.CalisthenicsOsTheme
import com.example.ui.viewmodel.DashboardViewModel
import com.example.ui.viewmodel.ExercisesViewModel
import com.example.ui.viewmodel.LiveWorkoutViewModel
import com.example.ui.viewmodel.ProgressViewModel
import com.example.ui.viewmodel.SettingsViewModel
import com.example.ui.viewmodel.SkillsViewModel
import com.example.ui.viewmodel.TrainingViewModel

object Routes {
  const val DASHBOARD = "dashboard"
  const val TRAINING = "training"
  const val EXERCISES = "exercises"
  const val PROGRESS = "progress"
  const val SKILLS = "skills"
  const val SETTINGS = "settings"
  const val LIVE_WORKOUT = "live_workout/{sessionId}"
  fun liveWorkout(sessionId: String) = "live_workout/$sessionId"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as CalisthenicsApp).container
    setContent {
      CalisthenicsOsRoot(container = container)
    }
  }
}

@Composable
fun CalisthenicsOsRoot(container: AppContainer) {
  var seeded by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    container.repository.ensureSeededIfNeeded()
    seeded = true
  }

  val settings by container.repository.settingsFlow.collectAsStateWithLifecycle(
    initialValue = com.example.domain.model.UserSettings()
  )
  val equipmentItems by container.repository.allEquipmentFlow.collectAsStateWithLifecycle(initialValue = emptyList())

  val resolvedDirection = when (settings.layoutDirectionMode) {
    LayoutDirectionMode.AUTO -> if (settings.language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    LayoutDirectionMode.RTL -> LayoutDirection.Rtl
    LayoutDirectionMode.LTR -> LayoutDirection.Ltr
  }
  val appStrings = stringsFor(settings.language)

  CompositionLocalProvider(
    LocalLayoutDirection provides resolvedDirection,
    LocalStrings provides appStrings,
    LocalAppLanguage provides settings.language
  ) {
    CalisthenicsOsTheme(
      themeMode = settings.themeMode,
      isArabic = settings.language == AppLanguage.ARABIC
    ) {
      if (!seeded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
        return@CalisthenicsOsTheme
      }

      val dashboardVm: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory(container.repository))
      val trainingVm: TrainingViewModel = viewModel(factory = TrainingViewModel.Factory(container.repository))
      val exercisesVm: ExercisesViewModel = viewModel(factory = ExercisesViewModel.Factory(container.repository))
      val liveWorkoutVm: LiveWorkoutViewModel = viewModel(factory = LiveWorkoutViewModel.Factory(container.repository, container.appContext))
      val progressVm: ProgressViewModel = viewModel(factory = ProgressViewModel.Factory(container.repository))
      val skillsVm: SkillsViewModel = viewModel(factory = SkillsViewModel.Factory(container.repository))
      val settingsVm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(container.repository, container.appContext))

      if (!settings.onboardingCompleted) {
        OnboardingScreen(
          currentLanguage = settings.language,
          equipmentItems = equipmentItems,
          onLanguageChanged = { settingsVm.setLanguage(it) },
          onComplete = { lang, exp, eqIds, days, hr, min ->
            dashboardVm.completeOnboarding(lang, exp, eqIds, days, hr, min)
          },
          onSkip = { dashboardVm.skipOnboarding() }
        )
        return@CalisthenicsOsTheme
      }

      val navController = rememberNavController()
      val backStackEntry by navController.currentBackStackEntryAsState()
      val currentRoute = backStackEntry?.destination?.route
      var trainingInitialTab by remember { mutableIntStateOf(0) }

      val showBottomBar = currentRoute != null && !currentRoute.startsWith("live_workout")

      val navItems = listOf(
        NavDestinationItem(Routes.DASHBOARD, appStrings.navDashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        NavDestinationItem(Routes.TRAINING, appStrings.navTraining, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
        NavDestinationItem(Routes.EXERCISES, appStrings.navExercises, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
        NavDestinationItem(Routes.PROGRESS, appStrings.navProgress, Icons.Filled.Analytics, Icons.Outlined.Analytics),
        NavDestinationItem(Routes.SKILLS, appStrings.navSkills, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
        NavDestinationItem(Routes.SETTINGS, appStrings.navSettings, Icons.Filled.Settings, Icons.Outlined.Settings)
      )

      Scaffold(
        bottomBar = {
          if (showBottomBar) {
            NavigationBar {
              navItems.forEach { item ->
                val selected = currentRoute == item.route
                NavigationBarItem(
                  selected = selected,
                  onClick = {
                    if (item.route == Routes.TRAINING) trainingInitialTab = 0
                    navController.navigate(item.route) {
                      popUpTo(Routes.DASHBOARD) { saveState = true }
                      launchSingleTop = true
                      restoreState = true
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = item.label
                    )
                  },
                  label = {
                    Text(
                      text = item.label,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  },
                  modifier = Modifier.testTag("nav_${item.route}")
                )
              }
            }
          }
        }
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = Routes.DASHBOARD,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
          composable(Routes.DASHBOARD) {
            val dashState by dashboardVm.uiState.collectAsStateWithLifecycle()
            DashboardScreen(
              state = dashState,
              onStartWorkout = { templateId ->
                dashboardVm.startWorkout(templateId) { sessionId ->
                  navController.navigate(Routes.liveWorkout(sessionId))
                }
              },
              onResumeWorkout = { sessionId ->
                navController.navigate(Routes.liveWorkout(sessionId))
              },
              onOpenTrainingBuilder = {
                trainingInitialTab = 1
                navController.navigate(Routes.TRAINING) {
                  popUpTo(Routes.DASHBOARD) { saveState = true }
                  launchSingleTop = true
                }
              },
              onOpenHistory = {
                trainingInitialTab = 3
                navController.navigate(Routes.TRAINING) {
                  popUpTo(Routes.DASHBOARD) { saveState = true }
                  launchSingleTop = true
                }
              },
              onOpenRecovery = {
                navController.navigate(Routes.PROGRESS) {
                  popUpTo(Routes.DASHBOARD) { saveState = true }
                  launchSingleTop = true
                }
              },
              onInspectSession = { sessionId ->
                trainingInitialTab = 3
                trainingVm.inspectSession(sessionId)
                navController.navigate(Routes.TRAINING) {
                  popUpTo(Routes.DASHBOARD) { saveState = true }
                  launchSingleTop = true
                }
              }
            )
          }

          composable(Routes.TRAINING) {
            val tState by trainingVm.uiState.collectAsStateWithLifecycle()
            TrainingScreen(
              state = tState,
              viewModel = trainingVm,
              initialTabIndex = trainingInitialTab,
              onStartWorkout = { templateId ->
                dashboardVm.startWorkout(templateId) { sessionId ->
                  navController.navigate(Routes.liveWorkout(sessionId))
                }
              }
            )
          }

          composable(Routes.EXERCISES) {
            val eState by exercisesVm.uiState.collectAsStateWithLifecycle()
            ExercisesScreen(state = eState, viewModel = exercisesVm)
          }

          composable(Routes.PROGRESS) {
            val pState by progressVm.uiState.collectAsStateWithLifecycle()
            ProgressScreen(state = pState, viewModel = progressVm)
          }

          composable(Routes.SKILLS) {
            val skState by skillsVm.uiState.collectAsStateWithLifecycle()
            SkillsScreen(state = skState, viewModel = skillsVm)
          }

          composable(Routes.SETTINGS) {
            val sState by settingsVm.uiState.collectAsStateWithLifecycle()
            SettingsScreen(state = sState, viewModel = settingsVm)
          }

          composable(
            route = Routes.LIVE_WORKOUT,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
          ) { entry ->
            val sessionId = entry.arguments?.getString("sessionId") ?: return@composable
            LaunchedEffect(sessionId) {
              liveWorkoutVm.loadSession(sessionId)
            }
            val liveState by liveWorkoutVm.uiState.collectAsStateWithLifecycle()
            LiveWorkoutScreen(
              state = liveState,
              viewModel = liveWorkoutVm,
              onNavigateBack = { navController.popBackStack() }
            )
          }
        }
      }
    }
  }
}

private data class NavDestinationItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector
)
