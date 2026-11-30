package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.DayStatus
import com.example.domain.model.ExercisePerformancePoint
import com.example.domain.model.FrequencyBucket
import com.example.domain.model.MovementPattern
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StatusCompletedColor
import com.example.ui.theme.StatusMissedColor
import com.example.ui.theme.StatusPlannedColor
import com.example.ui.theme.StatusRescheduledColor
import com.example.ui.theme.StatusRestColor

@Composable
fun SectionCard(
  modifier: Modifier = Modifier,
  borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
  content: @Composable ColumnScope.() -> Unit
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(1.dp, borderColor),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      content = content
    )
  }
}

@Composable
fun DayStatusChip(status: DayStatus, modifier: Modifier = Modifier) {
  val strings = LocalStrings.current
  val (color, icon) = when (status) {
    DayStatus.COMPLETED -> StatusCompletedColor to Icons.Filled.CheckCircle
    DayStatus.PLANNED -> StatusPlannedColor to Icons.Filled.FitnessCenter
    DayStatus.REST -> StatusRestColor to Icons.Filled.Hotel
    DayStatus.MISSED -> StatusMissedColor to Icons.Filled.RemoveCircleOutline
    DayStatus.RESCHEDULED -> StatusRescheduledColor to Icons.Filled.EventRepeat
  }
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = color.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = strings.dayStatusLabel(status),
        tint = color,
        modifier = Modifier.size(14.dp)
      )
      Text(
        text = strings.dayStatusLabel(status),
        style = MaterialTheme.typography.labelMedium,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

fun colorForDayStatus(status: DayStatus): Color = when (status) {
  DayStatus.COMPLETED -> StatusCompletedColor
  DayStatus.PLANNED -> StatusPlannedColor
  DayStatus.REST -> StatusRestColor
  DayStatus.MISSED -> StatusMissedColor
  DayStatus.RESCHEDULED -> StatusRescheduledColor
}

@Composable
fun MetricPill(
  label: String,
  value: String,
  accent: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
        color = accent,
        fontWeight = FontWeight.Bold,
        maxLines = 1
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

/**
 * Clean geometric vector badge drawn natively on Compose Canvas to represent movement patterns
 * without using unverified external exercise media.
 */
@Composable
fun MovementPatternGlyph(
  pattern: MovementPattern,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .size(44.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(accentColor.copy(alpha = 0.14f)),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.size(24.dp)) {
      val w = size.width
      val h = size.height
      val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
      when (pattern) {
        MovementPattern.VERTICAL_PULL -> {
          drawLine(accentColor, Offset(w * 0.15f, h * 0.22f), Offset(w * 0.85f, h * 0.22f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.5f, h * 0.85f), Offset(w * 0.5f, h * 0.35f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.3f, h * 0.55f), Offset(w * 0.5f, h * 0.35f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.7f, h * 0.55f), Offset(w * 0.5f, h * 0.35f), stroke.width, StrokeCap.Round)
        }
        MovementPattern.HORIZONTAL_PULL -> {
          drawLine(accentColor, Offset(w * 0.2f, h * 0.28f), Offset(w * 0.8f, h * 0.28f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.25f, h * 0.72f), Offset(w * 0.75f, h * 0.52f), stroke.width, StrokeCap.Round)
          drawCircle(accentColor, radius = 2.5.dp.toPx(), center = Offset(w * 0.76f, h * 0.45f))
        }
        MovementPattern.VERTICAL_PUSH -> {
          drawLine(accentColor, Offset(w * 0.2f, h * 0.82f), Offset(w * 0.8f, h * 0.82f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.5f, h * 0.7f), Offset(w * 0.5f, h * 0.2f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.5f, h * 0.2f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.68f, h * 0.38f), Offset(w * 0.5f, h * 0.2f), stroke.width, StrokeCap.Round)
        }
        MovementPattern.HORIZONTAL_PUSH -> {
          drawLine(accentColor, Offset(w * 0.15f, h * 0.78f), Offset(w * 0.85f, h * 0.78f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.22f, h * 0.62f), Offset(w * 0.75f, h * 0.38f), stroke.width, StrokeCap.Round)
          drawLine(accentColor, Offset(w * 0.68f, h * 0.42f), Offset(w * 0.68f, h * 0.78f), stroke.width, StrokeCap.Round)
        }
        MovementPattern.SQUAT, MovementPattern.HINGE -> {
          val path = Path().apply {
            moveTo(w * 0.35f, h * 0.22f)
            lineTo(w * 0.65f, h * 0.48f)
            lineTo(w * 0.35f, h * 0.74f)
            lineTo(w * 0.65f, h * 0.86f)
          }
          drawPath(path, accentColor, style = stroke)
        }
        MovementPattern.STATIC_HOLD, MovementPattern.CORE_STABILITY -> {
          drawRoundRect(
            color = accentColor,
            topLeft = Offset(w * 0.15f, h * 0.32f),
            size = Size(w * 0.7f, h * 0.36f),
            cornerRadius = CornerRadius(6.dp.toPx()),
            style = stroke
          )
        }
        MovementPattern.MOBILITY_FLOW, MovementPattern.ISOLATION -> {
          drawArc(
            color = accentColor,
            startAngle = 30f,
            sweepAngle = 290f,
            useCenter = false,
            style = stroke
          )
        }
      }
    }
  }
}

@Composable
fun ConsistencyBarChart(
  buckets: List<FrequencyBucket>,
  modifier: Modifier = Modifier
) {
  if (buckets.isEmpty()) return
  val completedColor = StatusCompletedColor
  val scheduledColor = MaterialTheme.colorScheme.outline
  val maxVal = buckets.maxOf { maxOf(it.completedWorkouts, it.scheduledWorkouts) }.coerceAtLeast(1)

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(140.dp)
    ) {
      val slotWidth = size.width / buckets.size.coerceAtLeast(1)
      val barWidth = (slotWidth * 0.45f).coerceIn(10f, 36f)
      val bottomY = size.height - 8.dp.toPx()
      val chartHeight = size.height - 20.dp.toPx()

      buckets.forEachIndexed { index, bucket ->
        val centerX = slotWidth * index + slotWidth / 2f
        if (bucket.scheduledWorkouts > 0) {
          val schedH = (bucket.scheduledWorkouts.toFloat() / maxVal) * chartHeight
          drawRoundRect(
            color = scheduledColor.copy(alpha = 0.35f),
            topLeft = Offset(centerX - barWidth / 2f, bottomY - schedH),
            size = Size(barWidth, schedH),
            cornerRadius = CornerRadius(6.dp.toPx())
          )
        }
        if (bucket.completedWorkouts > 0) {
          val compH = (bucket.completedWorkouts.toFloat() / maxVal) * chartHeight
          drawRoundRect(
            color = completedColor,
            topLeft = Offset(centerX - barWidth / 2f, bottomY - compH),
            size = Size(barWidth, compH),
            cornerRadius = CornerRadius(6.dp.toPx())
          )
        }
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      buckets.take(7).forEach { b ->
        Text(
          text = b.label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1
        )
      }
    }
  }
}

