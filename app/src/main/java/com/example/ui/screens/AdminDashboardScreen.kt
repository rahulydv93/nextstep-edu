package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CollegeEntity
import com.example.data.EntranceExamEntity
import com.example.data.NewsArticleEntity
import com.example.data.ScholarshipEntity
import com.example.data.StudentEnquiryEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricMiniBox
import com.example.ui.components.PillBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatLpa
import com.example.ui.state.NextStepUiState

private val adminTabs = listOf("Overview", "Colleges", "Exams", "News", "Scholarships", "Enquiries")

@Composable
fun AdminDashboardScreen(
    state: NextStepUiState,
    onBack: () -> Unit,
    onSwitchToAdmin: () -> Unit,
    onUpsertCollege: (CollegeEntity) -> Unit,
    onDeleteCollege: (Int) -> Unit,
    onImportCollegesCsv: (String) -> Unit,
    onUpsertExam: (EntranceExamEntity) -> Unit,
    onDeleteExam: (Int) -> Unit,
    onPublishNews: (NewsArticleEntity) -> Unit,
    onDeleteNews: (Int) -> Unit,
    onAddScholarship: (ScholarshipEntity) -> Unit,
    onDeleteScholarship: (Int) -> Unit,
    onDeleteEnquiry: (StudentEnquiryEntity) -> Unit,
    onDeleteCloudEnquiry: (String) -> Unit,
    onOpenUpiSettings: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf("Overview") }
    var editingCollege by remember { mutableStateOf<CollegeEntity?>(null) }
    var showCollegeDialog by remember { mutableStateOf(false) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var showExamDialog by remember { mutableStateOf(false) }
    var showNewsDialog by remember { mutableStateOf(false) }
    var showScholarshipDialog by remember { mutableStateOf(false) }

    val csvFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { text ->
                if (text.isNotBlank()) onImportCollegesCsv(text)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Admin Dashboard",
            subtitle = if (state.isVerifiedAdmin) "Verified Admin (${com.example.firebase.ADMIN_EMAIL})" else "Local directory & enquiry manager",
            onBack = onBack,
        )

        if (state.profile.role != "ADMIN") {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Rounded.AdminPanelSettings,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                        Text("Admin Access Required", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Only administrators can add colleges, update placement stats, manage exams, or review enquiries. In this offline preview, switch to Admin Mode to explore the full panel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onSwitchToAdmin,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("enable_admin_mode_button"),
                        ) {
                            Text("Switch to Local Admin Mode")
                        }
                    }
                }
            }
            return@Column
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(adminTabs) { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (activeTab) {
                        "Overview" -> {
                            item {
                                Text("Platform Analytics (Local)", style = MaterialTheme.typography.titleLarge)
                            }
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MetricMiniBox("Colleges", "${state.colleges.size}", Modifier.weight(1f))
                                    MetricMiniBox("Exams", "${state.exams.size}", Modifier.weight(1f))
                                    MetricMiniBox("News", "${state.news.size}", Modifier.weight(1f))
                                }
                            }
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MetricMiniBox("Scholarships", "${state.scholarships.size}", Modifier.weight(1f))
                                    MetricMiniBox("Enquiries", "${state.cloudEnquiries.size + state.enquiries.size}", Modifier.weight(1f))
                                    MetricMiniBox("Saved Items", "${state.savedCollegeIds.size + state.savedExamIds.size}", Modifier.weight(1f))
                                }
                            }
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Quick Admin Actions", style = MaterialTheme.typography.titleMedium)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { editingCollege = null; showCollegeDialog = true },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp),
                                            ) {
                                                Icon(Icons.Rounded.Add, null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("College")
                                            }
                                            Button(
                                                onClick = { showNewsDialog = true },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp),
                                            ) {
                                                Icon(Icons.Rounded.Add, null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("News")
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { showExamDialog = true },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp),
                                            ) {
                                                Icon(Icons.Rounded.Add, null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Exam")
                                            }
                                            Button(
                                                onClick = { showScholarshipDialog = true },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(10.dp),
                                            ) {
                                                Icon(Icons.Rounded.Add, null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Scholarship")
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = onOpenUpiSettings,
                                            modifier = Modifier.fillMaxWidth().testTag("admin_upi_settings_button"),
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text("Configure UPI Payment ID")
                                        }
                                    }
                                }
                            }
                        }

                        "Colleges" -> {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = { editingCollege = null; showCollegeDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("admin_add_college"),
                                    ) {
                                        Icon(Icons.Rounded.Add, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add College")
                                    }
                                    OutlinedButton(
                                        onClick = { showCsvDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("admin_import_csv"),
                                    ) {
                                        Icon(Icons.Rounded.UploadFile, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Import CSV")
                                    }
                                }
                            }
                            items(state.colleges, key = { it.id }) { college ->
                                AdminItemCard(
                                    title = college.shortName,
                                    subtitle = "${college.city}, ${college.state} · Avg ₹${formatLpa(college.averagePackageLpa)}L (${college.placementYear})",
                                    badge = college.category,
                                    onEdit = { editingCollege = college; showCollegeDialog = true },
                                    onDelete = { onDeleteCollege(college.id) },
                                )
                            }
                        }

                        "Exams" -> {
                            item {
                                Button(
                                    onClick = { showExamDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.Add, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Entrance Exam")
                                }
                            }
                            items(state.exams, key = { it.id }) { exam ->
                                AdminItemCard(
                                    title = exam.name,
                                    subtitle = "${exam.conductingBody} · ${exam.nextDeadlineLabel}",
                                    badge = exam.stream,
                                    onDelete = { onDeleteExam(exam.id) },
                                )
                            }
                        }

                        "News" -> {
                            item {
                                Button(
                                    onClick = { showNewsDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.Add, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Publish News Article")
                                }
                            }
                            items(state.news, key = { it.id }) { article ->
                                AdminItemCard(
                                    title = article.title,
                                    subtitle = "${article.publishedDate} · ${article.sourceLabel}",
                                    badge = article.category,
                                    onDelete = { onDeleteNews(article.id) },
                                )
                            }
                        }

                        "Scholarships" -> {
                            item {
                                Button(
                                    onClick = { showScholarshipDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.Add, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Scholarship")
                                }
                            }
                            items(state.scholarships, key = { it.id }) { s ->
                                AdminItemCard(
                                    title = s.title,
                                    subtitle = "${s.provider} · ${s.deadlineLabel}",
                                    badge = s.category,
                                    onDelete = { onDeleteScholarship(s.id) },
                                )
                            }
                        }

                        "Enquiries" -> {
                            if (state.cloudEnquiries.isEmpty() && state.enquiries.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        icon = Icons.Rounded.AdminPanelSettings,
                                        title = "No enquiries yet",
                                        description = if (state.isVerifiedAdmin) {
                                            "Student and Parent counselling forms synced to Firestore appear here."
                                        } else {
                                            "Sign in with verified admin (${com.example.firebase.ADMIN_EMAIL}) to view all cloud enquiries."
                                        },
                                    )
                                }
                            } else {
                                if (state.cloudEnquiries.isNotEmpty()) {
                                    item {
                                        Text("Cloud Synced Enquiries", style = MaterialTheme.typography.titleMedium)
                                    }
                                    items(state.cloudEnquiries, key = { "cloud_enq_${it.id}" }) { enq ->
                                        AdminItemCard(
                                            title = "${enq.fullName} (${enq.enquiryType})",
                                            subtitle = "${enq.email} · ${enq.targetGoal}\n${enq.message}",
                                            badge = enq.currentClassOrStream.ifBlank { "Cloud" },
                                            onDelete = { onDeleteCloudEnquiry(enq.id) },
                                        )
                                    }
                                }
                                if (state.enquiries.isNotEmpty()) {
                                    item {
                                        Text("Local Device Enquiries", style = MaterialTheme.typography.titleMedium)
                                    }
                                    items(state.enquiries, key = { "local_enq_${it.id}" }) { enq ->
                                        AdminItemCard(
                                            title = "${enq.fullName} (${enq.enquiryType})",
                                            subtitle = "${enq.email} · ${enq.targetGoal}\n${enq.message}",
                                            badge = enq.currentClassOrStream.ifBlank { "Local" },
                                            onDelete = { onDeleteEnquiry(enq) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCollegeDialog) {
        val base = editingCollege
        var name by remember(base) { mutableStateOf(base?.name ?: "") }
        var shortName by remember(base) { mutableStateOf(base?.shortName ?: "") }
        var category by remember(base) { mutableStateOf(base?.category ?: "Government") }
        var ownership by remember(base) { mutableStateOf(base?.ownership ?: "Government") }
        var city by remember(base) { mutableStateOf(base?.city ?: "") }
        var st by remember(base) { mutableStateOf(base?.state ?: "") }
        var avgPkg by remember(base) { mutableStateOf(base?.averagePackageLpa?.toString() ?: "10.0") }
        var highPkg by remember(base) { mutableStateOf(base?.highestPackageLpa?.toString() ?: "32.0") }
        var fee by remember(base) { mutableStateOf(base?.annualFeesLakhs?.toString() ?: "2.0") }
        var year by remember(base) { mutableStateOf(base?.placementYear ?: "2026") }

        AlertDialog(
            onDismissRequest = { showCollegeDialog = false },
            title = { Text(if (base == null) "Add College" else "Edit College & Placements") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(name, { name = it }, label = { Text("Full Name *") }, singleLine = true)
                    OutlinedTextField(shortName, { shortName = it }, label = { Text("Short Name *") }, singleLine = true)
                    OutlinedTextField(category, { category = it }, label = { Text("Category (IIT/NIT/Medical/...)") }, singleLine = true)
                    OutlinedTextField(ownership, { ownership = it }, label = { Text("Ownership (Government/Private)") }, singleLine = true)
                    OutlinedTextField(city, { city = it }, label = { Text("City *") }, singleLine = true)
                    OutlinedTextField(st, { st = it }, label = { Text("State *") }, singleLine = true)
                    OutlinedTextField(fee, { fee = it }, label = { Text("Annual Fees (Lakhs)") }, singleLine = true)
                    OutlinedTextField(avgPkg, { avgPkg = it }, label = { Text("Avg Package (LPA)") }, singleLine = true)
                    OutlinedTextField(highPkg, { highPkg = it }, label = { Text("Highest Package (LPA)") }, singleLine = true)
                    OutlinedTextField(year, { year = it }, label = { Text("Placement Ref Year") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank() && shortName.isNotBlank() && city.isNotBlank(),
                    onClick = {
                        val avg = avgPkg.toDoubleOrNull() ?: 10.0
                        val high = highPkg.toDoubleOrNull() ?: 25.0
                        val fees = fee.toDoubleOrNull() ?: 2.0
                        val entity = (base ?: CollegeEntity(
                            name = name,
                            shortName = shortName,
                            category = category,
                            ownership = ownership,
                            city = city,
                            state = st.ifBlank { "India" },
                            establishedYear = 2000,
                            nirfRankLabel = "Admin Listing",
                            rating = 4.3f,
                            coursesCsv = "B.Tech, M.Tech, MBA",
                            eligibility = "Check official admission portal for eligibility criteria.",
                            admissionProcess = "National entrance test → Counselling.",
                            examsAcceptedCsv = "JEE Main, CUET",
                            annualFeesLakhs = fees,
                            feeSummary = "₹${fees}L / year (Admin entry)",
                            hostelInfo = "Residential hostel info editable by admin.",
                            highestPackageLpa = high,
                            averagePackageLpa = avg,
                            medianPackageLpa = avg * 0.9,
                            placementPercent = 85,
                            studentsPlaced = 300,
                            companiesVisited = 90,
                            topRecruitersCsv = "TCS, Infosys, Microsoft, Amazon",
                            branchPlacementsSummary = "CSE:${avg * 1.25}|ECE:${avg}|ME:${avg * 0.75}",
                            yearlyPlacementsSummary = "2024:${avg * 0.92}|2025:${avg * 0.96}|2026:$avg",
                            placementSource = "Admin verified local entry ($year)",
                            placementYear = year,
                            scholarshipsInfo = "Institute & NSP scholarships applicable.",
                            websiteUrl = "https://www.education.gov.in",
                            imageKey = if (category.equals("Medical", true)) "medical" else "campus",
                        )).copy(
                            name = name.trim(),
                            shortName = shortName.trim(),
                            category = category.trim(),
                            ownership = ownership.trim(),
                            city = city.trim(),
                            state = st.trim().ifBlank { "India" },
                            annualFeesLakhs = fees,
                            averagePackageLpa = avg,
                            highestPackageLpa = high,
                            placementYear = year.trim(),
                        )
                        onUpsertCollege(entity)
                        showCollegeDialog = false
                    },
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showCollegeDialog = false }) { Text("Cancel") } },
        )
    }

    if (showExamDialog) {
        var name by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        var stream by remember { mutableStateOf("Engineering") }
        var deadline by remember { mutableStateOf("May 2027") }
        var body by remember { mutableStateOf("NTA") }
        AlertDialog(
            onDismissRequest = { showExamDialog = false },
            title = { Text("Add Entrance Exam") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Exam Name *") }, singleLine = true)
                    OutlinedTextField(code, { code = it }, label = { Text("Short Code *") }, singleLine = true)
                    OutlinedTextField(stream, { stream = it }, label = { Text("Stream") }, singleLine = true)
                    OutlinedTextField(body, { body = it }, label = { Text("Conducting Body") }, singleLine = true)
                    OutlinedTextField(deadline, { deadline = it }, label = { Text("Next Date / Deadline") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank() && code.isNotBlank(),
                    onClick = {
                        onUpsertExam(
                            EntranceExamEntity(
                                name = name.trim(),
                                shortCode = code.trim().uppercase().take(5),
                                stream = stream.trim(),
                                conductingBody = body.trim(),
                                level = "National",
                                mode = "Computer Based Test",
                                eligibility = "Verify official notification.",
                                applicationProcess = "Online registration via official portal.",
                                importantDates = "Tentative: $deadline",
                                nextDeadlineLabel = deadline.trim(),
                                examPattern = "Objective MCQ pattern.",
                                syllabus = "Refer official brochure.",
                                applicationFees = "Varies by category.",
                                prepResources = "Official mocks & PYQs.",
                                previousPapersNote = "Check official archive.",
                                officialUrl = "https://nta.ac.in",
                            )
                        )
                        showExamDialog = false
                    },
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showExamDialog = false }) { Text("Cancel") } },
        )
    }

    if (showNewsDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Admissions") }
        var summary by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewsDialog = false },
            title = { Text("Publish News Article") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Headline *") })
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(summary, { summary = it }, label = { Text("Summary / Body *") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && summary.isNotBlank(),
                    onClick = {
                        onPublishNews(
                            NewsArticleEntity(
                                title = title.trim(),
                                category = category.trim(),
                                publishedDate = "Jan 2027",
                                readTime = "2 min read",
                                summary = summary.trim(),
                                body = summary.trim(),
                                sourceLabel = "NextStepEdu Admin",
                            )
                        )
                        showNewsDialog = false
                    },
                ) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showNewsDialog = false }) { Text("Cancel") } },
        )
    }

    if (showCsvDialog) {
        var csvInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCsvDialog = false },
            title = { Text("Bulk Import Colleges (CSV)") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Pick a .csv file from your phone or paste rows below.\nFormat:\nName,ShortName,Category,Ownership,City,State,FeesL,AvgLPA,HighLPA,Website",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = {
                            csvFileLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain"))
                            showCsvDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Rounded.UploadFile, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Pick .CSV File from Phone")
                    }
                    OutlinedTextField(
                        value = csvInput,
                        onValueChange = { csvInput = it },
                        label = { Text("Or paste CSV rows here") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = csvInput.isNotBlank(),
                    onClick = {
                        onImportCollegesCsv(csvInput)
                        showCsvDialog = false
                    },
                ) { Text("Import Rows") }
            },
            dismissButton = { TextButton(onClick = { showCsvDialog = false }) { Text("Close") } },
        )
    }

    if (showScholarshipDialog) {
        var title by remember { mutableStateOf("") }
        var provider by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Merit-based") }
        var amount by remember { mutableStateOf("₹50,000/yr") }
        var deadline by remember { mutableStateOf("Nov 2027") }
        AlertDialog(
            onDismissRequest = { showScholarshipDialog = false },
            title = { Text("Add Scholarship") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Scholarship Title *") })
                    OutlinedTextField(provider, { provider = it }, label = { Text("Provider *") }, singleLine = true)
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(amount, { amount = it }, label = { Text("Amount Badge") }, singleLine = true)
                    OutlinedTextField(deadline, { deadline = it }, label = { Text("Deadline") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && provider.isNotBlank(),
                    onClick = {
                        onAddScholarship(
                            ScholarshipEntity(
                                title = title.trim(),
                                provider = provider.trim(),
                                category = category.trim(),
                                eligibility = "Verify official eligibility guidelines.",
                                benefits = amount.trim(),
                                deadlineLabel = deadline.trim(),
                                officialUrl = "https://scholarships.gov.in",
                                amountBadge = amount.trim(),
                            )
                        )
                        showScholarshipDialog = false
                    },
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showScholarshipDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun AdminItemCard(
    title: String,
    subtitle: String,
    badge: String,
    onEdit: (() -> Unit)? = null,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PillBadge(badge)
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, "Edit", tint = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
