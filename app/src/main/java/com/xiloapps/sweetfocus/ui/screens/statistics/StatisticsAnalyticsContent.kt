package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.premium.PremiumFeature
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallTrigger
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionController
import com.xiloapps.sweetfocus.domain.logic.AdvancedAnalyticsSummary
import com.xiloapps.sweetfocus.domain.logic.AnalyticsBucket
import com.xiloapps.sweetfocus.domain.logic.AnalyticsTimeRange
import com.xiloapps.sweetfocus.domain.logic.AnalyticsTrendDirection
import com.xiloapps.sweetfocus.domain.logic.WeeklyProgressSummary
import com.xiloapps.sweetfocus.domain.logic.StudyStatistics
import com.xiloapps.sweetfocus.ui.components.PrimaryButton
import com.xiloapps.sweetfocus.ui.components.SecondaryButton
import com.xiloapps.sweetfocus.ui.theme.BorderLight
import com.xiloapps.sweetfocus.ui.theme.DeepPurple
import com.xiloapps.sweetfocus.ui.theme.Lilac
import com.xiloapps.sweetfocus.ui.theme.MediumPurple
import com.xiloapps.sweetfocus.ui.theme.MutedText
import com.xiloapps.sweetfocus.ui.theme.SoftPurple
import com.xiloapps.sweetfocus.ui.theme.TextPrimary
import com.xiloapps.sweetfocus.ui.theme.TextSecondary
import com.xiloapps.sweetfocus.ui.theme.VeryLightLavender
import com.xiloapps.sweetfocus.ui.theme.VeryLightPink
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
internal fun FreeStatisticsSection(
    stats: StudyStatistics,
    weeklySummary: WeeklyProgressSummary,
    analytics: AdvancedAnalyticsSummary,
    premiumController: PremiumSubscriptionController?
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        BasicWeeklyFocusCard(
            weeklySummary = weeklySummary,
            weeklyTrend = analytics.weeklyTrend,
            dailyBuckets = analytics.currentWeekDailyTotals
        )
        FreePreviewCard(
            analytics = analytics,
            premiumController = premiumController
        )
        OverviewSection(stats)
        SubjectDistributionCard(stats.minutesBySubject)
    }
}

@Composable
internal fun PremiumStatisticsSection(
    stats: StudyStatistics,
    analytics: AdvancedAnalyticsSummary
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PremiumHeadlineCard(analytics)
        OverviewSection(stats)
        WeeklyRhythmCard(analytics)
        InsightCardsRow(analytics)
        MonthlyEvolutionCard(analytics)
        DetailCardsRow(analytics)
    }
}

