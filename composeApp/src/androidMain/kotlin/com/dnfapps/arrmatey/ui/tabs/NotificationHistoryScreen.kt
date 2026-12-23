package com.dnfapps.arrmatey.ui.tabs

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dnfapps.arrmatey.downloadclient.repository.DownloadClientRepository
import com.dnfapps.arrmatey.navigation.NavigationManager
import com.dnfapps.arrmatey.notifications.NotificationEventType
import com.dnfapps.arrmatey.notifications.NotificationHistoryEntry
import com.dnfapps.arrmatey.notifications.NotificationHistoryReadFilter
import com.dnfapps.arrmatey.notifications.NotificationHistoryRepository
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.ui.components.navigation.BackButton
import com.dnfapps.arrmatey.utils.mokoString
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationHistoryScreen(
    focusEventKey: String?,
    onBack: () -> Unit,
    navigationManager: NavigationManager,
    repository: NotificationHistoryRepository = koinInject(),
    downloadClientRepository: DownloadClientRepository = koinInject(),
) {
    val entries by repository.observeLatest().collectAsStateWithLifecycle(initialValue = emptyList())
    var readFilter by rememberSaveable { mutableStateOf(NotificationHistoryReadFilter.ALL) }
    var selectedType by rememberSaveable { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val visibleEntries = remember(entries, readFilter, selectedType) {
        entries.filter { entry ->
            (readFilter == NotificationHistoryReadFilter.ALL || !entry.isRead) &&
                (selectedType == null || entry.eventType == selectedType)
        }
    }

    LaunchedEffect(focusEventKey, visibleEntries) {
        val index = visibleEntries.indexOfFirst { it.eventKey == focusEventKey }
        if (index >= 0) listState.animateScrollToItem(index)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(mokoString(MR.strings.notification_history_title)) },
                navigationIcon = { BackButton(onClick = onBack) },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = readFilter == NotificationHistoryReadFilter.ALL,
                    onClick = { readFilter = NotificationHistoryReadFilter.ALL },
                    label = { Text(mokoString(MR.strings.notification_history_filter_all)) },
                )
                FilterChip(
                    selected = readFilter == NotificationHistoryReadFilter.UNREAD,
                    onClick = { readFilter = NotificationHistoryReadFilter.UNREAD },
                    label = { Text(mokoString(MR.strings.notification_history_filter_unread)) },
                )
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text(mokoString(MR.strings.notification_history_filter_type)) },
                )
                NotificationEventType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type.name,
                        onClick = { selectedType = type.name },
                        label = { Text(mokoString(type.label)) },
                    )
                }
            }

            if (visibleEntries.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(mokoString(MR.strings.notification_history_empty))
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleEntries, key = NotificationHistoryEntry::eventKey) { entry ->
                        NotificationHistoryCard(
                            entry = entry,
                            onOpen = {
                                scope.launch {
                                    repository.setRead(entry.eventKey, true)
                                    val clients = runCatching { downloadClientRepository.getAllDownloadClients() }
                                        .getOrDefault(emptyList())
                                    navigationManager.openNotification(entry, clients)
                                }
                            },
                            onToggleRead = {
                                scope.launch { repository.toggleRead(entry.eventKey) }
                            },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationHistoryCard(
    entry: NotificationHistoryEntry,
    onOpen: () -> Unit,
    onToggleRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val type = NotificationEventType.entries.firstOrNull { it.name == entry.eventType }
    Card(
        onClick = onOpen,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.mediaTitle ?: type?.let { mokoString(it.title) } ?: entry.eventType,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (entry.isRead) FontWeight.Normal else FontWeight.SemiBold,
                )
                Text(
                    text = buildString {
                        append(type?.let { mokoString(it.label) } ?: entry.eventType)
                        append(" · ")
                        append(entry.source)
                        append(" · ")
                        append(formatTimestamp(entry.occurredAtEpochMillis))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!entry.isRead) {
                    Text(
                        text = mokoString(MR.strings.notification_history_unread_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (entry.eventType == NotificationEventType.Import.name) {
                    val availability = when (entry.plexAvailable) {
                        true -> mokoString(MR.strings.notification_history_plex_available)
                        false -> mokoString(MR.strings.notification_history_plex_unconfirmed)
                        null -> mokoString(MR.strings.notification_history_plex_unverified)
                    }
                    Text(
                        text = availability,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            TextButton(onClick = onToggleRead) {
                Text(
                    mokoString(
                        if (entry.isRead) {
                            MR.strings.notification_history_mark_unread
                        } else {
                            MR.strings.notification_history_mark_read
                        },
                    ),
                )
            }
        }
    }
}

private fun formatTimestamp(epochMillis: Long): String = DateFormat.getDateTimeInstance(
    DateFormat.SHORT,
    DateFormat.SHORT,
).format(Date(epochMillis))
