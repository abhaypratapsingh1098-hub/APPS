package com.example.ui.compete

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DashboardStats
import com.example.data.DsaCatalog
import com.example.data.LeaderboardSort
import com.example.data.PublicProfile
import com.example.data.Sprint
import com.example.data.UiState
import com.example.ui.components.ErrorBanner
import com.example.ui.theme.BronzeMedal
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAlgoColors
import com.example.ui.theme.SilverMedal

@Composable
fun LeaderboardScreen(
    currentUserId: String,
    myProfile: PublicProfile?,
    myStats: DashboardStats,
    leaderboardState: UiState<List<PublicProfile>>,
    sortedLeaderboard: List<PublicProfile>,
    sortMode: LeaderboardSort,
    sprintsState: UiState<List<Sprint>>,
    onSortChange: (LeaderboardSort) -> Unit,
    onOpenProfile: () -> Unit,
    onCreateSprint: (String, String, Int, (String) -> Unit) -> Unit,
    onJoinSprint: (String, () -> Unit) -> Unit,
    onDeleteSprint: (String) -> Unit
) {
    val algo = LocalAlgoColors.current
    var comparingProfile by remember { mutableStateOf<PublicProfile?>(null) }
    var showCreateSprint by remember { mutableStateOf(false) }
    var showJoinSprint by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.leaderboard_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val myRank = sortedLeaderboard.indexOfFirst { it.userId == currentUserId }
                        Text(
                            text = if (myRank >= 0) "Your rank: #${myRank + 1} · ${myStats.xpScore} XP"
                            else "Compete live with peers worldwide",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onOpenProfile, modifier = Modifier.testTag("compete_profile_button")) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Edit coder profile")
                    }
                }
            }

            // Sort chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LeaderboardSort.entries) { mode ->
                        FilterChip(
                            selected = sortMode == mode,
                            onClick = { onSortChange(mode) },
                            label = { Text("By ${mode.label}") },
                            modifier = Modifier.testTag("sort_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            // Podium + Ranked List
            when (leaderboardState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                    }
                }
                is UiState.Error -> {
                    item { ErrorBanner(leaderboardState.message) }
                }
                is UiState.Success -> {
                    if (sortedLeaderboard.isNotEmpty()) {
                        // Top 3 Podium
                        item {
                            PodiumRow(
                                topThree = sortedLeaderboard.take(3),
                                currentUserId = currentUserId,
                                sortMode = sortMode,
                                onSelect = { comparingProfile = it }
                            )
                        }

                        // Remaining ranked rows (or all if user taps to compare)
                        itemsIndexed(sortedLeaderboard, key = { _, p -> p.userId }) { idx, profile ->
                            LeaderboardRow(
                                rank = idx + 1,
                                profile = profile,
                                isMe = profile.userId == currentUserId,
                                sortMode = sortMode,
                                onClick = {
                                    if (profile.userId != currentUserId) {
                                        comparingProfile = profile
                                    } else {
                                        onOpenProfile()
                                    }
                                }
                            )
                        }
                    } else {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, algo.borderSubtle, RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldMedal, modifier = Modifier.size(36.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Be #1 on the board!", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Log problems to build XP and share your handle with friends to compete.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Study Sprints Section
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = algo.aiAccent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.sprints_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showJoinSprint = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("join_sprint_button")
                        ) {
                            Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Join")
                        }
                        Button(
                            onClick = { showCreateSprint = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("create_sprint_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New")
                        }
                    }
                }
            }

            when (sprintsState) {
                is UiState.Loading -> Unit
                is UiState.Error -> item { ErrorBanner(sprintsState.message) }
                is UiState.Success -> {
                    if (sprintsState.data.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, algo.borderSubtle, RoundedCornerShape(18.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Challenge friends with a Sprint", style = MaterialTheme.typography.titleSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Create a shared goal room with a 6-character invite code (e.g., DP Week — 10 problems) or join a friend's room.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(sprintsState.data, key = { it.id }) { sprint ->
                            SprintCard(
                                sprint = sprint,
                                isOwner = sprint.ownerId == currentUserId,
                                mySolvedCount = myStats.totalSolved,
                                onDelete = { onDeleteSprint(sprint.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    comparingProfile?.let { rival ->
        CompareProfilesSheet(
            me = myProfile,
            myStats = myStats,
            rival = rival,
            onDismiss = { comparingProfile = null }
        )
    }

    if (showCreateSprint) {
        CreateSprintSheet(
            onDismiss = { showCreateSprint = false },
            onCreate = { title, tag, target ->
                onCreateSprint(title, tag, target) { showCreateSprint = false }
            }
        )
    }

    if (showJoinSprint) {
        JoinSprintSheet(
            onDismiss = { showJoinSprint = false },
            onJoin = { code ->
                onJoinSprint(code) { showJoinSprint = false }
            }
        )
    }
}

@Composable
private fun PodiumRow(
    topThree: List<PublicProfile>,
    currentUserId: String,
    sortMode: LeaderboardSort,
    onSelect: (PublicProfile) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        topThree.forEachIndexed { idx, profile ->
            val medal = when (idx) {
                0 -> GoldMedal
                1 -> SilverMedal
                else -> BronzeMedal
            }
            val metricValue = when (sortMode) {
                LeaderboardSort.XP -> "${profile.xpScore} XP"
                LeaderboardSort.SOLVED -> "${profile.solvedCount} solved"
                LeaderboardSort.STREAK -> "${profile.streakDays}d"
                LeaderboardSort.HARD -> "${profile.hardCount} hard"
            }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = if (idx == 0) 2.dp else 1.dp,
                        color = medal.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelect(profile) }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = if (idx == 0) 16.dp else 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "#${idx + 1}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = medal
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    AvatarBadge(profile.photoUrl, medal, 44.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (profile.userId == currentUserId) "You" else profile.displayName.substringBefore(" "),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = metricValue,
                        style = MaterialTheme.typography.labelSmall,
                        color = medal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    profile: PublicProfile,
    isMe: Boolean,
    sortMode: LeaderboardSort,
    onClick: () -> Unit
) {
    val algo = LocalAlgoColors.current
    val highlight = if (isMe) MaterialTheme.colorScheme.primary else algo.borderSubtle
    Surface(
        color = if (isMe) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, highlight, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("leaderboard_row_${profile.userId}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$rank",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = when (rank) {
                    1 -> GoldMedal
                    2 -> SilverMedal
                    3 -> BronzeMedal
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.width(30.dp)
            )
            AvatarBadge(profile.photoUrl, highlight, 38.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMe) "${profile.displayName} (You)" else profile.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "@${profile.handle} · ${profile.topTag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (sortMode == LeaderboardSort.STREAK) Icons.Rounded.LocalFireDepartment else Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (sortMode == LeaderboardSort.STREAK) algo.medium else algo.easy,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = when (sortMode) {
                            LeaderboardSort.XP -> "${profile.xpScore}"
                            LeaderboardSort.SOLVED -> "${profile.solvedCount}"
                            LeaderboardSort.STREAK -> "${profile.streakDays}d"
                            LeaderboardSort.HARD -> "${profile.hardCount}"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "${profile.solvedCount} solved",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AvatarBadge(photoUrl: String?, borderColor: Color, size: androidx.compose.ui.unit.Dp) {
    if (!photoUrl.isNullOrBlank()) {
        AsyncImage(
            model = photoUrl,
            contentDescription = "Coder avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, borderColor, CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.5.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SprintCard(
    sprint: Sprint,
    isOwner: Boolean,
    mySolvedCount: Int,
    onDelete: () -> Unit
) {
    val algo = LocalAlgoColors.current
    val pct = (mySolvedCount.toFloat() / sprint.targetCount.coerceAtLeast(1L)).coerceIn(0f, 1f)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, algo.borderSubtle, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(sprint.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${sprint.tagFocus} · ${sprint.memberUids.size} coder${if (sprint.memberUids.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = algo.aiContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "CODE: ${sprint.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = algo.aiAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (isOwner) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete sprint", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            LinearProgressIndicator(
                progress = { pct },
                color = algo.easy,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )
            Text(
                text = "Your progress: ${minOf(mySolvedCount, sprint.targetCount.toInt())}/${sprint.targetCount} solved",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompareProfilesSheet(
    me: PublicProfile?,
    myStats: DashboardStats,
    rival: PublicProfile,
    onDismiss: () -> Unit
) {
    val algo = LocalAlgoColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Head-to-Head Comparison", style = MaterialTheme.typography.titleLarge)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(me?.displayName ?: "You", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text("VS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(rival.displayName, style = MaterialTheme.typography.titleSmall, color = algo.aiAccent)
            }
            CompareMetricBar("Pulse XP", myStats.xpScore, rival.xpScore.toInt())
            CompareMetricBar("Total Solved", myStats.totalSolved, rival.solvedCount.toInt())
            CompareMetricBar("Easy", myStats.easySolved, rival.easyCount.toInt())
            CompareMetricBar("Medium", myStats.mediumSolved, rival.mediumCount.toInt())
            CompareMetricBar("Hard", myStats.hardSolved, rival.hardCount.toInt())
            CompareMetricBar("Streak (days)", myStats.streakDays, rival.streakDays.toInt())
            Text(
                text = "Rival top pattern: ${rival.topTag} · Track: ${rival.targetTrack}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompareMetricBar(label: String, myVal: Int, rivalVal: Int) {
    val algo = LocalAlgoColors.current
    val max = maxOf(myVal, rivalVal, 1).toFloat()
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("$myVal", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$rivalVal", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = algo.aiAccent)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(
                progress = { myVal / max },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
            LinearProgressIndicator(
                progress = { rivalVal / max },
                color = algo.aiAccent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreateSprintSheet(
    onDismiss: () -> Unit,
    onCreate: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Dynamic Programming") }
    var targetStr by remember { mutableStateOf("10") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Create Study Sprint", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text("Sprint Name") },
                placeholder = { Text("e.g., Weekend Graph Grind") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = targetStr,
                onValueChange = { if (it.length <= 3) targetStr = it.filter(Char::isDigit) },
                label = { Text("Target Solved Count (1-200)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text("Focus Tag", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DsaCatalog.ALL_TAGS.take(8).forEach { t ->
                    FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t) })
                }
            }
            Button(
                onClick = { onCreate(title, tag, (targetStr.toIntOrNull() ?: 10).coerceIn(1, 200)) },
                enabled = title.trim().length >= 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Create & Generate Invite Code")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JoinSprintSheet(
    onDismiss: () -> Unit,
    onJoin: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Join Study Sprint", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.uppercase().take(12) },
                label = { Text("6-Character Invite Code") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onJoin(code) },
                enabled = code.trim().length >= 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Join Sprint")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsSheet(
    fallbackDisplayName: String,
    profile: PublicProfile?,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSave: (String, String, Int, String, Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    var displayName by remember { mutableStateOf(profile?.displayName ?: fallbackDisplayName) }
    var handle by remember { mutableStateOf(profile?.handle ?: "coder_${fallbackDisplayName.lowercase().take(4)}") }
    var dailyGoal by remember { mutableIntStateOf((profile?.dailyGoal ?: 2L).toInt()) }
    var targetTrack by remember { mutableStateOf(profile?.targetTrack ?: "FAANG Prep") }
    var isPublic by remember { mutableStateOf((profile?.visibility ?: "public") == "public") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.profile_settings), style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(60) },
                label = { Text("Public Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = handle,
                onValueChange = { handle = it.lowercase().replace(" ", "_").take(30) },
                label = { Text("Handle") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Target Track", style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DsaCatalog.TARGET_TRACKS.forEach { t ->
                    FilterChip(selected = targetTrack == t, onClick = { targetTrack = t }, label = { Text(t) })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Goal: $dailyGoal problems", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { if (dailyGoal > 1) dailyGoal-- }) { Text("-") }
                    OutlinedButton(onClick = { if (dailyGoal < 20) dailyGoal++ }) { Text("+") }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Appear on Public Leaderboard", style = MaterialTheme.typography.titleSmall)
                    Text("Email is never shared publicly.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = isPublic, onCheckedChange = { isPublic = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Obsidian Dark Theme", style = MaterialTheme.typography.titleSmall)
                Switch(checked = darkTheme, onCheckedChange = { onToggleTheme() })
            }

            Button(
                onClick = { onSave(displayName, handle, dailyGoal, targetTrack, isPublic) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Save Profile")
            }

            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out))
            }
        }
    }
}
