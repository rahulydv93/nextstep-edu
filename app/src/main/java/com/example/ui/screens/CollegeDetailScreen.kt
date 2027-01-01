package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CollegeEntity
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.MetricMiniBox
import com.example.ui.components.NextStepAsyncImage
import com.example.ui.components.PillBadge
import com.example.ui.components.PlacementBarChart
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatLpa
import com.example.ui.components.parsePairs
import com.example.ui.state.collegeImageDrawable
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SkyAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollegeDetailScreen(
    college: CollegeEntity,
    isSaved: Boolean,
    isCompared: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleCompare: () -> Unit,
    onOpenGuidance: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val uriHandler = LocalUriHandler.current

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = college.shortName,
            subtitle = "${college.city}, ${college.state}",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("detail_save_college"),
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove bookmark" else "Save college",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Hero Photo
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                        NextStepAsyncImage(
                            drawableRes = collegeImageDrawable(college.imageKey),
                            contentDescription = college.name,
                            modifier = Modifier.fillMaxWidth().height(210.dp),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, BrandNavy.copy(alpha = 0.85f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PillBadge(college.category, Color.White, MaterialTheme.colorScheme.primary)
                                PillBadge(college.ownership, EmeraldContainer, EmeraldSuccess)
                                if (college.sponsored) {
                                    PillBadge("Sponsored Listing", AmberContainer, AmberHighlight)
                                }
                            }
                            Text(
                                text = college.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.Star, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${college.rating} · Est. ${college.establishedYear} · ${college.nirfRankLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }

                // Action Buttons
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { runCatching { uriHandler.openUri(college.websiteUrl) } },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("college_official_website"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Official Site")
                        }
                        OutlinedButton(
                            onClick = onToggleCompare,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("detail_compare_button"),
                        ) {
                            Icon(Icons.Rounded.CompareArrows, null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isCompared) "In Compare" else "Compare")
                        }
                    }
                }

                // Placement Snapshot Metrics
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Placement Highlights", style = MaterialTheme.typography.titleLarge)
                                PillBadge("${college.placementYear} Ref", EmeraldContainer, EmeraldSuccess)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MetricMiniBox("Highest", "₹${formatLpa(college.highestPackageLpa)}L", Modifier.weight(1f))
                                MetricMiniBox("Average", "₹${formatLpa(college.averagePackageLpa)}L", Modifier.weight(1f))
                                MetricMiniBox("Median", "₹${formatLpa(college.medianPackageLpa)}L", Modifier.weight(1f))
                                MetricMiniBox("Placed", "${college.placementPercent}%", Modifier.weight(1f))
                            }
                            Text(
                                text = "${college.studentsPlaced} students placed across ${college.companiesVisited} visiting companies.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Branch-wise Avg Package (LPA)",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            PlacementBarChart(
                                entries = parsePairs(college.branchPlacementsSummary),
                                barColor = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Year-wise Avg Package Trend (LPA)",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                            PlacementBarChart(
                                entries = parsePairs(college.yearlyPlacementsSummary),
                                barColor = SkyAccent,
                            )
                            Text(
                                text = "Source: ${college.placementSource}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Courses & Exams
                item {
                    InfoSectionCard(
                        icon = Icons.Rounded.School,
                        title = "Courses Offered",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            college.coursesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { course ->
                                PillBadge(course, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Entrance Exams Accepted", style = MaterialTheme.typography.titleSmall)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            college.examsAcceptedCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { exam ->
                                PillBadge(exam, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Eligibility & Admission
                item {
                    InfoSectionCard(
                        icon = Icons.Rounded.CheckCircle,
                        title = "Eligibility & Admission Process",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text("Eligibility", style = MaterialTheme.typography.titleSmall)
                        Text(college.eligibility, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Admission Steps", style = MaterialTheme.typography.titleSmall)
                        Text(college.admissionProcess, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Fees & Hostel
                item {
                    InfoSectionCard(
                        icon = Icons.Rounded.Payments,
                        title = "Fees Structure & Hostel",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text(college.feeSummary, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Hotel, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(college.hostelInfo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Top Recruiters
                item {
                    InfoSectionCard(
                        icon = Icons.Rounded.Business,
                        title = "Top Recruiting Companies",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            college.topRecruitersCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { recruiter ->
                                PillBadge(recruiter, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                }

                // Scholarships
                item {
                    InfoSectionCard(
                        icon = Icons.Rounded.CardGiftcard,
                        title = "Scholarships & Financial Aid",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text(college.scholarshipsInfo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(
                            onClick = onOpenGuidance,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(top = 6.dp),
                        ) {
                            Text("Ask a Counsellor About This College")
                        }
                    }
                }

                item {
                    DemoNoticeBanner(
                        text = "Fees, rankings and placement statistics shown above are demo/reference entries (${college.placementSource}). Always confirm on the institute's official website.",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoSectionCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            content()
        }
    }
}
