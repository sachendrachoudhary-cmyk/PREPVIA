package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.launch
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.auth.AuthenticationState
import com.example.ui.components.AuthIdentityDialog
import com.example.ui.components.StudentAuthScreen
import com.example.ui.components.TopRoleNavigationBar
import com.example.ui.screens.AiUsageDashboardScreen
import com.example.ui.screens.ContentStudioScreen
import com.example.ui.screens.LearnerPortalScreen
import com.example.ui.screens.PrepviaStudentTheme
import com.example.ui.screens.StudentExam
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppRole
import com.example.ui.viewmodel.TeachingEngineViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TeachingEngineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val googleClientId = if (BuildConfig.PREPVIA_GOOGLE_SIGN_IN_ENABLED) {
            val resourceId = resources.getIdentifier("default_web_client_id", "string", packageName)
            if (resourceId != 0) getString(resourceId).takeIf { it.endsWith(".apps.googleusercontent.com") } else null
        } else null

        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }

                val googleScope = rememberCoroutineScope()
                var accountPickerOpen by remember { mutableStateOf(false) }
                val auth = uiState.authState
                val identity = when (auth) {
                    is AuthenticationState.Authenticated -> auth.identity
                    is AuthenticationState.AuthenticatedOffline -> auth.identity
                    else -> null
                }
                fun selectGoogleAccount(linkToUid: String? = null) {
                    if (googleClientId == null || accountPickerOpen) return
                    accountPickerOpen = true
                    googleScope.launch {
                        try {
                            val option = GetSignInWithGoogleOption.Builder(googleClientId).build()
                            val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
                            val credential = CredentialManager.create(this@MainActivity).getCredential(
                                context = this@MainActivity, request = request
                            ).credential
                            if (credential !is CustomCredential ||
                                credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                            ) {
                                viewModel.reportGooglePickerError("No Google sign-in credential was returned.")
                                return@launch
                            }
                            val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                            if (linkToUid == null) viewModel.acceptGoogleCredential(token)
                            else viewModel.linkGoogleCredential(token, linkToUid)
                        } catch (_: GetCredentialCancellationException) {
                            // Dismissing the account picker leaves the current screen in place.
                        } catch (_: NoCredentialException) {
                            viewModel.reportGooglePickerError("Add a Google account to this device or use email to sign in.")
                        } catch (_: GoogleIdTokenParsingException) {
                            viewModel.reportGooglePickerError("The Google sign-in response could not be read. Try again.")
                        } catch (_: GetCredentialException) {
                            viewModel.reportGooglePickerError("Google Sign-In is unavailable. Try again or sign in with email.")
                        } finally {
                            accountPickerOpen = false
                        }
                    }
                }

                val isProfileReady = identity != null && uiState.learnerProfile.id == identity.userId
                val exam = StudentExam.forProfile(uiState.learnerProfile.targetExam)
                LaunchedEffect(uiState.toastMessage) {
                    uiState.toastMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearToast()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (isProfileReady && uiState.role != AppRole.LEARNER_PORTAL) {
                            TopRoleNavigationBar(
                                currentRole = uiState.role,
                                onRoleSelected = { viewModel.setRole(it) },
                                authState = auth,
                                onAccountClicked = { viewModel.openAuthDialog(true) },
                                showAdaptiveEngine = exam == StudentExam.NEET,
                                accountName = uiState.learnerProfile.fullName,
                                onSignOut = viewModel::signOut
                            )
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    if (!isProfileReady) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (identity != null && uiState.googleProfileRequired) {
                                key(identity.userId) {
                                    PrepviaStudentTheme {
                                        StudentAuthScreen(
                                            authState = auth,
                                            onRegister = viewModel::registerWithEmailPassword,
                                            onSignIn = viewModel::signInWithEmailPassword,
                                            onPasswordReset = viewModel::sendPasswordResetEmail,
                                            onClearError = viewModel::clearAuthError,
                                            googleBusy = uiState.googleProfileSaving,
                                            googleSetupName = identity.displayName.orEmpty(),
                                            onCompleteGoogleSetup = viewModel::completeGoogleProfile,
                                            onExitGoogleSetup = viewModel::signOut
                                        )
                                    }
                                }
                            } else if (identity != null) {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(androidx.compose.ui.Alignment.Center)
                                )
                            } else {
                                PrepviaStudentTheme {
                                    StudentAuthScreen(
                                        authState = auth,
                                        onRegister = viewModel::registerWithEmailPassword,
                                        onSignIn = viewModel::signInWithEmailPassword,
                                        onPasswordReset = viewModel::sendPasswordResetEmail,
                                        onGoogleSignIn = if (googleClientId != null) ({ selectGoogleAccount() }) else null,
                                        googleBusy = accountPickerOpen,
                                        onClearError = {
                                            viewModel.clearAuthError()
                                            viewModel.clearToast()
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (uiState.showAuthDialog && identity != null) {
                                PrepviaStudentTheme {
                                    AuthIdentityDialog(
                                        identity = identity,
                                        name = uiState.learnerProfile.fullName,
                                        course = exam.label,
                                        isOffline = auth is AuthenticationState.AuthenticatedOffline,
                                        entitlement = uiState.userEntitlement,
                                        onDismiss = { viewModel.openAuthDialog(false) },
                                        onSignOut = viewModel::signOut,
                                        onLinkGoogle = if (googleClientId != null && !accountPickerOpen && !identity.signedInWithGoogle) {
                                            {
                                                viewModel.openAuthDialog(false)
                                                selectGoogleAccount(identity.userId)
                                            }
                                        } else null
                                    )
                                }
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
                                        (!com.example.BuildConfig.DEBUG && targetRole.isInternalAdmin) ||
                                        (targetRole == AppRole.ADAPTIVE_ENGINE && exam == StudentExam.JEE)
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

                                    AppRole.LEARNER_PORTAL -> PrepviaStudentTheme {
                                        LearnerPortalScreen(viewModel = viewModel, uiState = uiState)
                                    }

                                    AppRole.ADAPTIVE_ENGINE -> {
                                        val chapters = exam.chapters(uiState.chapters)
                                        val chapterIds = chapters.map { it.id }.toSet()
                                        val concepts = exam.concepts(uiState.chapters, uiState.concepts)
                                        val conceptIds = concepts.map { it.id }.toSet()
                                        com.example.ui.screens.AdaptiveLearningScreen(
                                            viewModel = viewModel,
                                            uiState = uiState.copy(
                                                chapters = chapters,
                                                concepts = concepts,
                                                allQuestions = uiState.allQuestions.filter { it.conceptId in conceptIds },
                                                chapterReadinessList = uiState.chapterReadinessList.filter { it.chapterId in chapterIds },
                                                conceptStates = uiState.conceptStates.filter { it.conceptId in conceptIds },
                                                adaptiveRecommendations = uiState.adaptiveRecommendations.filter { it.conceptId in conceptIds },
                                                unresolvedDiagnoses = uiState.unresolvedDiagnoses.filter { it.conceptId in conceptIds },
                                                plannedActivities = uiState.plannedActivities.filter { it.conceptId in conceptIds }
                                            )
                                        )
                                    }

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
