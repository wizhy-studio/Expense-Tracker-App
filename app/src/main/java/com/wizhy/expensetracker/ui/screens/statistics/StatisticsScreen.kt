package com.wizhy.expensetracker.ui.screens.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.domain.calculator.DailySpendingPoint
import com.wizhy.expensetracker.domain.calculator.MonthlyFlowPoint
import com.wizhy.expensetracker.domain.calculator.StatisticsSnapshot
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.components.WizhySectionHeader
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun StatisticsScreen(
    uiState: StatisticsSnapshot,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val currency = uiState.currencyCode

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        item {
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            WizhySectionHeader(
                title = "Statistics",
                subtitle = "Spending trends & local insights ($currency)",
            )
        }

        if (!uiState.hasData) {
            item {
                WizhyEmptyState(
                    icon = Icons.Outlined.BarChart,
                    title = "No spending data yet",
                    description = "Record expenses and income to unlock weekly charts, monthly trends, and financial insights.",
                )
            }
        } else {
            // Key Metrics Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
                ) {
                    WizhyCard(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Avg. Daily Spend",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(WizhySpacing.xs))
                        Text(
                            text = MoneyCalculator.format(uiState.averageDailyExpenseMinor, currency),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                        )
                    }
                    WizhyCard(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Top Category",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(WizhySpacing.xs))
                        Text(
                            text = uiState.highestSpendingCategory?.categoryName ?: "None",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.accentPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Weekly Expense Chart
            item {
                WizhyCard {
                    Text(
                        text = "Weekly Expenses (Mon–Sun)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WizhySpacing.md))
                    WeeklyBarChart(
                        points = uiState.weeklyPoints,
                        barColor = colors.accentPrimary,
                        trackColor = colors.surfaceElevated,
                    )
                }
            }

            // Monthly Income vs Expense Chart
            item {
                WizhyCard {
                    Text(
                        text = "Income vs. Expenses (6 Months)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WizhySpacing.xs))
                    Row(horizontalArrangement = Arrangement.spacedBy(WizhySpacing.lg)) {
                        LegendDot(color = colors.incomeMint, label = "Income")
                        LegendDot(color = colors.expenseCoral, label = "Expenses")
                    }
                    Spacer(modifier = Modifier.height(WizhySpacing.md))
                    MonthlyComparisonChart(
                        points = uiState.monthlyTrend,
                        incomeColor = colors.incomeMint,
                        expenseColor = colors.expenseCoral,
                    )
                }
            }

            // Category Breakdown
            if (uiState.categoryBreakdown.isNotEmpty()) {
                item {
                    WizhyCard {
                        Text(
                            text = "Category Breakdown (This Month)",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(WizhySpacing.md))
                        Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.md)) {
                            uiState.categoryBreakdown.forEach { cat ->
                                Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.xs)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = cat.categoryName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.textPrimary,
                                        )
                                        Text(
                                            text = "${MoneyCalculator.format(cat.amountMinor, currency)} (${cat.percentage}%)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.textSecondary,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (cat.percentage / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = Color(cat.colorHex),
                                        trackColor = colors.surfaceElevated,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Rule-Based Insights
            if (uiState.insights.isNotEmpty()) {
                item {
                    Text(
                        text = "Financial Insights",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                }
                items(uiState.insights) { insight ->
                    WizhyCard {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = if (insight.isPositive) colors.incomeMint else colors.warningAmber,
                            )
                            Column {
                                Text(
                                    text = insight.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(WizhySpacing.xs))
                                Text(
                                    text = insight.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(WizhySpacing.xxl)) }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val colors = WizhyTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(WizhySpacing.xs))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
    }
}

@Composable
private fun WeeklyBarChart(
    points: List<DailySpendingPoint>,
    barColor: Color,
    trackColor: Color,
) {
    val colors = WizhyTheme.colors
    val maxVal = points.maxOfOrNull { it.expenseMinor }?.coerceAtLeast(1L) ?: 1L

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
        ) {
            if (points.isEmpty()) return@Canvas
            val slotWidth = size.width / points.size
            val barWidth = slotWidth * 0.45f
            points.forEachIndexed { idx, pt ->
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                val ratio = (pt.expenseMinor.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barHeight = size.height * ratio
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(WizhySpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun MonthlyComparisonChart(
    points: List<MonthlyFlowPoint>,
    incomeColor: Color,
    expenseColor: Color,
) {
    val colors = WizhyTheme.colors
    val maxVal = points.maxOfOrNull { maxOf(it.incomeMinor, it.expenseMinor) }?.coerceAtLeast(1L) ?: 1L

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
        ) {
            if (points.isEmpty()) return@Canvas
            val slotWidth = size.width / points.size
            val barWidth = slotWidth * 0.28f
            val gap = 4.dp.toPx()
            points.forEachIndexed { idx, pt ->
                val center = idx * slotWidth + slotWidth / 2f
                val incHeight = size.height * (pt.incomeMinor.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val expHeight = size.height * (pt.expenseMinor.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)

                if (incHeight > 0f) {
                    drawRoundRect(
                        color = incomeColor,
                        topLeft = Offset(center - barWidth - gap / 2f, size.height - incHeight),
                        size = Size(barWidth, incHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    )
                }
                if (expHeight > 0f) {
                    drawRoundRect(
                        color = expenseColor,
                        topLeft = Offset(center + gap / 2f, size.height - expHeight),
                        size = Size(barWidth, expHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(WizhySpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}
