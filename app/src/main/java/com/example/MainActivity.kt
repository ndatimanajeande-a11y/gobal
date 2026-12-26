package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Stars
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.AppPreferences
import com.example.core.ThemeMode
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.isGlobalPathAdmin
import com.example.core.signOut
import com.example.data.GeminiAiRepository
import com.example.data.GlobalPathRepository
import com.example.data.OfficialOpportunityCatalog
import com.example.data.ScholarQuestData
import com.example.data.UiState
import com.example.ui.GlobalPathViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AdvisorChatScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.DocumentsCvScreen
import com.example.ui.screens.EssayStudioScreen
import com.example.ui.screens.MatcherScreen
import com.example.ui.screens.OpportunityDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResourcesScreen
import com.example.ui.screens.ScholarQuestScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.GlobalPathTheme
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold700
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val DIRECTORY = "directory"
    const val MATCHER = "matcher"
    const val TRACKER = "tracker"
    const val TOOLS = "tools"
    const val DETAIL = "opportunity/{id}"
    const val PROFILE = "profile"
    const val ESSAYS = "essays?oppId={oppId}"
    const val DOCUMENTS = "documents"
    const val RESOURCES = "resources"
    const val QUEST = "quest"
    const val ADVISOR = "advisor"
    const val ADMIN = "admin"

    fun detail(id: String) = "opportunity/$id"
    fun essays(oppId: String = "") = if (oppId.isBlank()) "essays" else "essays?oppId=$oppId"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val TOP_TABS = listOf(
    TopLevelTab(Routes.HOME, "Home", Icons.Filled.Dashboard, "nav_home"),
    TopLevelTab(Routes.DIRECTORY, "Directory", Icons.Filled.Explore, "nav_directory"),
    TopLevelTab(Routes.MATCHER, "AI Match", Icons.Filled.AutoAwesome, "nav_matcher"),
    TopLevelTab(Routes.TRACKER, "Tracker", Icons.Filled.BookmarkAdded, "nav_tracker"),
    TopLevelTab(Routes.TOOLS, "Tools", Icons.Filled.GridView, "nav_tools")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE enableEdgeToEdge(), setContent, or any ViewModel / Firebase.ai calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            var themeMode by remember { mutableStateOf(AppPreferences.getThemeMode(context)) }
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            GlobalPathTheme(darkTheme = useDarkTheme) {
                val currentUser by Firebase.auth.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

                val user = currentUser
                if (user == null) {
                    AuthScreen(onAuthSuccess = {})
                } else {
                    key(user.uid) {
                        GlobalPathAuthenticatedApp(
                            user = user,
                            themeMode = themeMode,
                            onSelectTheme = { mode ->
                                themeMode = mode
                                AppPreferences.setThemeMode(context, mode)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalPathAuthenticatedApp(
    user: FirebaseUser,
    themeMode: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val appContext = context.applicationContext
    val vm: GlobalPathViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val dbId = appContext.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                GlobalPathViewModel(
                    repository = GlobalPathRepository(firestore),
                    aiRepository = GeminiAiRepository(),
                    currentUserId = user.uid,
                    userDisplayName = user.displayName.orEmpty(),
                    userEmail = user.email.orEmpty(),
                    verifiedBootstrappedAdmin = user.isGlobalPathAdmin()
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val opportunitiesState by vm.opportunitiesState.collectAsStateWithLifecycle()
    val opportunities = when (val s = opportunitiesState) {
        is UiState.Success -> s.data
        else -> OfficialOpportunityCatalog.items
    }
    val profile by vm.profileState.collectAsStateWithLifecycle()
    val applications by vm.applicationsState.collectAsStateWithLifecycle()
    val matches by vm.matchesState.collectAsStateWithLifecycle()
    val drafts by vm.draftsState.collectAsStateWithLifecycle()
    val cvProfile by vm.cvState.collectAsStateWithLifecycle()
    val documents by vm.documentsState.collectAsStateWithLifecycle()
    val gameProgress by vm.gameProgressState.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val aiMatchState by vm.aiMatchState.collectAsStateWithLifecycle()
    val essayStreamState by vm.essayStreamState.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
    val scoreEvent by vm.scoreEvent.collectAsStateWithLifecycle()
    val advisorMessages by vm.advisorMessages.collectAsStateWithLifecycle()
    val advisorBusy by vm.advisorBusy.collectAsStateWithLifecycle()
    val advisorError by vm.advisorError.collectAsStateWithLifecycle()

    var highScore by remember(user.uid) {
        mutableLongStateOf(AppPreferences.getHighScore(context, user.uid))
    }

    LaunchedEffect(gameProgress.score) {
        highScore = AppPreferences.updateHighScore(context, user.uid, gameProgress.score)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    LaunchedEffect(scoreEvent) {
        if (scoreEvent != null) {
            delay(3200L)
            vm.clearScoreEvent()
        }
    }

    val topLevelRoutes = remember { TOP_TABS.map { it.route }.toSet() }
    val showBottomChrome = currentRoute in topLevelRoutes

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Navy900,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                if (showBottomChrome && !isWide) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        TOP_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Navy950,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = Gold100
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (showBottomChrome && isWide) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(modifier = Modifier.weight(0.2f))
                            TOP_TABS.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)
                        ) {
                            composable(Routes.HOME) {
                                DashboardScreen(
                                    userName = user.displayName.orEmpty(),
                                    profile = profile,
                                    opportunities = opportunities,
                                    applications = applications,
                                    matches = matches,
                                    docsCount = documents.size,
                                    draftsCount = drafts.size,
                                    gameProgress = gameProgress,
                                    isAdmin = isAdmin,
                                    onOpenDirectory = { navigateTopLevel(Routes.DIRECTORY) },
                                    onOpenOpportunity = { id -> navController.navigate(Routes.detail(id)) },
                                    onOpenMatcher = { navigateTopLevel(Routes.MATCHER) },
                                    onOpenTracker = { navigateTopLevel(Routes.TRACKER) },
                                    onOpenProfile = { navController.navigate(Routes.PROFILE) },
                                    onOpenEssays = { navController.navigate(Routes.essays()) },
                                    onOpenVault = { navController.navigate(Routes.DOCUMENTS) },
                                    onOpenQuest = { navController.navigate(Routes.QUEST) },
                                    onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                    onDiscoverCompassSecret = {
                                        ScholarQuestData.secrets
                                            .firstOrNull { it.id == "secret_golden_compass" }
                                            ?.let(vm::discoverSecret)
                                    }
                                )
                            }

                            composable(Routes.DIRECTORY) {
                                DirectoryScreen(
                                    opportunities = opportunities,
                                    onOpenOpportunity = { id -> navController.navigate(Routes.detail(id)) }
                                )
                            }

                            composable(Routes.MATCHER) {
                                MatcherScreen(
                                    profile = profile,
                                    matches = matches,
                                    aiState = aiMatchState,
                                    onRunFullMatch = { vm.runAiMatching() },
                                    onEditProfile = { navController.navigate(Routes.PROFILE) },
                                    onTrackMatch = { oppId ->
                                        opportunities.firstOrNull { it.id == oppId }?.let { vm.trackOpportunity(it) }
                                    },
                                    onDraftEssay = { oppId -> navController.navigate(Routes.essays(oppId)) }
                                )
                            }

                            composable(Routes.TRACKER) {
                                TrackerScreen(
                                    applications = applications,
                                    onUpdateApplication = vm::updateApplication,
                                    onDeleteApplication = vm::deleteApplication,
                                    onBrowseDirectory = { navigateTopLevel(Routes.DIRECTORY) }
                                )
                            }

                            composable(Routes.TOOLS) {
                                ToolsHubScreen(
                                    displayName = user.displayName.orEmpty(),
                                    email = user.email.orEmpty(),
                                    profileCompleteness = profile.completenessPercent,
                                    draftsCount = drafts.size,
                                    docsCount = documents.size,
                                    gameProgress = gameProgress,
                                    isAdmin = isAdmin,
                                    themeMode = themeMode,
                                    onSelectTheme = onSelectTheme,
                                    onNavigateProfile = { navController.navigate(Routes.PROFILE) },
                                    onNavigateAdvisor = { navController.navigate(Routes.ADVISOR) },
                                    onNavigateEssays = { navController.navigate(Routes.essays()) },
                                    onNavigateDocuments = { navController.navigate(Routes.DOCUMENTS) },
                                    onNavigateQuest = { navController.navigate(Routes.QUEST) },
                                    onNavigateResources = { navController.navigate(Routes.RESOURCES) },
                                    onNavigateAdmin = { navController.navigate(Routes.ADMIN) },
                                    onSignOut = {
                                        signOut(credentialManager, scope)
                                    }
                                )
                            }

                            composable(
                                route = Routes.DETAIL,
                                arguments = listOf(navArgument("id") { type = NavType.StringType })
                            ) { entry ->
                                val id = entry.arguments?.getString("id").orEmpty()
                                val opp = opportunities.firstOrNull { it.id == id }
                                    ?: OfficialOpportunityCatalog.items.firstOrNull { it.id == id }
                                    ?: OfficialOpportunityCatalog.items.first()
                                val isTracked = applications.any { it.opportunityId == opp.id }
                                OpportunityDetailScreen(
                                    opportunity = opp,
                                    isTracked = isTracked,
                                    onBack = { navController.popBackStack() },
                                    onTrack = { vm.trackOpportunity(opp) },
                                    onCheckAiEligibility = {
                                        vm.runAiMatching(targetOpportunity = opp) {
                                            navigateTopLevel(Routes.MATCHER)
                                        }
                                    },
                                    onDraftEssay = { navController.navigate(Routes.essays(opp.id)) }
                                )
                            }

                            composable(Routes.PROFILE) {
                                ProfileScreen(
                                    profile = profile,
                                    isBusy = isBusy,
                                    onSave = { updated ->
                                        vm.saveProfile(updated) { navController.popBackStack() }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = Routes.ESSAYS,
                                arguments = listOf(navArgument("oppId") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                    nullable = true
                                })
                            ) { entry ->
                                val oppId = entry.arguments?.getString("oppId")
                                EssayStudioScreen(
                                    opportunities = opportunities,
                                    drafts = drafts,
                                    streamState = essayStreamState,
                                    initialOpportunityId = oppId,
                                    isBusy = isBusy,
                                    onGenerate = vm::generateMotivationLetter,
                                    onSaveDraft = vm::saveDraft,
                                    onDeleteDraft = vm::deleteDraft,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.DOCUMENTS) {
                                DocumentsCvScreen(
                                    userId = user.uid,
                                    fullName = user.displayName.orEmpty(),
                                    email = user.email.orEmpty(),
                                    cvProfile = cvProfile,
                                    documents = documents,
                                    isBusy = isBusy,
                                    onSaveCv = vm::saveCvProfile,
                                    onImportDocument = { uri, title, type ->
                                        vm.importVaultDocument(context, uri, title, type)
                                    },
                                    onDeleteDocument = { rec -> vm.deleteVaultDocument(context, rec) },
                                    onShowMessage = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.RESOURCES) {
                                ResourcesScreen(
                                    discoveredSecretIds = gameProgress.discoveredSecretIds,
                                    onDiscoverSecret = vm::discoverSecret,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.QUEST) {
                                ScholarQuestScreen(
                                    progress = gameProgress,
                                    highScore = highScore,
                                    onSubmitChoice = vm::submitQuestChoice,
                                    onDiscoverSecret = vm::discoverSecret,
                                    onResetScore = vm::resetQuestScore,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.ADVISOR) {
                                AdvisorChatScreen(
                                    messages = advisorMessages,
                                    isBusy = advisorBusy,
                                    errorMessage = advisorError,
                                    onSendMessage = vm::sendAdvisorMessage,
                                    onClearChat = vm::clearAdvisorChat,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.ADMIN) {
                                AdminScreen(
                                    isAdmin = isAdmin,
                                    opportunities = opportunities,
                                    isBusy = isBusy,
                                    onSeedCatalog = vm::seedCatalogToFirestore,
                                    onUpsertOpportunity = vm::upsertOpportunity,
                                    onDeleteOpportunity = vm::deleteOpportunity,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }

                // Floating celebratory gold Score Event toast
                scoreEvent?.let { evt ->
                    Surface(
                        onClick = { vm.clearScoreEvent() },
                        shape = RoundedCornerShape(999.dp),
                        color = Navy950,
                        border = BorderStroke(1.5.dp, Gold500),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                            .testTag("score_event_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.Stars, contentDescription = null, tint = Gold500, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "+${evt.deltaPoints} pts!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Gold500,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = evt.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
