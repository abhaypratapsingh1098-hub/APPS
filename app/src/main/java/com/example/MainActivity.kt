package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.AiCoachRepository
import com.example.data.AlgoRepository
import com.example.data.Problem
import com.example.data.UiState
import com.example.data.configureAppCheck
import com.example.ui.auth.AuthScreen
import com.example.ui.coach.CoachScreen
import com.example.ui.compete.LeaderboardScreen
import com.example.ui.compete.ProfileSettingsSheet
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.problems.CuratedEssentialsSheet
import com.example.ui.problems.ProblemDetailScreen
import com.example.ui.problems.ProblemEditorSheet
import com.example.ui.problems.ProblemsScreen
import com.example.ui.theme.AlgoPulseTheme
import com.example.viewmodel.AlgoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PULSE("Pulse", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_pulse"),
    PROBLEMS("Problems", Icons.Rounded.ListAlt, Icons.Outlined.ListAlt, "nav_problems"),
    COACH("AI Coach", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_coach"),
    COMPETE("Compete", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_compete")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge layout
        enableEdgeToEdge()

        setContent {
            var darkTheme by remember { mutableStateOf(true) }
            AlgoPulseTheme(darkTheme = darkTheme) {
                AppContent(
                    darkTheme = darkTheme,
                    onToggleTheme = { darkTheme = !darkTheme }
                )
            }
        }
    }
}

@Composable
private fun AppContent(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        val uid = user.uid
        // Key by uid so account switches cleanly tear down and recreate listeners and ViewModel state
        key(uid) {
            AuthenticatedShell(
                user = user,
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    user: FirebaseUser,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val uid = user.uid
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AlgoViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AlgoViewModel(
                    repository = AlgoRepository(db),
                    aiRepository = AiCoachRepository(),
                    currentUserId = uid
                )
            }
        }
    )

    val problemsState by viewModel.problemsState.collectAsStateWithLifecycle()
    val filteredProblems by viewModel.filteredProblems.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val tagCounts by viewModel.tagCounts.collectAsStateWithLifecycle()
    val stats by viewModel.statsState.collectAsStateWithLifecycle()
    val explanationsState by viewModel.explanationsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val sortedLeaderboard by viewModel.sortedLeaderboard.collectAsStateWithLifecycle()
    val leaderboardSort by viewModel.leaderboardSort.collectAsStateWithLifecycle()
    val myProfile by viewModel.myProfileState.collectAsStateWithLifecycle()
    val sprintsState by viewModel.sprintsState.collectAsStateWithLifecycle()

    val coachMode by viewModel.coachMode.collectAsStateWithLifecycle()
    val coachTopic by viewModel.coachTopicInput.collectAsStateWithLifecycle()
    val coachContext by viewModel.coachContextInput.collectAsStateWithLifecycle()
    val coachUiState by viewModel.coachUiState.collectAsStateWithLifecycle()
    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val pendingNavCoach by viewModel.pendingNavCoach.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.PULSE) }
    var selectedProblemId by remember { mutableStateOf<String?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editingProblem by remember { mutableStateOf<Problem?>(null) }
    var showEssentials by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(pendingNavCoach) {
        if (pendingNavCoach) {
            selectedProblemId = null
            currentTab = MainTab.COACH
            viewModel.consumePendingCoachNav()
        }
    }

    val selectedProblem = remember(selectedProblemId, problemsState) {
        if (selectedProblemId == null) null
        else (problemsState as? UiState.Success)?.data?.firstOrNull { it.id == selectedProblemId }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (selectedProblem != null) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    ProblemDetailScreen(
                        problem = selectedProblem,
                        onBack = { selectedProblemId = null },
                        onEdit = {
                            editingProblem = selectedProblem
                            showEditor = true
                        },
                        onDelete = {
                            viewModel.deleteProblem(selectedProblem.id) {
                                selectedProblemId = null
                            }
                        },
                        onStatusChange = { viewModel.updateProblemStatus(selectedProblem.id, it) },
                        onAttemptsChange = { viewModel.updateProblemAttempts(selectedProblem.id, it) },
                        onConfidenceChange = { viewModel.updateProblemConfidence(selectedProblem.id, it) },
                        onToggleBookmark = { viewModel.toggleBookmark(selectedProblem) },
                        onAskCoach = { mode -> viewModel.launchCoachForProblem(selectedProblem, mode) }
                    )
                }
            }
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                floatingActionButton = {
                    if (currentTab == MainTab.PULSE || currentTab == MainTab.PROBLEMS) {
                        FloatingActionButton(
                            onClick = {
                                editingProblem = null
                                showEditor = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("fab_add_problem")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Log new problem")
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("${tab.testTag}_rail")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            MainTab.PULSE -> DashboardScreen(
                                displayName = myProfile?.displayName ?: user.displayName ?: "Coder",
                                photoUrl = user.photoUrl?.toString(),
                                problemsState = problemsState,
                                stats = stats,
                                myProfile = myProfile,
                                onOpenProfile = { showProfile = true },
                                onAddProblem = {
                                    editingProblem = null
                                    showEditor = true
                                },
                                onBrowseEssentials = { showEssentials = true },
                                onProblemClick = { selectedProblemId = it.id },
                                onQuickFilterTag = { tag ->
                                    viewModel.applyQuickTagFilter(tag)
                                    currentTab = MainTab.PROBLEMS
                                },
                                onAskCoachWeakTopic = { tag ->
                                    viewModel.launchCoachForTopic("How to master $tag in DSA interviews")
                                },
                                onOpenCompete = { currentTab = MainTab.COMPETE }
                            )

                            MainTab.PROBLEMS -> ProblemsScreen(
                                problemsState = problemsState,
                                filteredProblems = filteredProblems,
                                filterState = filterState,
                                tagCounts = tagCounts,
                                onSearchChange = viewModel::setSearchQuery,
                                onToggleDifficulty = viewModel::toggleDifficultyFilter,
                                onSelectStatus = viewModel::setStatusFilter,
                                onToggleTag = viewModel::toggleTagFilter,
                                onToggleMatchAllTags = viewModel::toggleMatchAllTags,
                                onToggleBookmarked = viewModel::toggleBookmarkedFilter,
                                onClearFilters = viewModel::clearFilters,
                                onAddProblem = {
                                    editingProblem = null
                                    showEditor = true
                                },
                                onOpenEssentials = { showEssentials = true },
                                onProblemClick = { selectedProblemId = it.id },
                                onToggleSolved = viewModel::cycleProblemStatus,
                                onToggleBookmarkProblem = viewModel::toggleBookmark,
                                onUnderstandClick = { problem ->
                                    viewModel.launchCoachForProblem(problem, com.example.data.CoachMode.EXPLAIN)
                                }
                            )

                            MainTab.COACH -> CoachScreen(
                                mode = coachMode,
                                topicInput = coachTopic,
                                contextInput = coachContext,
                                coachUiState = coachUiState,
                                chatHistory = chatHistory,
                                explanationsState = explanationsState,
                                stats = stats,
                                onModeChange = viewModel::setCoachMode,
                                onTopicChange = viewModel::setCoachTopic,
                                onContextChange = viewModel::setCoachContext,
                                onAskCoach = { viewModel.askCoach() },
                                onQuickPrompt = { prompt, m -> viewModel.launchCoachForTopic(prompt, m) },
                                onSaveToJournal = viewModel::saveCurrentExplanationToJournal,
                                onClearChat = viewModel::clearChat,
                                onDeleteExplanation = viewModel::deleteExplanation
                            )

                            MainTab.COMPETE -> LeaderboardScreen(
                                currentUserId = uid,
                                myProfile = myProfile,
                                myStats = stats,
                                leaderboardState = leaderboardState,
                                sortedLeaderboard = sortedLeaderboard,
                                sortMode = leaderboardSort,
                                sprintsState = sprintsState,
                                onSortChange = viewModel::setLeaderboardSort,
                                onOpenProfile = { showProfile = true },
                                onCreateSprint = viewModel::createSprint,
                                onJoinSprint = viewModel::joinSprint,
                                onDeleteSprint = viewModel::deleteSprint
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ProblemEditorSheet(
            editingProblem = editingProblem,
            onDismiss = {
                showEditor = false
                editingProblem = null
            },
            onSave = { existingId, title, num, platform, diff, status, tags, url, time, space, notes, snippet, attempts, conf, bookmarked, solvedAt ->
                viewModel.saveProblem(
                    existingId = existingId,
                    title = title,
                    problemNumber = num,
                    platform = platform,
                    difficulty = diff,
                    status = status,
                    tags = tags,
                    url = url,
                    timeComplexity = time,
                    spaceComplexity = space,
                    notes = notes,
                    solutionSnippet = snippet,
                    attempts = attempts,
                    confidence = conf,
                    bookmarked = bookmarked,
                    preserveSolvedAt = solvedAt,
                    onSaved = {
                        showEditor = false
                        editingProblem = null
                    }
                )
            }
        )
    }

    if (showEssentials) {
        val existingTitles = (problemsState as? UiState.Success)?.data
            ?.map { it.title.lowercase() }?.toSet() ?: emptySet()
        CuratedEssentialsSheet(
            existingTitles = existingTitles,
            onAddEssential = viewModel::quickAddEssential,
            onDismiss = { showEssentials = false }
        )
    }

    if (showProfile) {
        ProfileSettingsSheet(
            fallbackDisplayName = user.displayName ?: "Algo Coder",
            profile = myProfile,
            darkTheme = darkTheme,
            onToggleTheme = onToggleTheme,
            onSave = { name, handle, goal, track, isPublic ->
                viewModel.updatePublicProfileSettings(
                    displayName = name,
                    handle = handle,
                    dailyGoal = goal,
                    targetTrack = track,
                    isPublic = isPublic,
                    onDone = { showProfile = false }
                )
            },
            onSignOut = {
                showProfile = false
                signOut(credentialManager, scope)
            },
            onDismiss = { showProfile = false }
        )
    }
}
