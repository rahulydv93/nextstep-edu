package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricMiniBox
import com.example.ui.components.PillBadge
import com.example.ui.state.NextStepUiState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess

@Composable
fun DashboardScreen(
    state: NextStepUiState,
    onSaveProfile: (name: String, email: String, stream: String, cls: String, role: String, signedIn: Boolean) -> Unit,
    onSwitchRole: (String) -> Unit,
    onSignOut: () -> Unit,
    onOpenCollege: (Int) -> Unit,
    onNavigateExams: () -> Unit,
    onNavigateCareers: () -> Unit,
    onNavigatePlacements: () -> Unit,
    onNavigateScholarships: () -> Unit,
    onNavigateNews: () -> Unit,
    onNavigateGuidance: () -> Unit,
    onNavigateAi: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onNavigateStreamSelector: () -> Unit,
    onNavigateRankChecker: () -> Unit,
    onNavigateRoiCalculator: () -> Unit,
    onNavigateUpiPayment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showProfileDialog by remember { mutableStateOf(false) }

    val savedColleges = state.colleges.filter { it.id in state.savedCollegeIds }
    val trackedExams = state.exams.filter { it.id in state.savedExamIds }
    val savedCareers = state.careers.filter { it.id in state.savedCareerIds }
    val savedArticles = state.news.filter { it.id in state.savedArticleIds }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Profile Hero Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = BrandNavy,
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Person, null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = state.profile.fullName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                    )
                                    PillBadge(
                                        text = state.profile.role,
                                        containerColor = if (state.profile.role == "ADMIN") AmberContainer else EmeraldContainer,
                                        contentColor = if (state.profile.role == "ADMIN") AmberHighlight else EmeraldSuccess,
                                    )
                                }
                                Text(
                                    text = "${state.profile.currentClass} · ${state.profile.targetStream}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Text(
                                    text = state.profile.email,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.7f),
                                )
                            }
                            IconButton(
                                onClick = { showProfileDialog = true },
                                modifier = Modifier.testTag("edit_profile_button"),
                            ) {
                                Icon(Icons.Rounded.Edit, "Edit profile", tint = Color.White)
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilterChip(
                                selected = state.profile.role == "STUDENT",
                                onClick = { onSwitchRole("STUDENT") },
                                label = { Text("Student") },
                            )
                            FilterChip(
                                selected = state.profile.role == "ADMIN",
                                onClick = { onSwitchRole("ADMIN") },
                                label = { Text(if (state.isVerifiedAdmin) "Admin ✓" else "Admin Preview") },
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("dashboard_sign_out_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, "Sign out", tint = Color.White)
                            }
                        }
                    }
                }
            }

            // Personalization Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricMiniBox("Colleges", "${savedColleges.size}", Modifier.weight(1f))
                    MetricMiniBox("Exams", "${trackedExams.size}", Modifier.weight(1f))
                    MetricMiniBox("Careers", "${savedCareers.size}", Modifier.weight(1f))
                    MetricMiniBox("Articles", "${savedArticles.size}", Modifier.weight(1f))
                }
            }

            // Quick Portals & Tools
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Portals & Guidance Tools",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                        DashboardActionRow(Icons.Rounded.Quiz, "Class 10 Stream Selector", "Take quiz & save best-fit stream", onNavigateStreamSelector, tag = "dashboard_stream_selector")
                        DashboardActionRow(Icons.Rounded.Search, "Rank & Eligibility Checker", "Dream, Target & Safe college estimates", onNavigateRankChecker, tag = "dashboard_rank_checker")
                        DashboardActionRow(Icons.Rounded.Calculate, "Cost & ROI Calculator", "Fees, loan EMI & 5-year payback", onNavigateRoiCalculator, tag = "dashboard_roi_calculator")
                        DashboardActionRow(Icons.Rounded.AutoAwesome, "Live AI Guidance Advisor", "Real-time career & college chat", onNavigateAi)
                        DashboardActionRow(Icons.Rounded.BarChart, "Placement Insights", "Branch & year-wise trends", onNavigatePlacements)
                        DashboardActionRow(Icons.Rounded.CardGiftcard, "Scholarships", "${state.scholarships.size} schemes available", onNavigateScholarships)
                        DashboardActionRow(Icons.Rounded.Newspaper, "Education News & Updates", "${state.news.size} articles", onNavigateNews)
                        DashboardActionRow(Icons.Rounded.AccountBalanceWallet, "Pay via UPI", "Book 1-on-1 counselling via GPay / PhonePe", onNavigateUpiPayment, tag = "dashboard_upi_payment")
                        DashboardActionRow(Icons.Rounded.SupportAgent, "Counselling, FAQ & Contact", "Contact: ${com.example.firebase.SUPPORT_EMAIL}", onNavigateGuidance)
                        DashboardActionRow(
                            Icons.Rounded.AdminPanelSettings,
                            "Admin Dashboard",
                            if (state.isVerifiedAdmin) "Verified Admin · ${state.cloudEnquiries.size} cloud enquiries" else "Manage local directory & enquiries",
                            onNavigateAdmin,
                            tag = "open_admin_dashboard",
                        )
                    }
                }
            }

            // Saved Colleges
            item {
                Text("Saved Favourite Colleges", style = MaterialTheme.typography.titleLarge)
            }
            if (savedColleges.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.School,
                        title = "No saved colleges yet",
                        description = "Tap the bookmark icon on any college card to shortlist it here.",
                    )
                }
            } else {
                items(savedColleges, key = { "saved_c_${it.id}" }) { college ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenCollege(college.id) },
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(college.shortName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${college.city}, ${college.state} · ${college.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Tracked Exams
            item {
                Text("Tracked Entrance Exam Dates", style = MaterialTheme.typography.titleLarge)
            }
            if (trackedExams.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "No tracked exams yet",
                        description = "Bookmark JEE, NEET, CUET, or CAT in the Exams tab to track key deadlines.",
                    )
                }
            } else {
                items(trackedExams, key = { "saved_e_${it.id}" }) { exam ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateExams),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exam.name, style = MaterialTheme.typography.titleMedium)
                                Text(exam.importantDates, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            PillBadge(exam.nextDeadlineLabel, AmberContainer, AmberHighlight)
                        }
                    }
                }
            }

            // Saved Careers & Bookmarked Articles summary
            if (savedCareers.isNotEmpty() || savedArticles.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Bookmark, null, tint = MaterialTheme.colorScheme.primary)
                                Text("More Saved Items", style = MaterialTheme.typography.titleMedium)
                            }
                            savedCareers.forEach { c ->
                                Text("• Career: ${c.title} (${c.stage})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.clickable(onClick = onNavigateCareers))
                            }
                            savedArticles.forEach { a ->
                                Text("• Article: ${a.title}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.clickable(onClick = onNavigateNews))
                            }
                        }
                    }
                }
            }

            if (state.streamResults.isNotEmpty()) {
                item {
                    Text("Saved Class 10 Stream Matches", style = MaterialTheme.typography.titleLarge)
                }
                items(state.streamResults.take(3), key = { "dash_sr_${it.id}" }) { sr ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateStreamSelector),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.CloudDone, null, tint = EmeraldSuccess)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sr.recommendedStream, style = MaterialTheme.typography.titleSmall)
                                Text(sr.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            PillBadge("${sr.fitScore}%", EmeraldContainer, EmeraldSuccess)
                        }
                    }
                }
            }

            item {
                DemoNoticeBanner(
                    text = if (state.isCloudSynced) {
                        "Cloud Sync Active: Your profile, saved colleges, Class 10 stream quiz results, and enquiries sync securely with Firebase. Support: ${com.example.firebase.SUPPORT_EMAIL}"
                    } else {
                        state.cloudSyncError?.let { "Cloud Sync Warning: $it" }
                            ?: "Connecting to Firebase Cloud Sync… Support: ${com.example.firebase.SUPPORT_EMAIL}"
                    },
                    isWarning = state.cloudSyncError != null,
                )
            }
        }
    }

    if (showProfileDialog) {
        var name by remember { mutableStateOf(state.profile.fullName) }
        var email by remember { mutableStateOf(state.profile.email) }
        var stream by remember { mutableStateOf(state.profile.targetStream) }
        var cls by remember { mutableStateOf(state.profile.currentClass) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Update Student Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("Class / Year") }, singleLine = true)
                    OutlinedTextField(value = stream, onValueChange = { stream = it }, label = { Text("Target Stream") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveProfile(name, email, stream, cls, state.profile.role, true)
                    showProfileDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun DashboardActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .let { if (tag != null) it.testTag(tag) else it }
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}
