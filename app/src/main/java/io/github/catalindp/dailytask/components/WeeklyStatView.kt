package io.github.catalindp.dailytask.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.repository.DayProgress
import io.github.catalindp.dailytask.ui.labelRes
import io.github.catalindp.dailytask.ui.theme.DailyTaskManagerTheme
import io.github.catalindp.dailytask.utils.narrowDayLabel
import io.github.catalindp.dailytask.utils.toDay
import kotlin.math.roundToInt
import java.time.LocalDate

/**
 * One bar per day of the current week, in the locale's week order. The day letter sits under
 * the bar rather than inside it, so it stays readable however short the bar is.
 */
@Composable
fun WeeklyStatView(
    days: List<DayProgress>,
    today: LocalDate,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 104.dp,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { day ->
            val highlighted = day.date == today
            val fraction by animateFloatAsState(
                targetValue = (day.ratio ?: 0f).coerceIn(0.12f, 1f),
                animationSpec = tween(600),
                label = "bar${day.date}"
            )
            val dayName = stringResource(day.date.toDay().labelRes())
            val description = day.ratio
                ?.let { stringResource(R.string.week_bar_description, dayName, (it * 100).roundToInt()) }
                ?: dayName

            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier.height(chartHeight),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (highlighted) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            )
                    )
                }
                Text(
                    text = narrowDayLabel(day.date),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (highlighted) FontWeight.Bold else null,
                    color = if (highlighted) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WeeklyStatViewPreview() {
    val today = LocalDate.of(2026, 11, 4)
    val ratios = listOf(1f, 0.5f, 0f, null, null, null, null)
    DailyTaskManagerTheme {
        WeeklyStatView(
            days = ratios.mapIndexed { i, r -> DayProgress(today.minusDays(2).plusDays(i.toLong()), r) },
            today = today,
        )
    }
}
