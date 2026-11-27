package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BottomTab
import com.example.data.LocalizedCopy
import com.example.data.SatyadharStrings
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.SatyadharTopBar
import com.example.ui.components.TirangaToast
import com.example.ui.components.YouTubePlayerModal
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.YogaScreen
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavyMid
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.SatyadharTheme
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaSaffronSoft
import com.example.viewmodel.SatyadharViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            SatyadharTheme {
                SatyadharAppRoot()
            }
        }
    }
}

@Composable
private fun SatyadharAppRoot(
    viewModel: SatyadharViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val copy = SatyadharStrings.get(state.profile.language)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AshokaNavyDeep)
    ) {
        if (!state.isLoaded) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TirangaSaffron)
            }
        } else if (!state.profile.onboardingCompleted) {
            OnboardingScreen(
                selectedLanguage = state.profile.language,
                copy = copy,
                onSelectLanguage = viewModel::setLanguage,
                onComplete = viewModel::completeOnboarding
            )
        } else {
            // Return to Home tab on system Back when viewing any other tab
            BackHandler(enabled = state.activeTab != BottomTab.HOME) {
                viewModel.selectTab(BottomTab.HOME)
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 680.dp

                if (useNavRail) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = AshokaNavyMid,
                            contentColor = TirangaSaffron,
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                        ) {
                            BottomTab.entries.forEach { tab ->
                                val selected = state.activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tabLabel(tab, copy)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel(tab, copy),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = TirangaSaffron,
                                        selectedTextColor = TirangaSaffron,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = TirangaSaffronSoft
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            SatyadharTopBar(
                                copy = copy,
                                language = state.profile.language,
                                activeGoal = state.profile.goal,
                                onLanguageClick = { viewModel.setLanguageModalVisible(true) }
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .widthIn(max = 680.dp)
                                        .fillMaxWidth()
                                ) {
                                    ActiveTabContent(state = state, copy = copy, viewModel = viewModel)
                                }
                            }
                        }
                    }
                } else {
                    Scaffold(
                        containerColor = AshokaNavyDeep,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            SatyadharTopBar(
                                copy = copy,
                                language = state.profile.language,
                                activeGoal = state.profile.goal,
                                onLanguageClick = { viewModel.setLanguageModalVisible(true) }
                            )
                        },
                        bottomBar = {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(GlassBorder)
                                        .padding(top = 1.dp)
                                )
                                NavigationBar(
                                    containerColor = AshokaNavyMid,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    BottomTab.entries.forEach { tab ->
                                        val selected = state.activeTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = tabIcon(tab, selected),
                                                    contentDescription = tabLabel(tab, copy)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tabLabel(tab, copy),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = TirangaSaffron,
                                                selectedTextColor = TirangaSaffron,
                                                unselectedIconColor = TextSecondary,
                                                unselectedTextColor = TextSecondary,
                                                indicatorColor = TirangaSaffronSoft
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.route}")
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
                            ActiveTabContent(state = state, copy = copy, viewModel = viewModel)
                        }
                    }
                }
            }
        }

        // Quick Language Switcher Dialog
        if (state.showLanguageModal) {
            LanguagePickerDialog(
                currentLanguage = state.profile.language,
                title = copy.languageSettingTitle,
                onSelect = viewModel::setLanguage,
                onDismiss = { viewModel.setLanguageModalVisible(false) }
            )
        }

        // Embedded YouTube Video Modal
        state.activeVideoModal?.let { modal ->
            YouTubePlayerModal(
                modal = modal,
                openInYoutubeLabel = copy.openInYoutube,
                onDismiss = viewModel::closeVideoModal
            )
        }

        // Floating Toast Notification
        TirangaToast(
            message = state.toastMessage,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Composable
private fun ActiveTabContent(
    state: com.example.viewmodel.SatyadharUiState,
    copy: LocalizedCopy,
    viewModel: SatyadharViewModel
) {
    AnimatedContent(
        targetState = state.activeTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "satyadhar_tab_transition"
    ) { tab ->
        when (tab) {
            BottomTab.HOME -> HomeScreen(
                state = state,
                copy = copy,
                onToggleSensor = viewModel::toggleStepSensor,
                onWalkTest = { viewModel.addWalkTestSteps(250) },
                onUpdateMetrics = viewModel::updateBodyMetrics,
                onJumpToYoga = viewModel::jumpToRecommendedYogaTrack,
                onNextSwap = viewModel::nextFoodSwap
            )
            BottomTab.SCAN -> ScannerScreen(
                state = state,
                copy = copy,
                onSetLiveCameraOpen = viewModel::setLiveCameraOpen,
                onBarcodeDetected = viewModel::onBarcodeDetected,
                onManualBarcodeChange = viewModel::updateManualBarcode,
                onLookupBarcode = viewModel::lookupBarcode,
                onScanLabelPhoto = viewModel::scanLabelPhotoUri,
                onToggleSpeakVerdict = viewModel::toggleSpeakVerdict,
                onSubmitMissingProduct = viewModel::submitMissingProduct
            )
            BottomTab.REPORTS -> ReportsScreen(
                state = state,
                copy = copy,
                onSearchChange = viewModel::updateReportsSearch,
                onSelectSubTab = viewModel::selectReportsSubTab,
                onSelectVerdictFilter = viewModel::setLabVerdictFilter,
                onOpenVideo = viewModel::openVideoModal
            )
            BottomTab.YOGA -> YogaScreen(
                state = state,
                copy = copy,
                onSelectTrack = viewModel::selectYogaTrack,
                onSelectPose = viewModel::selectYogaPose,
                onToggleTimer = viewModel::toggleYogaTimer,
                onNextPose = viewModel::nextYogaPose,
                onToggleVoiceCoach = viewModel::toggleVoiceCoach,
                onWatchYoutubeGuide = viewModel::openVideoModal
            )
            BottomTab.PROFILE -> ProfileScreen(
                state = state,
                copy = copy,
                onSelectLanguage = viewModel::setLanguage,
                onSyncCloud = viewModel::syncProgressToCloud,
                onResetProfile = viewModel::resetProfile
            )
        }
    }
}

private fun tabLabel(tab: BottomTab, copy: LocalizedCopy): String = when (tab) {
    BottomTab.HOME -> copy.navHome
    BottomTab.SCAN -> copy.navScan
    BottomTab.REPORTS -> copy.navReports
    BottomTab.YOGA -> copy.navYoga
    BottomTab.PROFILE -> copy.navProfile
}

private fun tabIcon(tab: BottomTab, selected: Boolean): ImageVector = when (tab) {
    BottomTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    BottomTab.SCAN -> if (selected) Icons.Rounded.QrCodeScanner else Icons.Outlined.QrCodeScanner
    BottomTab.REPORTS -> if (selected) Icons.Rounded.Biotech else Icons.Outlined.Biotech
    BottomTab.YOGA -> if (selected) Icons.Rounded.SelfImprovement else Icons.Outlined.SelfImprovement
    BottomTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}
