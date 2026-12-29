package com.example.ui.coach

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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChatTurn
import com.example.data.CoachMode
import com.example.data.CoachUiState
import com.example.data.DashboardStats
import com.example.data.SavedExplanation
import com.example.data.UiState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.RichMarkdownText
import com.example.ui.components.TagChip
import com.example.ui.theme.LocalAlgoColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachScreen(
    mode: CoachMode,
    topicInput: String,
    contextInput: String,
    coachUiState: CoachUiState,
    chatHistory: List<ChatTurn>,
    explanationsState: UiState<List<SavedExplanation>>,
    stats: DashboardStats,
    onModeChange: (CoachMode) -> Unit,
    onTopicChange: (String) -> Unit,
    onContextChange: (String) -> Unit,
    onAskCoach: () -> Unit,
    onQuickPrompt: (String, CoachMode) -> Unit,
    onSaveToJournal: () -> Unit,
    onClearChat: () -> Unit,
    onDeleteExplanation: (String) -> Unit
) {
    val algo = LocalAlgoColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Mentor, 1 = Saved Journal
    val savedCount = (explanationsState as? UiState.Success)?.data?.size ?: 0
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_coach)
    } else null

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Sub-tab switch: Mentor vs Saved Notes
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = algo.aiAccent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("AI Mentor") },
                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("coach_tab_mentor")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Journal ($savedCount)") },
                    icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("coach_tab_journal")
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Hero Banner
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 6.2f)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, algo.aiAccent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        ) {
                            AsyncImage(
                                model = R.drawable.img_ai_coach,
                                contentDescription = "AI neural intuition artwork",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xE60B0F17),
                                                Color(0xAA0B0F17),
                                                Color(0x330B0F17)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(18.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.coach_banner_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = stringResource(R.string.coach_banner_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                        }
                    }

                    // Mode Selector Row
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CoachMode.entries) { m ->
                                FilterChip(
                                    selected = mode == m,
                                    onClick = { onModeChange(m) },
                                    label = { Text(m.label) },
                                    modifier = Modifier.testTag("coach_mode_${m.name.lowercase()}")
                                )
                            }
                        }
                    }

                    // Input Card
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, algo.borderSubtle, RoundedCornerShape(20.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = mode.shortHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = algo.aiAccent
                                )
                                OutlinedTextField(
                                    value = topicInput,
                                    onValueChange = onTopicChange,
                                    label = {
                                        Text(
                                            if (mode == CoachMode.CHAT) "Ask any DSA follow-up question..."
                                            else "Problem name or DSA concept"
                                        )
                                    },
                                    placeholder = { Text("e.g., Sliding Window, LRU Cache, Dijkstra...") },
                                    maxLines = 3,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = algo.aiAccent,
                                        unfocusedBorderColor = algo.borderSubtle
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("coach_topic_input")
                                )
                                if (mode != CoachMode.CHAT) {
                                    OutlinedTextField(
                                        value = contextInput,
                                        onValueChange = onContextChange,
                                        label = {
                                            Text(
                                                if (mode == CoachMode.REVIEW) "Paste your code or approach *"
                                                else "Optional context, stuck point, or code"
                                            )
                                        },
                                        minLines = 2,
                                        maxLines = 5,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = algo.aiAccent,
                                            unfocusedBorderColor = algo.borderSubtle
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (mode == CoachMode.CHAT && chatHistory.isNotEmpty()) {
                                        OutlinedButton(
                                            onClick = onClearChat,
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear chat", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Button(
                                        onClick = onAskCoach,
                                        enabled = coachUiState !is CoachUiState.Loading &&
                                            coachUiState !is CoachUiState.Streaming,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = algo.aiAccent,
                                            contentColor = Color(0xFF041C2B)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("coach_submit_button")
                                    ) {
                                        Icon(
                                            imageVector = if (mode == CoachMode.CHAT) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = when (mode) {
                                                CoachMode.EXPLAIN -> "Help Me Understand"
                                                CoachMode.HINTS -> "Give Me Hints"
                                                CoachMode.REVIEW -> "Review My Approach"
                                                CoachMode.QUIZ -> "Generate Mini-Quiz"
                                                CoachMode.CHAT -> "Send Message"
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick Smart Suggestions
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Quick Intuition Prompts",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val suggestions = buildList {
                                stats.weakestTag?.let { add("Master $it pattern" to CoachMode.EXPLAIN) }
                                add("When to use Sliding Window vs Two Pointers" to CoachMode.EXPLAIN)
                                add("Dynamic Programming memoization vs tabulation" to CoachMode.EXPLAIN)
                                add("LRU Cache hints (no spoilers)" to CoachMode.HINTS)
                                add("Graph BFS vs DFS quiz" to CoachMode.QUIZ)
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                suggestions.forEach { (promptLabel, targetMode) ->
                                    TagChip(
                                        label = promptLabel,
                                        onClick = { onQuickPrompt(promptLabel, targetMode) }
                                    )
                                }
                            }
                        }
                    }

                    // Multi-turn chat transcript (when in CHAT mode)
                    if (mode == CoachMode.CHAT && chatHistory.isNotEmpty()) {
                        items(chatHistory) { turn ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    color = if (turn.isUser) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .widthIn(max = 560.dp)
                                        .border(
                                            1.dp,
                                            if (turn.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else algo.borderSubtle,
                                            RoundedCornerShape(16.dp)
                                        )
                                ) {
                                    Box(modifier = Modifier.padding(14.dp)) {
                                        if (turn.isUser) {
                                            Text(
                                                text = turn.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        } else {
                                            RichMarkdownText(turn.text)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Streaming / Result Card
                    item {
                        when (coachUiState) {
                            is CoachUiState.Idle -> Unit
                            is CoachUiState.Loading -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, algo.aiAccent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp,
                                            color = algo.aiAccent
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "Building your intuition breakdown...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            is CoachUiState.Streaming -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, algo.aiAccent.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp,
                                                color = algo.aiAccent
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Streaming explanation...",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = algo.aiAccent
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        RichMarkdownText(coachUiState.text)
                                    }
                                }
                            }
                            is CoachUiState.Success -> {
                                if (mode != CoachMode.CHAT) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, algo.aiAccent.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                            .testTag("coach_response_card")
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = coachUiState.mode.label.uppercase(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = algo.aiAccent
                                                    )
                                                    Text(
                                                        text = coachUiState.topic,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = onSaveToJournal,
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.testTag("save_explanation_button")
                                                ) {
                                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Save")
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))
                                            RichMarkdownText(coachUiState.text)
                                        }
                                    }
                                }
                            }
                            is CoachUiState.Error -> {
                                ErrorBanner(
                                    message = coachUiState.message,
                                    onRetry = onAskCoach
                                )
                            }
                        }
                    }
                }
            } else {
                // Saved Study Journal Tab
                when (explanationsState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> {
                        ErrorBanner(
                            message = explanationsState.message,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    is UiState.Success -> {
                        if (explanationsState.data.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = algo.aiAccent,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("No saved explanations yet", style = MaterialTheme.typography.titleLarge)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "Ask the AI Mentor about any problem or tag, then tap Save to keep it in your personal study journal.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(explanationsState.data, key = { it.id }) { saved ->
                                    SavedExplanationCard(
                                        item = saved,
                                        onDelete = { onDeleteExplanation(saved.id) }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedExplanationCard(
    item: SavedExplanation,
    onDelete: () -> Unit
) {
    val algo = LocalAlgoColors.current
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, algo.borderSubtle, RoundedCornerShape(18.dp))
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.modeEnum.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = algo.aiAccent
                    )
                    Text(
                        text = item.topic,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand"
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error)
                }
            }
            if (item.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.tags.forEach { TagChip(it) }
                }
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                RichMarkdownText(item.content)
            }
        }
    }
}
