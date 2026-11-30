package com.example.domain.analytics

import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.RecoveryCheckInEntity
import com.example.data.local.entity.ScheduleExceptionEntity
import com.example.data.local.entity.SessionExerciseRecordEntity
import com.example.data.local.entity.SetRecordEntity
import com.example.data.local.entity.TrainingProgramEntity
import com.example.data.local.entity.WeeklyScheduleSlotEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutTemplateEntity
import com.example.domain.model.AnalyticsRange
import com.example.domain.model.AppDayOfWeek
import com.example.domain.model.AppLanguage
import com.example.domain.model.ConsistencyAnalytics
import com.example.domain.model.DayOverview
import com.example.domain.model.DayStatus
import com.example.domain.model.ExerciseAnalyticsSummary
import com.example.domain.model.ExercisePerformancePoint
import com.example.domain.model.FrequencyBucket
import com.example.domain.model.ProgressionInsightType
import com.example.domain.model.ProgressionSuggestion
import com.example.domain.model.RecoveryTrendPoint
import com.example.domain.model.ScheduleExceptionType
import com.example.domain.model.ScheduleSlotType
import com.example.domain.model.SessionExerciseStatus
import com.example.domain.model.SessionStatus
import com.example.domain.util.DateUtil

object AnalyticsEngine {

  fun resolveDayOverview(
    epochDay: Long,
    todayEpochDay: Long,
    activeProgram: TrainingProgramEntity?,
    slots: List<WeeklyScheduleSlotEntity>,
    exceptions: List<ScheduleExceptionEntity>,
    workoutsById: Map<String, WorkoutTemplateEntity>,
    completedSessions: List<WorkoutSessionEntity>,
    language: AppLanguage = AppLanguage.ENGLISH
  ): DayOverview {
    val dow = DateUtil.dayOfWeekFromEpochDay(epochDay)
    val completedOnDay = completedSessions.firstOrNull {
      it.dateEpochDay == epochDay && it.status == SessionStatus.COMPLETED.name
    }
    if (completedOnDay != null) {
      return DayOverview(
        epochDay = epochDay,
        dayOfWeek = dow,
        status = DayStatus.COMPLETED,
        workoutName = completedOnDay.workoutName,
        workoutTemplateId = completedOnDay.workoutTemplateId,
        completedSessionId = completedOnDay.id
      )
    }

    val dayExceptions = exceptions.filter { it.dateEpochDay == epochDay }
    val rescheduledToOrExtra = dayExceptions.firstOrNull {
      it.exceptionType == ScheduleExceptionType.RESCHEDULED_TO.name ||
        it.exceptionType == ScheduleExceptionType.EXTRA_WORKOUT.name
    }
    if (rescheduledToOrExtra != null) {
      val template = rescheduledToOrExtra.workoutTemplateId?.let { workoutsById[it] }
      val note = rescheduledToOrExtra.linkedDateEpochDay?.let { srcDay ->
        val dateLabel = DateUtil.formatShortDate(srcDay, language)
        if (language == AppLanguage.ARABIC) "منقول من $dateLabel" else "Moved from $dateLabel"
      } ?: rescheduledToOrExtra.notes.takeIf { it.isNotBlank() }

      val status = if (epochDay < todayEpochDay) DayStatus.MISSED else DayStatus.RESCHEDULED
      return DayOverview(
        epochDay = epochDay,
        dayOfWeek = dow,
        status = status,
        workoutName = template?.name ?: rescheduledToOrExtra.notes.ifBlank { null },
        workoutTemplateId = rescheduledToOrExtra.workoutTemplateId,
        rescheduledNote = note
      )
    }

    val movedAway = dayExceptions.firstOrNull {
      it.exceptionType == ScheduleExceptionType.RESCHEDULED_FROM.name
    }
    if (movedAway != null) {
      val note = movedAway.linkedDateEpochDay?.let { dstDay ->
        val dateLabel = DateUtil.formatShortDate(dstDay, language)
        if (language == AppLanguage.ARABIC) "تمت إعادة جدولته إلى $dateLabel" else "Rescheduled to $dateLabel"
      }
      return DayOverview(
        epochDay = epochDay,
        dayOfWeek = dow,
        status = DayStatus.RESCHEDULED,
        workoutName = null,
        workoutTemplateId = null,
        rescheduledNote = note
      )
    }

    val restOverride = dayExceptions.firstOrNull {
      it.exceptionType == ScheduleExceptionType.REST_OVERRIDE.name
    }
    if (restOverride != null) {
      return DayOverview(
        epochDay = epochDay,
        dayOfWeek = dow,
        status = DayStatus.REST,
        rescheduledNote = restOverride.notes.takeIf { it.isNotBlank() }
      )
    }

    val slot = slots.firstOrNull { it.dayOfWeekIso == dow.isoValue }
    if (slot == null || activeProgram == null || epochDay < activeProgram.startDateEpochDay) {
      return DayOverview(epochDay = epochDay, dayOfWeek = dow, status = DayStatus.REST)
    }

    return when (runCatching { ScheduleSlotType.valueOf(slot.slotType) }.getOrDefault(ScheduleSlotType.REST)) {
      ScheduleSlotType.REST -> DayOverview(
        epochDay = epochDay,
        dayOfWeek = dow,
        status = DayStatus.REST
      )
      ScheduleSlotType.OPTIONAL_REPLACEMENT -> DayOverview(
        epochDay = epochDay,
        dayOfWeek = dow,
        status = DayStatus.REST,
        isOptionalDay = true
      )
      ScheduleSlotType.WORKOUT -> {
        val template = slot.workoutTemplateId?.let { workoutsById[it] }
        val status = if (epochDay < todayEpochDay) DayStatus.MISSED else DayStatus.PLANNED
        DayOverview(
          epochDay = epochDay,
          dayOfWeek = dow,
          status = status,
          workoutName = template?.name,
          workoutTemplateId = slot.workoutTemplateId
        )
      }
    }
  }

