package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.BrandLogoMark
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.CareersScreen
import com.example.ui.screens.CollegeCompareScreen
import com.example.ui.screens.CollegeDetailScreen
import com.example.ui.screens.CollegeFinderScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.GuidanceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.PlacementsScreen
import com.example.ui.screens.RankCheckerScreen
import com.example.ui.screens.RoiCalculatorScreen
import com.example.ui.screens.ScholarshipsScreen
import com.example.ui.screens.StreamSelectorScreen
import com.example.ui.screens.UpiPaymentScreen
import com.example.ui.state.NextStepViewModel

object Routes {
    const val HOME = "home"
    const val COLLEGES = "colleges"
    const val EXAMS = "exams"
    const val CAREERS = "careers"
    const val DASHBOARD = "dashboard"
    const val COLLEGE_DETAIL = "college_detail/{collegeId}"
    const val COMPARE = "compare"
    const val PLACEMENTS = "placements"
    const val SCHOLARSHIPS = "scholarships"
    const val NEWS = "news"
    const val GUIDANCE = "guidance"
    const val AI_ASSISTANT = "ai_assistant"
    const val ADMIN = "admin"
    const val STREAM_SELECTOR = "stream_selector"
    const val RANK_CHECKER = "rank_checker"
    const val ROI_CALCULATOR = "roi_calculator"
    const val UPI_PAYMENT = "upi_payment"

