package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.SetRecordEntity
import com.example.domain.model.AppLanguage
import com.example.domain.model.WorkoutSessionFull
import com.example.domain.util.DateUtil
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SectionCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.HistoryTimeFilter
import com.example.ui.viewmodel.TrainingUiState
import com.example.ui.viewmodel.TrainingViewModel

@Composable
fun TrainingHistoryTab(
  state: TrainingUiState,
  viewModel: TrainingViewModel
) {
  val strings = LocalStrings.current
  val lang = state.settings.language

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = state.historySearchQuery,
          onValueChange = { viewModel.setHistorySearch(it) },
          label = { Text(strings.historySearchHint) },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("history_search_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = state.historyFilter == HistoryTimeFilter.DAILY,
            onClick = { viewModel.setHistoryFilter(HistoryTimeFilter.DAILY) },
            label = { Text(strings.filterDaily) }
          )
          FilterChip(
            selected = state.historyFilter == HistoryTimeFilter.WEEKLY,
            onClick = { viewModel.setHistoryFilter(HistoryTimeFilter.WEEKLY) },
            label = { Text(strings.filterWeekly) }
          )
          FilterChip(
            selected = state.historyFilter == HistoryTimeFilter.MONTHLY,
            onClick = { viewModel.setHistoryFilter(HistoryTimeFilter.MONTHLY) },
            label = { Text(strings.filterMonthly) }
          )
        }
      }
    }

    if (state.historySessions.isEmpty()) {
      item {
        SectionCard {
          EmptyStateBox(
            icon = Icons.Filled.History,
            message = strings.noSessionsYet
          )
        }
      }
    } else {
      items(state.historySessions, key = { it.id }) { sess ->
        SectionCard(
          modifier = Modifier
            .clickable { viewModel.inspectSession(sess.id) }
            .testTag("history_session_card_${sess.id}")
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(sess.workoutName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (sess.wasCorrected) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                  ) {
                    Text(
                      text = strings.correctedBadge,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onTertiaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                  }
                }
              }
              Text(
                text = "${DateUtil.formatDate(sess.dateEpochDay, lang)} • ${DateUtil.formatTimeOfDay(sess.startTimeMillis, lang)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = "${sess.programNameSnapshot} (${strings.versionPrefix} ${sess.programVersionNumber})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
              )
            }
            Text(
              text = DateUtil.formatDurationClock((sess.elapsedPausedMillis / 1000L).toInt()),
              style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
              color = MaterialTheme.colorScheme.primary
            )
          }
        }
      }
    }
  }

  state.inspectedSessionDetail?.let { sessionFull ->
    SessionHistoryDetailDialog(
      sessionFull = sessionFull,
      lang = lang,
      onSaveCorrection = { updatedSets, updatedNotes, reason ->
        viewModel.correctHistoricalSession(sessionFull.session.id, updatedSets, updatedNotes, reason)
      },
      onDismiss = { viewModel.closeInspectedSession() }
    )
  }
}

@Composable
fun SessionHistoryDetailDialog(
  sessionFull: WorkoutSessionFull,
  lang: AppLanguage,
  onSaveCorrection: (List<SetRecordEntity>, String, String) -> Unit,
  onDismiss: () -> Unit
) {
  val strings = LocalStrings.current
  val sess = sessionFull.session
  var editMode by remember(sess.id) { mutableStateOf(false) }
  var notesText by remember(sess.id) { mutableStateOf(sess.notes) }
  var correctionReason by remember(sess.id) { mutableStateOf(sess.correctionNotes) }
  val editedRepsMap = remember(sess.id) { mutableStateMapOf<String, String>() }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column {
        Text(sess.workoutName, style = MaterialTheme.typography.titleLarge)
        Text(
          text = "${DateUtil.formatDate(sess.dateEpochDay, lang)} • ${strings.versionPrefix} ${sess.programVersionNumber}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    },
    text = {
      LazyColumn(
        modifier = Modifier.height(360.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        if (sess.wasCorrected && sess.correctionNotes.isNotBlank()) {
          item {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
            ) {
              Text(
                text = "${strings.correctedBadge}: ${sess.correctionNotes}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(8.dp)
              )
            }
          }
        }

        items(sessionFull.exercises, key = { it.record.id }) { exItem ->
          val rec = exItem.record
          val exName = if (lang == AppLanguage.ARABIC) {
            rec.exerciseNameArSnapshot.ifBlank { rec.exerciseNameSnapshot }
          } else {
            rec.exerciseNameSnapshot
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Text(exName, style = MaterialTheme.typography.titleSmall)
              Text(
                text = "${strings.targetLabel}: ${rec.plannedSets} × ${rec.plannedRepsMin}-${rec.plannedRepsMax} • ${rec.plannedRestSec}s",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              exItem.sets.forEach { set ->
                val curStr = editedRepsMap[set.id] ?: (set.actualDurationSec ?: set.actualReps).toString()
                if (editMode) {
                  OutlinedTextField(
                    value = curStr,
                    onValueChange = { editedRepsMap[set.id] = it.filter(Char::isDigit) },
                    label = { Text("#${set.setNumber}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                  )
                } else {
                  val valText = if ((set.actualDurationSec ?: 0) > 0) "${set.actualDurationSec}s" else "${set.actualReps} reps"
                  Text(
                    text = "#${set.setNumber}: $valText${if (set.isAssisted) " (${strings.assistedLabel})" else ""}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
                  )
                }
              }
            }
          }
        }

        item {
          if (editMode) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                label = { Text(strings.notes) },
                modifier = Modifier.fillMaxWidth()
              )
              OutlinedTextField(
                value = correctionReason,
                onValueChange = { correctionReason = it },
                label = { Text(strings.correctionReasonLabel) },
                modifier = Modifier.fillMaxWidth()
              )
            }
          } else if (sess.notes.isNotBlank()) {
            Text("${strings.notes}: ${sess.notes}", style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    },
    confirmButton = {
      if (editMode) {
        Button(onClick = {
          val allSets = sessionFull.exercises.flatMap { it.sets }
          val updated = allSets.mapNotNull { s ->
            val raw = editedRepsMap[s.id] ?: return@mapNotNull null
            val num = raw.toIntOrNull() ?: return@mapNotNull null
            if (s.actualDurationSec != null) s.copy(actualDurationSec = num) else s.copy(actualReps = num)
          }
          onSaveCorrection(updated, notesText, correctionReason)
          editMode = false
        }) {
          Text(strings.save)
        }
      } else {
        OutlinedButton(onClick = { editMode = true }) {
          Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
          Text(strings.correctSessionTitle.take(24))
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.close) }
    }
  )
}
