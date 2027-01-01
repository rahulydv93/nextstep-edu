package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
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
import androidx.compose.ui.unit.dp
import com.example.data.SeedData
import com.example.data.StudentEnquiryEntity
import com.example.firebase.SUPPORT_EMAIL
import com.example.ui.components.SubScreenTopBar

@Composable
fun GuidanceScreen(
    onSubmitEnquiry: (StudentEnquiryEntity) -> Unit,
    onOpenUpiPayment: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var enquiryType by remember { mutableStateOf("Student") }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var currentClass by remember { mutableStateOf("") }
    var targetGoal by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var expandedFaqIndex by remember { mutableStateOf(-1) }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Guidance & Contact",
            subtitle = "About, counselling enquiries, FAQ & policies",
            onBack = onBack,
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // About Us
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("About NextStepEdu", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Your Education. Your Career. Your Next Step. NextStepEdu helps Indian students (Class 10–12, JEE/NEET, UG/PG, Government job aspirants) and their parents make confident, data-backed decisions on colleges, exams, scholarships, and career growth.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "Support Email: $SUPPORT_EMAIL · Language: English",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Book Paid Counselling via UPI
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Book 1-on-1 Counselling via UPI", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Reserve a dedicated session for Class 10 stream selection, college shortlisting, or ROI planning using GPay, PhonePe, Paytm, or BHIM.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = onOpenUpiPayment,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("guidance_open_upi_button"),
                            ) {
                                Text("Pay via UPI (From ₹299)")
                            }
                        }
                    }
                }

                // Enquiry Form
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Counselling Enquiry Form", style = MaterialTheme.typography.titleLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Student", "Parent").forEach { type ->
                                    FilterChip(
                                        selected = enquiryType == type,
                                        onClick = { enquiryType = type },
                                        label = { Text("$type Enquiry") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("$enquiryType Full Name *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone Number (Optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = currentClass,
                                onValueChange = { currentClass = it },
                                label = { Text("Current Class / Stream") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = targetGoal,
                                onValueChange = { targetGoal = it },
                                label = { Text("Target Exam / College / Career") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = message,
                                onValueChange = { message = it },
                                label = { Text("How can we help?") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    onSubmitEnquiry(
                                        StudentEnquiryEntity(
                                            enquiryType = enquiryType,
                                            fullName = fullName.trim(),
                                            email = email.trim(),
                                            phone = phone.trim(),
                                            currentClassOrStream = currentClass.trim(),
                                            targetGoal = targetGoal.trim(),
                                            message = message.trim(),
                                        )
                                    )
                                    fullName = ""
                                    email = ""
                                    phone = ""
                                    currentClass = ""
                                    targetGoal = ""
                                    message = ""
                                },
                                enabled = fullName.isNotBlank() && email.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("submit_enquiry_button"),
                            ) {
                                Text("Submit $enquiryType Enquiry")
                            }
                        }
                    }
                }

                // FAQs
                item {
                    Text("Frequently Asked Questions", style = MaterialTheme.typography.titleLarge)
                }
                items(SeedData.faqs.withIndex().toList(), key = { it.index }) { (idx, pair) ->
                    val expanded = expandedFaqIndex == idx
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { expandedFaqIndex = if (expanded) -1 else idx },
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(pair.first, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    pair.second,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
                            }
                        }
                    }
                }

                // Policies Summary
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Privacy Policy & Terms (Summary)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "• Privacy: Your profile, saved colleges, Class 10 stream quiz results, and counselling enquiries are securely synced to your Google account in Firebase Cloud Firestore. Questions or removal requests: $SUPPORT_EMAIL.\n• Terms: College fees, cutoffs, exam schedules, and placement metrics are informational references; confirm directly with official institutes before admission.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