  fun dateBoundsForRange(
    range: AnalyticsRange,
    todayEpochDay: Long,
    customStartEpochDay: Long?,
    customEndEpochDay: Long?,
    sessions: List<WorkoutSessionEntity>
  ): Pair<Long, Long> {
    return when (range) {
      AnalyticsRange.LAST_7_DAYS -> (todayEpochDay - 6) to todayEpochDay
      AnalyticsRange.LAST_30_DAYS -> (todayEpochDay - 29) to todayEpochDay
      AnalyticsRange.LAST_90_DAYS -> (todayEpochDay - 89) to todayEpochDay
      AnalyticsRange.LAST_6_MONTHS -> (todayEpochDay - 179) to todayEpochDay
      AnalyticsRange.ALL_TIME -> {
        val earliest = sessions.minOfOrNull { it.dateEpochDay } ?: (todayEpochDay - 29)
        minOf(earliest, todayEpochDay) to todayEpochDay
      }
      AnalyticsRange.CUSTOM -> {
        val start = customStartEpochDay ?: (todayEpochDay - 29)
        val end = customEndEpochDay ?: todayEpochDay
        minOf(start, end) to maxOf(start, end)
      }
    }
  }

  fun computeConsistencyAnalytics(
    startEpochDay: Long,
    endEpochDay: Long,
    todayEpochDay: Long,
    weekStartDay: AppDayOfWeek,
    activeProgram: TrainingProgramEntity?,
    slots: List<WeeklyScheduleSlotEntity>,
    exceptions: List<ScheduleExceptionEntity>,
    workoutsById: Map<String, WorkoutTemplateEntity>,
    allSessions: List<WorkoutSessionEntity>,
    language: AppLanguage
  ): ConsistencyAnalytics {
    val completedSessions = allSessions.filter { it.status == SessionStatus.COMPLETED.name }
    val rangedCompleted = completedSessions.filter { it.dateEpochDay in startEpochDay..endEpochDay }

    val totalCompletedDays = rangedCompleted.map { it.dateEpochDay }.distinct().size
    val totalCompletedWorkouts = rangedCompleted.size

    val currentWeekStart = DateUtil.startOfWeekEpochDay(todayEpochDay, weekStartDay)
    val currentWeekEnd = currentWeekStart + 6
    val weekDays = (currentWeekStart..currentWeekEnd).map {
      resolveDayOverview(it, todayEpochDay, activeProgram, slots, exceptions, workoutsById, completedSessions, language)
    }
    val trainingDaysThisWeek = weekDays.count { it.status == DayStatus.COMPLETED }
    val scheduledThisWeek = weekDays.count {
      it.status == DayStatus.COMPLETED || it.status == DayStatus.PLANNED ||
        it.status == DayStatus.MISSED || (it.status == DayStatus.RESCHEDULED && it.workoutTemplateId != null)
    }
    val weeklyConsistencyPercent = if (scheduledThisWeek == 0) {
      if (trainingDaysThisWeek > 0) 100 else 0
    } else {
      ((trainingDaysThisWeek * 100f) / scheduledThisWeek).toInt().coerceIn(0, 100)
    }

    val todayDate = DateUtil.fromEpochDay(todayEpochDay)
    val monthStart = DateUtil.toEpochDay(todayDate.year, todayDate.month, 1)
    val monthDaysCount = DateUtil.daysInMonth(todayDate.year, todayDate.month)
    val monthEnd = monthStart + monthDaysCount - 1
    val monthOverviews = (monthStart..monthEnd).map {
      resolveDayOverview(it, todayEpochDay, activeProgram, slots, exceptions, workoutsById, completedSessions, language)
    }
    val trainingDaysThisMonth = monthOverviews.count { it.status == DayStatus.COMPLETED }
    val elapsedScheduledInMonth = monthOverviews.count {
      it.epochDay <= todayEpochDay && (
        it.status == DayStatus.COMPLETED || it.status == DayStatus.MISSED ||
          it.status == DayStatus.PLANNED || (it.status == DayStatus.RESCHEDULED && it.workoutTemplateId != null)
        )
    }
    val monthlyConsistencyPercent = if (elapsedScheduledInMonth == 0) {
      if (trainingDaysThisMonth > 0) 100 else 0
    } else {
      ((trainingDaysThisMonth * 100f) / elapsedScheduledInMonth).toInt().coerceIn(0, 100)
    }

    val rangeOverviews = (startEpochDay..endEpochDay).map {
      resolveDayOverview(it, todayEpochDay, activeProgram, slots, exceptions, workoutsById, completedSessions, language)
    }
    val restDaysCount = rangeOverviews.count { it.status == DayStatus.REST }
    val missedCount = rangeOverviews.count { it.status == DayStatus.MISSED }

    val totalDays = (endEpochDay - startEpochDay + 1).toInt().coerceAtLeast(1)
    val bucketSize = when {
      totalDays <= 10 -> 1
      totalDays <= 45 -> 7
      else -> 30
    }
    val buckets = mutableListOf<FrequencyBucket>()
    var cursor = startEpochDay
    while (cursor <= endEpochDay) {
      val bucketEnd = minOf(cursor + bucketSize - 1, endEpochDay)
      val slice = rangeOverviews.filter { it.epochDay in cursor..bucketEnd }
      val completed = slice.count { it.status == DayStatus.COMPLETED }
      val scheduled = slice.count {
        it.status == DayStatus.COMPLETED || it.status == DayStatus.MISSED ||
          it.status == DayStatus.PLANNED || (it.status == DayStatus.RESCHEDULED && it.workoutTemplateId != null)
      }
      val label = if (bucketSize == 1) {
        DateUtil.dayOfWeekName(DateUtil.dayOfWeekFromEpochDay(cursor), language, short = true)
      } else {
        DateUtil.formatShortDate(cursor, language)
      }
      buckets.add(FrequencyBucket(label = label, completedWorkouts = completed, scheduledWorkouts = scheduled))
      cursor += bucketSize
    }

    return ConsistencyAnalytics(
      totalCompletedDays = totalCompletedDays,
      totalCompletedWorkouts = totalCompletedWorkouts,
      trainingDaysThisWeek = trainingDaysThisWeek,
      trainingDaysThisMonth = trainingDaysThisMonth,
      weeklyConsistencyPercent = weeklyConsistencyPercent,
      monthlyConsistencyPercent = monthlyConsistencyPercent,
      restDaysCount = restDaysCount,
      missedScheduledCount = missedCount,
      frequencyBuckets = buckets
    )
  }

