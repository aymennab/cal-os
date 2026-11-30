package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.SkillFull
import com.example.domain.util.DateUtil
import com.example.ui.components.SectionCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.SkillsUiState
import com.example.ui.viewmodel.SkillsViewModel

@Composable
fun SkillsScreen(
  state: SkillsUiState,
  viewModel: SkillsViewModel
) {
  val strings = LocalStrings.current
  val lang = state.settings.language
  var showCreateSkill by remember { mutableStateOf(false) }
  var practiceSkill by remember { mutableStateOf<SkillFull?>(null) }
  var addStageSkill by remember { mutableStateOf<SkillFull?>(null) }
  var editGoalSkill by remember { mutableStateOf<SkillFull?>(null) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Visual Banner Header
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(MaterialTheme.shapes.large)
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_skills_banner),
            contentDescription = strings.skillsTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Black.copy(alpha = 0.25f), MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
                )
              )
          )
          Row(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(strings.skillsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
              Text(strings.skillDisclaimer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
              onClick = { showCreateSkill = true },
              modifier = Modifier.testTag("skills_create_btn")
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.size(4.dp))
              Text(strings.createSkill)
            }
          }
        }
      }

      items(state.skills, key = { it.skill.id }) { skillFull ->
        val skill = skillFull.skill
        val stages = skillFull.stages
        val currentStage = stages.getOrNull(skill.currentStageIndex) ?: stages.firstOrNull()
        val nextStage = stages.getOrNull(skill.currentStageIndex + 1)

        SectionCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
              Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Column {
                Text(
                  text = if (lang == AppLanguage.ARABIC) skill.nameAr else skill.nameEn,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold
                )
                skillFull.linkedExercise?.let { linked ->
                  Text(
                    text = if (lang == AppLanguage.ARABIC) linked.nameAr else linked.nameEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                  )
                }
              }
            }
            IconButton(onClick = { editGoalSkill = skillFull }) {
              Icon(Icons.Filled.Edit, contentDescription = strings.edit)
            }
          }

          if (skill.personalGoal.isNotBlank()) {
            Text(
              text = "${strings.personalGoalLabel}: ${skill.personalGoal}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary
            )
          }
          if (skill.completionCriteria.isNotBlank()) {
            Text(
              text = "${strings.completionCriteriaLabel}: ${skill.completionCriteria}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          currentStage?.let { cs ->
            Text(
              text = "${strings.currentStageLabel}: ${if (lang == AppLanguage.ARABIC) cs.titleAr else cs.titleEn}",
              style = MaterialTheme.typography.titleSmall
            )
          }
          nextStage?.let { ns ->
            val prereq = if (lang == AppLanguage.ARABIC) ns.prerequisiteNoteAr else ns.prerequisiteNoteEn
            Text(
              text = "${strings.nextSuggestedStage}: ${if (lang == AppLanguage.ARABIC) ns.titleAr else ns.titleEn}${if (prereq.isNotBlank()) " ($prereq)" else ""}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.secondary
            )
          }

          // Interactive Stage Roadmap
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            stages.forEachIndexed { idx, st ->
              val isCurrent = idx == skill.currentStageIndex
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                  1.dp,
                  if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { viewModel.setCurrentStage(skill.id, idx) }
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "${idx + 1}. ${if (lang == AppLanguage.ARABIC) st.titleAr else st.titleEn}",
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                    )
                    val prereqText = if (lang == AppLanguage.ARABIC) st.prerequisiteNoteAr else st.prerequisiteNoteEn
                    if (prereqText.isNotBlank()) {
                      Text(prereqText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                  }
                  IconButton(onClick = { viewModel.toggleStageCompleted(st) }, modifier = Modifier.size(34.dp)) {
                    Icon(
                      imageVector = if (st.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                      contentDescription = strings.statusCompleted,
                      tint = if (st.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }
          }

          // Recent Practice Logs
          if (skillFull.practiceLogs.isNotEmpty()) {
            Text(
              text = "${strings.recentActivity} (${skillFull.practiceLogs.size})",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            skillFull.practiceLogs.take(3).forEach { log ->
              Text(
                text = "• ${DateUtil.formatShortDate(log.dateEpochDay, lang)} • ${log.durationSec}s • Q${log.qualityRating}/5${if (log.notes.isNotBlank()) " — ${log.notes}" else ""}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { practiceSkill = skillFull },
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.size(4.dp))
              Text(strings.logPractice)
            }
            OutlinedButton(
              onClick = { addStageSkill = skillFull },
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.size(4.dp))
              Text(strings.addStage)
            }
          }
        }
      }
    }
  }

  if (showCreateSkill) {
    var nameEn by remember { mutableStateOf("") }
    var nameAr by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var criteria by remember { mutableStateOf("") }
    var stage1 by remember { mutableStateOf("") }
    var stage2 by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showCreateSkill = false },
      title = { Text(strings.createSkill) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Skill Name (EN)") }, singleLine = true)
          OutlinedTextField(value = nameAr, onValueChange = { nameAr = it }, label = { Text("اسم المهارة (AR)") }, singleLine = true)
          OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text(strings.personalGoalLabel) })
          OutlinedTextField(value = criteria, onValueChange = { criteria = it }, label = { Text(strings.completionCriteriaLabel) })
          OutlinedTextField(value = stage1, onValueChange = { stage1 = it }, label = { Text("Stage 1") }, singleLine = true)
          OutlinedTextField(value = stage2, onValueChange = { stage2 = it }, label = { Text("Stage 2") }, singleLine = true)
        }
      },
      confirmButton = {
        Button(onClick = {
          if (nameEn.isNotBlank() || nameAr.isNotBlank()) {
            viewModel.createSkill(
              nameEn = nameEn.ifBlank { nameAr },
              nameAr = nameAr.ifBlank { nameEn },
              personalGoal = goal,
              completionCriteria = criteria,
              linkedExerciseId = null,
              stageTitles = listOf(stage1, stage2).filter { it.isNotBlank() }
            )
            showCreateSkill = false
          }
        }) { Text(strings.save) }
      },
      dismissButton = { TextButton(onClick = { showCreateSkill = false }) { Text(strings.cancel) } }
    )
  }

  addStageSkill?.let { sk ->
    var title by remember { mutableStateOf("") }
    var prereq by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { addStageSkill = null },
      title = { Text(strings.addStage) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.addStage) }, singleLine = true)
          OutlinedTextField(value = prereq, onValueChange = { prereq = it }, label = { Text(strings.notes) })
        }
      },
      confirmButton = {
        Button(onClick = {
          if (title.isNotBlank()) {
            viewModel.addStage(sk.skill.id, title, title, prereq)
            addStageSkill = null
          }
        }) { Text(strings.save) }
      },
      dismissButton = { TextButton(onClick = { addStageSkill = null }) { Text(strings.cancel) } }
    )
  }

  editGoalSkill?.let { sk ->
    var goal by remember(sk.skill.id) { mutableStateOf(sk.skill.personalGoal) }
    var criteria by remember(sk.skill.id) { mutableStateOf(sk.skill.completionCriteria) }
    var notes by remember(sk.skill.id) { mutableStateOf(sk.skill.notes) }
    AlertDialog(
      onDismissRequest = { editGoalSkill = null },
      title = { Text(if (lang == AppLanguage.ARABIC) sk.skill.nameAr else sk.skill.nameEn) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text(strings.personalGoalLabel) })
          OutlinedTextField(value = criteria, onValueChange = { criteria = it }, label = { Text(strings.completionCriteriaLabel) })
          OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(strings.notes) })
        }
      },
      confirmButton = {
        Button(onClick = {
          viewModel.updateSkillGoalAndCriteria(sk.skill.id, goal, criteria, notes)
          editGoalSkill = null
        }) { Text(strings.save) }
      },
      dismissButton = { TextButton(onClick = { editGoalSkill = null }) { Text(strings.cancel) } }
    )
  }

  practiceSkill?.let { sk ->
    var durationSec by remember { mutableStateOf("180") }
    var quality by remember { mutableIntStateOf(4) }
    var notes by remember { mutableStateOf("") }
    val activeStageId = sk.stages.getOrNull(sk.skill.currentStageIndex)?.id
    AlertDialog(
      onDismissRequest = { practiceSkill = null },
      title = { Text(strings.logPractice) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = durationSec,
            onValueChange = { durationSec = it.filter(Char::isDigit) },
            label = { Text(strings.durationSecLabel) },
            singleLine = true
          )
          Text("${strings.difficultyRatingLabel}: $quality/5")
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..5).forEach { q ->
              FilterChip(selected = quality == q, onClick = { quality = q }, label = { Text("$q") })
            }
          }
          OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(strings.notes) })
        }
      },
      confirmButton = {
        Button(onClick = {
          viewModel.logPractice(sk.skill.id, activeStageId, durationSec.toIntOrNull() ?: 60, quality, notes)
          practiceSkill = null
        }) { Text(strings.save) }
      },
      dismissButton = { TextButton(onClick = { practiceSkill = null }) { Text(strings.cancel) } }
    )
  }
}
