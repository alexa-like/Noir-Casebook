package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.InvestigationViewModel
import com.example.ui.screens.InvestigationScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.NoirCasebookTheme

object DetectiveRoutes {
    const val ROUTE_LOADING = "loading"
    const val ROUTE_TITLE = "title"
    const val ROUTE_INVESTIGATION = "investigation"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            NoirCasebookTheme {
                val navController = rememberNavController()
                val viewModel: InvestigationViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                NavHost(
                    navController = navController,
                    startDestination = DetectiveRoutes.ROUTE_LOADING,
                    enterTransition = { fadeIn(animationSpec = tween(380)) },
                    exitTransition = { fadeOut(animationSpec = tween(320)) }
                ) {
                    composable(DetectiveRoutes.ROUTE_LOADING) {
                        LoadingScreen(
                            onLoadingComplete = {
                                navController.navigate(DetectiveRoutes.ROUTE_TITLE) {
                                    popUpTo(DetectiveRoutes.ROUTE_LOADING) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(DetectiveRoutes.ROUTE_TITLE) {
                        TitleScreen(
                            cases = uiState.availableCases,
                            savedSummaries = uiState.savedSummaries,
                            onStartNewCase = { caseId ->
                                viewModel.startNewCase(caseId) {
                                    navController.navigate(DetectiveRoutes.ROUTE_INVESTIGATION) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onResumeCase = { caseId ->
                                viewModel.resumeCase(caseId) {
                                    navController.navigate(DetectiveRoutes.ROUTE_INVESTIGATION) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onResetCase = { caseId ->
                                viewModel.resetCaseSave(caseId)
                            }
                        )
                    }

                    composable(DetectiveRoutes.ROUTE_INVESTIGATION) {
                        val hotspots = viewModel.getCurrentLocationHotspots()
                        InvestigationScreen(
                            uiState = uiState,
                            hotspots = hotspots,
                            onBackToTitle = {
                                navController.popBackStack(DetectiveRoutes.ROUTE_TITLE, inclusive = false)
                            },
                            onHotspotTapped = viewModel::onHotspotTapped,
                            onSubmitSafeCode = viewModel::submitSafeCode,
                            onToggleUvMode = viewModel::toggleUvMode,
                            onUvSweptHotspot = viewModel::onUvSweptOverHotspot,
                            onUvSweptEvidence = viewModel::onUvSweptOverEvidence,
                            onRequestZoom = viewModel::requestZoom,
                            onResetCamera = viewModel::requestResetCamera,
                            onZoomChanged = viewModel::onZoomChanged,
                            onOpenOverlay = viewModel::openOverlay,
                            onCloseOverlay = viewModel::closeOverlay,
                            onNavigateLocation = viewModel::navigateToLocation,
                            onSelectEvidence = viewModel::selectEvidence,
                            onSelectSuspect = viewModel::selectSuspect,
                            onResetDialogue = viewModel::startOrResetInterview,
                            onChooseDialogue = viewModel::chooseDialogueOption,
                            isChoiceAvailable = viewModel::isDialogueChoiceAvailable,
                            onToggleEvidencePicker = viewModel::toggleInterviewEvidencePicker,
                            onPresentEvidence = viewModel::presentEvidenceToSuspect,
                            onSubmitDeduction = viewModel::submitDeduction,
                            onDismissBriefing = viewModel::dismissOpeningBriefing,
                            onSaveNow = viewModel::saveProgressNow
                        )
                    }
                }
            }
        }
    }
}
