package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CollegeEntity
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.MetricMiniBox
import com.example.ui.components.PillBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import kotlin.math.pow

@Composable
fun RoiCalculatorScreen(
    colleges: List<CollegeEntity>,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedCollegeName by remember { mutableStateOf("Custom") }
    var annualTuitionLakhs by remember { mutableStateOf("2.5") }
    var annualHostelLakhs by remember { mutableStateOf("0.9") }
    var yearsText by remember { mutableStateOf("4") }
    var scholarshipLakhs by remember { mutableStateOf("0.0") }
    var loanInterestPct by remember { mutableStateOf("9.0") }
    var startingPackageLpa by remember { mutableStateOf("12.0") }

    val tuition = (annualTuitionLakhs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val hostel = (annualHostelLakhs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val years = (yearsText.toIntOrNull() ?: 4).coerceIn(1, 7)
    val scholarship = (scholarshipLakhs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val annualRate = (loanInterestPct.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 25.0)
    val avgLpa = (startingPackageLpa.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)

    val grossCostLakhs = (tuition + hostel) * years
    val netCostLakhs = (grossCostLakhs - scholarship).coerceAtLeast(0.0)
    val netCostRupees = netCostLakhs * 100_000.0
    val monthlyRate = annualRate / 12.0 / 100.0
    val loanMonths = 60 // 5-year standard education loan estimate
    val monthlyEmi = if (netCostRupees <= 0.0) 0.0 else if (monthlyRate == 0.0) {
        netCostRupees / loanMonths
    } else {
        val factor = (1.0 + monthlyRate).pow(loanMonths)
        netCostRupees * monthlyRate * factor / (factor - 1.0)
    }

    // Approximate take-home ~75% of CTC for payback & 5-year net return estimate
    val takeHomeAnnualLpa = avgLpa * 0.75
    val paybackYears = if (takeHomeAnnualLpa > 0.0) netCostLakhs / takeHomeAnnualLpa else 0.0
    val fiveYearGrossEarnings = avgLpa * 5.0 * 1.12 // ~simple growth factor
    val roiPercent = if (netCostLakhs > 0.1) ((fiveYearGrossEarnings - netCostLakhs) / netCostLakhs) * 100.0 else 0.0

    val verdict = when {
        paybackYears <= 1.2 -> "Excellent ROI" to EmeraldSuccess
        paybackYears <= 2.5 -> "Strong ROI" to BrandBlue
        else -> "Compare Scholarships" to AmberHighlight
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Cost & ROI Calculator",
            subtitle = "Fees, loan EMI & 5-year earnings estimate",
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
                        text = "Estimated Calculation: Assumes ~75% in-hand share of starting package and a 5-year loan tenure. Verify exact tuition, hostel charges & placement stats on official websites.",
                    )
                }

                // Quick prefill from college catalog
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Quick Fill from College Directory", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(colleges.take(16), key = { it.id }) { college ->
                                FilterChip(
                                    selected = selectedCollegeName == college.shortName,
                                    onClick = {
                                        selectedCollegeName = college.shortName
                                        annualTuitionLakhs = "%.2f".format(college.annualFeesLakhs)
                                        annualHostelLakhs = if (college.ownership == "Government") "0.7" else "1.3"
                                        yearsText = when (college.category) {
                                            "Medical" -> "5"
                                            "Management" -> "2"
                                            else -> "4"
                                        }
                                        startingPackageLpa = "%.1f".format(college.averagePackageLpa)
                                    },
                                    label = { Text(college.shortName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Inputs Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Degree Cost & Package Inputs", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = annualTuitionLakhs,
                                    onValueChange = { annualTuitionLakhs = it; selectedCollegeName = "Custom" },
                                    label = { Text("Tuition (₹L/yr)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("roi_tuition_input"),
                                )
                                OutlinedTextField(
                                    value = annualHostelLakhs,
                                    onValueChange = { annualHostelLakhs = it },
                                    label = { Text("Hostel (₹L/yr)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = yearsText,
                                    onValueChange = { yearsText = it },
                                    label = { Text("Duration (Yrs)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = scholarshipLakhs,
                                    onValueChange = { scholarshipLakhs = it },
                                    label = { Text("Scholarship (₹L total)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = loanInterestPct,
                                    onValueChange = { loanInterestPct = it },
                                    label = { Text("Loan Rate (% p.a.)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = startingPackageLpa,
                                    onValueChange = { startingPackageLpa = it },
                                    label = { Text("Expected Avg (LPA)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("roi_package_input"),
                                )
                            }
                        }
                    }
                }

                // Summary Hero Card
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (selectedCollegeName == "Custom") "Custom Estimate" else selectedCollegeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                PillBadge(verdict.first, EmeraldContainer, verdict.second)
                            }
                            Text(
                                text = "Est. Payback: ${"%.1f".format(paybackYears)} years",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "5-year projected earnings vs net degree cost: ${"%.0f".format(roiPercent)}% ROI",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }

                // Metrics Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MetricMiniBox("Net Cost", "₹${"%.1f".format(netCostLakhs)}L", Modifier.weight(1f))
                        MetricMiniBox("Est. EMI", "₹${"%,.0f".format(monthlyEmi)}", Modifier.weight(1f))
                        MetricMiniBox("5-Yr Earn", "₹${"%.0f".format(fiveYearGrossEarnings)}L", Modifier.weight(1f))
                    }
                }

                // Cost vs 5-Year Earnings Bar Chart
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
                            Text("Cost vs. 5-Year Earnings (₹ Lakhs)", style = MaterialTheme.typography.titleMedium)
                            val maxVal = maxOf(netCostLakhs, fiveYearGrossEarnings, 1.0).toFloat()
                            val barTrackColor = MaterialTheme.colorScheme.surfaceVariant

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                    Text("Net Degree Cost (after scholarship)", style = MaterialTheme.typography.labelMedium)
                                    Text("₹${"%.1f".format(netCostLakhs)}L", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = AmberHighlight)
                                }
                                Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                                    drawRoundRect(barTrackColor, size = size, cornerRadius = CornerRadius(9f, 9f))
                                    val w = (size.width * (netCostLakhs.toFloat() / maxVal)).coerceAtLeast(6f)
                                    drawRoundRect(AmberHighlight, Offset.Zero, Size(w, size.height), CornerRadius(9f, 9f))
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                                    Text("Projected 5-Year Gross Earnings", style = MaterialTheme.typography.labelMedium)
                                    Text("₹${"%.1f".format(fiveYearGrossEarnings)}L", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = EmeraldSuccess)
                                }
                                Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                                    drawRoundRect(barTrackColor, size = size, cornerRadius = CornerRadius(9f, 9f))
                                    val w = (size.width * (fiveYearGrossEarnings.toFloat() / maxVal)).coerceAtLeast(6f)
                                    drawRoundRect(EmeraldSuccess, Offset.Zero, Size(w, size.height), CornerRadius(9f, 9f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