@Composable
fun ExerciseProgressLineChart(
  points: List<ExercisePerformancePoint>,
  modifier: Modifier = Modifier
) {
  if (points.isEmpty()) return
  val lineColor = MaterialTheme.colorScheme.primary
  val assistedColor = MaterialTheme.colorScheme.tertiary
  val gridColor = MaterialTheme.colorScheme.outlineVariant

  val values = points.map { if (it.totalDurationSec > 0) it.totalDurationSec else it.totalReps }
  val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1)

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(130.dp)
  ) {
    val leftPad = 8.dp.toPx()
    val rightPad = 8.dp.toPx()
    val topPad = 12.dp.toPx()
    val bottomPad = 12.dp.toPx()
    val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
    val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

    // Horizontal baseline guides
    for (i in 0..2) {
      val y = topPad + usableH * (i / 2f)
      drawLine(gridColor, Offset(leftPad, y), Offset(size.width - rightPad, y), strokeWidth = 1.dp.toPx())
    }

    val coords = points.mapIndexed { idx, p ->
      val v = if (p.totalDurationSec > 0) p.totalDurationSec else p.totalReps
      val x = if (points.size == 1) leftPad + usableW / 2f else leftPad + (idx.toFloat() / (points.size - 1)) * usableW
      val y = topPad + usableH - (v.toFloat() / maxVal) * usableH
      Offset(x, y) to p.isAssisted
    }

    for (i in 0 until coords.size - 1) {
      drawLine(
        color = lineColor.copy(alpha = 0.85f),
        start = coords[i].first,
        end = coords[i + 1].first,
        strokeWidth = 2.6.dp.toPx(),
        cap = StrokeCap.Round
      )
    }

    coords.forEach { (pt, assisted) ->
      drawCircle(
        color = if (assisted) assistedColor else lineColor,
        radius = 4.5.dp.toPx(),
        center = pt
      )
    }
  }
}

@Composable
fun ConfirmActionDialog(
  title: String,
  message: String,
  confirmLabel: String,
  cancelLabel: String,
  isDestructive: Boolean = true,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, style = MaterialTheme.typography.titleLarge) },
    text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = if (isDestructive) {
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
          )
        } else {
          ButtonDefaults.buttonColors()
        }
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(cancelLabel)
      }
    }
  )
}

@Composable
fun EmptyStateBox(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  message: String,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surfaceContainer,
      modifier = Modifier.size(56.dp)
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(26.dp)
        )
      }
    }
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}
