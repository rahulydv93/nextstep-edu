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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CollegeEntity
import com.example.data.EntranceExamEntity
import com.example.data.NewsArticleEntity
import com.example.data.ScholarshipEntity
import com.example.data.SeedData
import com.example.ui.components.BrandWordmark
import com.example.ui.components.CollegeCard
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.NextStepAsyncImage
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatLpa
import com.example.ui.state.NextStepUiState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyAccentLight

@Composable
fun HomeScreen(
    state: NextStepUiState,
    onSearchTap: () -> Unit,
    onOpenCollege: (Int) -> Unit,
    onToggleSaveCollege: (Int) -> Unit,
    onNavigateColleges: (String?) -> Unit,
    onNavigateExams: () -> Unit,
    onNavigateCareers: () -> Unit,
    onNavigatePlacements: () -> Unit,
    onNavigateScholarships: () -> Unit,
    onNavigateNews: () -> Unit,
    onNavigateGuidance: () -> Unit,
    onNavigateAi: () -> Unit,
    onNavigateStreamSelector: () -> Unit,
    onNavigateRankChecker: () -> Unit,
    onNavigateRoiCalculator: () -> Unit,
    onNavigateUpiPayment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val engineeringColleges = state.colleges.filter {
        it.category in listOf("IIT", "NIT", "IIIT", "Government", "Private")
    }
    val medicalColleges = state.colleges.filter { it.category == "Medical" }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("home_list"),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    BrandWordmark()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onNavigateAi,
                            modifier = Modifier.testTag("home_ai_button"),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "AI Guidance Assistant",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(7.dp).size(19.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = onNavigateGuidance,
                            modifier = Modifier.testTag("home_guidance_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = "Counselling & Guidance",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Hero Banner
            item {
                HeroBanner(
                    collegeCount = state.colleges.size,
                    examCount = state.exams.size,
                    scholarshipCount = state.scholarships.size,
                    onSearchTap = onSearchTap,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // Quick Discovery Grid
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Explore NextStepEdu",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickPortalTile(
                            title = "Colleges",
                            subtitle = "IIT · NIT · Med",
                            icon = Icons.Rounded.School,
                            tint = BrandBlue,
                            onClick = { onNavigateColleges(null) },
                            modifier = Modifier.weight(1f).testTag("quick_colleges"),
                        )
                        QuickPortalTile(
                            title = "Exams",
                            subtitle = "JEE · NEET · CAT",
                            icon = Icons.Rounded.CalendarMonth,
                            tint = SkyAccent,
                            onClick = onNavigateExams,
                            modifier = Modifier.weight(1f).testTag("quick_exams"),
                        )
                        QuickPortalTile(
                            title = "Careers",
                            subtitle = "After 10th/12th",
                            icon = Icons.Rounded.Explore,
                            tint = EmeraldSuccess,
                            onClick = onNavigateCareers,
                            modifier = Modifier.weight(1f).testTag("quick_careers"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickPortalTile(
                            title = "Placements",
                            subtitle = "ROI & Packages",
                            icon = Icons.Rounded.BarChart,
                            tint = BrandBlue,
                            onClick = onNavigatePlacements,
                            modifier = Modifier.weight(1f).testTag("quick_placements"),
                        )
                        QuickPortalTile(
                            title = "Scholarships",
                            subtitle = "Govt & Merit",
                            icon = Icons.Rounded.CardGiftcard,
                            tint = AmberHighlight,
                            onClick = onNavigateScholarships,
                            modifier = Modifier.weight(1f).testTag("quick_scholarships"),
                        )
                        QuickPortalTile(
                            title = "News",
                            subtitle = "Alerts & Policy",
                            icon = Icons.Rounded.Newspaper,
                            tint = SkyAccent,
                            onClick = onNavigateNews,
                            modifier = Modifier.weight(1f).testTag("quick_news"),
                        )
                    }
                    // Smart Student Tools Section
                    Text(
                        text = "Smart Student Tools",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onNavigateStreamSelector)
                            .testTag("home_stream_selector_banner"),
                        shape = RoundedCornerShape(20.dp),
                        color = BrandNavy,
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Quiz,
                                    contentDescription = "Class 10 Stream Selector",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                PillBadge(
                                    text = "FOR CLASS 10 STUDENTS",
                                    containerColor = EmeraldContainer,
                                    contentColor = EmeraldSuccess,
                                )
                                Text(
                                    text = "Which Stream Fits You Best?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Take the 6-question quiz to compare PCM, PCB, Commerce, Arts & Diploma.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Start quiz",
                                tint = Color.White,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickPortalTile(
                            title = "Rank Checker",
                            subtitle = "Dream · Safe",
                            icon = Icons.Rounded.Search,
                            tint = BrandBlue,
                            onClick = onNavigateRankChecker,
                            modifier = Modifier.weight(1f).testTag("quick_rank_checker"),
                        )
                        QuickPortalTile(
                            title = "ROI Calculator",
                            subtitle = "EMI & Payback",
                            icon = Icons.Rounded.Calculate,
                            tint = EmeraldSuccess,
                            onClick = onNavigateRoiCalculator,
                            modifier = Modifier.weight(1f).testTag("quick_roi_calculator"),
                        )
                        QuickPortalTile(
                            title = "AI Advisor",
                            subtitle = "Live AI Help",
                            icon = Icons.Rounded.AutoAwesome,
                            tint = AmberHighlight,
                            onClick = onNavigateAi,
                            modifier = Modifier.weight(1f).testTag("quick_ai_advisor"),
                        )
                    }
                }
            }

            // Popular Colleges Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Popular Colleges",
                        subtitle = "Top-rated institutes across India (Demo ref)",
                        actionLabel = "See All",
                        onAction = { onNavigateColleges(null) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(state.colleges.take(6), key = { it.id }) { college ->
                            CollegeCard(
                                college = college,
                                isSaved = college.id in state.savedCollegeIds,
                                onClick = { onOpenCollege(college.id) },
                                onToggleSave = { onToggleSaveCollege(college.id) },
                                modifier = Modifier.width(292.dp),
                            )
                        }
                    }
                }
            }

            // Top Engineering Colleges Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Top Engineering Colleges",
                        subtitle = "IITs, NITs, IIITs & leading tech universities",
                        actionLabel = "Filter",
                        onAction = { onNavigateColleges("IIT") },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(engineeringColleges.take(5), key = { "eng_${it.id}" }) { college ->
                            CompactCollegePillCard(
                                college = college,
                                onClick = { onOpenCollege(college.id) },
                            )
                        }
                    }
                }
            }

            // Top Medical Colleges
            if (medicalColleges.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(
                            title = "Top Medical Colleges",
                            subtitle = "MBBS & postgraduate clinical campuses",
                            actionLabel = "Explore",
                            onAction = { onNavigateColleges("Medical") },
                        )
                        medicalColleges.forEach { college ->
                            CompactMedicalRowCard(
                                college = college,
                                onClick = { onOpenCollege(college.id) },
                            )
                        }
                    }
                }
            }

            // Upcoming Entrance Examinations
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SectionHeader(
                        title = "Upcoming Entrance Exams",
                        subtitle = "Key timelines, patterns & syllabus portals",
                        actionLabel = "All Exams",
                        onAction = onNavigateExams,
                    )
                    state.exams.take(4).forEach { exam ->
                        ExamPreviewCard(
                            exam = exam,
                            onClick = onNavigateExams,
                        )
                    }
                }
            }

            // Career Guidance Hero Card
            item {
                CareerGuidanceBanner(
                    onExploreCareers = onNavigateCareers,
                    onAskAi = onNavigateAi,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // Scholarship Opportunities
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Scholarship Opportunities",
                        subtitle = "Government, state, merit & need-based grants",
                        actionLabel = "View All",
                        onAction = onNavigateScholarships,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.scholarships.take(5), key = { it.id }) { item ->
                            ScholarshipMiniCard(
                                scholarship = item,
                                onClick = onNavigateScholarships,
                            )
                        }
                    }
                }
            }

            // Latest Education News
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SectionHeader(
                        title = "Latest Education News",
                        subtitle = "Admissions, exam updates & policy briefs",
                        actionLabel = "Read All",
                        onAction = onNavigateNews,
                    )
                    state.news.take(3).forEach { article ->
                        NewsPreviewRowCard(
                            article = article,
                            onClick = onNavigateNews,
                        )
                    }
                }
            }

            // Student Success Stories
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Student Success Stories",
                        subtitle = "Illustrative journeys from Indian aspirants",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(SeedData.successStories, key = { it.id }) { story ->
                            Surface(
                                modifier = Modifier.width(270.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FormatQuote,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                        PillBadge(
                                            text = story.examBadge,
                                            containerColor = EmeraldContainer,
                                            contentColor = EmeraldSuccess,
                                        )
                                    }
                                    Text(
                                        text = "\"${story.quote}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Column {
                                        Text(
                                            text = story.studentName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = story.outcome,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Student & Parent Call to Action
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = BrandNavy,
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PillBadge(
                            text = "FOR STUDENTS & PARENTS",
                            containerColor = SkyAccentLight.copy(alpha = 0.2f),
                            contentColor = SkyAccentLight,
                        )
                        Text(
                            text = "Confused about the right college or stream?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Text(
                            text = "Submit a counselling enquiry for personalized guidance on cutoffs, ROI, hostel fit, and scholarships.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onNavigateGuidance,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = BrandBlue,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("home_cta_enquiry"),
                            ) {
                                Text("Book Free Enquiry")
                            }
                            OutlinedButton(
                                onClick = onNavigateUpiPayment,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("home_cta_upi"),
                            ) {
                                Text("Pay via UPI")
                            }
                        }
                    }
                }
            }

            // Demo Data Transparency Banner
            item {
                DemoNoticeBanner(
                    text = stringResource(R.string.demo_data_notice),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroBanner(
    collegeCount: Int,
    examCount: Int,
    scholarshipCount: Int,
    onSearchTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
    ) {
        NextStepAsyncImage(
            drawableRes = R.drawable.img_hero_campus,
            contentDescription = "Modern Indian university campus",
            modifier = Modifier.fillMaxWidth().height(290.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BrandNavy.copy(alpha = 0.42f),
                            BrandNavy.copy(alpha = 0.88f),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PillBadge(
                text = "Your Education. Your Career. Your Next Step.",
                containerColor = Color.White.copy(alpha = 0.18f),
                contentColor = Color.White,
            )
            Text(
                text = stringResource(R.string.hero_headline),
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
            )
            Text(
                text = stringResource(R.string.hero_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            // Search Trigger Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onSearchTap)
                    .testTag("home_search_bar"),
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = BrandBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF475569),
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        color = BrandBlue,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "Find",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroStatChip("$collegeCount+ Colleges", modifier = Modifier.weight(1f))
                HeroStatChip("$examCount Exams", modifier = Modifier.weight(1f))
                HeroStatChip("$scholarshipCount Scholarships", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroStatChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.25f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickPortalTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CompactCollegePillCard(
    college: CollegeEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillBadge(text = college.category)
                Text(
                    text = "★ ${college.rating}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberHighlight,
                )
            }
            Text(
                text = college.shortName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${college.city}, ${college.state}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Avg ₹${formatLpa(college.averagePackageLpa)}L · ${college.placementPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = EmeraldSuccess,
                )
            }
        }
    }
}

@Composable
private fun CompactMedicalRowCard(
    college: CollegeEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NextStepAsyncImage(
                drawableRes = R.drawable.img_college_medical,
                contentDescription = college.name,
                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = college.shortName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${college.city}, ${college.state} · ${college.nirfRankLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Exams: ${college.examsAcceptedCsv} · ${college.placementPercent}% placed",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ExamPreviewCard(
    exam: EntranceExamEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = exam.shortCode,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = exam.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${exam.stream} · ${exam.mode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            PillBadge(
                text = exam.nextDeadlineLabel,
                containerColor = AmberContainer,
                contentColor = AmberHighlight,
            )
        }
    }
}

@Composable
private fun CareerGuidanceBanner(
    onExploreCareers: () -> Unit,
    onAskAi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
    ) {
        NextStepAsyncImage(
            drawableRes = R.drawable.img_career_guidance,
            contentDescription = "Students exploring career options",
            modifier = Modifier.fillMaxWidth().height(205.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(205.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            BrandNavy.copy(alpha = 0.92f),
                            BrandBlue.copy(alpha = 0.65f),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillBadge(
                text = "CAREER ROADMAPS",
                containerColor = Color.White.copy(alpha = 0.2f),
                contentColor = Color.White,
            )
            Text(
                text = "Not sure what to pick after 10th or 12th?",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )
            Text(
                text = "Compare salary outlook, skills, courses & exams for Science, Commerce, Arts, Tech & Medical.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 2,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                Button(
                    onClick = onExploreCareers,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BrandBlue),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Explore Paths")
                }
                OutlinedButton(
                    onClick = onAskAi,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Guide")
                }
            }
        }
    }
}

@Composable
private fun ScholarshipMiniCard(
    scholarship: ScholarshipEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(240.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillBadge(text = scholarship.category)
                PillBadge(
                    text = scholarship.amountBadge,
                    containerColor = EmeraldContainer,
                    contentColor = EmeraldSuccess,
                )
            }
            Text(
                text = scholarship.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Deadline: ${scholarship.deadlineLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = AmberHighlight,
            )
        }
    }
}

@Composable
private fun NewsPreviewRowCard(
    article: NewsArticleEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillBadge(
                    text = article.category,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = "${article.publishedDate} · ${article.readTime}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
