package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.auth.AccountStatus
import com.example.data.auth.AuthenticationState

/**
 * PHASE 7A: Student Account & Identity Dialog.
 *
 * Provides a clean, accessible interface for:
 * 1. Viewing current authentication state (Guest vs. Authenticated vs. Offline).
 * 2. Authenticating via development identity or external token.
 * 3. Signing out (clearing session tokens while safely preserving learning history).
 * 4. Verifying token protection and security boundaries.
 */
@Composable
fun AuthIdentityDialog(
    authState: AuthenticationState,
    entitlement: com.example.data.entitlement.UserEntitlement? = null,
    onDismiss: () -> Unit,
    allowDismiss: Boolean = true,
    onSignInDevelopment: (name: String, email: String) -> Unit,
    onRegister: (name: String, email: String, mobileNumber: String, password: String, course: String) -> Unit,
    onSignInEmailPassword: (email: String, password: String) -> Unit,
    onPasswordReset: (email: String) -> Unit,
    onSignOut: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var devName by remember { mutableStateOf("Aspirant Rahul") }
    var devEmail by remember { mutableStateOf("") }
    var devMobile by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<String?>(null) }
    var authPassword by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(true) }

    Dialog(onDismissRequest = { if (allowDismiss) onDismiss() }) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .testTag("auth_identity_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Account Identity",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Student Identity",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Authentication Foundation",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (allowDismiss) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("auth_dialog_close")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                // Content based on AuthenticationState
                when (authState) {
                    is AuthenticationState.SignedOut -> {
                        GuestModeView(
                            devName = devName,
                            onNameChange = { devName = it },
                            devEmail = devEmail,
                            onEmailChange = { devEmail = it },
                            mobileNumber = devMobile,
                            onMobileNumberChange = { devMobile = it.filter { ch -> ch.isDigit() }.take(10) },
                            selectedCourse = selectedCourse,
                            onCourseChange = { selectedCourse = it },
                            entitlement = entitlement,
                            password = authPassword,
                            onPasswordChange = { authPassword = it },
                            isRegisterMode = isRegisterMode,
                            onModeChange = { isRegisterMode = it },
                            onRegister = { onRegister(devName.trim(), devEmail.trim(), devMobile, authPassword, selectedCourse ?: "") },
                            onSignIn = { onSignInEmailPassword(devEmail.trim(), authPassword) },
                            onPasswordReset = { onPasswordReset(devEmail.trim()) }
                        )
                    }

                    is AuthenticationState.Authenticating -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Securing authentication session...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    is AuthenticationState.Authenticated -> {
                        AuthenticatedUserView(
                            identity = authState.identity,
                            session = authState.session,
                            isOffline = false,
                            entitlement = entitlement,
                            onSignOut = onSignOut
                        )
                    }

                    is AuthenticationState.AuthenticatedOffline -> {
                        AuthenticatedUserView(
                            identity = authState.identity,
                            session = authState.session,
                            isOffline = true,
                            entitlement = entitlement,
                            onSignOut = onSignOut
                        )
                    }

                    is AuthenticationState.AuthErrorState -> {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Authentication Error",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = authState.error.userMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onClearError,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_error_dismiss_button")
                            ) {
                                Text("Try Again")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestModeView(
    devName: String,
    onNameChange: (String) -> Unit,
    devEmail: String,
    onEmailChange: (String) -> Unit,
    mobileNumber: String,
    onMobileNumberChange: (String) -> Unit,
    selectedCourse: String?,
    onCourseChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    isRegisterMode: Boolean,
    onModeChange: (Boolean) -> Unit,
    entitlement: com.example.data.entitlement.UserEntitlement? = null,
    onRegister: () -> Unit,
    onSignIn: () -> Unit,
    onPasswordReset: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "PREPVIA Student Account",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Your account is authenticated with Firebase. Learning progress synchronization is configured separately.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    entitlement?.let {
                        Text(
                            text = "Current access: ${it.accessType.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isRegisterMode) "Create your student account" else "Log in to PREPVIA",
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (isRegisterMode) {
            OutlinedTextField(
                value = devName,
                onValueChange = onNameChange,
                label = { Text("Student Name") },
                modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        OutlinedTextField(
            value = devEmail,
            onValueChange = onEmailChange,
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Email
            )
        )

        if (isRegisterMode) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = mobileNumber,
                onValueChange = onMobileNumberChange,
                label = { Text("Indian Mobile Number (10 digits)") },
                modifier = Modifier.fillMaxWidth().testTag("auth_mobile_input"),
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                )
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Choose your course", fontWeight = FontWeight.SemiBold)

            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.RadioButton(
                    selected = selectedCourse == "NEET",
                    onClick = { onCourseChange("NEET") }
                )
                Text("NEET")
                Spacer(modifier = Modifier.width(24.dp))
                androidx.compose.material3.RadioButton(
                    selected = selectedCourse == "JEE_MAIN",
                    onClick = { onCourseChange("JEE_MAIN") }
                )
                Text("JEE")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password (minimum 6 characters)") },
            modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
            singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Password
            )
        )

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { if (isRegisterMode) onRegister() else onSignIn() },
            enabled = devEmail.isNotBlank() && password.length >= 6 && (!isRegisterMode || (devName.isNotBlank() && mobileNumber.length == 10 && selectedCourse != null)),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_sign_in_button")
        ) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isRegisterMode) "Create Account" else "Log In")
        }

        Spacer(modifier = Modifier.height(8.dp))
        androidx.compose.material3.TextButton(
            onClick = { onModeChange(!isRegisterMode) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isRegisterMode) "Already registered? Log in" else "New to PREPVIA? Create an account")
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Use the same email and password on each device. This signs you in to your account; learning-progress cloud sync is a separate step.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AuthenticatedUserView(
    identity: com.example.data.auth.UserIdentity,
    session: com.example.data.auth.UserSession,
    isOffline: Boolean,
    entitlement: com.example.data.entitlement.UserEntitlement? = null,
    onSignOut: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isOffline) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = identity.displayName ?: "NEET Aspirant",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                             imageVector = if (isOffline) Icons.Default.CloudOff else Icons.Default.CloudDone,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (isOffline) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isOffline) "Offline Session" else "Active",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isOffline) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                identity.email?.let { email ->
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Provider: ${identity.provider.name}",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Status: ${identity.accountStatus.name}",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                entitlement?.let { ent ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Access Tier: ${ent.accessType.name}",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "Plan: ${ent.planId ?: "free_tier"}",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "User ID: ${identity.userId.take(16)}...",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!isOffline && identity.accountStatus == AccountStatus.ACTIVE) {
            com.example.coupon.LocalCouponAction(identity.userId)
        }

        OutlinedButton(
            onClick = onSignOut,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("auth_sign_out_button")
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out")
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Sign out clears session tokens. Local learning data remains safe.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}
