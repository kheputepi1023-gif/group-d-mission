package com.rrb.groupdmission.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.rrb.groupdmission.AppContainer
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.i18n.stringsForLanguage
import com.rrb.groupdmission.ui.screens.home.HomeScreen
import com.rrb.groupdmission.ui.screens.practice.GkCurrentAffairsScreen
import com.rrb.groupdmission.ui.screens.practice.MockTestScreen
import com.rrb.groupdmission.ui.screens.practice.PracticeHubScreen
import com.rrb.groupdmission.ui.screens.practice.ScienceMcqScreen
import com.rrb.groupdmission.ui.screens.profile.AiMentorScreen
import com.rrb.groupdmission.ui.screens.profile.PetTrackerScreen
import com.rrb.groupdmission.ui.screens.profile.ProfileScreen
import com.rrb.groupdmission.ui.screens.revision.MistakeBookScreen
import com.rrb.groupdmission.ui.screens.revision.RevisionHubScreen
import com.rrb.groupdmission.ui.screens.study.FormulaNotesScreen
import com.rrb.groupdmission.ui.screens.study.PlannerScreen
import com.rrb.groupdmission.ui.screens.study.StudyHubScreen
import com.rrb.groupdmission.ui.screens.study.SubjectTrackerScreen
import com.rrb.groupdmission.ui.screens.study.SyllabusScreen
import com.rrb.groupdmission.ui.theme.GroupDMissionTheme
import com.rrb.groupdmission.ui.viewmodel.AppViewModelFactory
import com.rrb.groupdmission.ui.viewmodel.HomeViewModel
import com.rrb.groupdmission.ui.viewmodel.PracticeViewModel
import com.rrb.groupdmission.ui.viewmodel.ProfileViewModel
import com.rrb.groupdmission.ui.viewmodel.RevisionViewModel
import com.rrb.groupdmission.ui.viewmodel.StudyViewModel

object Routes {
    const val GRAPH_HOME = "graph_home"
    const val HOME_MAIN = "home_main"

    const val GRAPH_STUDY = "graph_study"
    const val STUDY_HUB = "study_hub"
    const val STUDY_SYLLABUS = "study_syllabus"
    const val STUDY_PLANNER = "study_planner"
    const val STUDY_MATH = "study_math"
    const val STUDY_REASONING = "study_reasoning"
    const val STUDY_FORMULAS = "study_formulas"

    const val GRAPH_PRACTICE = "graph_practice"
    const val PRACTICE_HUB = "practice_hub"
    const val PRACTICE_SCIENCE = "practice_science"
    const val PRACTICE_GK = "practice_gk"
    const val PRACTICE_MOCK = "practice_mock"

    const val GRAPH_REVISION = "graph_revision"
    const val REVISION_MAIN = "revision_main"
    const val REVISION_MISTAKES = "revision_mistakes"

    const val GRAPH_PROFILE = "graph_profile"
    const val PROFILE_MAIN = "profile_main"
    const val PROFILE_PET = "profile_pet"
    const val PROFILE_AI_MENTOR = "profile_ai_mentor"
}