  fun computeExerciseAnalytics(
    startEpochDay: Long,
    endEpochDay: Long,
    allSessions: List<WorkoutSessionEntity>,
    allExerciseRecords: List<SessionExerciseRecordEntity>,
    allSetRecords: List<SetRecordEntity>,
    exercisesById: Map<String, ExerciseEntity>
  ): List<ExerciseAnalyticsSummary> {
    val completedSessionsById = allSessions
      .filter { it.status == SessionStatus.COMPLETED.name && it.dateEpochDay in startEpochDay..endEpochDay }
      .associateBy { it.id }

    if (completedSessionsById.isEmpty()) return emptyList()

    val setsByRecordId = allSetRecords.groupBy { it.sessionExerciseRecordId }
    val groupedRecords = allExerciseRecords
      .filter { record ->
        record.sessionId in completedSessionsById &&
          record.status != SessionExerciseStatus.SKIPPED.name
      }
      .groupBy { it.originalExerciseId ?: it.exerciseNameSnapshot }

    return groupedRecords.mapNotNull { (key, records) ->
      val sorted = records.sortedBy { completedSessionsById[it.sessionId]?.dateEpochDay ?: 0L }
      val points = sorted.mapNotNull { rec ->
        val session = completedSessionsById[rec.sessionId] ?: return@mapNotNull null
        val completedSets = setsByRecordId[rec.id].orEmpty().filter { it.isCompleted }
        if (completedSets.isEmpty()) return@mapNotNull null

        val totalReps = completedSets.sumOf { it.actualReps }
        val totalDuration = completedSets.sumOf { it.actualDurationSec ?: 0 }
        val bestReps = completedSets.maxOfOrNull { it.actualReps } ?: 0
        val bestDuration = completedSets.maxOfOrNull { it.actualDurationSec ?: 0 } ?: 0
        val anyAssisted = rec.isAssisted || completedSets.any { it.isAssisted }
        val variationLabel = if (anyAssisted) "Assisted" else "Standard"

        ExercisePerformancePoint(
          dateEpochDay = session.dateEpochDay,
          totalReps = totalReps,
          totalDurationSec = totalDuration,
          setsCompleted = completedSets.size,
          bestSetReps = bestReps,
          bestSetDurationSec = bestDuration,
          isAssisted = anyAssisted,
          exerciseVariationLabel = variationLabel
        )
      }
      if (points.isEmpty()) return@mapNotNull null

      val latestRecord = sorted.last()
      val libraryMatch = latestRecord.originalExerciseId?.let { exercisesById[it] }
      val nameEn = libraryMatch?.nameEn ?: latestRecord.exerciseNameSnapshot
      val nameAr = libraryMatch?.nameAr ?: latestRecord.exerciseNameArSnapshot.ifBlank { nameEn }

      val unassistedPoints = points.filter { !it.isAssisted }
      val assistedPoints = points.filter { it.isAssisted }

      val (cmpEn, cmpAr) = buildComparisonText(points)

      ExerciseAnalyticsSummary(
        exerciseKey = key,
        exerciseNameEn = nameEn,
        exerciseNameAr = nameAr,
        totalHistoricalReps = points.sumOf { it.totalReps },
        totalSetsCompleted = points.sumOf { it.setsCompleted },
        totalDurationSec = points.sumOf { it.totalDurationSec },
        sessionCount = points.size,
        bestUnassistedRepsInSet = unassistedPoints.maxOfOrNull { it.bestSetReps }?.takeIf { it > 0 },
        bestAssistedRepsInSet = assistedPoints.maxOfOrNull { it.bestSetReps }?.takeIf { it > 0 },
        bestDurationInSetSec = points.maxOfOrNull { it.bestSetDurationSec }?.takeIf { it > 0 },
        points = points,
        latestComparisonTextEn = cmpEn,
        latestComparisonTextAr = cmpAr
      )
    }.sortedByDescending { it.sessionCount }
  }