@Composable
internal fun LowDataStatisticsSection(
    analytics: AdvancedAnalyticsSummary,
    onStartSession: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        LowDataHeroCard(analytics)
        UpcomingInsightsCard()
        PrimaryButton(
            text = stringResource(R.string.analytics_start_focus_session),
            onClick = onStartSession,
            icon = Icons.Rounded.PlayArrow,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BasicWeeklyFocusCard(
    weeklySummary: WeeklyProgressSummary,
    weeklyTrend: com.xiloapps.sweetfocus.domain.logic.AnalyticsTrend,
    dailyBuckets: List<AnalyticsBucket<DayOfWeek>>
) {
    AnalyticsCard(
        title = stringResource(R.string.analytics_basic_weekly_title),
        subtitle = when {
            weeklyTrend.direction == AnalyticsTrendDirection.UP && weeklyTrend.changePercent != null ->
                stringResource(
                    R.string.analytics_weekly_trend_up,
                    weeklyTrend.changePercent.roundToInt().coerceAtLeast(0)
                )
            weeklyTrend.direction == AnalyticsTrendDirection.DOWN && weeklyTrend.changePercent != null ->
                stringResource(
                    R.string.analytics_weekly_trend_down,
                    abs(weeklyTrend.changePercent).roundToInt().coerceAtLeast(0)
                )
            else -> stringResource(R.string.analytics_weekly_trend_flat)
        },
        titleValue = stringResource(R.string.duration_minutes_short, weeklySummary.totalFocusMinutes),
        chipText = stringResource(R.string.analytics_basic_weekly_chip)
    ) {
        WeekBarChart(
            buckets = dailyBuckets,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FreePreviewCard(
    analytics: AdvancedAnalyticsSummary,
    premiumController: PremiumSubscriptionController?
) {
    val bestTimeRangeLabel = analytics.insights.bestTimeRange?.let { timeRangeLabel(it) }
    val previewText = when {
        bestTimeRangeLabel != null -> stringResource(
            R.string.analytics_free_preview_best_time_range,
            bestTimeRangeLabel
        )
        analytics.insights.bestWeekday != null -> stringResource(
            R.string.analytics_free_preview_best_weekday,
            weekdayLabel(analytics.insights.bestWeekday)
        )
        else -> stringResource(R.string.analytics_free_preview_generic)
    }

    AnalyticsCard(
        title = stringResource(R.string.analytics_free_preview_title),
        subtitle = stringResource(R.string.analytics_free_preview_subtitle),
        chipText = stringResource(R.string.analytics_premium_chip),
        leadingIcon = Icons.Rounded.Lock
    ) {
        LockedInsightCard(
            title = previewText,
            body = stringResource(R.string.analytics_free_preview_body)
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (premiumController != null) {
            SecondaryButton(
                text = stringResource(R.string.analytics_upgrade_cta),
                onClick = {
                    premiumController.requestUpgrade(
                        entryPoint = PremiumPaywallEntryPoint.STATISTICS_PREVIEW,
                        feature = PremiumFeature.ADVANCED_ANALYTICS,
                        trigger = PremiumPaywallTrigger.VALUE
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Text(
            text = stringResource(R.string.analytics_free_note),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MutedText,
                fontWeight = FontWeight.Medium
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PremiumHeadlineCard(analytics: AdvancedAnalyticsSummary) {
    val trend = analytics.weeklyTrend
    val trendLabel = when {
        trend.direction == AnalyticsTrendDirection.UP && trend.changePercent != null ->
            stringResource(
                R.string.analytics_weekly_trend_up,
                trend.changePercent.roundToInt().coerceAtLeast(0)
            )
        trend.direction == AnalyticsTrendDirection.DOWN && trend.changePercent != null ->
                stringResource(
                    R.string.analytics_weekly_trend_down,
                    abs(trend.changePercent).roundToInt().coerceAtLeast(0)
                )
        else -> stringResource(R.string.analytics_weekly_trend_flat)
    }
    val supportingLabel = analytics.insights.bestTimeRange?.let { range ->
        stringResource(R.string.analytics_weekly_trend_supporting, timeRangeLabel(range))
    } ?: stringResource(
        R.string.analytics_weekly_trend_supporting_generic,
        analytics.insights.longestStreakDays
    )

    AnalyticsCard(
        title = stringResource(R.string.analytics_premium_title),
        subtitle = stringResource(R.string.analytics_premium_subtitle),
        chipText = stringResource(R.string.analytics_premium_chip),
        leadingIcon = Icons.Rounded.AutoAwesome
    ) {
        LockedInsightCard(
            title = trendLabel,
            body = supportingLabel
        )
    }
}

@Composable
private fun WeeklyRhythmCard(analytics: AdvancedAnalyticsSummary) {
    AnalyticsCard(
        title = stringResource(R.string.analytics_weekly_rhythm_title),
        titleTrailing = stringResource(
            R.string.analytics_weekly_rhythm_state,
            when (analytics.weeklyTrend.direction) {
                AnalyticsTrendDirection.UP -> stringResource(R.string.analytics_trend_rising)
                AnalyticsTrendDirection.DOWN -> stringResource(R.string.analytics_trend_falling)
                AnalyticsTrendDirection.FLAT -> stringResource(R.string.analytics_trend_stable)
            }
        ),
        subtitle = stringResource(R.string.analytics_weekly_rhythm_subtitle)
    ) {
        WeekBarChart(
            buckets = analytics.currentWeekDailyTotals,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun InsightCardsRow(analytics: AdvancedAnalyticsSummary) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        InsightCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.analytics_best_day_title),
            value = analytics.insights.bestWeekday?.let { weekdayLabel(it) } ?: stringResource(R.string.analytics_insight_not_enough_data),
            subtitle = analytics.insights.bestWeekday?.let {
                stringResource(R.string.analytics_best_day_subtitle)
            } ?: stringResource(R.string.analytics_insight_not_enough_data_body),
            icon = Icons.Rounded.CalendarMonth
        )
        InsightCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.analytics_best_time_title),
            value = analytics.insights.bestTimeRange?.let { timeRangeLabel(it) } ?: stringResource(R.string.analytics_insight_not_enough_data),
            subtitle = analytics.insights.bestTimeRange?.let {
                stringResource(R.string.analytics_best_time_subtitle)
            } ?: stringResource(R.string.analytics_insight_not_enough_data_body),
            icon = Icons.Rounded.AccessTime
        )
    }
}

@Composable
private fun MonthlyEvolutionCard(analytics: AdvancedAnalyticsSummary) {
    val currentMonthLabel = analytics.monthlyTotals.lastOrNull()?.month?.let { monthLabel(it) }
        ?: stringResource(R.string.analytics_monthly_evolution_title)
    val changeLabel = analytics.monthlyTrend.changePercent?.let { change ->
        if (change >= 0) {
            stringResource(R.string.analytics_monthly_change_up, change.roundToInt().coerceAtLeast(0))
        } else {
            stringResource(R.string.analytics_monthly_change_down, abs(change).roundToInt().coerceAtLeast(0))
        }
    } ?: stringResource(R.string.analytics_monthly_change_no_history)

    AnalyticsCard(
        title = stringResource(R.string.analytics_monthly_evolution_title),
        titleTrailing = changeLabel,
        subtitle = currentMonthLabel
    ) {
        MonthLineChart(
            points = analytics.monthlyTotals,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DetailCardsRow(analytics: AdvancedAnalyticsSummary) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        ConsistencyCard(
            modifier = Modifier.weight(1f),
            analytics = analytics
        )
        CategorySplitCard(
            modifier = Modifier.weight(1f),
            analytics = analytics
        )
    }
}

@Composable
private fun LowDataHeroCard(analytics: AdvancedAnalyticsSummary) {
    val sessions = analytics.insights.activeDays.coerceAtLeast(0)
    val required = analytics.insights.requiredSessionsForInsights.coerceAtLeast(1)
    val progress = (analytics.basicStats.totalSessions.toFloat() / required.toFloat()).coerceIn(0f, 1f)
    AnalyticsCard(
        title = stringResource(R.string.analytics_low_data_title),
        subtitle = stringResource(R.string.analytics_low_data_subtitle),
        chipText = stringResource(R.string.analytics_low_data_chip),
        leadingIcon = Icons.Rounded.BarChart
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(VeryLightLavender, RoundedCornerShape(22.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Lilac.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SoftPurple
                    )
                }
                Text(
                    text = stringResource(R.string.analytics_low_data_heading),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = DeepPurple,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.analytics_low_data_body),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 260.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(
                            R.string.analytics_low_data_progress,
                            analytics.basicStats.totalSessions,
                            required
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DeepPurple,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(BorderLight, RoundedCornerShape(99.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(8.dp)
                                .background(
                                    color = SoftPurple,
                                    shape = RoundedCornerShape(99.dp)
                                )
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.analytics_low_data_note, sessions),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun UpcomingInsightsCard() {
    AnalyticsCard(
        title = stringResource(R.string.analytics_upcoming_title),
        subtitle = stringResource(R.string.analytics_upcoming_subtitle)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            UpcomingInsightRow(
                icon = Icons.Rounded.CalendarMonth,
                text = stringResource(R.string.analytics_upcoming_weekday)
            )
            UpcomingInsightRow(
                icon = Icons.Rounded.AccessTime,
                text = stringResource(R.string.analytics_upcoming_hours)
            )
            UpcomingInsightRow(
                icon = Icons.Rounded.BarChart,
                text = stringResource(R.string.analytics_upcoming_trends)
            )
        }
    }
}

@Composable
private fun AnalyticsCard(
    title: String,
    subtitle: String? = null,
    titleValue: String? = null,
    titleTrailing: String? = null,
    chipText: String? = null,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    if (leadingIcon != null) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(VeryLightLavender, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = leadingIcon, contentDescription = null, tint = SoftPurple)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = DeepPurple,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        subtitle?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 18.sp
                                )
                            )
                        }
                        titleValue?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = DeepPurple,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
                if (chipText != null) {
                    Box(
                        modifier = Modifier
                            .background(VeryLightLavender, RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = chipText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = SoftPurple,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                } else if (titleTrailing != null) {
                    Text(
                        text = titleTrailing,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = SoftPurple,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun LockedInsightCard(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VeryLightPink, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                color = DeepPurple,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp
            )
        )
    }
}

@Composable
private fun InsightCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(VeryLightLavender, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = SoftPurple)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MutedText,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = DeepPurple,
                    fontWeight = FontWeight.ExtraBold
                ),
                lineHeight = 22.sp
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
            )
        }
    }
}

@Composable
private fun ConsistencyCard(
    modifier: Modifier = Modifier,
    analytics: AdvancedAnalyticsSummary
) {
    val percent = (analytics.insights.consistencyRate * 100).roundToInt()
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.analytics_consistency_title),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MutedText,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = stringResource(R.string.analytics_consistency_value, percent),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = DeepPurple,
                    fontWeight = FontWeight.ExtraBold
                )
            )
            Text(
                text = stringResource(
                    R.string.analytics_consistency_body,
                    analytics.insights.activeDays,
                    analytics.insights.historicalDays.coerceAtLeast(1)
                ),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
            )
            Text(
                text = stringResource(R.string.analytics_longest_streak, analytics.insights.longestStreakDays),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SoftPurple,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun CategorySplitCard(
    modifier: Modifier = Modifier,
    analytics: AdvancedAnalyticsSummary
) {
    val categories = analytics.categoryTotals
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, VeryLightLavender)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.analytics_category_title),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MutedText,
                    fontWeight = FontWeight.Bold
                )
            )
            if (categories.isEmpty()) {
                Text(
                    text = stringResource(R.string.analytics_insight_not_enough_data_body),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
            } else {
                CategoryDonutChart(categories = categories)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.take(3).forEach { category ->
                        CategoryLegendRow(category = category)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryDonutChart(categories: List<AnalyticsBucket<String>>) {
    val total = categories.sumOf { it.value }.coerceAtLeast(1)
    val colors = listOf(Color(0xFF7A4DA3), Color(0xFF9B6DC6), Color(0xFFCFA5FF), Color(0xFFF8C8DC))
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(88.dp)
                .aspectRatio(1f)
        ) {
            val strokeWidth = size.minDimension * 0.24f
            var startAngle = -90f
            categories.forEachIndexed { index, category ->
                val sweep = (category.value.toFloat() / total.toFloat()) * 360f
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt, join = StrokeJoin.Round)
                )
                startAngle += sweep
            }
        }
    }
}

@Composable
private fun CategoryLegendRow(category: AnalyticsBucket<String>) {
    val total = category.value
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(SoftPurple, CircleShape)
        )
        Text(
            text = category.key,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = stringResource(R.string.duration_minutes_short, total),
            style = MaterialTheme.typography.bodySmall.copy(
                color = DeepPurple,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun WeekBarChart(
    buckets: List<AnalyticsBucket<DayOfWeek>>,
    modifier: Modifier = Modifier
) {
    val maxValue = max(1, buckets.maxOfOrNull { it.value } ?: 1)
    val locale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    val labels = buckets.map { it.key.getDisplayName(TextStyle.SHORT, locale) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            buckets.forEach { bucket ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        val barHeight = max(6f, (bucket.value.toFloat() / maxValue.toFloat()) * 58f)
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(barHeight.dp)
                                .background(
                                    color = barColorForDay(bucket.key),
                                    shape = RoundedCornerShape(12.dp)
                                )
                        )
                    }
                    Text(
                        text = labels[buckets.indexOf(bucket)],
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthLineChart(
    points: List<com.xiloapps.sweetfocus.domain.logic.AnalyticsMonthPoint>,
    modifier: Modifier = Modifier
) {
    val maxValue = max(1, points.maxOfOrNull { it.value } ?: 1)
    val locale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        ) {
            val safePoints = points.ifEmpty { listOf(com.xiloapps.sweetfocus.domain.logic.AnalyticsMonthPoint(points.firstOrNull()?.month ?: java.time.YearMonth.now(), 0)) }
            val step = if (safePoints.size <= 1) size.width else size.width / (safePoints.size - 1).coerceAtLeast(1)
            val path = androidx.compose.ui.graphics.Path()
            safePoints.forEachIndexed { index, point ->
                val x = step * index
                val y = size.height - ((point.value.toFloat() / maxValue.toFloat()) * (size.height - 16f))
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            drawPath(
                path = path,
                color = SoftPurple,
                style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            safePoints.forEachIndexed { index, point ->
                val x = step * index
                val y = size.height - ((point.value.toFloat() / maxValue.toFloat()) * (size.height - 16f))
                drawCircle(color = if (index == safePoints.lastIndex) MediumPurple else Lilac, radius = 6f, center = Offset(x, y))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { point ->
                Text(
                    text = point.month.atDay(1).format(java.time.format.DateTimeFormatter.ofPattern("MMM", locale)),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun UpcomingInsightRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(VeryLightLavender, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = SoftPurple)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

private fun barColorForDay(day: DayOfWeek): Color {
    return when (day) {
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY -> Lilac
        DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY -> SoftPurple
        DayOfWeek.FRIDAY -> MediumPurple
        DayOfWeek.SATURDAY, DayOfWeek.SUNDAY -> Color(0xFFF8C8DC)
    }
}

@Composable
private fun timeRangeLabel(range: AnalyticsTimeRange): String {
    return when (range) {
        AnalyticsTimeRange.NIGHT -> stringResource(R.string.analytics_time_night)
        AnalyticsTimeRange.MORNING -> stringResource(R.string.analytics_time_morning)
        AnalyticsTimeRange.AFTERNOON -> stringResource(R.string.analytics_time_afternoon)
        AnalyticsTimeRange.EVENING -> stringResource(R.string.analytics_time_evening)
    }
}

@Composable
private fun weekdayLabel(dayOfWeek: DayOfWeek): String {
    val locale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    return dayOfWeek.getDisplayName(TextStyle.FULL, locale)
}

@Composable
private fun monthLabel(month: java.time.YearMonth): String {
    val locale = LocalContext.current.resources.configuration.locales[0] ?: Locale.getDefault()
    return month.atDay(1).format(java.time.format.DateTimeFormatter.ofPattern("MMMM", locale))
}
