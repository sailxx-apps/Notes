package com.okto.notes.ui

import android.app.Activity
import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.okto.notes.OktoViewModel
import com.okto.notes.data.Lang

private const val OKTO_SITE = "https://sailxx-apps.github.io/Okto/"

@Composable
fun PrivacyLink() {
    val handler = LocalUriHandler.current
    val anchor = if (S === stringsFor(Lang.RU)) "ru-notes" else "en-notes"
    TextButton(onClick = { handler.openUri("${OKTO_SITE}privacy.html#$anchor") }) { Text(S.privacyPolicy) }
}

@Composable
fun AddPasswordLink() {
    val handler = LocalUriHandler.current
    TextButton(onClick = { handler.openUri(OKTO_SITE) }) { Text(S.addPasswordOnWeb) }
}

@Composable
fun AccountDialog(vm: OktoViewModel) {
    val activity = LocalContext.current as Activity
    var email by remember { mutableStateOf(vm.syncAccount) }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var register by remember { mutableStateOf(false) }
    val canSend = !vm.authBusy && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val meetsPolicy = password.length in 15..128 && password.all { it in ' '..'~' }

    AlertDialog(
        onDismissRequest = vm::closeAccount,
        containerColor = C.surface,
        title = { Text(if (register) S.createAccount else S.accountTitle, style = T.cardTitle) },
        text = {
            Column(
                Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(S.syncSub, style = T.bodyText, color = C.muted)
                OutlinedTextField(
                    value = email, onValueChange = { email = it }, label = { Text(S.emailLabel) },
                    singleLine = true, enabled = !vm.authBusy, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
                OutlinedTextField(
                    value = password, onValueChange = { password = it }, label = { Text(S.passwordLabel) },
                    singleLine = true, enabled = !vm.authBusy, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { visible = !visible }) { Text(if (visible) S.hidePassword else S.showPassword) }
                    },
                )
                if (register) Text(S.passwordRules, style = T.bodyText, color = C.muted)
                if (vm.authFeedback.isNotEmpty()) {
                    Text(vm.authFeedback, style = T.bodyText, color = C.onBg, modifier = Modifier.padding(vertical = 4.dp))
                }
                if (!register) {
                    TextButton(onClick = { vm.resetPassword(email.trim()) }, enabled = canSend) { Text(S.resetPassword) }
                }
                if (vm.canRegister) {
                    TextButton(
                        onClick = { register = !register; password = ""; visible = false },
                        enabled = !vm.authBusy,
                    ) { Text(if (register) S.syncSignIn else S.createAccount) }
                }
                if (!register && vm.googleAvailable) {
                    TextButton(onClick = { vm.signInWithGoogle(activity) }, enabled = !vm.authBusy) { Text(S.googleSignIn) }
                    AddPasswordLink()
                }
                PrivacyLink()
            }
        },
        confirmButton = {
            TextButton(
                onClick = { vm.signInWithEmail(email.trim(), password, register) },
                enabled = canSend && if (register) meetsPolicy else password.isNotEmpty(),
            ) { Text(if (vm.authBusy) S.syncing else if (register) S.createAccount else S.syncSignIn) }
        },
        dismissButton = {
            TextButton(onClick = vm::closeAccount, enabled = !vm.authBusy) { Text(S.continueOffline) }
        },
    )
}
