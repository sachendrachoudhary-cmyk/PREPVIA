$ErrorActionPreference = 'Stop'

# PREPVIA Firebase email/password login UI patch.
# Makes a timestamped backup and refuses to patch if expected source blocks differ.

$project = 'D:\AI Learning\AI_PROJECTS\AI_Teaching_Engine (PREPVIA)\Final APP (As on 04.10.2026)\PREPVIA-Phase2-Recovery-Backup-20261017-103837'
$source = Join-Path $project 'app\src\main\java'
$dialogPath = Join-Path $source 'com\example\ui\components\AuthIdentityDialog.kt'
$vmPath = Join-Path $source 'com\example\ui\viewmodel\TeachingEngineViewModel.kt'
$activityPath = Join-Path $source 'com\example\MainActivity.kt'

foreach ($path in @($dialogPath, $vmPath, $activityPath)) {
    if (-not (Test-Path -LiteralPath $path)) { throw "Required source file not found: $path" }
}

$dialog = Get-Content -LiteralPath $dialogPath -Raw
$vm = Get-Content -LiteralPath $vmPath -Raw
$activity = Get-Content -LiteralPath $activityPath -Raw

# Validate the known backend APIs before changing anything.
$servicePath = Join-Path $source 'com\example\data\auth\AuthenticationService.kt'
$service = Get-Content -LiteralPath $servicePath -Raw
foreach ($pattern in @('suspend fun registerWithEmailPassword', 'suspend fun signInWithEmailPassword')) {
    if ($service -notmatch [regex]::Escape($pattern)) { throw "Expected Firebase service API not found: $pattern. No files changed." }
}

# Exact, unique dialog signature/state/callback connection checks.
if (-not $dialog.Contains('onSignInDevelopment: (name: String, email: String) -> Unit,')) { throw 'Dialog callback signature did not match. No files changed.' }
if (-not $dialog.Contains('var devEmail by remember { mutableStateOf("rahul@neet.ai") }')) { throw 'Dialog state declaration did not match. No files changed.' }
if (-not $dialog.Contains('onSignIn = { onSignInDevelopment(devName, devEmail) }')) { throw 'Guest view callback did not match. No files changed.' }
if (-not $dialog.Contains('private fun GuestModeView(')) { throw 'GuestModeView function not found. No files changed.' }

# Add callbacks and local UI state.
$dialog = $dialog.Replace(
    'onSignInDevelopment: (name: String, email: String) -> Unit,',
    'onSignInDevelopment: (name: String, email: String) -> Unit,' + "`r`n" +
    '    onRegister: (name: String, email: String, password: String) -> Unit,' + "`r`n" +
    '    onSignInEmailPassword: (email: String, password: String) -> Unit,'
)
$dialog = $dialog.Replace(
    '    var devEmail by remember { mutableStateOf("rahul@neet.ai") }',
    '    var devEmail by remember { mutableStateOf("") }' + "`r`n" +
    '    var authPassword by remember { mutableStateOf("") }' + "`r`n" +
    '    var isRegisterMode by remember { mutableStateOf(true) }'
)
$dialog = $dialog.Replace(
    '                            onSignIn = { onSignInDevelopment(devName, devEmail) }',
    '                            password = authPassword,' + "`r`n" +
    '                            onPasswordChange = { authPassword = it },' + "`r`n" +
    '                            isRegisterMode = isRegisterMode,' + "`r`n" +
    '                            onModeChange = { isRegisterMode = it },' + "`r`n" +
    '                            onRegister = { onRegister(devName.trim(), devEmail.trim(), authPassword) },' + "`r`n" +
    '                            onSignIn = { onSignInEmailPassword(devEmail.trim(), authPassword) }'
)

