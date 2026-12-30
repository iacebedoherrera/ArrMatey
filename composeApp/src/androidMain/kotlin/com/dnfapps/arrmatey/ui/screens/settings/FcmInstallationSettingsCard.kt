package com.dnfapps.arrmatey.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dnfapps.arrmatey.notifications.FcmInstallationConfigStore
import com.dnfapps.arrmatey.notifications.FcmInstallationWorkScheduler
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.ui.components.AMOutlinedTextField
import com.dnfapps.arrmatey.utils.mokoString

@Composable
fun FcmInstallationSettingsCard() {
    val context = LocalContext.current
    val store = remember(context) { FcmInstallationConfigStore(context) }
    val configFlow = remember(store) { store.observe() }
    val config by configFlow.collectAsStateWithLifecycle(initialValue = null)
    val registeredMessage = mokoString(MR.strings.fcm_installation_registered)
    val registrationPendingMessage = mokoString(MR.strings.fcm_installation_registration_pending)
    val revocationPendingMessage = mokoString(MR.strings.fcm_installation_revocation_pending)
    val savedMessage = mokoString(MR.strings.fcm_installation_saved)
    val queuedMessage = mokoString(MR.strings.fcm_installation_disconnect_queued)
    val invalidMessage = mokoString(MR.strings.fcm_installation_invalid)
    val unavailableMessage = mokoString(MR.strings.fcm_installation_unavailable)
    var relayBaseUrl by remember { mutableStateOf("") }
    var enrollmentKey by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    val hasInstalledCredentials = config?.let { it.installationId != null && it.managementCredential != null } == true
    val hasInstallationId = config?.installationId != null

    LaunchedEffect(config) {
        relayBaseUrl = config?.relayBaseUrl.orEmpty()
        enrollmentKey = config?.enrollmentKey.orEmpty()
        if (config == null) {
            statusMessage = null
            statusIsError = false
        }
    }

    LaunchedEffect(config?.registrationPending, config?.revocationPending) {
        if (config?.registrationPending == true || config?.revocationPending == true) {
            FcmInstallationWorkScheduler.schedule(context)
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = mokoString(MR.strings.fcm_installation_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = mokoString(MR.strings.fcm_installation_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            when {
                config?.revocationPending == true -> Text(
                    text = revocationPendingMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )

                config?.registrationPending == true -> {
                    Text(
                        text = registrationPendingMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            FcmInstallationWorkScheduler.schedule(context)
                            statusIsError = false
                            statusMessage = savedMessage
                        },
                    ) {
                        Text(mokoString(MR.strings.fcm_installation_retry))
                    }
                    TextButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            try {
                                if (store.requestRevocation()) {
                                    FcmInstallationWorkScheduler.schedule(context)
                                    statusIsError = false
                                    statusMessage = queuedMessage
                                }
                            } catch (_: Exception) {
                                statusIsError = true
                                statusMessage = unavailableMessage
                            }
                        },
                    ) {
                        Text(mokoString(MR.strings.fcm_installation_disconnect))
                    }
                }

                hasInstalledCredentials -> {
                    Text(
                        text = registeredMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    TextButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            try {
                                if (store.requestRevocation()) {
                                    FcmInstallationWorkScheduler.schedule(context)
                                    statusIsError = false
                                    statusMessage = queuedMessage
                                }
                            } catch (_: Exception) {
                                statusIsError = true
                                statusMessage = unavailableMessage
                            }
                        },
                    ) {
                        Text(mokoString(MR.strings.fcm_installation_disconnect))
                    }
                }

                hasInstallationId -> Text(
                    text = unavailableMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )

                else -> {
                    AMOutlinedTextField(
                        label = mokoString(MR.strings.fcm_installation_server),
                        value = relayBaseUrl,
                        onValueChange = { relayBaseUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = "https://relay.example.net",
                        singleLine = true,
                    )
                    AMOutlinedTextField(
                        label = mokoString(MR.strings.fcm_installation_enrollment_key),
                        value = enrollmentKey,
                        onValueChange = { enrollmentKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                    )
                    Text(
                        text = mokoString(MR.strings.fcm_installation_enrollment_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = relayBaseUrl.isNotBlank() && enrollmentKey.isNotBlank(),
                        onClick = {
                            try {
                                store.saveEnrollment(relayBaseUrl, enrollmentKey)
                                FcmInstallationWorkScheduler.schedule(context)
                                statusIsError = false
                                statusMessage = savedMessage
                            } catch (_: Exception) {
                                statusIsError = true
                                statusMessage = invalidMessage
                            }
                        },
                    ) {
                        Text(mokoString(MR.strings.fcm_installation_save))
                    }
                }
            }

            statusMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (statusIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
