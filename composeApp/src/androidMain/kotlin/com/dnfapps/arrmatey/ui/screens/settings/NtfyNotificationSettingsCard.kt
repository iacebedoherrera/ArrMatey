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
import com.dnfapps.arrmatey.notifications.NtfyNotificationConfigStore
import com.dnfapps.arrmatey.notifications.NtfyNotificationWorkScheduler
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.ui.components.AMOutlinedTextField
import com.dnfapps.arrmatey.utils.mokoString

@Composable
fun NtfyNotificationSettingsCard() {
    val context = LocalContext.current
    val store = remember(context) { NtfyNotificationConfigStore(context) }
    val savedMessage = mokoString(MR.strings.notification_transport_saved)
    val invalidMessage = mokoString(MR.strings.notification_transport_invalid)
    val removedMessage = mokoString(MR.strings.notification_transport_removed)
    var baseUrl by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var accessToken by remember { mutableStateOf("") }
    var isConfigured by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    LaunchedEffect(store) {
        store.load()?.let { config ->
            baseUrl = config.baseUrl
            topic = config.topic
            accessToken = config.accessToken
            isConfigured = true
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = mokoString(MR.strings.notification_transport_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = mokoString(MR.strings.notification_transport_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AMOutlinedTextField(
                label = mokoString(MR.strings.notification_transport_server),
                value = baseUrl,
                onValueChange = { baseUrl = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = "https://ntfy.example.net",
                singleLine = true,
            )
            AMOutlinedTextField(
                label = mokoString(MR.strings.notification_transport_topic),
                value = topic,
                onValueChange = { topic = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            AMOutlinedTextField(
                label = mokoString(MR.strings.notification_transport_read_token),
                value = accessToken,
                onValueChange = { accessToken = it },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
            )
            Text(
                text = mokoString(MR.strings.notification_transport_security_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            statusMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (statusIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = baseUrl.isNotBlank() && topic.isNotBlank() && accessToken.isNotBlank(),
                onClick = {
                    try {
                        store.save(baseUrl, topic, accessToken)
                        NtfyNotificationWorkScheduler.schedule(context)
                        isConfigured = true
                        statusIsError = false
                        statusMessage = savedMessage
                    } catch (_: IllegalArgumentException) {
                        statusIsError = true
                        statusMessage = invalidMessage
                    } catch (_: Exception) {
                        statusIsError = true
                        statusMessage = invalidMessage
                    }
                },
            ) {
                Text(mokoString(MR.strings.notification_transport_save))
            }
            if (isConfigured) {
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        store.clear()
                        NtfyNotificationWorkScheduler.cancel(context)
                        baseUrl = ""
                        topic = ""
                        accessToken = ""
                        isConfigured = false
                        statusIsError = false
                        statusMessage = removedMessage
                    },
                ) {
                    Text(mokoString(MR.strings.notification_transport_remove))
                }
            }
        }
    }
}