# Replace GuestModeView only; preserve the rest of the dialog file.
$guestPattern = '(?s)@Composable\s+private fun GuestModeView\(.*?\n\}\s*\n\n@Composable\s+private fun AuthenticatedUserView'
$guestReplacement = @'
@Composable
private fun GuestModeView(
    devName: String,
    onNameChange: (String) -> Unit,
    devEmail: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    isRegisterMode: Boolean,
    onModeChange: (Boolean) -> Unit,
    entitlement: com.example.data.entitlement.UserEntitlement? = null,
    onRegister: () -> Unit,
    onSignIn: () -> Unit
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
            enabled = devEmail.isNotBlank() && password.length >= 6 && (!isRegisterMode || devName.isNotBlank()),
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
private fun AuthenticatedUserView
'@
$guestRegex = [regex]::new($guestPattern)
$guestMatch = $guestRegex.Match($dialog)
if (-not $guestMatch.Success) { throw 'Could not safely locate GuestModeView. No files changed.' }
$dialogNew = $dialog.Substring(0, $guestMatch.Index) + $guestReplacement + $dialog.Substring($guestMatch.Index + $guestMatch.Length)
if ($dialogNew -eq $dialog) { throw 'Could not safely replace GuestModeView. No files changed.' }
$dialog = $dialogNew

# Add ViewModel entry points beside the existing development method.
if (-not $vm.Contains('fun signInDevelopment(displayName: String, email: String)')) { throw 'ViewModel development method not found. No files changed.' }
if ($vm.Contains('fun registerWithEmailPassword(') -or $vm.Contains('fun signInWithEmailPassword(')) { throw 'Firebase ViewModel methods already exist; refusing duplicate insertion. No files changed.' }
$anchor = '    fun signInDevelopment(displayName: String, email: String) {'
$vmMethods = @'
    fun registerWithEmailPassword(displayName: String, email: String, password: String) {
        if (displayName.isBlank() || email.isBlank() || password.length < 6) {
            _uiState.value = _uiState.value.copy(
                toastMessage = "Enter your name, a valid email, and a password of at least 6 characters."
            )
            return
        }
        viewModelScope.launch {
            val result = authService.registerWithEmailPassword(
                email = email.trim(),
                password = password,
                displayName = displayName.trim()
            )
            when (result) {
                is com.example.data.auth.AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        showAuthDialog = false,
                        toastMessage = "Account created. Welcome, ${result.identity.displayName ?: displayName}!"
                    )
                }
                is com.example.data.auth.AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Registration failed: ${result.error.userMessage}"
                    )
                }
            }
        }
    }

    fun signInWithEmailPassword(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(toastMessage = "Enter your email and password.")
            return
        }
        viewModelScope.launch {
            val result = authService.signInWithEmailPassword(email = email.trim(), password = password)
            when (result) {
                is com.example.data.auth.AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        showAuthDialog = false,
                        toastMessage = "Welcome back, ${result.identity.displayName ?: email}!"
                    )
                }
                is com.example.data.auth.AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        toastMessage = "Login failed: ${result.error.userMessage}"
                    )
                }
            }
        }
    }

'@
$vmNew = $vm.Replace($anchor, $vmMethods + $anchor)
if ($vmNew -eq $vm) { throw 'Could not insert ViewModel methods. No files changed.' }
$vm = $vmNew

# Wire MainActivity callbacks.
$oldActivityCall = 'onSignInDevelopment = { name, email -> viewModel.signInDevelopment(name, email) },'
if (-not $activity.Contains($oldActivityCall)) { throw 'MainActivity callback anchor not found. No files changed.' }
$newActivityCall = $oldActivityCall + "`r`n" +
    '                            onRegister = { name, email, password -> viewModel.registerWithEmailPassword(name, email, password) },' + "`r`n" +
    '                            onSignInEmailPassword = { email, password -> viewModel.signInWithEmailPassword(email, password) },'
$activity = $activity.Replace($oldActivityCall, $newActivityCall)

# Ensure all new call sites and declarations are coherent before touching disk.
if (-not $dialog.Contains('onRegister: (name: String, email: String, password: String) -> Unit,')) { throw 'Registration callback validation failed. No files changed.' }
if (-not $dialog.Contains('onSignInEmailPassword: (email: String, password: String) -> Unit,')) { throw 'Login callback validation failed. No files changed.' }
if (-not $activity.Contains('onSignInEmailPassword = { email, password -> viewModel.signInWithEmailPassword(email, password) }')) { throw 'Activity login callback validation failed. No files changed.' }

# Create backup only after every in-memory validation has passed.
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$backupDir = Join-Path $project "PREPVIA-before-firebase-login-patch-$stamp"
New-Item -ItemType Directory -Path $backupDir | Out-Null
foreach ($path in @($dialogPath, $vmPath, $activityPath)) {
    Copy-Item -LiteralPath $path -Destination $backupDir
}

# Write UTF-8 without BOM to avoid Kotlin source encoding surprises.
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($dialogPath, $dialog, $utf8NoBom)
[System.IO.File]::WriteAllText($vmPath, $vm, $utf8NoBom)
[System.IO.File]::WriteAllText($activityPath, $activity, $utf8NoBom)

Write-Host "`nPATCH APPLIED. Backup: $backupDir" -ForegroundColor Green
Write-Host "Changed files:" -ForegroundColor Cyan
Get-Item -LiteralPath $dialogPath, $vmPath, $activityPath | Select-Object Name, Length, LastWriteTime
Write-Host "`nFirebase registration/login callback checks:" -ForegroundColor Cyan
Select-String -LiteralPath $dialogPath -Pattern 'Create Account|Log In|auth_password_input|onRegister:|onSignInEmailPassword:'
Select-String -LiteralPath $vmPath -Pattern 'fun registerWithEmailPassword|fun signInWithEmailPassword'
Select-String -LiteralPath $activityPath -Pattern 'onRegister =|onSignInEmailPassword ='
