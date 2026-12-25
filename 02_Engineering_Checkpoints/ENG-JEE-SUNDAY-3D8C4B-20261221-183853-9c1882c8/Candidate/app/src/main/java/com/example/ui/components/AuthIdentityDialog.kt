package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.coupon.LocalCouponAction
import com.example.data.auth.AccountStatus
import com.example.R
import com.example.data.auth.AuthenticationState
import com.example.data.auth.UserIdentity
import com.example.data.entitlement.UserEntitlement
import java.util.Locale

private enum class AuthPage { LOGIN, REGISTER, RESET }

@Composable
internal fun PrepviaWordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = Color(0xFF0F1B3D),
            contentColor = Color(0xFFF5A524)
        ) {
            Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                Text("P", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        Text("PREPVIA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun StudentAuthScreen(
    authState: AuthenticationState,
    onRegister: (String, String, String, String, String) -> Unit,
    onSignIn: (String, String) -> Unit,
    onPasswordReset: (String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
    onGoogleSignIn: (() -> Unit)? = null,
    googleBusy: Boolean = false,
    googleSetupName: String? = null,
    onCompleteGoogleSetup: (String, String, String) -> Unit = { _, _, _ -> },
    onExitGoogleSetup: () -> Unit = {}
) {
    val isGoogleSetup = googleSetupName != null
    var page by rememberSaveable { mutableStateOf(AuthPage.LOGIN) }
    var name by rememberSaveable { mutableStateOf(googleSetupName.orEmpty()) }
    var email by rememberSaveable { mutableStateOf("") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var course by rememberSaveable { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val busy = googleBusy || authState is AuthenticationState.Authenticating
    val needsProfileFields = page == AuthPage.REGISTER || isGoogleSetup
    val error = (authState as? AuthenticationState.AuthErrorState)?.error?.userMessage
    val validEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    fun open(next: AuthPage) {
        page = next
        password = ""
        showPassword = false
        onClearError()
    }

    BackHandler(enabled = isGoogleSetup || page != AuthPage.LOGIN) {
        if (!busy) {
            if (isGoogleSetup) onExitGoogleSetup() else open(AuthPage.LOGIN)
        }
    }

    Surface(modifier = modifier.fillMaxSize().testTag("student_auth_screen"), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 448.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (page != AuthPage.LOGIN) {
                        IconButton(onClick = { open(AuthPage.LOGIN) }, enabled = !busy) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to login")
                        }
                    }
                    PrepviaWordmark()
                }

                Text(
                    text = if (isGoogleSetup) "Set up your student profile" else when (page) {
                        AuthPage.LOGIN -> "Log in"
                        AuthPage.REGISTER -> "Create your account"
                        AuthPage.RESET -> "Reset your password"
                    },
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                if (needsProfileFields) {
                    Text("Choose your course", style = MaterialTheme.typography.titleSmall)
                    Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        CourseChoice("NEET", course == "NEET", !busy) { course = "NEET" }
                        CourseChoice("JEE", course == "JEE_MAIN", !busy) { course = "JEE_MAIN" }
                    }
                    OutlinedTextField(
                        value = name, onValueChange = { name = it }, label = { Text("Full name") },
                        modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                        enabled = !busy, singleLine = true
                    )
                }

                if (!isGoogleSetup && page == AuthPage.LOGIN && onGoogleSignIn != null) {
                    OutlinedButton(
                        onClick = onGoogleSignIn, enabled = !busy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("auth_google_button")
                    ) {
                        Icon(
                            painterResource(R.drawable.prepvia_google_mark),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )
                        Text("Continue with Google", Modifier.padding(start = 8.dp))
                    }
                    Text("or", Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.bodySmall)
                }

                if (!isGoogleSetup) OutlinedTextField(
                    value = email, onValueChange = { email = it }, label = { Text("Email address") },
                    modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
                    enabled = !busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                if (needsProfileFields) {
                    OutlinedTextField(
                        value = mobile, onValueChange = { mobile = it.filter { char -> char in '0'..'9' }.take(10) },
                        label = { Text("Mobile number") }, prefix = { Text("+91 ") },
                        supportingText = { Text(if (mobile.length < 10) "Enter all 10 digits of your mobile number" else "10-digit mobile number entered") },
                        modifier = Modifier.fillMaxWidth().testTag("auth_mobile_input"),
                        enabled = !busy, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }

                if (!isGoogleSetup && page != AuthPage.RESET) {
                    PasswordField(
                        value = password, onValueChange = { password = it }, label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                        enabled = !busy, singleLine = true,
                        showRequirement = page == AuthPage.REGISTER,
                        showPassword = showPassword,
                        onToggleVisibility = { showPassword = !showPassword }
                    )
                }

                if (!isGoogleSetup && page == AuthPage.LOGIN) {
                    TextButton(
                        onClick = { open(AuthPage.RESET) }, enabled = !busy,
                        modifier = Modifier.align(Alignment.End).testTag("auth_password_reset_button")
                    ) { Text("Forgot password?") }
                }

                if (error != null) {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        if (isGoogleSetup) {
                            course?.let { onCompleteGoogleSetup(name.trim(), mobile, it) }
                        } else when (page) {
                            AuthPage.LOGIN -> onSignIn(email.trim(), password)
                            AuthPage.REGISTER -> course?.let { onRegister(name.trim(), email.trim(), mobile, password, it) }
                            AuthPage.RESET -> onPasswordReset(email.trim())
                        }
                    },
                    enabled = !busy && if (isGoogleSetup) {
                        name.isNotBlank() && mobile.length == 10 && course != null
                    } else validEmail && when (page) {
                        AuthPage.LOGIN -> password.isNotEmpty()
                        AuthPage.REGISTER -> name.isNotBlank() && mobile.length == 10 && password.length >= 6 && course != null
                        AuthPage.RESET -> true
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("auth_sign_in_button")
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(if (isGoogleSetup) "Finish setup" else when (page) {
                            AuthPage.LOGIN -> "Log in"
                            AuthPage.REGISTER -> "Create account"
                            AuthPage.RESET -> "Send reset email"
                        })
                    }
                }

                TextButton(
                    onClick = {
                        if (isGoogleSetup) onExitGoogleSetup()
                        else open(if (page == AuthPage.LOGIN) AuthPage.REGISTER else AuthPage.LOGIN)
                    },
                    enabled = !busy,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(if (isGoogleSetup) "Sign out" else when (page) {
                        AuthPage.LOGIN -> "New to PREPVIA? Create account"
                        AuthPage.REGISTER -> "Already registered? Log in"
                        AuthPage.RESET -> "Back to login"
                    })
                }
            }
        }
    }
}

@Composable
private fun CourseChoice(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .testTag("auth_course_$label")
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null, enabled = enabled)
        Text(label, Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    singleLine: Boolean,
    showRequirement: Boolean,
    showPassword: Boolean,
    onToggleVisibility: () -> Unit
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = label, modifier = modifier,
        enabled = enabled, singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onToggleVisibility, enabled = enabled) {
                Icon(
                    if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (showPassword) "Hide password" else "Show password"
                )
            }
        },
        supportingText = if (showRequirement) ({ Text("At least 6 characters") }) else null
    )
}

@Composable
internal fun AuthIdentityDialog(
    identity: UserIdentity,
    name: String,
    course: String,
    isOffline: Boolean,
    entitlement: UserEntitlement?,
    onDismiss: () -> Unit,
    onSignOut: () -> Unit,
    onLinkGoogle: (() -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(name.ifBlank { "PREPVIA student" }, style = MaterialTheme.typography.titleMedium)
                identity.email?.takeIf { it.isNotBlank() }?.let { Text(it) }
                Text(course)
                entitlement?.let {
                    Text("Access: ${it.accessType.name.lowercase(Locale.ROOT).replace('_', ' ')}")
                }
                if (isOffline) Text("Offline")
                if (!isOffline && onLinkGoogle != null) {
                    TextButton(onClick = onLinkGoogle, modifier = Modifier.testTag("auth_google_link_button")) {
                        Text("Link Google account")
                    }
                }
                if (!isOffline && identity.accountStatus == AccountStatus.ACTIVE) {
                    LocalCouponAction(identity.userId)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        dismissButton = {
            TextButton(onClick = onSignOut, modifier = Modifier.testTag("auth_sign_out_button")) {
                Text("Sign out", color = MaterialTheme.colorScheme.error)
            }
        }
    )
}
