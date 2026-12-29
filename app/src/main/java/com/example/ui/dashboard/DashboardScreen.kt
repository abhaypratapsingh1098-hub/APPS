package com.example.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DashboardStats
import com.example.data.Difficulty
import com.example.data.Problem
import com.example.data.PublicProfile
import com.example.data.TopicMastery
import com.example.data.UiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EmptyTrackerState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAlgoColors

@Composable
fun DashboardScreen(
    displayName: String,
    photoUrl: String?,
    problemsState: UiState<List<Problem>>,
    stats: DashboardStats,
    myProfile: PublicProfile?,
    onOpenProfile: () -> Unit,
    onAddProblem: () -> Unit,
    onBrowseEssentials: () -> Unit,
    onProblemClick: (Problem) -> Unit,
    onQuickFilterTag: (String) -> Unit,
    onAskCoachWeakTopic: (String) -> Unit,
    onOpenCompete: () -> Unit
) {
    val algo = LocalAlgoColors.current
    val dailyGoal = (myProfile?.dailyGoal?.toInt() ?: 2).coerceAtLeast(1)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WELCOME BACK",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = displayName.substringBefore(" ").ifBlank { "Coder" },
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.testTag("profile_avatar_button")
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Open profile settings",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Open profile settings",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Metric Telemetry Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = algo.medium,
                        value = "${stats.streakDays}d",
                        label = "Streak"
                    )
                    MetricTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Bolt,
                        iconTint = algo.easy,
                        value = "${stats.xpScore}",
                        label = "Pulse XP",
                        onClick = onOpenCompete
                    )
                    MetricTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.TrackChanges,
                        iconTint = algo.aiAccent,
                        value = "${stats.solvedToday}/$dailyGoal",
                        label = "Today"
                    )
                }
            }

            when (problemsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        ErrorBanner(message = problemsState.message)
                    }
                }
                is UiState.Success -> {
                    // Progress Ring Card
                    item {
                        SolvedBreakdownCard(stats = stats, dailyGoal = dailyGoal)
                    }

                    // Activity Heatmap (12 weeks)
                    item {
                        ActivityHeatmapCard(counts = stats.heatmapCounts)
                    }

                    // Smart AI Nudge for weakest topic
                    stats.weakestTag?.let { weakTag ->
                        item {
                            WeakTopicCoachCard(
                                tag = weakTag,
                                hasProblems = problemsState.data.isNotEmpty(),
                                onLearnClick = { onAskCoachWeakTopic(weakTag) }
                            )
                        }
                    }

                    if (problemsState.data.isEmpty()) {
                        item {
                            EmptyTrackerState(
                                title = "Build your DSA momentum",
                                body = "Add a LeetCode problem manually or grab curated essentials like Two Sum, LRU Cache, and Coin Change.",
                                primaryLabel = "Log Problem",
                                onPrimaryClick = onAddProblem,
                                secondaryLabel = "Essentials",
                                onSecondaryClick = onBrowseEssentials
                            )
                        }
                    } else {
                        // Topic Mastery Breakdown
                        if (stats.topicMastery.isNotEmpty()) {
                            item {
                                TopicMasteryCard(
                                    topics = stats.topicMastery.take(6),
                                    onTagClick = onQuickFilterTag
                                )
                            }
                        }

                        // Review Queue
                        if (stats.reviewQueue.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = null,
                                        tint = algo.review,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Needs Review & In Progress",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                            items(stats.reviewQueue.take(4), key = { it.id }) { problem ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, algo.borderSubtle, RoundedCornerShape(16.dp))
                                        .clickable { onProblemClick(problem) }
                                        .testTag("review_item_${problem.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (problem.problemNumber != null) {
                                                    Text(
                                                        text = "#${problem.problemNumber}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                DifficultyBadge(problem.difficultyEnum)
                                                StatusPill(problem.statusEnum)
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = problem.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "Open problem",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val algo = LocalAlgoColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, algo.borderSubtle, RoundedCornerShape(16.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SolvedBreakdownCard(stats: DashboardStats, dailyGoal: Int) {
    val algo = LocalAlgoColors.current
    val totalTarget = maxOf(stats.totalTracked, stats.totalSolved, 1)
    val easyRatio by animateFloatAsState(stats.easySolved.toFloat() / totalTarget, spring(), label = "easy")
    val medRatio by animateFloatAsState(stats.mediumSolved.toFloat() / totalTarget, spring(), label = "med")
    val hardRatio by animateFloatAsState(stats.hardSolved.toFloat() / totalTarget, spring(), label = "hard")

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, algo.borderSubtle, RoundedCornerShape(22.dp))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 11.dp.toPx()
                    val pad = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val topLeft = Offset(pad, pad)

                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )

                    var start = -90f
                    val easySweep = easyRatio * 360f
                    val medSweep = medRatio * 360f
                    val hardSweep = hardRatio * 360f

                    if (easySweep > 0.5f) {
                        drawArc(
                            color = algo.easy,
                            startAngle = start,
                            sweepAngle = easySweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                        start += easySweep
                    }
                    if (medSweep > 0.5f) {
                        drawArc(
                            color = algo.medium,
                            startAngle = start,
                            sweepAngle = medSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                        start += medSweep
                    }
                    if (hardSweep > 0.5f) {
                        drawArc(
                            color = algo.hard,
                            startAngle = start,
                            sweepAngle = hardSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${stats.totalSolved}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "of ${stats.totalTracked}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Solved Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                DifficultyBarRow("Easy", stats.easySolved, totalTarget, algo.easy)
                DifficultyBarRow("Medium", stats.mediumSolved, totalTarget, algo.medium)
                DifficultyBarRow("Hard", stats.hardSolved, totalTarget, algo.hard)
                Text(
                    text = "Daily target: ${stats.solvedToday}/$dailyGoal solved",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DifficultyBarRow(label: String, count: Int, total: Int, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = color, fontWeight = FontWeight.SemiBold)
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { (count.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
private fun ActivityHeatmapCard(counts: List<Int>) {
    val algo = LocalAlgoColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, algo.borderSubtle, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "12-Week Consistency",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${counts.sum()} logs",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                val cols = 12
                val rows = 7
                val gap = 4.dp.toPx()
                val cellW = (size.width - gap * (cols - 1)) / cols
                val cellH = (size.height - gap * (rows - 1)) / rows
                val cellSize = minOf(cellW, cellH)
                val gridW = cellSize * cols + gap * (cols - 1)
                val startX = (size.width - gridW) / 2f

                for (col in 0 until cols) {
                    for (row in 0 until rows) {
                        val idx = col * rows + row
                        val value = counts.getOrElse(idx) { 0 }
                        val color = when {
                            value <= 0 -> algo.heatLevel0
                            value == 1 -> algo.heatLevel1
                            value == 2 -> algo.heatLevel2
                            value == 3 -> algo.heatLevel3
                            else -> algo.heatLevel4
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(startX + col * (cellSize + gap), row * (cellSize + gap)),
                            size = Size(cellSize, cellSize),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Less", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(6.dp))
                listOf(algo.heatLevel0, algo.heatLevel1, algo.heatLevel2, algo.heatLevel3, algo.heatLevel4).forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(c)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text("More", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun WeakTopicCoachCard(
    tag: String,
    hasProblems: Boolean,
    onLearnClick: () -> Unit
) {
    val algo = LocalAlgoColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(algo.aiContainer, MaterialTheme.colorScheme.surface)
                )
            )
            .border(1.dp, algo.aiAccent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(algo.aiAccent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = algo.aiAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (hasProblems) "Focus Recommendation" else "Start With a Core Pattern",
                    style = MaterialTheme.typography.labelSmall,
                    color = algo.aiAccent
                )
                Text(
                    text = "Master $tag",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Get an intuition-first breakdown and dry run.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onLearnClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = algo.aiAccent,
                    contentColor = Color(0xFF041C2B)
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("dashboard_ai_nudge_button")
            ) {
                Text("Explain", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TopicMasteryCard(
    topics: List<TopicMastery>,
    onTagClick: (String) -> Unit
) {
    val algo = LocalAlgoColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, algo.borderSubtle, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Pattern Mastery",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            topics.forEach { mastery ->
                val pct = mastery.solved.toFloat() / mastery.total.coerceAtLeast(1)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTagClick(mastery.tag) }
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = mastery.tag,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${mastery.solved}/${mastery.total} solved",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { pct.coerceIn(0f, 1f) },
                        color = if (pct >= 0.7f) algo.easy else if (pct >= 0.4f) algo.medium else algo.aiAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}
