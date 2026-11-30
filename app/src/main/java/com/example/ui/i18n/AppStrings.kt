package com.example.ui.i18n

import androidx.compose.runtime.compositionLocalOf
import com.example.domain.model.AppLanguage
import com.example.domain.model.DayStatus
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.ExerciseType
import com.example.domain.model.ExperienceLevel
import com.example.domain.model.MovementPattern
import com.example.domain.model.MuscleCategory
import com.example.domain.model.ScheduleSlotType
import com.example.domain.model.WorkoutSectionType

data class AppStrings(
  val appName: String,
  // Bottom Nav
  val navDashboard: String,
  val navTraining: String,
  val navExercises: String,
  val navProgress: String,
  val navSkills: String,
  val navSettings: String,
  // Common actions
  val save: String,
  val cancel: String,
  val delete: String,
  val edit: String,
  val add: String,
  val close: String,
  val confirm: String,
  val done: String,
  val search: String,
  val all: String,
  val reset: String,
  val notes: String,
  val optional: String,
  val back: String,
  val next: String,
  val skip: String,
  // Onboarding
  val onboardingTitle: String,
  val onboardingSubtitle: String,
  val chooseLanguage: String,
  val trainingExperienceLabel: String,
  val selectEquipmentLabel: String,
  val preferredDaysLabel: String,
  val preferredTimeLabel: String,
  val initialProgramNotice: String,
  val startUsingApp: String,
  // Dashboard
  val activeProgramLabel: String,
  val todayActivityLabel: String,
  val startWorkout: String,
  val resumeWorkout: String,
  val restDayTitle: String,
  val restDaySubtitle: String,
  val optionalDaySubtitle: String,
  val weeklyOverview: String,
  val completedThisWeek: String,
  val totalTrainingDays: String,
  val weeklyConsistency: String,
  val upcomingWorkout: String,
  val recentActivity: String,
  val noRecentActivity: String,
  val quickHistory: String,
  val dailyRecoveryCheckIn: String,
  val logUnscheduledWorkout: String,
  // Day Statuses
  val statusCompleted: String,
  val statusPlanned: String,
  val statusRest: String,
  val statusMissed: String,
  val statusRescheduled: String,
  // Training Builder & Calendar & History
  val tabPrograms: String,
  val tabSchedule: String,
  val tabWorkouts: String,
  val tabHistory: String,
  val createProgram: String,
  val programName: String,
  val programDescription: String,
  val trainingFocus: String,
  val activateProgram: String,
  val activeBadge: String,
  val versionHistory: String,
  val versionPrefix: String,
  val createWorkout: String,
  val duplicateWorkout: String,
  val renameWorkout: String,
  val addExercise: String,
  val replaceExercise: String,
  val setsLabel: String,
  val repsRangeLabel: String,
  val durationSecLabel: String,
  val restSecLabel: String,
  val assistedLabel: String,
  val weeklyTemplateTitle: String,
  val monthlyCalendarTitle: String,
  val rescheduleAction: String,
  val markRestDay: String,
  val addOneTimeWorkout: String,
  val clearException: String,
  val historySearchHint: String,
  val filterDaily: String,
  val filterWeekly: String,
  val filterMonthly: String,
  val correctSessionTitle: String,
  val correctionReasonLabel: String,
  val correctedBadge: String,
  val noSessionsYet: String,
  // Exercises
  val exerciseSearchHint: String,
  val myEquipmentOnly: String,
  val favoritesOnly: String,
  val showHidden: String,
  val createCustomExercise: String,
  val equipmentProfileTitle: String,
  val addCustomEquipment: String,
  val instructionsTitle: String,
  val commonMistakesTitle: String,
  val safetyNotesTitle: String,
  val variationsTitle: String,
  val easierLabel: String,
  val harderLabel: String,
  val alternativesLabel: String,
  val personalNotesLabel: String,
  val addToWorkout: String,
  // Live Workout
  val liveSessionTitle: String,
  val startedAt: String,
  val previousPerformance: String,
  val currentSet: String,
  val targetLabel: String,
  val actualRepsLabel: String,
  val actualSecondsLabel: String,
  val logSetButton: String,
  val addExtraSet: String,
  val skipExercise: String,
  val unskipExercise: String,
  val difficultyRatingLabel: String,
  val restTimerTitle: String,
  val pauseTimer: String,
  val resumeTimer: String,
  val resetTimer: String,
  val pauseSession: String,
  val resumeSession: String,
  val finishSession: String,
  val cancelSession: String,
  val cancelSessionConfirmTitle: String,
  val cancelSessionConfirmMsg: String,
  val sessionSummaryTitle: String,
  val durationLabel: String,
  val exercisesCompletedLabel: String,
  val setsCompletedLabel: String,
  val totalRepsLabel: String,
  val skippedExercisesLabel: String,
  // Progress & Recovery
  val consistencySection: String,
  val trainingDaysMonth: String,
  val monthlyConsistency: String,
  val restDaysLabel: String,
  val missedSessionsLabel: String,
  val exerciseAnalyticsSection: String,
  val progressionAssistantTitle: String,
  val progressionDisclaimer: String,
  val recoverySectionTitle: String,
  val sleepQuality: String,
  val energyLevel: String,
  val generalFatigue: String,
  val recoveryFeeling: String,
  val discomfortToggle: String,
  val discomfortAreaLabel: String,
  val painSafetyWarning: String,
  val saveCheckIn: String,
  // Skills
  val skillsTitle: String,
  val createSkill: String,
  val addStage: String,
  val currentStageLabel: String,
  val nextSuggestedStage: String,
  val personalGoalLabel: String,
  val completionCriteriaLabel: String,
  val logPractice: String,
  val skillDisclaimer: String,
  // Settings
  val appearanceAndLanguage: String,
  val languageLabel: String,
  val layoutDirectionLabel: String,
  val themeLabel: String,
  val metricUnitsLabel: String,
  val trainingPreferences: String,
  val defaultRestLabel: String,
  val weekStartDayLabel: String,
  val soundFeedbackLabel: String,
  val vibrationFeedbackLabel: String,
  val notificationsSection: String,
  val enableReminders: String,
  val preSessionReminderLabel: String,
  val testNotification: String,
  val backupAndDataSection: String,
  val exportBackup: String,
  val importBackup: String,
  val resetProgramData: String,
  val resetConfirmTitle: String,
  val resetConfirmMessage: String
) {
  fun dayStatusLabel(status: DayStatus): String = when (status) {
    DayStatus.COMPLETED -> statusCompleted
    DayStatus.PLANNED -> statusPlanned
    DayStatus.REST -> statusRest
    DayStatus.MISSED -> statusMissed
    DayStatus.RESCHEDULED -> statusRescheduled
  }

  fun muscleLabel(m: MuscleCategory, lang: AppLanguage): String =
    if (lang == AppLanguage.ARABIC) {
      when (m) {
        MuscleCategory.CHEST -> "الصدر"
        MuscleCategory.BACK -> "الظهر"
        MuscleCategory.SHOULDERS -> "الأكتاف"
        MuscleCategory.BICEPS -> "البايسبس"
        MuscleCategory.TRICEPS -> "الترايسبس"
        MuscleCategory.FOREARMS -> "الساعدين"
        MuscleCategory.QUADRICEPS -> "الأفخاذ الأمامية"
        MuscleCategory.HAMSTRINGS -> "الأفخاذ الخلفية"
        MuscleCategory.GLUTES -> "الأرداف"
        MuscleCategory.CALVES -> "السمانة"
        MuscleCategory.CORE -> "الجذع والبطن"
        MuscleCategory.MOBILITY -> "المرونة"
        MuscleCategory.CALISTHENICS_SKILLS -> "مهارات الكاليسثينكس"
      }
    } else {
      when (m) {
        MuscleCategory.CHEST -> "Chest"
        MuscleCategory.BACK -> "Back"
        MuscleCategory.SHOULDERS -> "Shoulders"
        MuscleCategory.BICEPS -> "Biceps"
        MuscleCategory.TRICEPS -> "Triceps"
        MuscleCategory.FOREARMS -> "Forearms"
        MuscleCategory.QUADRICEPS -> "Quadriceps"
        MuscleCategory.HAMSTRINGS -> "Hamstrings"
        MuscleCategory.GLUTES -> "Glutes"
        MuscleCategory.CALVES -> "Calves"
        MuscleCategory.CORE -> "Core"
        MuscleCategory.MOBILITY -> "Mobility"
        MuscleCategory.CALISTHENICS_SKILLS -> "Calisthenics Skills"
      }
    }

  fun difficultyLabel(d: DifficultyLevel, lang: AppLanguage): String =
    if (lang == AppLanguage.ARABIC) {
      when (d) {
        DifficultyLevel.BEGINNER -> "مبتدئ"
        DifficultyLevel.INTERMEDIATE -> "متوسط"
        DifficultyLevel.ADVANCED -> "متقدم"
        DifficultyLevel.ELITE -> "نخبة"
      }
    } else {
      when (d) {
        DifficultyLevel.BEGINNER -> "Beginner"
        DifficultyLevel.INTERMEDIATE -> "Intermediate"
        DifficultyLevel.ADVANCED -> "Advanced"
        DifficultyLevel.ELITE -> "Elite"
      }
    }

  fun patternLabel(p: MovementPattern, lang: AppLanguage): String =
    if (lang == AppLanguage.ARABIC) {
      when (p) {
        MovementPattern.HORIZONTAL_PUSH -> "دفع أفقي"
        MovementPattern.VERTICAL_PUSH -> "دفع عمودي"
        MovementPattern.HORIZONTAL_PULL -> "سحب أفقي"
        MovementPattern.VERTICAL_PULL -> "سحب عمودي"
        MovementPattern.SQUAT -> "قرفصاء (سكوات)"
        MovementPattern.HINGE -> "مفصلة الورك"
        MovementPattern.CORE_STABILITY -> "ثبات الجذع"
        MovementPattern.STATIC_HOLD -> "ثبات حركي"
        MovementPattern.MOBILITY_FLOW -> "مرونة وحركة"
        MovementPattern.ISOLATION -> "عزل"
      }
    } else {
      when (p) {
        MovementPattern.HORIZONTAL_PUSH -> "Horizontal Push"
        MovementPattern.VERTICAL_PUSH -> "Vertical Push"
        MovementPattern.HORIZONTAL_PULL -> "Horizontal Pull"
        MovementPattern.VERTICAL_PULL -> "Vertical Pull"
        MovementPattern.SQUAT -> "Squat"
        MovementPattern.HINGE -> "Hinge"
        MovementPattern.CORE_STABILITY -> "Core Stability"
        MovementPattern.STATIC_HOLD -> "Static Hold"
        MovementPattern.MOBILITY_FLOW -> "Mobility"
        MovementPattern.ISOLATION -> "Isolation"
      }
    }

  fun exerciseTypeLabel(t: ExerciseType, lang: AppLanguage): String =
    if (lang == AppLanguage.ARABIC) {
      when (t) {
        ExerciseType.REPS -> "تكرارات"
        ExerciseType.DURATION -> "ثبات زمني"
        ExerciseType.ASSISTED -> "بمساعدة"
      }
    } else {
      when (t) {
        ExerciseType.REPS -> "Reps"
        ExerciseType.DURATION -> "Timed Hold"
        ExerciseType.ASSISTED -> "Assisted"
      }
    }

  fun sectionLabel(s: WorkoutSectionType, lang: AppLanguage): String =
    if (lang == AppLanguage.ARABIC) {
      when (s) {
        WorkoutSectionType.WARMUP -> "الإحماء"
        WorkoutSectionType.MAIN -> "التمرين الأساسي"
        WorkoutSectionType.COOLDOWN -> "التهدئة والإطالة"
      }
    } else {
      when (s) {
        WorkoutSectionType.WARMUP -> "Warm-up"
        WorkoutSectionType.MAIN -> "Main Workout"
        WorkoutSectionType.COOLDOWN -> "Cooldown"
      }
    }

  fun slotTypeLabel(s: ScheduleSlotType, lang: AppLanguage): String =
    if (lang == AppLanguage.ARABIC) {
      when (s) {
        ScheduleSlotType.WORKOUT -> "تمرين"
        ScheduleSlotType.REST -> "راحة"
        ScheduleSlotType.OPTIONAL_REPLACEMENT -> "يوم تعويضي اختياري"
      }
    } else {
      when (s) {
        ScheduleSlotType.WORKOUT -> "Workout"
        ScheduleSlotType.REST -> "Rest"
        ScheduleSlotType.OPTIONAL_REPLACEMENT -> "Optional Replacement"
      }
    }

  fun experienceLabel(e: ExperienceLevel, lang: AppLanguage): String =
    if (lang == AppLanguage.ARABIC) {
      when (e) {
        ExperienceLevel.BEGINNER -> "مبتدئ"
        ExperienceLevel.INTERMEDIATE -> "متوسط"
        ExperienceLevel.ADVANCED -> "متقدم"
      }
    } else {
      when (e) {
        ExperienceLevel.BEGINNER -> "Beginner"
        ExperienceLevel.INTERMEDIATE -> "Intermediate"
        ExperienceLevel.ADVANCED -> "Advanced"
      }
    }
}

