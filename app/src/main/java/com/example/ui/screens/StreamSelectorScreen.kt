package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.firebase.CloudStreamResult
import com.example.ui.components.PillBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SkyAccent

enum class StreamOption(
    val title: String,
    val shortLabel: String,
    val subjects: String,
    val topExams: String,
    val careers: String,
    val color: Color,
    val summary: String,
) {
    PCM(
        title = "Science (PCM)",
        shortLabel = "PCM",
        subjects = "Physics, Chemistry, Mathematics + CS/Economics",
        topExams = "JEE Main, JEE Advanced, BITSAT, NDA, CUET",
        careers = "Software Engineering, AI/Data Science, Architecture, Aviation, Defence",
        color = BrandBlue,
        summary = "Strong fit for analytical problem-solving, engineering, technology, and quantitative careers.",
    ),
    PCB(
        title = "Science (PCB)",
        shortLabel = "PCB",
        subjects = "Physics, Chemistry, Biology + Psychology/Maths",
        topExams = "NEET UG, AIIMS, IISER, CUET (Life Sciences)",
        careers = "MBBS Doctor, Dentist, Pharmacist, Biotech Research, Physiotherapy, Nursing",
        color = EmeraldSuccess,
        summary = "Ideal if you enjoy biology, healthcare, helping patients, or life-science research.",
    ),
    COMMERCE(
        title = "Commerce + Maths",
        shortLabel = "Commerce",
        subjects = "Accountancy, Business Studies, Economics, Applied/Core Maths",
        topExams = "CUET (SRCC/DU), IPMAT, CA Foundation, CAT (PG), CLAT",
        careers = "Chartered Accountant, Finance & Investment Banking, Analytics, MBA, Entrepreneurship",
        color = SkyAccent,
        summary = "Great launchpad for business, finance, economics, startups, and corporate leadership.",
    ),
    ARTS(
        title = "Arts / Humanities",
        shortLabel = "Arts",
        subjects = "Political Science, History, Economics, Psychology, Geography",
        topExams = "CUET, CLAT (Law), NID/UCEED (Design), UPSC (after grad)",
        careers = "Lawyer, Civil Services (IAS/IPS), Journalism, UX/Product Design, Psychology, Public Policy",
        color = Color(0xFF7C3AED),
        summary = "Strongest track for critical thinking, law, governance, creative design, and social impact.",
    ),
    POLYTECHNIC(
        title = "Polytechnic Diploma",
        shortLabel = "Diploma",
        subjects = "3-year Practical Diploma (CS, Mechanical, Civil, Electrical)",
        topExams = "State Polytechnic CET (JEECUP, DET, etc.) → Lateral B.Tech",
        careers = "Junior Engineer, Technician, Industrial Specialist, Early Earning or B.Tech Lateral Entry",
        color = Color(0xFFB45309),
        summary = "Hands-on, job-ready technical pathway right after Class 10 with option to join 2nd-year B.Tech.",
    ),
}

private data class QuizQuestion(
    val prompt: String,
    val choices: List<QuizChoice>,
)

private data class QuizChoice(
    val label: String,
    val weights: Map<StreamOption, Int>,
)