  private fun buildComparisonText(points: List<ExercisePerformancePoint>): Pair<String?, String?> {
    if (points.size < 2) return null to null
    val prev = points[points.size - 2]
    val curr = points.last()
    if (prev.isAssisted != curr.isAssisted) {
      val en = "Variation changed (${prev.exerciseVariationLabel} -> ${curr.exerciseVariationLabel}); compare within same variation."
      val ar = "تغير نوع التمرين (${if (curr.isAssisted) "بمساعدة" else "بوزن الجسم الكامل"})؛ قارن ضمن نفس المستوى."
      return en to ar
    }
    return if (curr.totalDurationSec > 0 || prev.totalDurationSec > 0) {
      val diff = curr.totalDurationSec - prev.totalDurationSec
      when {
        diff > 0 -> "+${diff}s total hold vs previous session" to "+${diff} ثانية ثبات مقارنة بالجلسة السابقة"
        diff < 0 -> "${diff}s total hold vs previous session" to "${diff} ثانية ثبات مقارنة بالجلسة السابقة"
        else -> "Matched previous session duration (${curr.totalDurationSec}s)" to "مطابق لمدة الجلسة السابقة (${curr.totalDurationSec} ثانية)"
      }
    } else {
      val diff = curr.totalReps - prev.totalReps
      when {
        diff > 0 -> "+$diff reps vs previous session" to "+$diff تكرار مقارنة بالجلسة السابقة"
        diff < 0 -> "$diff reps vs previous session" to "$diff تكرار مقارنة بالجلسة السابقة"
        else -> "Matched previous session (${curr.totalReps} reps)" to "مطابق للجلسة السابقة (${curr.totalReps} تكرار)"
      }
    }
  }