val ArabicStrings = AppStrings(
  appName = "Calisthenics OS",
  navDashboard = "الرئيسية",
  navTraining = "التدريب",
  navExercises = "التمارين",
  navProgress = "التقدم",
  navSkills = "المهارات",
  navSettings = "الإعدادات",
  save = "حفظ",
  cancel = "إلغاء",
  delete = "حذف",
  edit = "تعديل",
  add = "إضافة",
  close = "إغلاق",
  confirm = "تأكيد",
  done = "تم",
  search = "بحث",
  all = "الكل",
  reset = "إعادة ضبط",
  notes = "ملاحظات",
  optional = "اختياري",
  back = "رجوع",
  next = "التالي",
  skip = "تخطي",
  onboardingTitle = "نظام التدريب الشخصي للكاليسثينكس",
  onboardingSubtitle = "نظام مرن يتكيف مع برنامجك، يحفظ سجلك التاريخي، ويعمل بالكامل بدون إنترنت.",
  chooseLanguage = "اختر اللغة",
  trainingExperienceLabel = "مستوى الخبرة التدريبية",
  selectEquipmentLabel = "الأدوات المتوفرة لديك",
  preferredDaysLabel = "أيام التدريب المفضلة",
  preferredTimeLabel = "وقت التذكير المفضل (الافتراضي ١٣:٠٠–١٥:٠٠)",
  initialProgramNotice = "تم تجهيز برنامج أساسيات قابل للتعديل بالكامل (Upper A / Lower A / Upper B / Lower B) يمكنك تغييره في أي وقت.",
  startUsingApp = "ابدأ التدريب",
  activeProgramLabel = "البرنامج النشط",
  todayActivityLabel = "نشاط اليوم",
  startWorkout = "ابدأ التمرين",
  resumeWorkout = "استكمال التمرين غير المكتمل",
  restDayTitle = "يوم راحة واستشفاء",
  restDaySubtitle = "استثمر اليوم في الراحة أو الإطالة الخفيفة دون إجهاد.",
  optionalDaySubtitle = "يوم تعويضي اختياري — يمكنك تعويض جلسة فائتة أو أخذ راحة.",
  weeklyOverview = "نظرة الأسبوع",
  completedThisWeek = "تمارين هذا الأسبوع",
  totalTrainingDays = "إجمالي أيام التدريب",
  weeklyConsistency = "الالتزام الأسبوعي",
  upcomingWorkout = "التمرين القادم",
  recentActivity = "النشاط الأخير",
  noRecentActivity = "لا توجد جلسات مكتملة بعد. ابدأ أول تمرين لتسجيل أدائك الحقيقي.",
  quickHistory = "سجل التمارين",
  dailyRecoveryCheckIn = "تقييم التعافي اليومي",
  logUnscheduledWorkout = "تسجيل تمرين غير مجدول",
  statusCompleted = "مكتمل",
  statusPlanned = "مخطط",
  statusRest = "راحة",
  statusMissed = "فائت",
  statusRescheduled = "معاد جدولته",
  tabPrograms = "البرامج",
  tabSchedule = "الجدول",
  tabWorkouts = "الحصص",
  tabHistory = "السجل",
  createProgram = "برنامج جديد",
  programName = "اسم البرنامج",
  programDescription = "وصف البرنامج",
  trainingFocus = "التركيز التدريبي",
  activateProgram = "تفعيل البرنامج",
  activeBadge = "نشط",
  versionHistory = "سجل إصدارات البرنامج",
  versionPrefix = "الإصدار",
  createWorkout = "حصة جديدة",
  duplicateWorkout = "نسخ الحصة",
  renameWorkout = "إعادة تسمية",
  addExercise = "إضافة تمرين",
  replaceExercise = "استبدال",
  setsLabel = "المجموعات",
  repsRangeLabel = "نطاق التكرارات",
  durationSecLabel = "المدة (ث)",
  restSecLabel = "الراحة (ث)",
  assistedLabel = "بمساعدة",
  weeklyTemplateTitle = "القالب الأسبوعي القابل للتعديل",
  monthlyCalendarTitle = "التقويم الشهري والجدولة",
  rescheduleAction = "إعادة جدولة ليوم آخر",
  markRestDay = "تعيين كيوم راحة",
  addOneTimeWorkout = "إضافة تمرين لهذا اليوم",
  clearException = "إلغاء الاستثناء",
  historySearchHint = "ابحث باسم التمرين أو الحصة...",
  filterDaily = "يومي",
  filterWeekly = "أسبوعي",
  filterMonthly = "شهري",
  correctSessionTitle = "تصحيح سجل الجلسة (مع حفظ التاريخ الأصلي)",
  correctionReasonLabel = "سبب التصحيح",
  correctedBadge = "تم تصحيحه",
  noSessionsYet = "لا يوجد سجل جلسات في هذا النطاق.",
  exerciseSearchHint = "ابحث عن تمرين بالعربية أو الإنجليزية...",
  myEquipmentOnly = "أدواتي المتاحة فقط",
  favoritesOnly = "المفضلة",
  showHidden = "إظهار المخفية",
  createCustomExercise = "تمرين مخصص",
  equipmentProfileTitle = "ملف الأدوات المتوفرة",
  addCustomEquipment = "إضافة أداة مخصصة",
  instructionsTitle = "طريقة التنفيذ الصحيحة",
  commonMistakesTitle = "الأخطاء الشائعة",
  safetyNotesTitle = "ملاحظات السلامة",
  variationsTitle = "التدرجات والبدائل",
  easierLabel = "أسهل",
  harderLabel = "أصعب",
  alternativesLabel = "بدائل",
  personalNotesLabel = "ملاحظاتي الشخصية",
  addToWorkout = "أضف إلى حصة",
  liveSessionTitle = "جلسة التدريب المباشرة",
  startedAt = "بدأت الساعة",
  previousPerformance = "الأداء السابق",
  currentSet = "المجموعة الحالية",
  targetLabel = "الهدف",
  actualRepsLabel = "التكرارات الفعلية",
  actualSecondsLabel = "الثواني الفعلية",
  logSetButton = "تسجيل المجموعة",
  addExtraSet = "مجموعة إضافية",
  skipExercise = "تخطي التمرين",
  unskipExercise = "إلغاء التخطي",
  difficultyRatingLabel = "مستوى الصعوبة (١–٥)",
  restTimerTitle = "مؤقت الراحة",
  pauseTimer = "إيقاف مؤقت",
  resumeTimer = "استئناف",
  resetTimer = "تصفير",
  pauseSession = "إيقاف الجلسة مؤقتاً",
  resumeSession = "استئناف الجلسة",
  finishSession = "إنهاء وحفظ الجلسة",
  cancelSession = "إلغاء الجلسة",
  cancelSessionConfirmTitle = "إلغاء الجلسة غير المكتملة؟",
  cancelSessionConfirmMsg = "سيتم حذف بيانات هذه الجلسة الحالية غير المحفوظة نهائياً.",
  sessionSummaryTitle = "ملخص إتمام الجلسة",
  durationLabel = "المدة",
  exercisesCompletedLabel = "تمارين مكتملة",
  setsCompletedLabel = "مجموعات مكتملة",
  totalRepsLabel = "إجمالي التكرارات",
  skippedExercisesLabel = "تمارين تم تخطيها",
  consistencySection = "الالتزام والاستمرارية",
  trainingDaysMonth = "أيام التدريب هذا الشهر",
  monthlyConsistency = "الالتزام الشهري",
  restDaysLabel = "أيام الراحة",
  missedSessionsLabel = "حصص فائتة",
  exerciseAnalyticsSection = "تحليلات التمارين والأداء",
  progressionAssistantTitle = "مساعد التدرج الذكي (اختياري)",
  progressionDisclaimer = "توصيات اختيارية مبنية على سجلاتك فقط. لا يتم تعديل برنامجك تلقائياً.",
  recoverySectionTitle = "جاهزية الجسم والتعافي اليومي",
  sleepQuality = "جودة النوم",
  energyLevel = "مستوى الطاقة",
  generalFatigue = "الإجهاد العام",
  recoveryFeeling = "الشعور بالتعافي",
  discomfortToggle = "هل تشعر بألم أو انزعاج غير معتاد؟",
  discomfortAreaLabel = "موضع الانزعاج",
  painSafetyWarning = "تنبيه سلامة: إذا كنت تشعر بألم أو انزعاج غير معتاد، يُنصح بالتوقف عن الحركة المسببة له واستشارة مختص عند الحاجة. لا تتدرب عبر الألم.",
  saveCheckIn = "حفظ تقييم اليوم",
  skillsTitle = "تطوير مهارات الكاليسثينكس",
  createSkill = "إضافة مهارة",
  addStage = "إضافة مرحلة",
  currentStageLabel = "المرحلة الحالية",
  nextSuggestedStage = "المرحلة المقترحة التالية (للاطلاع)",
  personalGoalLabel = "الهدف الشخصي",
  completionCriteriaLabel = "معايير الإتقان الشخصية",
  logPractice = "تسجيل تدريب مهارة",
  skillDisclaimer = "أنت من يحدد انتقالك للمرحلة التالية بناءً على معاييرك وجودة أدائك.",
  appearanceAndLanguage = "المظهر واللغة",
  languageLabel = "اللغة",
  layoutDirectionLabel = "اتجاه الواجهة",
  themeLabel = "السمة",
  metricUnitsLabel = "الوحدات المترية",
  trainingPreferences = "تفضيلات التدريب",
  defaultRestLabel = "مدة الراحة الافتراضية",
  weekStartDayLabel = "بداية الأسبوع",
  soundFeedbackLabel = "صوت مؤقت الراحة",
  vibrationFeedbackLabel = "اهتزاز مؤقت الراحة",
  notificationsSection = "التنبيهات والتذكيرات المحلية",
  enableReminders = "تفعيل تذكيرات التدريب",
  preSessionReminderLabel = "تنبيه قبل الحصة",
  testNotification = "إرسال إشعار تجريبي",
  backupAndDataSection = "سلامة البيانات والنسخ الاحتياطي",
  exportBackup = "تصدير نسخة احتياطية (JSON)",
  importBackup = "استعادة نسخة احتياطية (JSON)",
  resetProgramData = "إعادة ضبط البيانات الافتراضية",
  resetConfirmTitle = "تأكيد إعادة الضبط",
  resetConfirmMessage = "سيتم مسح السجل التاريخي وإعادة البيانات الأولية. يُنصح بتصدير نسخة احتياطية أولاً."
)

