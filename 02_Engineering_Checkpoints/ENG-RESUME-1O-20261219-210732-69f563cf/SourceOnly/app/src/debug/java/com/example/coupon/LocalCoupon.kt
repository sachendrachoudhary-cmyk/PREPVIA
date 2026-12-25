package com.example.coupon

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun LocalCouponAction(userId: String) {
    if (localCouponGrantKeys().isEmpty()) return

    val context = LocalContext.current.applicationContext
    val client = remember(context) { LocalCouponClient(context) }
    val scope = rememberCoroutineScope()
    var open by remember(userId) { mutableStateOf(false) }
    var code by remember(userId) { mutableStateOf("") }
    var result by remember(userId) { mutableStateOf<CouponResult?>(null) }
    var busy by remember(userId) { mutableStateOf(false) }

    TextButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
        Text("Redeem coupon")
    }
    if (!open) return

    fun dismiss() {
        if (!busy) {
            open = false
            code = ""
            result = null
        }
    }

    val validCode = Regex("[A-Za-z0-9-]{4,32}").matches(code.trim())
    val activated = result is CouponResult.Activated
    val redeem = result is CouponResult.Preview || result == CouponResult.Retry
    AlertDialog(
        onDismissRequest = { dismiss() },
        title = { Text("Redeem coupon") },
        text = {
            Column {
                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        code = it.take(32)
                        result = null
                    },
                    enabled = !busy && !activated,
                    singleLine = true,
                    label = { Text("Coupon code") }
                )
                when (val state = result) {
                    is CouponResult.Preview -> Text("${state.label} • ${state.days} days of access. No payment.")
                    is CouponResult.Activated -> Text(
                        "Access active until ${DateFormat.getDateTimeInstance().format(Date(state.expiresAt))}."
                    )
                    is CouponResult.Message -> Text(state.text)
                    CouponResult.Retry -> Text("A redemption is pending. Retry to check and apply your access.")
                    null -> Unit
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && (activated || validCode),
                onClick = {
                    if (activated) {
                        dismiss()
                    } else {
                        val normalized = code.trim().uppercase(Locale.ROOT)
                        busy = true
                        scope.launch {
                            try {
                                result = client.submit(userId, normalized, redeem)
                            } finally {
                                busy = false
                            }
                        }
                    }
                }
            ) {
                Text(when {
                    busy -> "Checking…"
                    activated -> "Done"
                    result == CouponResult.Retry -> "Retry redemption"
                    redeem -> "Redeem"
                    else -> "Preview"
                })
            }
        },
        dismissButton = {
            if (!activated) TextButton(onClick = { dismiss() }, enabled = !busy) { Text("Cancel") }
        }
    )
}
