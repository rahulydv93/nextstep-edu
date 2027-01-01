package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CollegeEntity
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatLpa
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess

private val checkerExams = listOf("JEE Main", "JEE Advanced", "NEET UG", "CAT", "CUET")
private val checkerCategories = listOf("General", "EWS", "OBC-NCL", "SC", "ST")

private data class MatchResult(
    val college: CollegeEntity,
    val band: String, // "Dream", "Target", "Safe"
    val estimatedNote: String,
)

@Composable
fun RankCheckerScreen(
    colleges: List<CollegeEntity>,
    onOpenCollege: (Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedExam by remember { mutableStateOf("JEE Main") }
    var selectedCategory by remember { mutableStateOf("General") }
    var inputScore by remember { mutableStateOf("") }
    var hasSearched by remember { mutableStateOf(false) }

    val inputLabel = when (selectedExam) {
        "JEE Main", "CAT", "CUET" -> "Your Percentile (0 – 100)"
        "JEE Advanced" -> "Your Estimated All-India Rank (AIR)"
        "NEET UG" -> "Your NEET Score (0 – 720)"
        else -> "Score / Rank"
    }

    val categoryBoost = when (selectedCategory) {
        "EWS" -> 1.5
        "OBC-NCL" -> 2.8
        "SC" -> 7.5
        "ST" -> 11.0
        else -> 0.0
    }

    val matches = remember(selectedExam, selectedCategory, inputScore, hasSearched, colleges) {
        if (!hasSearched) return@remember emptyList<MatchResult>()
        val raw = inputScore.trim().toDoubleOrNull() ?: return@remember emptyList<MatchResult>()

        val eligibleColleges = colleges.filter { c ->
            c.examsAcceptedCsv.contains(selectedExam, ignoreCase = true) ||
                (selectedExam == "CUET" && c.category in listOf("Government", "Private")) ||
                (selectedExam == "CAT" && c.category == "Management") ||
                (selectedExam == "NEET UG" && c.category == "Medical")
        }.sortedByDescending { it.averagePackageLpa }

        // Convert user input to a normalized 0..100 competitiveness score (higher = stronger)
        val userStrength = when (selectedExam) {
            "JEE Main", "CAT", "CUET" -> (raw.coerceIn(0.0, 100.0) + categoryBoost).coerceAtMost(100.0)
            "NEET UG" -> {
                val basePct = (raw.coerceIn(0.0, 720.0) / 720.0) * 100.0
                (basePct + categoryBoost * 0.7).coerceAtMost(100.0)
            }
            "JEE Advanced" -> {
                val rank = raw.coerceAtLeast(1.0)
                val adjustedRank = rank / when (selectedCategory) {
                    "EWS" -> 1.25
                    "OBC-NCL" -> 1.55
                    "SC" -> 2.8
                    "ST" -> 4.2
                    else -> 1.0
                }
                when {
                    adjustedRank <= 1200 -> 99.0
                    adjustedRank <= 3500 -> 95.0
                    adjustedRank <= 7500 -> 90.0
                    adjustedRank <= 12000 -> 84.0
                    adjustedRank <= 18000 -> 78.0
                    else -> 70.0
                }
            }
            else -> raw.coerceIn(0.0, 100.0)
        }

        val total = eligibleColleges.size.coerceAtLeast(1)
        eligibleColleges.mapIndexedNotNull { idx, college ->
            val rankFactor = 1.0 - (idx.toDouble() / total)
            val estCutoffStrength = when (selectedExam) {
                "JEE Advanced" -> 76.0 + (rankFactor * 22.0)
                "NEET UG" -> 64.0 + (rankFactor * 30.0)
                "CAT" -> 74.0 + (rankFactor * 24.0)
                "CUET" -> 62.0 + (rankFactor * 32.0)
                else -> 68.0 + (rankFactor * 29.0)
            }
            val diff = userStrength - estCutoffStrength
            when {
                diff >= 2.5 -> MatchResult(college, "Safe", "Good estimated chance ($selectedCategory ref)")
                diff >= -4.0 -> MatchResult(college, "Target", "Competitive range ($selectedCategory ref)")
                diff >= -11.0 -> MatchResult(college, "Dream", "Stretch option — keep backup")
                else -> null
            }
        }.take(24)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Rank & Eligibility Checker",
            subtitle = "Estimated Dream, Target & Safe matches",
            onBack = onBack,
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    DemoNoticeBanner(
                        text = "Estimated Reference Only: Cutoff bands are approximate indicators to help shortlist Dream, Target, and Safe institutes. Always confirm exact closing ranks on JoSAA, MCC, or official portals.",
                        isWarning = true,
                    )
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("Select Entrance Exam", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(checkerExams) { exam ->
                                    FilterChip(
                                        selected = selectedExam == exam,
                                        onClick = {
                                            selectedExam = exam
                                            hasSearched = false
                                        },
                                        label = { Text(exam) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                            }

                            Text("Category", style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(checkerCategories) { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = inputScore,
                                onValueChange = { inputScore = it },
                                label = { Text(inputLabel) },
                                placeholder = {
                                    Text(
                                        when (selectedExam) {
                                            "JEE Advanced" -> "e.g. 4500"
                                            "NEET UG" -> "e.g. 645"
                                            else -> "e.g. 96.5"
                                        }
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("rank_checker_input"),
                            )

                            Button(
                                onClick = { hasSearched = true },
                                enabled = inputScore.trim().toDoubleOrNull() != null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("rank_checker_submit"),
                            ) {
                                Icon(Icons.Rounded.Search, null)
                                Text("  Check Estimated Matches")
                            }
                        }
                    }
                }

                if (hasSearched) {
                    if (matches.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Search,
                                title = "No close matches for this input",
                                description = "Try adjusting your percentile/rank or explore state & private options in the College Finder.",
                            )
                        }
                    } else {
                        item {
                            val safeCount = matches.count { it.band == "Safe" }
                            val targetCount = matches.count { it.band == "Target" }
                            val dreamCount = matches.count { it.band == "Dream" }
                            Text(
                                text = "Matches: $dreamCount Dream · $targetCount Target · $safeCount Safe",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        items(matches, key = { it.college.id }) { m ->
                            val (bg, fg) = when (m.band) {
                                "Safe" -> EmeraldContainer to EmeraldSuccess
                                "Target" -> MaterialTheme.colorScheme.primaryContainer to BrandBlue
                                else -> AmberContainer to AmberHighlight
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenCollege(m.college.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            PillBadge(m.band, bg, fg)
                                            PillBadge(m.college.category)
                                        }
                                        Text(m.college.shortName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${m.college.city}, ${m.college.state} · Avg ₹${formatLpa(m.college.averagePackageLpa)}L · Fees ₹${formatLpa(m.college.annualFeesLakhs)}L/yr",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            m.estimatedNote,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = fg,
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Open college", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
