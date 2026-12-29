package com.example.ui.problems

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Difficulty
import com.example.data.DsaCatalog
import com.example.data.Platform
import com.example.data.Problem
import com.example.data.ProblemStatus
import com.example.ui.components.TagChip
import com.example.ui.theme.LocalAlgoColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProblemEditorSheet(
    editingProblem: Problem?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        title: String,
        problemNumber: Int?,
        platform: Platform,
        difficulty: Difficulty,
        status: ProblemStatus,
        tags: List<String>,
        url: String?,
        timeComplexity: String?,
        spaceComplexity: String?,
        notes: String?,
        solutionSnippet: String?,
        attempts: Int,
        confidence: Int,
        bookmarked: Boolean,
        preserveSolvedAt: com.google.firebase.Timestamp?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val algo = LocalAlgoColors.current

    var title by remember { mutableStateOf(editingProblem?.title ?: "") }
    var numberStr by remember { mutableStateOf(editingProblem?.problemNumber?.toString() ?: "") }
    var platform by remember { mutableStateOf(editingProblem?.platformEnum ?: Platform.LEETCODE) }
    var difficulty by remember { mutableStateOf(editingProblem?.difficultyEnum ?: Difficulty.MEDIUM) }
    var status by remember { mutableStateOf(editingProblem?.statusEnum ?: ProblemStatus.SOLVED) }
    var selectedTags by remember { mutableStateOf(editingProblem?.tags?.toSet() ?: setOf("Arrays")) }
    var timeComplexity by remember { mutableStateOf(editingProblem?.timeComplexity ?: "O(n)") }
    var spaceComplexity by remember { mutableStateOf(editingProblem?.spaceComplexity ?: "O(1)") }
    var url by remember { mutableStateOf(editingProblem?.url ?: "") }
    var notes by remember { mutableStateOf(editingProblem?.notes ?: "") }
    var snippet by remember { mutableStateOf(editingProblem?.solutionSnippet ?: "") }
    var attempts by remember { mutableIntStateOf((editingProblem?.attempts ?: 1L).toInt()) }
    var confidence by remember { mutableIntStateOf((editingProblem?.confidence ?: 3L).toInt()) }
    var bookmarked by remember { mutableStateOf(editingProblem?.bookmarked ?: false) }
    var titleError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editingProblem == null) "Log DSA Problem" else "Edit Problem",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = numberStr,
                    onValueChange = { if (it.length <= 5) numberStr = it.filter(Char::isDigit) },
                    label = { Text("#") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(88.dp)
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(150)
                        titleError = false
                    },
                    label = { Text("Problem Title *") },
                    isError = titleError,
                    supportingText = if (titleError) { { Text("Title is required") } } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_title_input")
                )
            }

            // Platform
            Text("Platform", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Platform.entries.forEach { p ->
                    FilterChip(
                        selected = platform == p,
                        onClick = { platform = p },
                        label = { Text(p.label) }
                    )
                }
            }

            // Difficulty
            Text("Difficulty", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Difficulty.entries.forEach { d ->
                    FilterChip(
                        selected = difficulty == d,
                        onClick = { difficulty = d },
                        label = { Text(d.label) },
                        modifier = Modifier.testTag("editor_diff_${d.name.lowercase()}")
                    )
                }
            }

            // Status
            Text("Status", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProblemStatus.entries.forEach { s ->
                    FilterChip(
                        selected = status == s,
                        onClick = { status = s },
                        label = { Text(s.label) },
                        modifier = Modifier.testTag("editor_status_${s.name.lowercase()}")
                    )
                }
            }

            // Tags multi-select (up to 10)
            Text(
                "DSA Tags (${selectedTags.size}/10)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DsaCatalog.ALL_TAGS.forEach { tag ->
                    val isSelected = tag in selectedTags
                    TagChip(
                        label = tag,
                        selected = isSelected,
                        onClick = {
                            selectedTags = when {
                                isSelected -> selectedTags - tag
                                selectedTags.size < 10 -> selectedTags + tag
                                else -> selectedTags
                            }
                        }
                    )
                }
            }

            // Complexity
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = timeComplexity,
                    onValueChange = { timeComplexity = it.take(60) },
                    label = { Text("Time Big-O") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = spaceComplexity,
                    onValueChange = { spaceComplexity = it.take(60) },
                    label = { Text("Space Big-O") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DsaCatalog.COMPLEXITY_PRESETS.forEach { preset ->
                    FilterChip(
                        selected = timeComplexity == preset,
                        onClick = { timeComplexity = preset },
                        label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Attempts & Confidence
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Attempts", style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = { if (attempts > 0) attempts-- }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease attempts")
                    }
                    Text("$attempts", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { if (attempts < 999) attempts++ }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase attempts")
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Save", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(checked = bookmarked, onCheckedChange = { bookmarked = it })
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Confidence:", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.width(8.dp))
                (1..5).forEach { star ->
                    IconButton(onClick = { confidence = star }) {
                        Icon(
                            imageVector = if (star <= confidence) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "Confidence $star",
                            tint = if (star <= confidence) algo.medium else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(4000) },
                label = { Text("Intuition, Approach & Pitfalls") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = snippet,
                onValueChange = { snippet = it.take(8000) },
                label = { Text("Key Code / Pseudocode (optional)") },
                minLines = 2,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = url,
                onValueChange = { url = it.take(500) },
                label = { Text("Problem URL (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (title.trim().isEmpty()) {
                            titleError = true
                            return@Button
                        }
                        onSave(
                            editingProblem?.id,
                            title,
                            numberStr.toIntOrNull(),
                            platform,
                            difficulty,
                            status,
                            selectedTags.toList(),
                            url,
                            timeComplexity,
                            spaceComplexity,
                            notes,
                            snippet,
                            attempts,
                            confidence,
                            bookmarked,
                            editingProblem?.solvedAt
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_save_button")
                ) {
                    Text(if (editingProblem == null) "Log Problem" else "Save Changes")
                }
            }
        }
    }
}
