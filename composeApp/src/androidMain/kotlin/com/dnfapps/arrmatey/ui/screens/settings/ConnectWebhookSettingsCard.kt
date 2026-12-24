package com.dnfapps.arrmatey.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.notifications.webhook.ConnectWebhookMessage
import com.dnfapps.arrmatey.notifications.webhook.ConnectWebhookSetupState
import com.dnfapps.arrmatey.notifications.webhook.ConnectWebhookSetupViewModel
import com.dnfapps.arrmatey.notifications.webhook.buildConnectWebhookDestination
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.ui.components.AMOutlinedTextField
import com.dnfapps.arrmatey.utils.mokoString

@Composable
fun ConnectWebhookSettingsCard(
    instances: List<Instance>,
    states: Map<Long, ConnectWebhookSetupState>,
    viewModel: ConnectWebhookSetupViewModel,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = mokoString(MR.strings.connect_webhook_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = mokoString(MR.strings.connect_webhook_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (instances.isEmpty()) {
                Text(
                    text = mokoString(MR.strings.connect_webhook_no_instances),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                instances.forEachIndexed { index, instance ->
                    if (index > 0) HorizontalDivider()
                    ConnectWebhookInstanceSettings(
                        instance = instance,
                        state = states[instance.id] ?: ConnectWebhookSetupState(),
                        viewModel = viewModel,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectWebhookInstanceSettings(
    instance: Instance,
    state: ConnectWebhookSetupState,
    viewModel: ConnectWebhookSetupViewModel,
) {
    val savedRelayBaseUrl = viewModel.savedRelayBaseUrl(instance)
    var relayBaseUrl by remember(instance.id) {
        mutableStateOf(savedRelayBaseUrl)
    }
    var username by remember(instance.id) { mutableStateOf("") }
    var password by remember(instance.id) { mutableStateOf("") }
    var showPassword by remember(instance.id) { mutableStateOf(false) }
    var showManual by remember(instance.id) { mutableStateOf(false) }
    var showConsent by remember(instance.id) { mutableStateOf(false) }
    var showRollback by remember(instance.id) { mutableStateOf(false) }
    val destinationUrl = buildConnectWebhookDestination(instance, relayBaseUrl)

    LaunchedEffect(instance.id) {
        if (savedRelayBaseUrl.isNotBlank()) {
            viewModel.detect(instance, savedRelayBaseUrl)
        }
    }
    val stateMatchesDestination = state.targetUrl == destinationUrl
    val currentRecords = if (stateMatchesDestination) state.records else emptyList()
    val currentOwnedRecord = if (stateMatchesDestination) state.ownedRecord else null

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "${instance.type.name}: ${instance.label}",
            style = MaterialTheme.typography.titleSmall,
        )
        AMOutlinedTextField(
            label = mokoString(MR.strings.connect_webhook_relay_url),
            value = relayBaseUrl,
            onValueChange = { relayBaseUrl = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = "https://webhooks.example.net",
            description = mokoString(MR.strings.connect_webhook_relay_url_description),
            singleLine = true,
        )
        AMOutlinedTextField(
            label = mokoString(MR.strings.connect_webhook_username),
            value = username,
            onValueChange = { username = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        AMOutlinedTextField(
            label = mokoString(MR.strings.connect_webhook_password),
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(
                        mokoString(
                            if (showPassword) {
                                MR.strings.connect_webhook_hide_password
                            } else {
                                MR.strings.connect_webhook_show_password
                            },
                        ),
                    )
                }
            },
            singleLine = true,
        )
        Text(
            text = mokoString(MR.strings.connect_webhook_security_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        destinationUrl?.let { url ->
            Text(
                text = mokoString(MR.strings.connect_webhook_target, url),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
                enabled = !state.isBusy && destinationUrl != null,
                onClick = { viewModel.detect(instance, relayBaseUrl) },
            ) {
                Text(mokoString(MR.strings.connect_webhook_detect))
            }
            TextButton(
                enabled = !state.isBusy && destinationUrl != null && username.isNotBlank() && password.isNotBlank(),
                onClick = { viewModel.test(instance, relayBaseUrl, username, password) },
            ) {
                Text(mokoString(MR.strings.connect_webhook_test))
            }
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isBusy && destinationUrl != null && username.isNotBlank() && password.isNotBlank(),
            onClick = { showConsent = true },
        ) {
            Text(mokoString(MR.strings.connect_webhook_configure_api))
        }
        TextButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = destinationUrl != null && username.isNotBlank() && password.isNotBlank(),
            onClick = { showManual = !showManual },
        ) {
            Text(
                mokoString(
                    if (showManual) MR.strings.connect_webhook_hide_manual else MR.strings.connect_webhook_manual,
                ),
            )
        }
        if (showManual && destinationUrl != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(mokoString(MR.strings.connect_webhook_manual_title), style = MaterialTheme.typography.labelLarge)
                Text(
                    mokoString(MR.strings.connect_webhook_manual_url, destinationUrl),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(mokoString(MR.strings.connect_webhook_manual_method), style = MaterialTheme.typography.bodySmall)
                Text(
                    mokoString(
                        MR.strings.connect_webhook_manual_auth,
                        username.ifBlank { "—" },
                        if (showPassword) password.ifBlank { "—" } else "••••••",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(mokoString(MR.strings.connect_webhook_manual_events), style = MaterialTheme.typography.bodySmall)
                Text(mokoString(MR.strings.connect_webhook_manual_test), style = MaterialTheme.typography.bodySmall)
            }
        }

        currentRecords.firstOrNull()?.let {
            TextButton(
                enabled = !state.isBusy,
                onClick = { viewModel.testExisting(instance) },
            ) {
                Text(mokoString(MR.strings.connect_webhook_test_existing))
            }
        }
        currentOwnedRecord?.let { ownedRecord ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = mokoString(MR.strings.connect_webhook_owned_state),
                    modifier = Modifier.weight(1f).padding(top = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Switch(
                    checked = ownedRecord.isEnabled,
                    enabled = !state.isBusy,
                    onCheckedChange = { enabled -> viewModel.setEnabled(instance, enabled) },
                )
            }
            TextButton(
                enabled = !state.isBusy,
                onClick = { showRollback = true },
            ) {
                Text(mokoString(MR.strings.connect_webhook_remove))
            }
        }
        state.message?.takeIf { stateMatchesDestination }?.let { message ->
            Text(
                text = mokoString(message.resource()),
                style = MaterialTheme.typography.bodySmall,
                color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }
    }

    if (showConsent) {
        AlertDialog(
            onDismissRequest = { showConsent = false },
            title = { Text(mokoString(MR.strings.connect_webhook_consent_title)) },
            text = { Text(mokoString(MR.strings.connect_webhook_consent_message, instance.label)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConsent = false
                        viewModel.configure(instance, relayBaseUrl, username, password, consentGiven = true)
                    },
                ) {
                    Text(mokoString(MR.strings.connect_webhook_confirm_create))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConsent = false }) {
                    Text(mokoString(MR.strings.cancel))
                }
            },
        )
    }

    if (showRollback) {
        AlertDialog(
            onDismissRequest = { showRollback = false },
            title = { Text(mokoString(MR.strings.connect_webhook_remove_title)) },
            text = { Text(mokoString(MR.strings.connect_webhook_remove_message, instance.label)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRollback = false
                        viewModel.rollback(instance, confirmed = true)
                    },
                ) {
                    Text(mokoString(MR.strings.connect_webhook_remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRollback = false }) {
                    Text(mokoString(MR.strings.cancel))
                }
            },
        )
    }
}

private fun ConnectWebhookMessage.resource() = when (this) {
    ConnectWebhookMessage.InvalidRelayUrl -> MR.strings.connect_webhook_error_url
    ConnectWebhookMessage.CredentialsRequired -> MR.strings.connect_webhook_error_credentials
    ConnectWebhookMessage.NoWebhookFound -> MR.strings.connect_webhook_no_webhook_found
    ConnectWebhookMessage.WebhookFound -> MR.strings.connect_webhook_found
    ConnectWebhookMessage.TestSent -> MR.strings.connect_webhook_test_sent
    ConnectWebhookMessage.AlreadyConfigured -> MR.strings.connect_webhook_already_configured
    ConnectWebhookMessage.ExistingUnchanged -> MR.strings.connect_webhook_existing_unchanged
    ConnectWebhookMessage.Configured -> MR.strings.connect_webhook_configured
    ConnectWebhookMessage.CreatedNotTracked -> MR.strings.connect_webhook_created_not_tracked
    ConnectWebhookMessage.NotOwned -> MR.strings.connect_webhook_not_owned
    ConnectWebhookMessage.Enabled -> MR.strings.connect_webhook_enabled
    ConnectWebhookMessage.Disabled -> MR.strings.connect_webhook_disabled
    ConnectWebhookMessage.Removed -> MR.strings.connect_webhook_removed
    ConnectWebhookMessage.RemovedNotTracked -> MR.strings.connect_webhook_removed_not_tracked
    ConnectWebhookMessage.ConnectionUnavailable -> MR.strings.connect_webhook_connection_unavailable
    ConnectWebhookMessage.DetectBeforeTest -> MR.strings.connect_webhook_detect_before_test
    ConnectWebhookMessage.PermissionDenied -> MR.strings.connect_webhook_permission_denied
    ConnectWebhookMessage.OperationFailed -> MR.strings.connect_webhook_operation_failed
}