val EnglishStrings = AppStrings(
  appName = "Calisthenics OS",
  navDashboard = "Dashboard",
  navTraining = "Training",
  navExercises = "Exercises",
  navProgress = "Progress",
  navSkills = "Skills",
  navSettings = "Settings",
  save = "Save",
  cancel = "Cancel",
  delete = "Delete",
  edit = "Edit",
  add = "Add",
  close = "Close",
  confirm = "Confirm",
  done = "Done",
  search = "Search",
  all = "All",
  reset = "Reset",
  notes = "Notes",
  optional = "Optional",
  back = "Back",
  next = "Next",
  skip = "Skip",
  onboardingTitle = "Adaptive Personal Calisthenics OS",
  onboardingSubtitle = "A training system that adapts to your evolving schedule, protects your history, and works 100% offline.",
  chooseLanguage = "Choose Language",
  trainingExperienceLabel = "Training Experience",
  selectEquipmentLabel = "Available Equipment",
  preferredDaysLabel = "Preferred Training Days",
  preferredTimeLabel = "Preferred Reminder Time (Default 13:00–15:00)",
  initialProgramNotice = "An editable Foundations program (Upper A / Lower A / Upper B / Lower B) is preloaded and can be changed anytime.",
  startUsingApp = "Start Training",
  activeProgramLabel = "Active Program",
  todayActivityLabel = "Today's Schedule",
  startWorkout = "Start Workout",
  resumeWorkout = "Resume Unfinished Session",
  restDayTitle = "Rest & Recovery Day",
  restDaySubtitle = "Prioritize recovery, sleep, or light joint mobility today.",
  optionalDaySubtitle = "Optional replacement day — use it to make up a missed session or rest.",
  weeklyOverview = "Weekly Overview",
  completedThisWeek = "Workouts This Week",
  totalTrainingDays = "Total Training Days",
  weeklyConsistency = "Weekly Consistency",
  upcomingWorkout = "Upcoming Workout",
  recentActivity = "Recent Activity",
  noRecentActivity = "No completed sessions yet. Finish your first workout to start tracking real data.",
  quickHistory = "Workout History",
  dailyRecoveryCheckIn = "Daily Recovery Check-in",
  logUnscheduledWorkout = "Log Unscheduled Workout",
  statusCompleted = "Completed",
  statusPlanned = "Planned",
  statusRest = "Rest",
  statusMissed = "Missed",
  statusRescheduled = "Rescheduled",
  tabPrograms = "Programs",
  tabSchedule = "Schedule",
  tabWorkouts = "Workouts",
  tabHistory = "History",
  createProgram = "New Program",
  programName = "Program Name",
  programDescription = "Description",
  trainingFocus = "Training Focus",
  activateProgram = "Set Active",
  activeBadge = "Active",
  versionHistory = "Program Version History",
  versionPrefix = "Version",
  createWorkout = "New Workout",
  duplicateWorkout = "Duplicate",
  renameWorkout = "Rename",
  addExercise = "Add Exercise",
  replaceExercise = "Replace",
  setsLabel = "Sets",
  repsRangeLabel = "Target Reps",
  durationSecLabel = "Hold (sec)",
  restSecLabel = "Rest (sec)",
  assistedLabel = "Assisted",
  weeklyTemplateTitle = "Editable Weekly Schedule",
  monthlyCalendarTitle = "Monthly Calendar & Exceptions",
  rescheduleAction = "Reschedule to Another Date",
  markRestDay = "Set as Rest Day",
  addOneTimeWorkout = "Schedule Workout on Date",
  clearException = "Clear Date Override",
  historySearchHint = "Search by exercise or workout name...",
  filterDaily = "Daily",
  filterWeekly = "Weekly",
  filterMonthly = "Monthly",
  correctSessionTitle = "Correct Logged Session (Preserves Original Date)",
  correctionReasonLabel = "Correction Reason",
  correctedBadge = "Corrected",
  noSessionsYet = "No workout sessions recorded in this period.",
  exerciseSearchHint = "Search exercises in English or Arabic...",
  myEquipmentOnly = "My Equipment Only",
  favoritesOnly = "Favorites",
  showHidden = "Show Hidden",
  createCustomExercise = "Custom Exercise",
  equipmentProfileTitle = "Equipment Profile",
  addCustomEquipment = "Add Custom Equipment",
  instructionsTitle = "Form Instructions",
  commonMistakesTitle = "Common Mistakes",
  safetyNotesTitle = "Safety Notes",
  variationsTitle = "Variations & Alternatives",
  easierLabel = "Easier",
  harderLabel = "Harder",
  alternativesLabel = "Alternatives",
  personalNotesLabel = "Personal Notes",
  addToWorkout = "Add to Workout",
  liveSessionTitle = "Live Workout Engine",
  startedAt = "Started",
  previousPerformance = "Previous",
  currentSet = "Current Set",
  targetLabel = "Target",
  actualRepsLabel = "Actual Reps",
  actualSecondsLabel = "Actual Seconds",
  logSetButton = "Log Set",
  addExtraSet = "Extra Set",
  skipExercise = "Skip Exercise",
  unskipExercise = "Resume Exercise",
  difficultyRatingLabel = "Difficulty (1–5)",
  restTimerTitle = "Rest Timer",
  pauseTimer = "Pause",
  resumeTimer = "Resume",
  resetTimer = "Reset",
  pauseSession = "Pause Session",
  resumeSession = "Resume Session",
  finishSession = "Finish & Save Session",
  cancelSession = "Cancel Session",
  cancelSessionConfirmTitle = "Cancel Unfinished Workout?",
  cancelSessionConfirmMsg = "This will permanently discard this unfinished workout session.",
  sessionSummaryTitle = "Session Completed",
  durationLabel = "Duration",
  exercisesCompletedLabel = "Exercises Done",
  setsCompletedLabel = "Sets Logged",
  totalRepsLabel = "Total Reps",
  skippedExercisesLabel = "Skipped",
  consistencySection = "Consistency Metrics",
  trainingDaysMonth = "Training Days This Month",
  monthlyConsistency = "Monthly Consistency",
  restDaysLabel = "Rest Days",
  missedSessionsLabel = "Missed Sessions",
  exerciseAnalyticsSection = "Exercise Performance Analytics",
  progressionAssistantTitle = "Rule-Based Progression Assistant",
  progressionDisclaimer = "Optional insights based strictly on your logs. Your program is never modified automatically.",
  recoverySectionTitle = "Recovery & Training Readiness",
  sleepQuality = "Sleep Quality",
  energyLevel = "Energy Level",
  generalFatigue = "General Fatigue",
  recoveryFeeling = "Recovery Feeling",
  discomfortToggle = "Unusual pain or discomfort?",
  discomfortAreaLabel = "Discomfort Area",
  painSafetyWarning = "Safety Notice: If you feel unusual pain or discomfort, stop the irritating movement and seek qualified professional guidance when appropriate. Never train through pain.",
  saveCheckIn = "Save Today's Check-in",
  skillsTitle = "Skill Progression System",
  createSkill = "New Skill",
  addStage = "Add Stage",
  currentStageLabel = "Current Stage",
  nextSuggestedStage = "Next Suggested Stage (Reference)",
  personalGoalLabel = "Personal Goal",
  completionCriteriaLabel = "User Completion Criteria",
  logPractice = "Log Practice Session",
  skillDisclaimer = "The app never auto-promotes you; you decide when your mastery criteria are met.",
  appearanceAndLanguage = "Language & Appearance",
  languageLabel = "Language",
  layoutDirectionLabel = "Layout Direction",
  themeLabel = "Theme",
  metricUnitsLabel = "Metric Units",
  trainingPreferences = "Training Preferences",
  defaultRestLabel = "Default Rest Duration",
  weekStartDayLabel = "Week Starts On",
  soundFeedbackLabel = "Rest Timer Sound",
  vibrationFeedbackLabel = "Rest Timer Vibration",
  notificationsSection = "Local Notifications",
  enableReminders = "Enable Training Reminders",
  preSessionReminderLabel = "Pre-Session Reminder",
  testNotification = "Send Test Notification",
  backupAndDataSection = "Data Integrity & Backup",
  exportBackup = "Export Backup (JSON)",
  importBackup = "Import & Restore (JSON)",
  resetProgramData = "Reset to Initial Data",
  resetConfirmTitle = "Confirm Data Reset",
  resetConfirmMessage = "This erases workout history and restores default templates. Export a JSON backup first."
)

fun stringsFor(language: AppLanguage): AppStrings =
  if (language == AppLanguage.ARABIC) ArabicStrings else EnglishStrings

val LocalStrings = compositionLocalOf { ArabicStrings }
val LocalAppLanguage = compositionLocalOf { AppLanguage.ARABIC }