private data class BottomNavTab(
    val graphRoute: String,
    val startRoute: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun GroupDMissionRoot(container: AppContainer) {
    val factory = AppViewModelFactory(container)
    val homeVm: HomeViewModel = viewModel(factory = factory)
    val studyVm: StudyViewModel = viewModel(factory = factory)
    val practiceVm: PracticeViewModel = viewModel(factory = factory)
    val revisionVm: RevisionViewModel = viewModel(factory = factory)
    val profileVm: ProfileViewModel = viewModel(factory = factory)

    val homeState by homeVm.uiState.collectAsStateWithLifecycle()
    val studyState by studyVm.uiState.collectAsStateWithLifecycle()
    val practiceState by practiceVm.uiState.collectAsStateWithLifecycle()
    val revisionState by revisionVm.uiState.collectAsStateWithLifecycle()
    val profileState by profileVm.uiState.collectAsStateWithLifecycle()

    val prefs = profileState.preferences
    val strings = stringsForLanguage(prefs.languageCode)

    GroupDMissionTheme(darkTheme = prefs.isDarkTheme) {
        CompositionLocalProvider(LocalAppStrings provides strings) {
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val currentRoute = currentDestination?.route

            val topLevelRoutes = setOf(
                Routes.HOME_MAIN,
                Routes.STUDY_HUB,
                Routes.PRACTICE_HUB,
                Routes.REVISION_MAIN,
                Routes.PROFILE_MAIN
            )

            val tabs = listOf(
                BottomNavTab(Routes.GRAPH_HOME, Routes.HOME_MAIN, strings.navHome, Icons.Default.Home),
                BottomNavTab(Routes.GRAPH_STUDY, Routes.STUDY_HUB, strings.navStudy, Icons.Default.MenuBook),
                BottomNavTab(Routes.GRAPH_PRACTICE, Routes.PRACTICE_HUB, strings.navPractice, Icons.Default.Quiz),
                BottomNavTab(Routes.GRAPH_REVISION, Routes.REVISION_MAIN, strings.navRevision, Icons.Default.Autorenew),
                BottomNavTab(Routes.GRAPH_PROFILE, Routes.PROFILE_MAIN, strings.navProfile, Icons.Default.Person)
            )

            Scaffold(
                bottomBar = {
                    if (currentRoute in topLevelRoutes) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.graphRoute } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.graphRoute) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Routes.GRAPH_HOME,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    // 1. HOME GRAPH
                    navigation(startDestination = Routes.HOME_MAIN, route = Routes.GRAPH_HOME) {
                        composable(Routes.HOME_MAIN) {
                            HomeScreen(
                                state = homeState,
                                onToggleGoal = studyVm::toggleGoalCompleted,
                                onNavigatePlanner = { navController.navigate(Routes.STUDY_PLANNER) },
                                onNavigateScienceMcq = { navController.navigate(Routes.PRACTICE_SCIENCE) },
                                onNavigateMockTest = { navController.navigate(Routes.PRACTICE_MOCK) },
                                onNavigateMistakeBook = { navController.navigate(Routes.REVISION_MISTAKES) },
                                onNavigateRevision = { navController.navigate(Routes.REVISION_MAIN) },
                                onNavigateAiMentor = { navController.navigate(Routes.PROFILE_AI_MENTOR) },
                                onNavigatePet = { navController.navigate(Routes.PROFILE_PET) },
                                onNavigateFormulas = { navController.navigate(Routes.STUDY_FORMULAS) }
                            )
                        }
                    }

                    // 2. STUDY GRAPH
                    navigation(startDestination = Routes.STUDY_HUB, route = Routes.GRAPH_STUDY) {
                        composable(Routes.STUDY_HUB) {
                            StudyHubScreen(
                                state = studyState,
                                onToggleTimer = studyVm::startOrPauseTimer,
                                onStopAndSaveTimer = studyVm::stopAndSaveTimer,
                                onOpenSyllabus = { navController.navigate(Routes.STUDY_SYLLABUS) },
                                onOpenPlanner = { navController.navigate(Routes.STUDY_PLANNER) },
                                onOpenMathTracker = { navController.navigate(Routes.STUDY_MATH) },
                                onOpenReasoningTracker = { navController.navigate(Routes.STUDY_REASONING) },
                                onOpenFormulaBank = { navController.navigate(Routes.STUDY_FORMULAS) }
                            )
                        }
                        composable(Routes.STUDY_SYLLABUS) {
                            SyllabusScreen(
                                state = studyState,
                                onBack = { navController.popBackStack() },
                                onUpdateChapter = studyVm::updateChapter,
                                onAddCustomChapter = studyVm::addCustomChapter,
                                onDeleteCustomChapter = studyVm::deleteCustomChapter,
                                onClearMessage = studyVm::clearMessage
                            )
                        }
                        composable(Routes.STUDY_PLANNER) {
                            PlannerScreen(
                                state = studyState,
                                onBack = { navController.popBackStack() },
                                onSetTimerSubject = { studyVm.setTimerSubject(it) },
                                onToggleTimer = studyVm::startOrPauseTimer,
                                onStopAndSaveTimer = studyVm::stopAndSaveTimer,
                                onAddGoal = { scope, dateKey, subj, title, mins, s, e ->
                                    studyVm.addGoal(scope, dateKey, subj, null, "", title, mins, s, e)
                                },
                                onUpdateGoal = studyVm::updateGoal,
                                onToggleGoal = studyVm::toggleGoalCompleted,
                                onDeleteGoal = studyVm::deleteGoal,
                                onGenerateShiftSchedule = studyVm::generateShiftSchedule,
                                onLogManualSession = studyVm::logManualStudySession,
                                onDeleteSession = studyVm::deleteSession,
                                onClearMessage = studyVm::clearMessage
                            )
                        }
                        composable(Routes.STUDY_MATH) {
                            SubjectTrackerScreen(
                                subjectId = SubjectId.MATHEMATICS.code,
                                state = studyState,
                                onBack = { navController.popBackStack() },
                                onUpdateChapter = studyVm::updateChapter,
                                onLogPractice = studyVm::logChapterPractice,
                                onClearMessage = studyVm::clearMessage
                            )
                        }
                        composable(Routes.STUDY_REASONING) {
                            SubjectTrackerScreen(
                                subjectId = SubjectId.REASONING.code,
                                state = studyState,
                                onBack = { navController.popBackStack() },
                                onUpdateChapter = studyVm::updateChapter,
                                onLogPractice = studyVm::logChapterPractice,
                                onClearMessage = studyVm::clearMessage
                            )
                        }
                        composable(Routes.STUDY_FORMULAS) {
                            FormulaNotesScreen(
                                state = studyState,
                                onBack = { navController.popBackStack() },
                                onSaveNote = studyVm::saveNote,
                                onToggleBookmark = studyVm::toggleNoteBookmark,
                                onDeleteNote = studyVm::deleteNote
                            )
                        }
                    }

                    // 3. PRACTICE GRAPH
                    navigation(startDestination = Routes.PRACTICE_HUB, route = Routes.GRAPH_PRACTICE) {
                        composable(Routes.PRACTICE_HUB) {
                            PracticeHubScreen(
                                state = practiceState,
                                onOpenScienceMcq = { navController.navigate(Routes.PRACTICE_SCIENCE) },
                                onOpenGkCa = { navController.navigate(Routes.PRACTICE_GK) },
                                onOpenMockTest = { navController.navigate(Routes.PRACTICE_MOCK) }
                            )
                        }
                        composable(Routes.PRACTICE_SCIENCE) {
                            ScienceMcqScreen(
                                state = practiceState,
                                onBack = { navController.popBackStack() },
                                onSubmitAttempt = practiceVm::submitMcqAttempt,
                                onToggleBookmark = practiceVm::toggleBookmark,
                                onToggleMastered = practiceVm::toggleMastered,
                                onImportText = practiceVm::importQuestionsFromText,
                                onAddManualQuestion = practiceVm::addManualQuestion,
                                onClearMessage = practiceVm::clearMessage
                            )
                        }
                        composable(Routes.PRACTICE_GK) {
                            GkCurrentAffairsScreen(
                                state = practiceState,
                                onBack = { navController.popBackStack() },
                                onSubmitAttempt = practiceVm::submitMcqAttempt,
                                onToggleBookmark = practiceVm::toggleBookmark,
                                onImportText = practiceVm::importQuestionsFromText,
                                onAddManualQuestion = practiceVm::addManualQuestion,
                                onClearMessage = practiceVm::clearMessage
                            )
                        }
                        composable(Routes.PRACTICE_MOCK) {
                            MockTestScreen(
                                state = practiceState,
                                onBack = { navController.popBackStack() },
                                onStartFullCbt = practiceVm::startFullCbtMock,
                                onStartFilteredMock = practiceVm::startFilteredMock,
                                onSelectOption = practiceVm::selectMockOption,
                                onClearResponse = practiceVm::clearMockResponse,
                                onToggleMarkReview = practiceVm::toggleMarkForReview,
                                onNavigateQuestion = practiceVm::navigateMockQuestion,
                                onSubmitMock = practiceVm::submitActiveMock,
                                onAbandonMock = practiceVm::abandonMock,
                                onDeleteMockResult = practiceVm::deleteMockResult,
                                onClearLatestCompleted = practiceVm::clearLatestCompletedMock,
                                onClearMessage = practiceVm::clearMessage
                            )
                        }
                    }

                    // 4. REVISION GRAPH
                    navigation(startDestination = Routes.REVISION_MAIN, route = Routes.GRAPH_REVISION) {
                        composable(Routes.REVISION_MAIN) {
                            RevisionHubScreen(
                                state = revisionState,
                                onScheduleManual = revisionVm::scheduleManualRevision,
                                onCompleteRevision = revisionVm::completeRevision,
                                onDeleteRevision = revisionVm::deleteRevision,
                                onOpenMistakeBook = { navController.navigate(Routes.REVISION_MISTAKES) },
                                onClearMessage = revisionVm::clearMessage
                            )
                        }
                        composable(Routes.REVISION_MISTAKES) {
                            MistakeBookScreen(
                                state = revisionState,
                                onBack = { navController.popBackStack() },
                                onAddManualMistake = revisionVm::addManualMistake,
                                onUpdateMistake = revisionVm::updateMistake,
                                onResolveMistake = revisionVm::resolveMistake,
                                onDeleteMistake = revisionVm::deleteMistake,
                                onClearMessage = revisionVm::clearMessage
                            )
                        }
                    }

                    // 5. PROFILE GRAPH
                    navigation(startDestination = Routes.PROFILE_MAIN, route = Routes.GRAPH_PROFILE) {
                        composable(Routes.PROFILE_MAIN) {
                            ProfileScreen(
                                state = profileState,
                                onUpdateProfile = profileVm::updateProfile,
                                onSetLanguage = profileVm::setLanguage,
                                onSetDarkTheme = profileVm::setDarkTheme,
                                onUpdateNotifications = profileVm::updateNotifications,
                                onSaveGeminiKey = profileVm::saveGeminiApiKey,
                                onGenerateJsonBackup = profileVm::generateJsonBackup,
                                onGenerateMistakesCsv = profileVm::generateMistakesCsv,
                                onGenerateSessionsCsv = profileVm::generateStudySessionsCsv,
                                onGenerateMockCsv = profileVm::generateMockResultsCsv,
                                onStageRestoreJson = profileVm::stageRestoreJson,
                                onConfirmRestore = profileVm::confirmRestore,
                                onCancelRestore = profileVm::cancelPendingRestore,
                                onResetAll = profileVm::resetAllProgress,
                                onOpenPetTracker = { navController.navigate(Routes.PROFILE_PET) },
                                onOpenAiMentor = { navController.navigate(Routes.PROFILE_AI_MENTOR) },
                                onClearMessage = profileVm::clearMessage
                            )
                        }
                        composable(Routes.PROFILE_PET) {
                            PetTrackerScreen(
                                state = profileState,
                                onBack = { navController.popBackStack() },
                                onAddRunLog = profileVm::addRunLog,
                                onAddStrengthOrRest = profileVm::addStrengthOrRestLog,
                                onDeleteRecord = profileVm::deleteFitnessRecord,
                                onClearMessage = profileVm::clearMessage
                            )
                        }
                        composable(Routes.PROFILE_AI_MENTOR) {
                            AiMentorScreen(
                                state = profileState,
                                onBack = { navController.popBackStack() },
                                onAskMentor = profileVm::askAiMentor
                            )
                        }
                    }
                }
            }
        }
    }
}
