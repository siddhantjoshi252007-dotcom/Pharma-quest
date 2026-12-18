package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.JourneyNode
import com.example.data.PharmaRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.local.LocalPharmaRepository
import com.example.data.local.PharmaDatabase
import com.example.ui.PharmaQuestViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FlashcardDialog
import com.example.ui.screens.FocusLabScreen
import com.example.ui.screens.JourneyMapScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestStationSheet
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.StoryQuestDialog
import com.example.ui.screens.SyllabusScreen
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ForestInk
import com.example.ui.theme.PharmaQuestTheme
import com.example.ui.theme.SageInk
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class MainTab(val label: String, val emoji: String, val icon: ImageVector) {
    JOURNEY("Journey", "🗺️", Icons.Default.Explore),
    SYLLABUS("Syllabus", "📚", Icons.Default.MenuBook),
    FOCUS("Lab", "⚗️", Icons.Default.Timer),
    STATS("Stats", "📊", Icons.Default.BarChart),
    PROFILE("Profile", "🏆", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        PharmaQuestTheme {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        key(user.uid) {
            PharmaQuestShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "Pharma Explorer",
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun PharmaQuestShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: PharmaQuestViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val localDb = PharmaDatabase.getInstance(app)
                PharmaQuestViewModel(
                    repository = PharmaRepository(db),
                    localRepository = LocalPharmaRepository(localDb.pharmaDao()),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val progressState by vm.nodeProgressState.collectAsStateWithLifecycle()
    val logsState by vm.studyLogsState.collectAsStateWithLifecycle()
    val notesState by vm.notesState.collectAsStateWithLifecycle()
    val selectedSemester by vm.selectedSemester.collectAsStateWithLifecycle()
    val offlineSummary by vm.offlineSummary.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(
        userId = currentUserId,
        displayName = userDisplayName
    )
    val progressList = (progressState as? UiState.Success)?.data.orEmpty()
    val studyLogs = (logsState as? UiState.Success)?.data.orEmpty()
    val notes = (notesState as? UiState.Success)?.data.orEmpty()

    var activeTab by remember { mutableStateOf(MainTab.JOURNEY) }
    var stationNode by remember { mutableStateOf<JourneyNode?>(null) }
    var questNode by remember { mutableStateOf<JourneyNode?>(null) }
    var flashcardNode by remember { mutableStateOf<JourneyNode?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        vm.feedback.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler returns secondary tabs to Journey map cleanly
    BackHandler(enabled = activeTab != MainTab.JOURNEY) {
        activeTab = MainTab.JOURNEY
    }

    PharmaQuestTheme(accentTheme = profile.avatarTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = CreamBackground,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ForestInk,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 6.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = { Text(tab.emoji, fontSize = if (selected) 21.sp else 19.sp) },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedTextColor = SageInk
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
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
                        NavigationRail(
                            containerColor = Color.White,
                            modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                        ) {
                            Spacer(Modifier.height(12.dp))
                            MainTab.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = activeTab == tab,
                                    onClick = { activeTab = tab },
                                    icon = { Text(tab.emoji, fontSize = 20.sp) },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (profileState is UiState.Loading) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = EmeraldPrimary)
                                Spacer(Modifier.height(12.dp))
                                Text("Opening your apothecary map… 🌿", color = SageInk)
                            }
                        } else {
                            AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "mainTabContent"
                            ) { tab ->
                                when (tab) {
                                    MainTab.JOURNEY -> JourneyMapScreen(
                                        profile = profile,
                                        selectedSemester = selectedSemester,
                                        progressList = progressList,
                                        onSelectSemester = vm::selectSemester,
                                        onNodeClicked = { node -> stationNode = node },
                                        onOpenShop = { activeTab = MainTab.PROFILE },
                                        onQuickBrew = { activeTab = MainTab.FOCUS }
                                    )

                                    MainTab.SYLLABUS -> SyllabusScreen(
                                        selectedSemester = selectedSemester,
                                        progressList = progressList,
                                        notes = notes,
                                        onSelectSemester = vm::selectSemester,
                                        onOpenNode = { node -> stationNode = node },
                                        onAddNote = vm::addNote,
                                        onToggleNote = vm::toggleNoteDone,
                                        onDeleteNote = vm::deleteNote
                                    )

                                    MainTab.FOCUS -> FocusLabScreen(
                                        selectedSemester = selectedSemester,
                                        totalStudyMinutes = profile.totalStudyMinutes,
                                        onBrewCompleted = vm::logFocusBrew
                                    )

                                    MainTab.STATS -> StatsScreen(
                                        profile = profile,
                                        progressList = progressList,
                                        studyLogs = studyLogs
                                    )

                                    MainTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        userEmail = userEmail,
                                        offlineSummary = offlineSummary,
                                        onBuyHeartRefill = vm::buyHeartRefill,
                                        onBuyStreakFreeze = vm::buyStreakFreeze,
                                        onSelectOrBuyTheme = vm::selectOrBuyTheme,
                                        onUpdateDailyGoal = vm::updateDailyGoal,
                                        onReseedOfflineSyllabus = vm::reseedOfflineSyllabus,
                                        onSignOut = {
                                            signOut(credentialManager, scope)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Journey Node Quest Station Bottom Sheet
            val currentStation = stationNode
            if (currentStation != null) {
                QuestStationSheet(
                    node = currentStation,
                    progress = progressList.firstOrNull { it.nodeId == currentStation.id },
                    isChestClaimed = profile.claimedChestIds.contains(currentStation.id),
                    onDismiss = { stationNode = null },
                    onToggleTopic = { topicId -> vm.toggleTopicCompleted(currentStation, topicId) },
                    onStartStoryQuest = {
                        stationNode = null
                        questNode = currentStation
                    },
                    onOpenFlashcards = {
                        stationNode = null
                        flashcardNode = currentStation
                    },
                    onClaimChest = { vm.claimTreasureChest(currentStation) },
                    onStartFocusBrew = { activeTab = MainTab.FOCUS }
                )
            }

            // Fullscreen Story Quest Encounter
            val activeQuest = questNode
            if (activeQuest != null) {
                StoryQuestDialog(
                    node = activeQuest,
                    startingHearts = profile.hearts.toInt(),
                    onDismiss = { questNode = null },
                    onFinish = { scorePct, heartsLeft ->
                        vm.completeStoryQuest(activeQuest, scorePct, heartsLeft)
                        questNode = null
                    }
                )
            }

            // Fullscreen 3D Flashcards Deck
            val activeCards = flashcardNode
            if (activeCards != null) {
                FlashcardDialog(
                    node = activeCards,
                    onDismiss = { flashcardNode = null },
                    onComplete = { count ->
                        vm.recordFlashcardsReviewed(activeCards, count)
                        flashcardNode = null
                    }
                )
            }
        }
    }
}
