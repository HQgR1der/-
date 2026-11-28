package com.example.ui

import android.content.res.Configuration
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.MainViewModel
import com.example.navigation.SanctuaryDestination
import com.example.ui.components.SanctuaryBottomBar
import com.example.ui.components.SanctuaryNavigationRail
import com.example.ui.screens.chakras.ChakraDetailScreen
import com.example.ui.screens.chakras.ChakraMeditationScreen
import com.example.ui.screens.chakras.ChakrasScreen
import com.example.ui.screens.chakras.EncyclopediaArticleScreen
import com.example.ui.screens.chakras.StickyMiniAudioPlayer
import com.example.ui.screens.education.BuddhismGuideScreen
import com.example.ui.screens.education.EducationalArticleScreen
import com.example.ui.screens.education.YogaGuideScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.meditation.MeditationScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.theme.ObitelTheme
import java.util.Locale

private const val ROUTE_BUDDHISM_GUIDE = "buddhism_guide"
private const val ROUTE_YOGA_GUIDE = "yoga_guide"
private const val ROUTE_ARTICLE_DETAIL = "article_detail/{articleId}"
private const val ROUTE_CHAKRA_DETAILS = "chakra_details/{chakraId}"
private const val ROUTE_CHAKRA_MEDITATION = "chakra_meditation/{chakraId}?mantraId={mantraId}"
private const val ROUTE_ENCYCLOPEDIA_ARTICLE = "encyclopedia_article/{articleId}"