  fun computeProgressionSuggestions(
    todayEpochDay: Long,
    allSessions: List<WorkoutSessionEntity>,
    allExerciseRecords: List<SessionExerciseRecordEntity>,
    allSetRecords: List<SetRecordEntity>,
    exercisesById: Map<String, ExerciseEntity>
  ): List<ProgressionSuggestion> {
    val completedSessionsById = allSessions
      .filter { it.status == SessionStatus.COMPLETED.name }
      .associateBy { it.id }
    if (completedSessionsById.isEmpty()) return emptyList()

    val setsByRecordId = allSetRecords.groupBy { it.sessionExerciseRecordId }
    val grouped = allExerciseRecords
      .filter { it.sessionId in completedSessionsById && it.status != SessionExerciseStatus.SKIPPED.name }
      .groupBy { it.originalExerciseId ?: it.exerciseNameSnapshot }

    val suggestions = mutableListOf<ProgressionSuggestion>()

    for ((_, records) in grouped) {
      val sorted = records.sortedBy { completedSessionsById[it.sessionId]?.dateEpochDay ?: 0L }
      val entries = sorted.mapNotNull { rec ->
        val session = completedSessionsById[rec.sessionId] ?: return@mapNotNull null
        val sets = setsByRecordId[rec.id].orEmpty().filter { it.isCompleted }
        if (sets.isEmpty()) return@mapNotNull null
        Triple(session.dateEpochDay, rec, sets)
      }
      if (entries.isEmpty()) continue

      val latest = entries.last()
      val libEx = latest.second.originalExerciseId?.let { exercisesById[it] }
      val nameEn = libEx?.nameEn ?: latest.second.exerciseNameSnapshot
      val nameAr = libEx?.nameAr ?: latest.second.exerciseNameArSnapshot.ifBlank { nameEn }
      val daysSince = todayEpochDay - latest.first

      if (daysSince >= 14) {
        suggestions.add(
          ProgressionSuggestion(
            exerciseId = latest.second.originalExerciseId,
            exerciseNameEn = nameEn,
            exerciseNameAr = nameAr,
            insightType = ProgressionInsightType.NOT_TRAINED_RECENTLY,
            messageEn = "Not logged for $daysSince days.",
            messageAr = "لم يتم تسجيله منذ $daysSince يوماً.",
            optionalReviewHintEn = "Optional: ease back in with controlled sets if returning after a break.",
            optionalReviewHintAr = "اختياري: ابدأ بمجموعات مضبوطة عند العودة بعد التوقف."
          )
        )
        continue
      }

      if (entries.size >= 2) {
        val prev = entries[entries.size - 2]
        val prevAssisted = prev.second.isAssisted || prev.third.any { it.isAssisted }
        val currAssisted = latest.second.isAssisted || latest.third.any { it.isAssisted }
        if (prevAssisted != currAssisted) continue

        val prevMetric = prev.third.sumOf { it.actualDurationSec ?: it.actualReps }
        val currMetric = latest.third.sumOf { it.actualDurationSec ?: it.actualReps }
        val isDuration = (latest.third.firstOrNull()?.actualDurationSec ?: 0) > 0

        if (currMetric > prevMetric) {
          val delta = currMetric - prevMetric
          val unitEn = if (isDuration) "s" else " reps"
          val unitAr = if (isDuration) " ث" else " تكرار"
          suggestions.add(
            ProgressionSuggestion(
              exerciseId = latest.second.originalExerciseId,
              exerciseNameEn = nameEn,
              exerciseNameAr = nameAr,
              insightType = ProgressionInsightType.IMPROVED,
              messageEn = "Performance improved by +$delta$unitEn compared to the prior session.",
              messageAr = "تحسن الأداء بمقدار +$delta$unitAr مقارنة بالجلسة السابقة.",
              optionalReviewHintEn = "Optional: keep consolidating clean form or review targets in your program when ready.",
              optionalReviewHintAr = "اختياري: واصل تثبيت الأداء السليم أو راجع الأهداف في برنامجك عندما تكون مستعداً."
            )
          )
        } else if (currMetric == prevMetric) {
          suggestions.add(
            ProgressionSuggestion(
              exerciseId = latest.second.originalExerciseId,
              exerciseNameEn = nameEn,
              exerciseNameAr = nameAr,
              insightType = ProgressionInsightType.UNCHANGED,
              messageEn = "Matched the same output across the last two sessions.",
              messageAr = "الأداء ثابت في آخر جلستين.",
              optionalReviewHintEn = "Optional: review rest duration, tempo, or target reps if you want a new stimulus.",
              optionalReviewHintAr = "اختياري: راجع مدة الراحة أو سرعة التنفيذ أو الأهداف إذا أردت تحدياً جديداً."
            )
          )
        }
      }
    }

    return suggestions.take(8)
  }

  fun computeRecoveryTrends(
    checkIns: List<RecoveryCheckInEntity>,
    sessions: List<WorkoutSessionEntity>
  ): List<RecoveryTrendPoint> {
    val completedByDay = sessions
      .filter { it.status == SessionStatus.COMPLETED.name }
      .groupBy { it.dateEpochDay }
    return checkIns.map { ci ->
      val daySessions = completedByDay[ci.dateEpochDay].orEmpty()
      RecoveryTrendPoint(
        checkIn = ci,
        hadCompletedWorkout = daySessions.isNotEmpty(),
        workoutNames = daySessions.map { it.workoutName }
      )
    }
  }
}
