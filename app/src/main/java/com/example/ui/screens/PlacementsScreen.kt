package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.CollegeEntity
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.MetricMiniBox
import com.example.ui.components.PillBadge
import com.example.ui.components.PlacementBarChart
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatLpa
import com.example.ui.components.parsePairs
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SkyAccent

@Composable
fun PlacementsScreen(
    colleges: List<CollegeEntity>,
    onBack: () -> Unit,
    onOpenCollege: (Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedId by remember(colleges) { mutableIntStateOf(colleges.firstOrNull()?.id ?: 0) }
    val selectedCollege = colleges.firstOrNull { it.id == selectedId } ?: colleges.firstOrNull()

    val highestOverall = colleges.maxOfOrNull { it.highestPackageLpa } ?: 0.0
    val avgAcross = if (colleges.isEmpty()) 0.0 else colleges.map { it.averagePackageLpa }.average()
    val medianAcross = if (colleges.isEmpty()) 0.0 else colleges.map { it.medianPackageLpa }.average()
    val totalCompanies = colleges.sumOf { it.companiesVisited }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Placement Insights",
            subtitle = "Verified-style reference stats & trends",
            onBack = onBack,
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    DemoNoticeBanner(
                        text = "Do not rely solely on highest packages. Compare median & average packages with official NIRF / institute placement reports. Data shown below is clearly labelled demo/reference data for 2025.",
                    )
                }

                // KPI Overview
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Directory Snapshot", style = MaterialTheme.typography.titleLarge)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MetricMiniBox("Peak Pkg", "₹${formatLpa(highestOverall)}L", Modifier.weight(1f))
                                MetricMiniBox("Mean Avg", "₹${formatLpa(avgAcross)}L", Modifier.weight(1f))
                                MetricMiniBox("Mean Med", "₹${formatLpa(medianAcross)}L", Modifier.weight(1f))
                                MetricMiniBox("Recruiters", "$totalCompanies+", Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Average Package Comparison Bar Chart
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("Average Package Comparison (LPA)", style = MaterialTheme.typography.titleLarge)
                            val chartEntries = colleges
                                .sortedByDescending { it.averagePackageLpa }
                                .take(8)
                                .map { it.shortName.take(10) to it.averagePackageLpa }
                            PlacementBarChart(
                                entries = chartEntries,
                                barColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Deep Dive Selector
                if (selectedCollege != null) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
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
                                    Text("Institute Deep Dive", style = MaterialTheme.typography.titleLarge)
                                    PillBadge("${selectedCollege.placementYear} Ref", EmeraldContainer, EmeraldSuccess)
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(colleges, key = { it.id }) { c ->
                                        FilterChip(
                                            selected = c.id == selectedCollege.id,
                                            onClick = { selectedId = c.id },
                                            label = { Text(c.shortName) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = Color.White,
                                            ),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    MetricMiniBox("Placed %", "${selectedCollege.placementPercent}%", Modifier.weight(1f))
                                    MetricMiniBox("Students", "${selectedCollege.studentsPlaced}", Modifier.weight(1f))
                                    MetricMiniBox("Companies", "${selectedCollege.companiesVisited}", Modifier.weight(1f))
                                }
                                Text("Branch-wise Avg Package (LPA)", style = MaterialTheme.typography.titleSmall)
                                PlacementBarChart(
                                    entries = parsePairs(selectedCollege.branchPlacementsSummary),
                                    barColor = MaterialTheme.colorScheme.primary,
                                )
                                Text("Year-wise Avg Package Trend (LPA)", style = MaterialTheme.typography.titleSmall)
                                PlacementBarChart(
                                    entries = parsePairs(selectedCollege.yearlyPlacementsSummary),
                                    barColor = SkyAccent,
                                )
                                Text(
                                    text = "Top Recruiters: ${selectedCollege.topRecruitersCsv}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Source: ${selectedCollege.placementSource}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
