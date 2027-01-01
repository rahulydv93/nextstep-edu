package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.CollegeCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.state.CollegeFilters
import com.example.ui.state.NextStepUiState

private val collegeCategories = listOf(
    "All", "IIT", "NIT", "IIIT", "Government", "Private", "Medical", "Management", "Law"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CollegeFinderScreen(
    state: NextStepUiState,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onApplyFilters: (CollegeFilters) -> Unit,
    onResetFilters: () -> Unit,
    onOpenCollege: (Int) -> Unit,
    onToggleSaveCollege: (Int) -> Unit,
    onToggleCompare: (Int) -> Unit,
    onOpenCompare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showFilterSheet by remember { mutableStateOf(false) }

    val activeFilterCount = listOf(
        state.filters.state != "All",
        state.filters.city != "All",
        state.filters.course != "All",
        state.filters.ownership != "All",
        state.filters.exam != "All",
        state.filters.maxAnnualFeesLakhs < 14.9f,
        state.filters.minAvgPackageLpa > 0.1f,
    ).count { it }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
        ) {
            // Sticky Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier.padding(top = 14.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "College Finder",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${state.filteredColleges.size} colleges match · Demo/Ref data",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            color = if (activeFilterCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            IconButton(
                                onClick = { showFilterSheet = true },
                                modifier = Modifier.testTag("open_filters_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FilterList,
                                    contentDescription = "Filters",
                                    tint = if (activeFilterCount > 0) Color.White else MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = state.filters.query,
                        onValueChange = onQueryChange,
                        placeholder = { Text("Search IIT, AIIMS, Delhi, CSE, NEET…") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (state.filters.query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("college_search_input"),
                    )

                    // Category Chips
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(collegeCategories) { cat ->
                            val selected = state.filters.category == cat
                            FilterChip(
                                selected = selected,
                                onClick = { onCategoryChange(cat) },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                ),
                                modifier = Modifier.testTag("category_chip_$cat"),
                            )
                        }
                    }
                }
            }

            // Compare Bar
            AnimatedVisibility(visible = state.compareCollegeIds.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${state.compareCollegeIds.size}/3 selected for comparison",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Button(
                            onClick = onOpenCompare,
                            enabled = state.compareCollegeIds.size >= 2,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("open_compare_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CompareArrows,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 6.dp),
                            )
                            Text("Compare")
                        }
                    }
                }
            }

            // Results List
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("college_results_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (activeFilterCount > 0) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "$activeFilterCount advanced filter(s) active",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            OutlinedButton(
                                onClick = onResetFilters,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text("Reset all")
                            }
                        }
                    }
                }

                if (state.filteredColleges.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.SearchOff,
                            title = "No colleges match your filters",
                            description = "Try broadening the fee ceiling, state, or search keywords.",
                        )
                    }
                } else {
                    items(state.filteredColleges, key = { it.id }) { college ->
                        CollegeCard(
                            college = college,
                            isSaved = college.id in state.savedCollegeIds,
                            isCompared = college.id in state.compareCollegeIds,
                            onClick = { onOpenCollege(college.id) },
                            onToggleSave = { onToggleSaveCollege(college.id) },
                            onToggleCompare = { onToggleCompare(college.id) },
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        val states = remember(state.colleges) { listOf("All") + state.colleges.map { it.state }.distinct().sorted() }
        val cities = remember(state.colleges) { listOf("All") + state.colleges.map { it.city }.distinct().sorted() }
        val courses = listOf("All", "B.Tech", "CSE", "ECE", "MBBS", "MBA", "B.Sc", "B.Des")
        val exams = listOf("All", "JEE Main", "JEE Advanced", "NEET UG", "CAT", "GATE", "BITSAT")
        val ownerships = listOf("All", "Government", "Private")

        var draft by remember(state.filters) { mutableStateOf(state.filters) }

        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Filter Colleges",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                FilterGroup("Ownership", ownerships, draft.ownership) { draft = draft.copy(ownership = it) }
                FilterGroup("State", states, draft.state) { draft = draft.copy(state = it) }
                FilterGroup("City", cities, draft.city) { draft = draft.copy(city = it) }
                FilterGroup("Course", courses, draft.course) { draft = draft.copy(course = it) }
                FilterGroup("Entrance Exam Accepted", exams, draft.exam) { draft = draft.copy(exam = it) }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Max Annual Fees", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (draft.maxAnnualFeesLakhs >= 14.9f) "Any" else "≤ ₹${String.format("%.1f", draft.maxAnnualFeesLakhs)}L/yr",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = draft.maxAnnualFeesLakhs,
                        onValueChange = { draft = draft.copy(maxAnnualFeesLakhs = it) },
                        valueRange = 0.5f..15f,
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Min Average Package", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (draft.minAvgPackageLpa <= 0.1f) "Any" else "≥ ₹${String.format("%.0f", draft.minAvgPackageLpa)} LPA",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = draft.minAvgPackageLpa,
                        onValueChange = { draft = draft.copy(minAvgPackageLpa = it) },
                        valueRange = 0f..35f,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onResetFilters()
                            showFilterSheet = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Reset")
                    }
                    Button(
                        onClick = {
                            onApplyFilters(draft)
                            showFilterSheet = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("apply_filters_button"),
                    ) {
                        Text("Apply Filters")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }
    }
}