private val streamQuizQuestions = listOf(
    QuizQuestion(
        prompt = "1. Which school subject do you genuinely enjoy most?",
        choices = listOf(
            QuizChoice("Mathematics, Physics, coding or puzzles", mapOf(StreamOption.PCM to 3, StreamOption.COMMERCE to 1)),
            QuizChoice("Biology, human body, nature or lab work", mapOf(StreamOption.PCB to 3)),
            QuizChoice("Business news, numbers, budgeting & markets", mapOf(StreamOption.COMMERCE to 3)),
            QuizChoice("Stories, debate, history, society or drawing", mapOf(StreamOption.ARTS to 3)),
            QuizChoice("Building/fixing gadgets, machines or practical projects", mapOf(StreamOption.POLYTECHNIC to 3, StreamOption.PCM to 1)),
        ),
    ),
    QuizQuestion(
        prompt = "2. What kind of work excites you in the future?",
        choices = listOf(
            QuizChoice("Designing apps, rockets, EVs or smart systems", mapOf(StreamOption.PCM to 3, StreamOption.POLYTECHNIC to 1)),
            QuizChoice("Treating patients or discovering medicines", mapOf(StreamOption.PCB to 3)),
            QuizChoice("Running a company, investing or auditing", mapOf(StreamOption.COMMERCE to 3)),
            QuizChoice("Arguing law cases, policy, media or design", mapOf(StreamOption.ARTS to 3)),
            QuizChoice("Hands-on technical work & earning earlier", mapOf(StreamOption.POLYTECHNIC to 3)),
        ),
    ),
    QuizQuestion(
        prompt = "3. How comfortable are you with Maths right now?",
        choices = listOf(
            QuizChoice("Very strong — I enjoy algebra & geometry", mapOf(StreamOption.PCM to 3, StreamOption.COMMERCE to 2)),
            QuizChoice("Moderate — okay for practical calculations", mapOf(StreamOption.COMMERCE to 2, StreamOption.PCB to 1, StreamOption.POLYTECHNIC to 2)),
            QuizChoice("Prefer science concepts without heavy calculus", mapOf(StreamOption.PCB to 3)),
            QuizChoice("Prefer reading, writing & logical arguments over Maths", mapOf(StreamOption.ARTS to 3)),
        ),
    ),
    QuizQuestion(
        prompt = "4. How many years of higher study are you open to?",
        choices = listOf(
            QuizChoice("4 years (B.Tech / B.Sc / B.Arch)", mapOf(StreamOption.PCM to 3)),
            QuizChoice("5–8 years (MBBS / MD / Research)", mapOf(StreamOption.PCB to 3)),
            QuizChoice("3–5 years (B.Com / BBA / CA / MBA)", mapOf(StreamOption.COMMERCE to 3)),
            QuizChoice("3–5 years (BA / LLB / Design / Govt exams)", mapOf(StreamOption.ARTS to 3)),
            QuizChoice("3 years practical diploma, then job or lateral B.Tech", mapOf(StreamOption.POLYTECHNIC to 3)),
        ),
    ),
    QuizQuestion(
        prompt = "5. Which free-time project sounds most fun to you?",
        choices = listOf(
            QuizChoice("Coding a game or automating something", mapOf(StreamOption.PCM to 3, StreamOption.POLYTECHNIC to 1)),
            QuizChoice("Volunteering at a health camp or reading anatomy", mapOf(StreamOption.PCB to 3)),
            QuizChoice("Starting a small online store or tracking stocks", mapOf(StreamOption.COMMERCE to 3)),
            QuizChoice("Making a short film, poster or debate speech", mapOf(StreamOption.ARTS to 3)),
            QuizChoice("Repairing electronics, bikes or 3D-printing parts", mapOf(StreamOption.POLYTECHNIC to 3)),
        ),
    ),
    QuizQuestion(
        prompt = "6. Which entrance path appeals most after school?",
        choices = listOf(
            QuizChoice("JEE Main / JEE Advanced / BITSAT / NDA", mapOf(StreamOption.PCM to 3)),
            QuizChoice("NEET UG / IISER / Allied Health CUET", mapOf(StreamOption.PCB to 3)),
            QuizChoice("CA Foundation / CUET Commerce / IPMAT", mapOf(StreamOption.COMMERCE to 3)),
            QuizChoice("CLAT (Law) / UCEED (Design) / CUET / UPSC later", mapOf(StreamOption.ARTS to 3)),
            QuizChoice("State Polytechnic CET for direct technical skills", mapOf(StreamOption.POLYTECHNIC to 3)),
        ),
    ),
)

