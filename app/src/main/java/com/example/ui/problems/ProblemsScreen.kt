package com.example.ui.problems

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Difficulty
import com.example.data.DsaCatalog
import com.example.data.Problem
import com.example.data.ProblemStatus
import com.example.data.UiState
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.EmptyTrackerState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.TagChip
import com.example.ui.theme.LocalAlgoColors
import com.example.viewmodel.ProblemFilterState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProblemsScreen(
    problemsState: UiState<List<Problem>>,
    filteredProblems: List<Problem>,
    filterState: ProblemFilterState,
    tagCounts: Map<String, Int>,
    onSearchChange: (String) -> Unit,
    onToggleDifficulty: (Difficulty) -> Unit,
    onSelectStatus: (ProblemStatus?) -> Unit,
    onToggleTag: (String) -> Unit,
    onToggleMatchAllTags: () -> Unit,
    onToggleBookmarked: () -> Unit,
    onClearFilters: () -> Unit,
    onAddProblem: () -> Unit,
    onOpenEssentials: () -> Unit,
    onProblemClick: (Problem) -> Unit,
    onToggleSolved: (Problem) -> Unit,
    onToggleBookmarkProblem: (Problem) -> Unit,
    onUnderstandClick: (Problem) -> Unit
) {
    val algo = LocalAlgoColors.current
    var showTagSheet by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Problem Tracker",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val total = (problemsState as? UiState.Success)?.data?.size ?: 0
                    Text(
                        text = "${filteredProblems.size} showing of $total tracked",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenEssentials,
                    modifier = Modifier.testTag("browse_essentials_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryBooks,
                        contentDescription = "Browse curated essentials",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = { showTagSheet = true },
                    modifier = Modifier.testTag("open_tag_sheet_button")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Filter tags",
                            tint = if (filterState.selectedTags.isNotEmpty()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = filterState.query,
                onValueChange = onSearchChange,
                placeholder = { Text("Search title, #number, tag, or notes...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (filterState.query.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = algo.borderSubtle
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("problems_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Difficulty + Status + Bookmark quick row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Difficulty.entries) { diff ->
                    val selected = diff in filterState.selectedDifficulties
                    val tint = when (diff) {
                        Difficulty.EASY -> algo.easy
                        Difficulty.MEDIUM -> algo.medium
                        Difficulty.HARD -> algo.hard
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleDifficulty(diff) },
                        label = {
                            Text(
                                diff.label,
                                color = if (selected) tint else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.testTag("filter_diff_${diff.name.lowercase()}")
                    )
                }
                items(ProblemStatus.entries) { status ->
                    FilterChip(
                        selected = filterState.selectedStatus == status,
                        onClick = { onSelectStatus(status) },
                        label = { Text(status.label) },
                        modifier = Modifier.testTag("filter_status_${status.name.lowercase()}")
                    )
                }
                item {
                    FilterChip(
                        selected = filterState.onlyBookmarked,
                        onClick = onToggleBookmarked,
                        leadingIcon = {
                            Icon(
                                imageVector = if (filterState.onlyBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Saved") },
                        modifier = Modifier.testTag("filter_bookmarked")
                    )
                }
            }

            // Horizontal Tag Filter Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sortedTags = DsaCatalog.ALL_TAGS.sortedByDescending {
                    (if (it in filterState.selectedTags) 10000 else 0) + (tagCounts[it] ?: 0)
                }
                items(sortedTags) { tag ->
                    TagChip(
                        label = tag,
                        count = tagCounts[tag],
                        selected = tag in filterState.selectedTags,
                        onClick = { onToggleTag(tag) },
                        modifier = Modifier.testTag("tag_filter_$tag")
                    )
                }
            }

            // Active Filter Bar
            if (filterState.activeFilterCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = buildString {
                            append("${filterState.activeFilterCount} filter")
                            if (filterState.activeFilterCount > 1) append("s")
                            append(" active")
                            if (filterState.selectedTags.size > 1) {
                                append(if (filterState.matchAllTags) " · Match ALL tags" else " · Match ANY tag")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = onClearFilters,
                        modifier = Modifier.testTag("clear_all_filters_button")
                    ) {
                        Text(stringResource(R.string.clear_filters))
                    }
                }
            }

            // Problem List
            when (problemsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    ErrorBanner(
                        message = problemsState.message,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                is UiState.Success -> {
                    if (problemsState.data.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyTrackerState(
                                title = stringResource(R.string.empty_problems_title),
                                body = stringResource(R.string.empty_problems_body),
                                primaryLabel = stringResource(R.string.add_problem),
                                onPrimaryClick = onAddProblem,
                                secondaryLabel = stringResource(R.string.quick_pick_essentials),
                                onSecondaryClick = onOpenEssentials
                            )
                        }
                    } else if (filteredProblems.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyTrackerState(
                                title = stringResource(R.string.empty_filter_title),
                                body = stringResource(R.string.empty_filter_body),
                                primaryLabel = stringResource(R.string.clear_filters),
                                onPrimaryClick = onClearFilters
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 104.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredProblems, key = { it.id }) { problem ->
                                ProblemCard(
                                    problem = problem,
                                    onClick = { onProblemClick(problem) },
                                    onToggleSolved = { onToggleSolved(problem) },
                                    onToggleBookmark = { onToggleBookmarkProblem(problem) },
                                    onUnderstandClick = { onUnderstandClick(problem) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTagSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTagSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter by DSA Tags",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onClearFilters) {
                        Text("Reset")
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Strict AND matching",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Require problems to include every selected tag",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = filterState.matchAllTags,
                        onCheckedChange = { onToggleMatchAllTags() }
                    )
                }
                HorizontalDivider(color = algo.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DsaCatalog.ALL_TAGS.forEach { tag ->
                        TagChip(
                            label = tag,
                            count = tagCounts[tag],
                            selected = tag in filterState.selectedTags,
                            onClick = { onToggleTag(tag) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProblemCard(
    problem: Problem,
    onClick: () -> Unit,
    onToggleSolved: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUnderstandClick: () -> Unit
) {
    val algo = LocalAlgoColors.current
    val solved = problem.statusEnum == ProblemStatus.SOLVED

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (solved) algo.easy.copy(alpha = 0.35f) else algo.borderSubtle,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag("problem_card_${problem.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleSolved,
                    modifier = Modifier.testTag("toggle_solved_${problem.id}")
                ) {
                    Icon(
                        imageVector = if (solved) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (solved) "Mark for review" else "Mark solved",
                        tint = if (solved) algo.easy else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = problem.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_${problem.id}")
                ) {
                    Icon(
                        imageVector = if (problem.bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Toggle bookmark",
                        tint = if (problem.bookmarked) algo.medium else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (problem.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    problem.tags.take(4).forEach { tag ->
                        TagChip(label = tag)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = problem.platformEnum.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!problem.timeComplexity.isNullOrBlank()) {
                        Text(
                            text = "T:${problem.timeComplexity}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Confidence",
                            tint = algo.medium,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${problem.confidence}/5",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedButton(
                    onClick = onUnderstandClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("understand_button_${problem.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = algo.aiAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.understand),
                        style = MaterialTheme.typography.labelMedium,
                        color = algo.aiAccent
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CuratedEssentialsSheet(
    existingTitles: Set<String>,
    onAddEssential: (DsaCatalog.EssentialTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val algo = LocalAlgoColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Curated DSA Essentials",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap + to add classic interview problems straight into your tracker.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(DsaCatalog.CURATED_ESSENTIALS, key = { it.problemNumber }) { item ->
                    val alreadyAdded = item.title.lowercase() in existingTitles
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, algo.borderSubtle, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "#${item.problemNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    DifficultyBadge(item.difficulty)
                                    Text(
                                        text = item.timeComplexity,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item.tags.forEach { tag ->
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { if (!alreadyAdded) onAddEssential(item) },
                                enabled = !alreadyAdded,
                                modifier = Modifier.testTag("quick_add_${item.problemNumber}")
                            ) {
                                Icon(
                                    imageVector = if (alreadyAdded) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                    contentDescription = if (alreadyAdded) "Already added" else "Add problem",
                                    tint = if (alreadyAdded) algo.easy else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
