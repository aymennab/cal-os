package com.example.domain.model

enum class AppLanguage(val code: String) {
  ARABIC("ar"),
  ENGLISH("en");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: ARABIC
  }
}

enum class LayoutDirectionMode {
  AUTO,
  RTL,
  LTR
}

enum class ThemeMode {
  DARK,
  LIGHT,
  SYSTEM
}

enum class ExperienceLevel {
  BEGINNER,
  INTERMEDIATE,
  ADVANCED
}

enum class MuscleCategory {
  CHEST,
  BACK,
  SHOULDERS,
  BICEPS,
  TRICEPS,
  FOREARMS,
  QUADRICEPS,
  HAMSTRINGS,
  GLUTES,
  CALVES,
  CORE,
  MOBILITY,
  CALISTHENICS_SKILLS
}

enum class DifficultyLevel {
  BEGINNER,
  INTERMEDIATE,
  ADVANCED,
  ELITE
}

enum class MovementPattern {
  HORIZONTAL_PUSH,
  VERTICAL_PUSH,
  HORIZONTAL_PULL,
  VERTICAL_PULL,
  SQUAT,
  HINGE,
  CORE_STABILITY,
  STATIC_HOLD,
  MOBILITY_FLOW,
  ISOLATION
}

enum class ExerciseType {
  REPS,
  DURATION,
  ASSISTED
}

enum class WorkoutSectionType {
  WARMUP,
  MAIN,
  COOLDOWN
}

enum class ScheduleSlotType {
  WORKOUT,
  REST,
  OPTIONAL_REPLACEMENT
}

enum class ScheduleExceptionType {
  RESCHEDULED_FROM,
  RESCHEDULED_TO,
  REST_OVERRIDE,
  EXTRA_WORKOUT
}

enum class SessionStatus {
  IN_PROGRESS,
  PAUSED,
  COMPLETED,
  CANCELLED
}

enum class SessionExerciseStatus {
  PENDING,
  COMPLETED,
  SKIPPED
}

enum class DayStatus {
  COMPLETED,
  PLANNED,
  REST,
  MISSED,
  RESCHEDULED
}

enum class AnalyticsRange {
  LAST_7_DAYS,
  LAST_30_DAYS,
  LAST_90_DAYS,
  LAST_6_MONTHS,
  ALL_TIME,
  CUSTOM
}

enum class AppDayOfWeek(val isoValue: Int) {
  MONDAY(1),
  TUESDAY(2),
  WEDNESDAY(3),
  THURSDAY(4),
  FRIDAY(5),
  SATURDAY(6),
  SUNDAY(7);

  companion object {
    fun fromIso(iso: Int): AppDayOfWeek =
      entries.firstOrNull { it.isoValue == iso } ?: SUNDAY
  }
}

enum class VariationType {
  EASIER,
  HARDER,
  ALTERNATIVE,
  ASSISTED
}
