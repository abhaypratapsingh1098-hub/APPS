package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pending
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Difficulty
import com.example.data.ProblemStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAlgoColors

@Composable
fun DifficultyBadge(
    difficulty: Difficulty,
    modifier: Modifier = Modifier
) {
    val algo = LocalAlgoColors.current
    val (fg, bg) = when (difficulty) {
        Difficulty.EASY -> algo.easy to algo.easyContainer
        Difficulty.MEDIUM -> algo.medium to algo.mediumContainer
        Difficulty.HARD -> algo.hard to algo.hardContainer
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = difficulty.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun StatusPill(
    status: ProblemStatus,
    modifier: Modifier = Modifier
) {
    val algo = LocalAlgoColors.current
    val (icon, fg, bg) = when (status) {
        ProblemStatus.SOLVED -> Triple(Icons.Rounded.CheckCircle, algo.easy, algo.easyContainer)
        ProblemStatus.REVIEW -> Triple(Icons.Rounded.Replay, algo.review, algo.reviewContainer)
        ProblemStatus.IN_PROGRESS -> Triple(Icons.Rounded.Pending, algo.medium, algo.mediumContainer)
        ProblemStatus.TODO -> Triple(
            Icons.Rounded.RadioButtonUnchecked,
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.surfaceVariant
        )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = status.label,
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun TagChip(
    label: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val algo = LocalAlgoColors.current
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) MaterialTheme.colorScheme.primary else algo.borderSubtle

    val baseModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(0.75.dp, border, RoundedCornerShape(8.dp))
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = baseModifier.padding(
            horizontal = if (onClick != null) 12.dp else 8.dp,
            vertical = if (onClick != null) 8.dp else 4.dp
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (count != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else fg.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun EmptyTrackerState(
    title: String,
    body: String,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val algo = LocalAlgoColors.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_tracker)
    } else null

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, algo.borderSubtle, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = R.drawable.img_empty_tracker,
                contentDescription = "Balanced binary tree blocks illustration",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (secondaryLabel != null && onSecondaryClick != null) {
                    OutlinedButton(
                        onClick = onSecondaryClick,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(secondaryLabel)
                    }
                }
                Button(
                    onClick = onPrimaryClick,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(primaryLabel)
                }
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(onClick = onRetry) {
                    Text("Retry", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }
}

@Composable
fun RichMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val algo = LocalAlgoColors.current
    val segments = parseMarkdownSegments(markdown)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        segments.forEach { seg ->
            when (seg) {
                is MdSegment.Heading -> {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = seg.text,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = algo.aiAccent
                    )
                }
                is MdSegment.Bullet -> {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "•  ",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = formatInlineStyles(seg.text, algo.aiAccent, MaterialTheme.colorScheme.surfaceVariant),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                is MdSegment.CodeBlock -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF070A10))
                            .border(1.dp, algo.borderSubtle, RoundedCornerShape(12.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Column {
                            if (seg.lang.isNotBlank()) {
                                Text(
                                    text = seg.lang.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = algo.aiAccent.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                            Text(
                                text = seg.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
                is MdSegment.Paragraph -> {
                    Text(
                        text = formatInlineStyles(seg.text, algo.aiAccent, MaterialTheme.colorScheme.surfaceVariant),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private sealed interface MdSegment {
    data class Heading(val text: String) : MdSegment
    data class Bullet(val text: String) : MdSegment
    data class CodeBlock(val lang: String, val code: String) : MdSegment
    data class Paragraph(val text: String) : MdSegment
}

private fun parseMarkdownSegments(input: String): List<MdSegment> {
    val lines = input.lines()
    val result = mutableListOf<MdSegment>()
    var inCode = false
    var codeLang = ""
    val codeBuf = StringBuilder()

    for (rawLine in lines) {
        val trimmed = rawLine.trim()
        if (trimmed.startsWith("```")) {
            if (inCode) {
                result.add(MdSegment.CodeBlock(codeLang, codeBuf.toString().trimEnd()))
                codeBuf.clear()
                codeLang = ""
                inCode = false
            } else {
                inCode = true
                codeLang = trimmed.removePrefix("```").trim()
            }
            continue
        }
        if (inCode) {
            codeBuf.appendLine(rawLine)
            continue
        }
        if (trimmed.isEmpty()) continue
        when {
            trimmed.startsWith("### ") -> result.add(MdSegment.Heading(trimmed.removePrefix("### ").replace("**", "")))
            trimmed.startsWith("## ") -> result.add(MdSegment.Heading(trimmed.removePrefix("## ").replace("**", "")))
            trimmed.startsWith("# ") -> result.add(MdSegment.Heading(trimmed.removePrefix("# ").replace("**", "")))
            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> result.add(MdSegment.Bullet(trimmed.drop(2)))
            else -> result.add(MdSegment.Paragraph(trimmed))
        }
    }
    if (inCode && codeBuf.isNotEmpty()) {
        result.add(MdSegment.CodeBlock(codeLang, codeBuf.toString().trimEnd()))
    }
    return result
}

private fun formatInlineStyles(text: String, codeColor: Color, codeBg: Color) = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(text.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append("**")
                    i += 2
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = codeColor,
                            background = codeBg.copy(alpha = 0.7f)
                        )
                    ) {
                        append(" ${text.substring(i + 1, end)} ")
                    }
                    i = end + 1
                } else {
                    append('`')
                    i++
                }
            }
            else -> {
                append(text[i])
                i++
            }
        }
    }
}

@Composable
fun BookmarkIcon(bookmarked: Boolean, tint: Color = MaterialTheme.colorScheme.secondary) {
    if (bookmarked) {
        Icon(
            imageVector = Icons.Rounded.Bookmark,
            contentDescription = "Bookmarked",
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}