    fun collegeDetail(id: Int) = "college_detail/$id"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val topNavItems = listOf(
    TopNavItem(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TopNavItem(Routes.COLLEGES, "Colleges", Icons.Rounded.School, Icons.Outlined.School, "nav_colleges"),
    TopNavItem(Routes.EXAMS, "Exams", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_exams"),
    TopNavItem(Routes.CAREERS, "Careers", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_careers"),
    TopNavItem(Routes.DASHBOARD, "Dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
)

@Composable
fun NextStepApp(
    viewModel: NextStepViewModel,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topNavItems.map { it.route }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Box(modifier = Modifier.padding(vertical = 12.dp)) {
                                BrandLogoMark(size = 38.dp)
                            }
                        },
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            state = state,
                            onSearchTap = { navigateTab(Routes.COLLEGES) },
                            onOpenCollege = { id -> navController.navigate(Routes.collegeDetail(id)) },
                            onToggleSaveCollege = viewModel::toggleSaveCollege,
                            onNavigateColleges = { category ->
                                if (category != null) {
                                    viewModel.updateCategory(category)
                                } else {
                                    viewModel.updateCategory("All")
                                }
                                navigateTab(Routes.COLLEGES)
                            },
                            onNavigateExams = { navigateTab(Routes.EXAMS) },
                            onNavigateCareers = { navigateTab(Routes.CAREERS) },
                            onNavigatePlacements = { navController.navigate(Routes.PLACEMENTS) },
                            onNavigateScholarships = { navController.navigate(Routes.SCHOLARSHIPS) },
                            onNavigateNews = { navController.navigate(Routes.NEWS) },
                            onNavigateGuidance = { navController.navigate(Routes.GUIDANCE) },
                            onNavigateAi = { navController.navigate(Routes.AI_ASSISTANT) },
                            onNavigateStreamSelector = { navController.navigate(Routes.STREAM_SELECTOR) },
                            onNavigateRankChecker = { navController.navigate(Routes.RANK_CHECKER) },
                            onNavigateRoiCalculator = { navController.navigate(Routes.ROI_CALCULATOR) },
                            onNavigateUpiPayment = { navController.navigate(Routes.UPI_PAYMENT) },
                        )
                    }

                    composable(Routes.COLLEGES) {
                        CollegeFinderScreen(
                            state = state,
                            onQueryChange = viewModel::updateQuery,
                            onCategoryChange = viewModel::updateCategory,
                            onApplyFilters = viewModel::applyFilters,
                            onResetFilters = viewModel::resetFilters,
                            onOpenCollege = { id -> navController.navigate(Routes.collegeDetail(id)) },
                            onToggleSaveCollege = viewModel::toggleSaveCollege,
                            onToggleCompare = viewModel::toggleCompare,
                            onOpenCompare = { navController.navigate(Routes.COMPARE) },
                        )
                    }

                    composable(
                        route = Routes.COLLEGE_DETAIL,
                        arguments = listOf(navArgument("collegeId") { type = NavType.IntType }),
                    ) { entry ->
                        val id = entry.arguments?.getInt("collegeId") ?: 0
                        val college = state.colleges.firstOrNull { it.id == id }
                        if (college != null) {
                            CollegeDetailScreen(
                                college = college,
                                isSaved = college.id in state.savedCollegeIds,
                                isCompared = college.id in state.compareCollegeIds,
                                onBack = { navController.popBackStack() },
                                onToggleSave = { viewModel.toggleSaveCollege(college.id) },
                                onToggleCompare = { viewModel.toggleCompare(college.id) },
                                onOpenGuidance = { navController.navigate(Routes.GUIDANCE) },
                            )
                        }
                    }

                    composable(Routes.COMPARE) {
                        val compared = state.colleges.filter { it.id in state.compareCollegeIds }
                        CollegeCompareScreen(
                            colleges = compared,
                            onBack = { navController.popBackStack() },
                            onClear = {
                                viewModel.clearCompare()
                                navController.popBackStack()
                            },
                        )
                    }

                    composable(Routes.EXAMS) {
                        ExamsScreen(
                            exams = state.exams,
                            savedExamIds = state.savedExamIds,
                            onToggleSaveExam = viewModel::toggleSaveExam,
                        )
                    }

                    composable(Routes.CAREERS) {
                        CareersScreen(
                            careers = state.careers,
                            savedCareerIds = state.savedCareerIds,
                            onToggleSaveCareer = viewModel::toggleSaveCareer,
                            onOpenAi = { navController.navigate(Routes.AI_ASSISTANT) },
                        )
                    }

                    composable(Routes.PLACEMENTS) {
                        PlacementsScreen(
                            colleges = state.colleges,
                            onBack = { navController.popBackStack() },
                            onOpenCollege = { id -> navController.navigate(Routes.collegeDetail(id)) },
                        )
                    }

                    composable(Routes.SCHOLARSHIPS) {
                        ScholarshipsScreen(
                            scholarships = state.scholarships,
                            savedScholarshipIds = state.savedScholarshipIds,
                            onToggleSave = viewModel::toggleSaveScholarship,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.NEWS) {
                        NewsScreen(
                            articles = state.news,
                            savedArticleIds = state.savedArticleIds,
                            onToggleSave = viewModel::toggleSaveArticle,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            state = state,
                            onSaveProfile = viewModel::saveProfile,
                            onSwitchRole = viewModel::switchRole,
                            onSignOut = onSignOut,
                            onOpenCollege = { id -> navController.navigate(Routes.collegeDetail(id)) },
                            onNavigateExams = { navigateTab(Routes.EXAMS) },
                            onNavigateCareers = { navigateTab(Routes.CAREERS) },
                            onNavigatePlacements = { navController.navigate(Routes.PLACEMENTS) },
                            onNavigateScholarships = { navController.navigate(Routes.SCHOLARSHIPS) },
                            onNavigateNews = { navController.navigate(Routes.NEWS) },
                            onNavigateGuidance = { navController.navigate(Routes.GUIDANCE) },
                            onNavigateAi = { navController.navigate(Routes.AI_ASSISTANT) },
                            onNavigateAdmin = { navController.navigate(Routes.ADMIN) },
                            onNavigateStreamSelector = { navController.navigate(Routes.STREAM_SELECTOR) },
                            onNavigateRankChecker = { navController.navigate(Routes.RANK_CHECKER) },
                            onNavigateRoiCalculator = { navController.navigate(Routes.ROI_CALCULATOR) },
                            onNavigateUpiPayment = { navController.navigate(Routes.UPI_PAYMENT) },
                        )
                    }

                    composable(Routes.GUIDANCE) {
                        GuidanceScreen(
                            onSubmitEnquiry = viewModel::submitEnquiry,
                            onOpenUpiPayment = { navController.navigate(Routes.UPI_PAYMENT) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.AI_ASSISTANT) {
                        AiAssistantScreen(
                            messages = chatMessages,
                            isThinking = isAiThinking,
                            aiError = aiError,
                            onClearError = viewModel::clearAiError,
                            onSendPrompt = viewModel::sendAiPrompt,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.STREAM_SELECTOR) {
                        StreamSelectorScreen(
                            savedResults = state.streamResults,
                            onSaveResult = viewModel::saveStreamResult,
                            onDeleteResult = viewModel::deleteStreamResult,
                            onAskAiWithPrompt = { prompt ->
                                navController.navigate(Routes.AI_ASSISTANT)
                                viewModel.sendAiPrompt(prompt)
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.RANK_CHECKER) {
                        RankCheckerScreen(
                            colleges = state.colleges,
                            onOpenCollege = { id -> navController.navigate(Routes.collegeDetail(id)) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.ROI_CALCULATOR) {
                        RoiCalculatorScreen(
                            colleges = state.colleges,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.UPI_PAYMENT) {
                        UpiPaymentScreen(
                            defaultName = state.profile.fullName,
                            defaultEmail = state.profile.email,
                            isAdmin = state.isVerifiedAdmin || state.profile.role == "ADMIN",
                            onSubmitBooking = viewModel::submitEnquiry,
                            onShowMessage = viewModel::showMessage,
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Routes.ADMIN) {
                        AdminDashboardScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onSwitchToAdmin = { viewModel.switchRole("ADMIN") },
                            onUpsertCollege = viewModel::upsertCollege,
                            onDeleteCollege = viewModel::deleteCollege,
                            onImportCollegesCsv = viewModel::importCollegesCsv,
                            onUpsertExam = viewModel::upsertExam,
                            onDeleteExam = viewModel::deleteExam,
                            onPublishNews = viewModel::publishNews,
                            onDeleteNews = viewModel::deleteNews,
                            onAddScholarship = viewModel::addScholarship,
                            onDeleteScholarship = viewModel::deleteScholarship,
                            onDeleteEnquiry = viewModel::deleteEnquiry,
                            onDeleteCloudEnquiry = viewModel::deleteCloudEnquiry,
                            onOpenUpiSettings = { navController.navigate(Routes.UPI_PAYMENT) },
                        )
                    }
                }
            }
        }
    }
}