@Composable
fun SanctuaryApp(
    viewModel: MainViewModel,
) {
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()

    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val localizedContext = remember(preferences.languageCode, baseContext, baseConfig) {
        val locale = Locale.forLanguageTag(preferences.languageCode)
        val config = Configuration(baseConfig).apply {
            setLocale(locale)
        }
        baseContext.createConfigurationContext(config)
    }

    ObitelTheme(themePreference = preferences.themePreference) {
        CompositionLocalProvider(
            LocalContext provides localizedContext,
            LocalConfiguration provides localizedContext.resources.configuration,
        ) {
            SanctuaryShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun SanctuaryShell(
    viewModel: MainViewModel,
) {
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val recommendedArticles by viewModel.recommendedArticles.collectAsStateWithLifecycle()
    val continueReadingArticles by viewModel.continueReadingArticles.collectAsStateWithLifecycle()
    val bookmarkedArticles by viewModel.bookmarkedArticles.collectAsStateWithLifecycle()

    val filteredBuddhismArticles by viewModel.filteredBuddhismArticles.collectAsStateWithLifecycle()
    val buddhismSearchQuery by viewModel.buddhismSearchQuery.collectAsStateWithLifecycle()
    val selectedStudyLevel by viewModel.selectedStudyLevel.collectAsStateWithLifecycle()

    val filteredYogaArticles by viewModel.filteredYogaArticles.collectAsStateWithLifecycle()
    val yogaSearchQuery by viewModel.yogaSearchQuery.collectAsStateWithLifecycle()
    val selectedYogaCategory by viewModel.selectedYogaCategory.collectAsStateWithLifecycle()

    val encyclopediaArticles by viewModel.encyclopediaArticles.collectAsStateWithLifecycle()
    val practiceSessions by viewModel.practiceSessions.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    var requestedChakrasTab by rememberSaveable { mutableStateOf<Int?>(null) }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val topLevelRoutes = remember { SanctuaryDestination.entries.map { it.route }.toSet() }
    val showTopLevelNav = currentRoute in topLevelRoutes
    val showMiniAudioBar = currentRoute != ROUTE_CHAKRA_MEDITATION

    val navigateToTab: (SanctuaryDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openChakraDetails: (String) -> Unit = { chakraId ->
        navController.navigate("chakra_details/$chakraId") {
            launchSingleTop = true
        }
    }

    val openChakraMeditation: (String, String?) -> Unit = { chakraId, mantraId ->
        val query = if (!mantraId.isNullOrBlank()) "?mantraId=$mantraId" else ""
        navController.navigate("chakra_meditation/$chakraId$query") {
            launchSingleTop = true
        }
    }

    val openEncyclopediaArticle: (String) -> Unit = { articleId ->
        navController.navigate("encyclopedia_article/$articleId") {
            launchSingleTop = true
        }
    }

    val openArticleDetail: (String) -> Unit = { articleId ->
        navController.navigate("article_detail/$articleId") {
            launchSingleTop = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 600.dp
        val currentDestination = remember(currentRoute) {
            SanctuaryDestination.entries.firstOrNull { it.route == currentRoute }
                ?: SanctuaryDestination.HOME
        }

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal + WindowInsetsSides.Top,
            ),
            bottomBar = {
                if (!isWideLayout && showTopLevelNav) {
                    Column {
                        if (showMiniAudioBar) {
                            StickyMiniAudioPlayer(
                                playbackState = playbackState,
                                onTogglePlayPause = viewModel::togglePlayPauseActiveAudio,
                                onToggleLoop = viewModel::toggleAudioLoop,
                                onStopAll = viewModel::stopAllAudio,
                            )
                        }
                        SanctuaryBottomBar(
                            currentRoute = currentRoute,
                            onNavigate = navigateToTab,
                        )
                    }
                } else if (!isWideLayout && showMiniAudioBar) {
                    StickyMiniAudioPlayer(
                        playbackState = playbackState,
                        onTogglePlayPause = viewModel::togglePlayPauseActiveAudio,
                        onToggleLoop = viewModel::toggleAudioLoop,
                        onStopAll = viewModel::stopAllAudio,
                    )
                }
            },
        ) { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                if (isWideLayout && showTopLevelNav) {
                    SanctuaryNavigationRail(
                        currentRoute = currentRoute,
                        onNavigate = navigateToTab,
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(if (isWideLayout && showTopLevelNav) Modifier.navigationBarsPadding() else Modifier),
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = SanctuaryDestination.HOME.route,
                        enterTransition = { fadeIn(animationSpec = tween(220)) },
                        exitTransition = { fadeOut(animationSpec = tween(160)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                        popExitTransition = { fadeOut(animationSpec = tween(160)) },
                    ) {
                        // 1. HOME SCREEN
                        composable(SanctuaryDestination.HOME.route) {
                            HomeScreen(
                                quotes = viewModel.quotes,
                                practices = viewModel.meditationPractices,
                                recommendedArticles = recommendedArticles,
                                continueReadingArticles = continueReadingArticles,
                                traditionFilter = preferences.traditionFilter,
                                isWideLayout = isWideLayout,
                                onOpenBuddhismGuide = { navController.navigate(ROUTE_BUDDHISM_GUIDE) },
                                onOpenYogaGuide = { navController.navigate(ROUTE_YOGA_GUIDE) },
                                onOpenArticle = openArticleDetail,
                                onStartMeditation = { navigateToTab(SanctuaryDestination.MEDITATION) },
                                onOpenChakras = {
                                    requestedChakrasTab = 0
                                    navigateToTab(SanctuaryDestination.CHAKRAS)
                                },
                            )
                        }

                        // 2. BUDDHISM EDUCATIONAL GUIDE
                        composable(ROUTE_BUDDHISM_GUIDE) {
                            BuddhismGuideScreen(
                                articles = filteredBuddhismArticles,
                                searchQuery = buddhismSearchQuery,
                                selectedLevel = selectedStudyLevel,
                                onSearchChange = viewModel::setBuddhismSearchQuery,
                                onLevelSelect = viewModel::setStudyLevelFilter,
                                onOpenArticle = openArticleDetail,
                                onToggleBookmark = viewModel::toggleArticleBookmark,
                                onNavigateBack = { navController.popBackStack() },
                            )
                        }

                        // 3. YOGA EDUCATIONAL GUIDE
                        composable(ROUTE_YOGA_GUIDE) {
                            YogaGuideScreen(
                                articles = filteredYogaArticles,
                                searchQuery = yogaSearchQuery,
                                selectedCategory = selectedYogaCategory,
                                onSearchChange = viewModel::setYogaSearchQuery,
                                onCategorySelect = viewModel::setYogaCategoryFilter,
                                onOpenArticle = openArticleDetail,
                                onToggleBookmark = viewModel::toggleArticleBookmark,
                                onOpenChakras = {
                                    requestedChakrasTab = 0
                                    navigateToTab(SanctuaryDestination.CHAKRAS)
                                },
                                onNavigateBack = { navController.popBackStack() },
                            )
                        }

                        // 4. ARTICLE DETAIL SCREEN
                        composable(
                            route = ROUTE_ARTICLE_DETAIL,
                            arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
                        ) { entry ->
                            val articleId = entry.arguments?.getString("articleId") ?: return@composable
                            val article = viewModel.getArticleById(articleId)
                            EducationalArticleScreen(
                                article = article,
                                onNavigateBack = { navController.popBackStack() },
                                onToggleBookmark = viewModel::toggleArticleBookmark,
                                onOpenRelatedArticle = openArticleDetail,
                                onOpenChakra = openChakraDetails,
                                onOpenMantra = { mantraId ->
                                    val m = viewModel.detailedMantras.firstOrNull { it.id == mantraId }
                                    openChakraMeditation(m?.associatedChakraId ?: "anahata", mantraId)
                                },
                                onRecordRead = viewModel::recordArticleRead,
                            )
                        }

                        // 5. MEDITATION SCREEN
                        composable(SanctuaryDestination.MEDITATION.route) {
                            MeditationScreen(
                                practices = viewModel.meditationPractices,
                                featuredMantras = viewModel.detailedMantras.filter { it.audioAsset != null }.take(4),
                                ambientBowlAsset = viewModel.ambientBowlAsset,
                                quartzBowlsAsset = viewModel.quartzBowlsAsset,
                                playbackState = playbackState,
                                onSessionCompleted = viewModel::recordCompletedMeditation,
                                onPlayEndingBell = viewModel::playMeditationEndingBell,
                                onToggleAmbientBowl = viewModel::toggleAmbientBowl,
                                onToggleQuartzBowls = { viewModel.playOrToggleAsset(viewModel.quartzBowlsAsset) },
                                onPlayMantra = viewModel::playOrToggleMantra,
                                onOpenMantraMeditation = { mantra ->
                                    openChakraMeditation(mantra.associatedChakraId ?: "anahata", mantra.id)
                                },
                                onStartMeditationAudio = { asset ->
                                    viewModel.startMeditationSession(null, asset ?: viewModel.ambientBowlAsset)
                                },
                                onPauseMeditationAudio = viewModel::pauseMeditationSession,
                                onResumeMeditationAudio = viewModel::resumeMeditationSession,
                                onStopAudio = viewModel::stopAllAudio,
                            )
                        }

                        // 6. CHAKRAS SCREEN
                        composable(SanctuaryDestination.CHAKRAS.route) {
                            ChakrasScreen(
                                chakras = viewModel.detailedChakras,
                                mantras = viewModel.detailedMantras,
                                articles = encyclopediaArticles,
                                practiceSessions = practiceSessions,
                                preferences = preferences,
                                playbackState = playbackState,
                                onOpenChakraDetail = openChakraDetails,
                                onStartChakraMeditation = openChakraMeditation,
                                onToggleFavoriteChakra = viewModel::toggleFavoriteChakra,
                                onToggleFavoriteMantra = viewModel::toggleFavoriteMantra,
                                onPlayMantra = viewModel::playOrToggleMantra,
                                onToggleLoop = viewModel::toggleAudioLoop,
                                onSpeedChange = viewModel::setAudioSpeed,
                                onVolumeChange = viewModel::setAudioVolume,
                                onSeekAudio = viewModel::seekAudio,
                                onDownloadMantraAudio = { /* raw bundled files are always offline */ },
                                onOpenArticle = openEncyclopediaArticle,
                                onToggleArticleOffline = { article ->
                                    if (article.isDownloadedOffline) {
                                        viewModel.removeDownloadedArticle(article.id)
                                    } else {
                                        viewModel.downloadArticleOffline(article.id)
                                    }
                                },
                                onDownloadAllArticlesOffline = viewModel::downloadAllArticlesOffline,
                                onUpdateDailyGoals = viewModel::updateDailyPracticeGoals,
                                requestedTab = requestedChakrasTab,
                                onRequestedTabConsumed = { requestedChakrasTab = null },
                            )
                        }

                        // 7. CHAKRA DETAIL SCREEN
                        composable(
                            route = ROUTE_CHAKRA_DETAILS,
                            arguments = listOf(navArgument("chakraId") { type = NavType.StringType }),
                        ) { entry ->
                            val chakraId = entry.arguments?.getString("chakraId") ?: return@composable
                            val chakra = viewModel.detailedChakras.firstOrNull { it.id == chakraId } ?: return@composable
                            val recMantra = viewModel.detailedMantras.firstOrNull { it.id == chakra.recommendedMantraId }
                            ChakraDetailScreen(
                                chakra = chakra,
                                recommendedMantra = recMantra,
                                isFavorite = preferences.favoriteChakraIds.contains(chakra.id),
                                playbackState = playbackState,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavoriteChakra(chakra.id) },
                                onStartMeditation = openChakraMeditation,
                                onPlayMantra = viewModel::playOrToggleMantra,
                                onToggleLoop = viewModel::toggleAudioLoop,
                                onSpeedChange = viewModel::setAudioSpeed,
                                onVolumeChange = viewModel::setAudioVolume,
                                onSeek = viewModel::seekAudio,
                                onDownloadAudio = { /* bundled offline */ },
                            )
                        }

                        // 8. CHAKRA MEDITATION SCREEN
                        composable(
                            route = ROUTE_CHAKRA_MEDITATION,
                            arguments = listOf(
                                navArgument("chakraId") { type = NavType.StringType },
                                navArgument("mantraId") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                },
                            ),
                        ) { entry ->
                            val chakraId = entry.arguments?.getString("chakraId") ?: return@composable
                            val mantraId = entry.arguments?.getString("mantraId")?.takeIf { it.isNotBlank() }
                            val chakra = viewModel.detailedChakras.firstOrNull { it.id == chakraId } ?: return@composable
                            val mantra = viewModel.detailedMantras.firstOrNull { it.id == (mantraId ?: chakra.recommendedMantraId) }
                            val fallbackOm = viewModel.detailedMantras.firstOrNull { it.id == "om_pranava" }
                            ChakraMeditationScreen(
                                chakra = chakra,
                                mantra = mantra,
                                fallbackOmMantra = fallbackOm,
                                ambientBowlAsset = viewModel.ambientBowlAsset,
                                playbackState = playbackState,
                                onBack = { navController.popBackStack() },
                                onToggleMantraAudio = viewModel::playOrToggleMantra,
                                onToggleLoop = viewModel::toggleAudioLoop,
                                onToggleAmbientBowl = viewModel::toggleAmbientBowl,
                                onStopAudio = viewModel::stopAllAudio,
                                onPauseAudio = viewModel::pauseMeditationSession,
                                onCompletePractice = viewModel::recordPracticeSession,
                            )
                        }

                        // 9. ENCYCLOPEDIA ARTICLE SCREEN (from Chakras Hub)
                        composable(
                            route = ROUTE_ENCYCLOPEDIA_ARTICLE,
                            arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
                        ) { entry ->
                            val articleId = entry.arguments?.getString("articleId") ?: return@composable
                            val article = encyclopediaArticles.firstOrNull { it.id == articleId } ?: return@composable
                            EncyclopediaArticleScreen(
                                article = article,
                                onBack = { navController.popBackStack() },
                                onToggleOffline = { encArticle ->
                                    if (encArticle.isDownloadedOffline) {
                                        viewModel.removeDownloadedArticle(encArticle.id)
                                    } else {
                                        viewModel.downloadArticleOffline(encArticle.id)
                                    }
                                },
                            )
                        }

                        // 10. PROFILE SCREEN
                        composable(SanctuaryDestination.PROFILE.route) {
                            ProfileScreen(
                                preferences = preferences,
                                savedArticles = bookmarkedArticles,
                                onThemeChanged = viewModel::setThemePreference,
                                onTraditionFilterChanged = viewModel::setTraditionFilter,
                                onLanguageSelected = { lang ->
                                    viewModel.setLanguageCode(lang.code)
                                },
                                onOpenArticle = openArticleDetail,
                                onToggleBookmark = viewModel::toggleArticleBookmark,
                            )
                        }
                    }
                }
            }
        }
    }
}