@Composable
fun StreamSelectorScreen(
    savedResults: List<CloudStreamResult>,
    onSaveResult: (stream: String, fitScore: Int, summary: String) -> Unit,
    onDeleteResult: (String) -> Unit,
    onAskAiWithPrompt: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var currentStep by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    val showResult = currentStep >= streamQuizQuestions.size

    val scoredStreams = remember(selectedAnswers.toMap()) {
        val raw = StreamOption.entries.associateWith { 0 }.toMutableMap()
        selectedAnswers.forEach { (qIdx, cIdx) ->
            val choice = streamQuizQuestions.getOrNull(qIdx)?.choices?.getOrNull(cIdx) ?: return@forEach
            choice.weights.forEach { (stream, weight) ->
                raw[stream] = (raw[stream] ?: 0) + weight
            }
        }
        val maxPossible = (streamQuizQuestions.size * 3).coerceAtLeast(1)
        StreamOption.entries
            .map { stream ->
                val pct = ((raw[stream] ?: 0) * 100f / maxPossible).toInt().coerceIn(0, 100)
                stream to pct
            }
            .sortedByDescending { it.second }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Class 10 Stream Selector",
            subtitle = "Find your best fit after Board Exams",
            onBack = onBack,
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!showResult) {
                    val question = streamQuizQuestions[currentStep]
                    val progress = (currentStep + 1).toFloat() / streamQuizQuestions.size

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = BrandNavy,
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PillBadge(
                                        text = "Question ${currentStep + 1} of ${streamQuizQuestions.size}",
                                        containerColor = Color.White.copy(alpha = 0.18f),
                                        contentColor = Color.White,
                                    )
                                    Text(
                                        text = "${(progress * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = EmeraldSuccess,
                                    trackColor = Color.White.copy(alpha = 0.2f),
                                )
                                Text(
                                    text = question.prompt,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    items(question.choices.withIndex().toList(), key = { "${currentStep}_${it.index}" }) { (idx, choice) ->
                        val isSelected = selectedAnswers[currentStep] == idx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedAnswers[currentStep] = idx
                                }
                                .testTag("stream_choice_${currentStep}_$idx"),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (currentStep > 0) {
                                OutlinedButton(
                                    onClick = { currentStep-- },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Previous")
                                }
                            }
                            Button(
                                onClick = { currentStep++ },
                                enabled = selectedAnswers.containsKey(currentStep),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("stream_next_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(if (currentStep == streamQuizQuestions.lastIndex) "See My Stream Match" else "Next Question")
                            }
                        }
                    }
                } else {
                    val topMatch = scoredStreams.first()
                    val topStream = topMatch.first
                    val topScore = topMatch.second

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = BrandNavy,
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                PillBadge(
                                    text = "RECOMMENDED STREAM • $topScore% FIT",
                                    containerColor = EmeraldContainer,
                                    contentColor = EmeraldSuccess,
                                )
                                Text(
                                    text = topStream.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = topStream.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            onSaveResult(topStream.title, topScore, topStream.summary)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = BrandBlue,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("save_stream_result_button"),
                                    ) {
                                        Icon(Icons.Rounded.CloudUpload, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Save Result")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onAskAiWithPrompt(
                                                "I just took the Class 10 Stream Selector and matched with ${topStream.title} ($topScore% fit). Help me plan my Class 11 subjects, top entrance exams, and backup careers."
                                            )
                                        },
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Ask AI")
                                    }
                                }
                            }
                        }
                    }

                    // Visual Fit Comparison Chart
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
                                Text("Your Stream Fit Breakdown", style = MaterialTheme.typography.titleMedium)
                                scoredStreams.forEach { (stream, score) ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(stream.title, style = MaterialTheme.typography.labelMedium)
                                            Text(
                                                "$score%",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = stream.color,
                                            )
                                        }
                                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                                            drawRoundRect(
                                                color = trackColor,
                                                size = Size(size.width, size.height),
                                                cornerRadius = CornerRadius(size.height / 2, size.height / 2),
                                            )
                                            val fillW = (size.width * (score / 100f)).coerceAtLeast(if (score > 0) 8f else 0f)
                                            drawRoundRect(
                                                color = stream.color,
                                                size = Size(fillW, size.height),
                                                cornerRadius = CornerRadius(size.height / 2, size.height / 2),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Detailed Roadmap for Top 2 Streams
                    items(scoredStreams.take(2), key = { it.first.name }) { (stream, score) ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(stream.title, style = MaterialTheme.typography.titleMedium)
                                    PillBadge("$score% match", stream.color.copy(alpha = 0.14f), stream.color)
                                }
                                Text("Subjects: ${stream.subjects}", style = MaterialTheme.typography.bodySmall)
                                Text("Key Exams: ${stream.topExams}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Text("Top Careers: ${stream.careers}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = {
                                selectedAnswers.clear()
                                currentStep = 0
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Retake Stream Quiz")
                        }
                    }
                }

                // Cloud-Saved History
                if (savedResults.isNotEmpty()) {
                    item {
                        Text(
                            "Your Saved Cloud Results",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    items(savedResults, key = { it.id }) { res ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(res.recommendedStream, style = MaterialTheme.typography.titleSmall)
                                        PillBadge("${res.fitScore}% fit", EmeraldContainer, EmeraldSuccess)
                                    }
                                    Text(
                                        res.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onDeleteResult(res.id) }) {
                                    Icon(Icons.Rounded.Delete, "Delete result", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
