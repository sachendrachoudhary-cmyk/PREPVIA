package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.auth.AuthenticationState
import com.example.ui.components.TopRoleNavigationBar
import com.example.ui.screens.AiUsageDashboardScreen
import com.example.ui.screens.ContentStudioScreen
import com.example.ui.screens.LearnerPortalScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppRole
import com.example.ui.viewmodel.TeachingEngineViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TeachingEngineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }

                val auth = uiState.authState
                val isAuthenticated =
                    auth is AuthenticationState.Authenticated ||
                    auth is AuthenticationState.AuthenticatedOffline
                val isCheckingSession =
                    auth is AuthenticationState.Authenticating

                LaunchedEffect(uiState.toastMessage) {
                    uiState.toastMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearToast()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (isAuthenticated) {
                            TopRoleNavigationBar(
                                currentRole = uiState.role,
                                onRoleSelected = { viewModel.setRole(it) },
                                authState = auth,
                                onAccountClicked = { viewModel.openAuthDialog(true) }
                            )
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    if (!isAuthenticated) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (isCheckingSession) {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(
                                        androidx.compose.ui.Alignment.Center
                                    )
                                )
                            } else {
                                com.example.ui.components.AuthIdentityDialog(
                                    authState = auth,
                                    entitlement = uiState.userEntitlement,
                                    onDismiss = {},
                                    allowDismiss = false,
                                    onSignInDevelopment = { name, email ->
                                        viewModel.signInDevelopment(name, email)
                                    },
                                    onRegister = { name, email, mobileNumber, password, course ->
                                        viewModel.registerWithEmailPassword(
                                            name, email, mobileNumber, password, course
                                        )
                                    },
                                    onSignInEmailPassword = { email, password ->
                                        viewModel.signInWithEmailPassword(email, password)
                                    },
                                    onPasswordReset = { email -> viewModel.sendPasswordResetEmail(email) },
                                    onSignOut = { viewModel.signOut() },
                                    onClearError = { viewModel.clearAuthError() }
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (uiState.showAuthDialog) {
                                com.example.ui.components.AuthIdentityDialog(
                                    authState = auth,
                                    entitlement = uiState.userEntitlement,
                                    onDismiss = {
                                        viewModel.openAuthDialog(false)
                                    },
                                    allowDismiss = true,
                                    onSignInDevelopment = { name, email ->
                                        viewModel.signInDevelopment(name, email)
                                    },
                                    onRegister = { name, email, mobileNumber, password, course ->
                                        viewModel.registerWithEmailPassword(
                                            name, email, mobileNumber, password, course
                                        )
                                    },
                                    onSignInEmailPassword = { email, password ->
                                        viewModel.signInWithEmailPassword(email, password)
                                    },
                                    onPasswordReset = { email -> viewModel.sendPasswordResetEmail(email) },
                                    onSignOut = { viewModel.signOut() },
                                    onClearError = { viewModel.clearAuthError() }
                                )
                            }

                            AnimatedContent(
                                targetState = uiState.role,
                                transitionSpec = {
                                    fadeIn() togetherWith fadeOut()
                                },
                                label = "role_screen_transition"
                            ) { targetRole ->
                                val effectiveRole =
                                    if (
                                        !com.example.BuildConfig.DEBUG &&
                                        targetRole.isInternalAdmin
                                    ) {
                                        AppRole.LEARNER_PORTAL
                                    } else {
                                        targetRole
                                    }

                                when (effectiveRole) {
                                    AppRole.ADMIN_CMS -> ContentStudioScreen(
                                        viewModel = viewModel,
                                        uiState = uiState
                                    )

                                    AppRole.QUALITY_INTELLIGENCE ->
                                        com.example.ui.screens.QualityIntelligenceScreen(
                                            viewModel = viewModel,
                                            uiState = uiState
                                        )

                                    AppRole.AI_ANALYTICS -> AiUsageDashboardScreen(
                                        uiState = uiState
                                    )

                                    AppRole.LEARNER_PORTAL -> LearnerPortalScreen(
                                        viewModel = viewModel,
                                        uiState = uiState
                                    )

                                    AppRole.ADAPTIVE_ENGINE ->
                                        com.example.ui.screens.AdaptiveLearningScreen(
                                            viewModel = viewModel,
                                            uiState = uiState
                                        )

                                    AppRole.AI_TEACHER ->
                                        com.example.ui.screens.AITeacherSessionScreen(
                                            viewModel = viewModel,
                                            uiState = uiState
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