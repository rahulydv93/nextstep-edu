package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CollegeEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatLpa
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess

@Composable
fun CollegeCompareScreen(
    colleges: List<CollegeEntity>,
    onBack: () -> Unit,
    onClear: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Compare Colleges",
            subtitle = "${colleges.size} selected (Demo/Ref data)",
            onBack = onBack,
            trailing = {
                TextButton(onClick = onClear) {
                    Text("Clear")
                }
            },
        )
        if (colleges.size < 2) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Rounded.CompareArrows,
                    title = "Select at least 2 colleges",
                    description = "Go back to College Finder and tap '+ Compare' on 2 or 3 institutes to compare fees, packages, and placements side by side.",
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val bestAvg = colleges.maxOf { it.averagePackageLpa }
                val bestHigh = colleges.maxOf { it.highestPackageLpa }
                val bestPct = colleges.maxOf { it.placementPercent }
                val lowestFee = colleges.minOf { it.annualFeesLakhs }

                Column(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Header row
                    CompareRow(
                        label = "Attribute",
                        values = colleges.map { it.shortName },
                        isHeader = true,
                    )
                    CompareRow("Category", colleges.map { it.category })
                    CompareRow("Ownership", colleges.map { it.ownership })
                    CompareRow("Location", colleges.map { "${it.city}, ${it.state}" })
                    CompareRow("Established", colleges.map { "${it.establishedYear}" })
                    CompareRow(
                        label = "Annual Fee",
                        values = colleges.map {
                            if (it.annualFeesLakhs < 0.2) "₹${(it.annualFeesLakhs * 100000).toInt()}"
                            else "₹${formatLpa(it.annualFeesLakhs)}L/yr"
                        },
                        highlightIndex = colleges.indexOfFirst { it.annualFeesLakhs == lowestFee },
                    )
                    CompareRow(
                        label = "Avg Package",
                        values = colleges.map { "₹${formatLpa(it.averagePackageLpa)} LPA" },
                        highlightIndex = colleges.indexOfFirst { it.averagePackageLpa == bestAvg },
                    )
                    CompareRow(
                        label = "Median Pkg",
                        values = colleges.map { "₹${formatLpa(it.medianPackageLpa)} LPA" },
                    )
                    CompareRow(
                        label = "Highest Pkg",
                        values = colleges.map { "₹${formatLpa(it.highestPackageLpa)} LPA" },
                        highlightIndex = colleges.indexOfFirst { it.highestPackageLpa == bestHigh },
                    )
                    CompareRow(
                        label = "Placement %",
                        values = colleges.map { "${it.placementPercent}%" },
                        highlightIndex = colleges.indexOfFirst { it.placementPercent == bestPct },
                    )
                    CompareRow("Placed", colleges.map { "${it.studentsPlaced} students" })
                    CompareRow("Companies", colleges.map { "${it.companiesVisited}" })
                    CompareRow("Exams", colleges.map { it.examsAcceptedCsv })
                    CompareRow("Ref Year", colleges.map { it.placementYear })
                }
            }
        }
    }
}

@Composable
private fun CompareRow(
    label: String,
    values: List<String>,
    isHeader: Boolean = false,
    highlightIndex: Int = -1,
) {
    Surface(
        color = if (isHeader) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isHeader) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(102.dp),
            )
            values.forEachIndexed { idx, value ->
                val isBest = idx == highlightIndex && !isHeader
                Surface(
                    color = if (isBest) EmeraldContainer else androidx.compose.ui.graphics.Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.width(136.dp),
                ) {
                    Text(
                        text = value,
                        style = if (isHeader) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        else MaterialTheme.typography.bodySmall.copy(fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal),
                        color = when {
                            isHeader -> MaterialTheme.colorScheme.onPrimary
                            isBest -> EmeraldSuccess
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = if (isBest) 8.dp else 0.dp, vertical = if (isBest) 4.dp else 0.dp),
                    )
                }
            }
        }
    }
}
