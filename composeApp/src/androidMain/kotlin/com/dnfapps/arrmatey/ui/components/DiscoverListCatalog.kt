package com.dnfapps.arrmatey.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dnfapps.arrmatey.compose.utils.SortOrder
import com.dnfapps.arrmatey.discover.model.DiscoverCategory
import com.dnfapps.arrmatey.discover.model.SavedDiscoverFilter
import com.dnfapps.arrmatey.discover.model.SavedDiscoverList
import com.dnfapps.arrmatey.discover.model.SavedDiscoverSortBy
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.ui.helpers.LocalFloatingBarBottomPadding
import com.dnfapps.arrmatey.utils.mokoString

@Composable
fun DiscoverListCatalog(
    categories: List<DiscoverCategory>,
    onListClick: (DiscoverCategory) -> Unit,
    modifier: Modifier = Modifier,
    savedLists: List<SavedDiscoverList> = emptyList(),
    canManagePersonalLists: Boolean = false,
    onSavedListClick: (SavedDiscoverList) -> Unit = {},
    onCreatePersonalList: () -> Unit = {},
    onEditPersonalList: (SavedDiscoverList) -> Unit = {},
    onDeletePersonalList: (SavedDiscoverList) -> Unit = {},
    onReorderPersonalLists: (DiscoverCategory, List<String>) -> Unit = { _, _ -> },
) {
    var pendingDelete by remember { mutableStateOf<SavedDiscoverList?>(null) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        DiscoverSourceLabel()

        if (categories.isEmpty()) {
            Text(
                text = mokoString(MR.strings.discover_no_visible_categories),
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).testTag("discover-list-catalog-empty"),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        } else {
            categories.forEach { category ->
                Card(
                    onClick = { onListClick(category) },
                    modifier = Modifier.fillMaxWidth().testTag("discover-list-${category.name.lowercase()}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = category.icon(),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = mokoString(category.title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = mokoString(MR.strings.discover_personal_lists),
                style = MaterialTheme.typography.titleLarge,
            )
            if (canManagePersonalLists) {
                TextButton(
                    onClick = onCreatePersonalList,
                    modifier = Modifier.testTag("discover-create-personal-list"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(mokoString(MR.strings.discover_create_list))
                }
            }
        }

        if (!canManagePersonalLists) {
            Text(
                text = mokoString(MR.strings.discover_sign_in_to_save_lists),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        } else if (savedLists.isEmpty()) {
            Text(
                text = mokoString(MR.strings.discover_saved_lists_empty),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("discover-personal-lists-empty"),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        } else {
            DiscoverCategory.entries.forEach { category ->
                val categoryLists = savedLists.filter { it.scope.source == category }.sortedBy { it.position }
                if (categoryLists.isNotEmpty()) {
                    Text(
                        text = mokoString(category.title),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    categoryLists.forEachIndexed { index, list ->
                        SavedDiscoverListCard(
                            list = list,
                            canMoveUp = index > 0,
                            canMoveDown = index < categoryLists.lastIndex,
                            onClick = { onSavedListClick(list) },
                            onEdit = { onEditPersonalList(list) },
                            onDelete = { pendingDelete = list },
                            onMoveUp = {
                                onReorderPersonalLists(
                                    category,
                                    categoryLists.map { it.id }.toMutableList().apply {
                                        add(index - 1, removeAt(index))
                                    },
                                )
                            },
                            onMoveDown = {
                                onReorderPersonalLists(
                                    category,
                                    categoryLists.map { it.id }.toMutableList().apply {
                                        add(index + 1, removeAt(index))
                                    },
                                )
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(LocalFloatingBarBottomPadding.current + 16.dp))
    }

    pendingDelete?.let { list ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(mokoString(MR.strings.delete)) },
            text = { Text(mokoString(MR.strings.discover_delete_list_confirmation, list.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        onDeletePersonalList(list)
                    },
                    modifier = Modifier.testTag("discover-confirm-delete-list-${list.id}"),
                ) {
                    Text(mokoString(MR.strings.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(mokoString(MR.strings.cancel))
                }
            },
        )
    }
}

@Composable
private fun SavedDiscoverListCard(
    list: SavedDiscoverList,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("discover-saved-list-${list.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(list.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = mokoString(MR.strings.discover_saved_list_active_filters, list.filter.activeFilterCount()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = onClick,
                    modifier = Modifier.testTag("discover-saved-list-apply-${list.id}"),
                ) {
                    Text(mokoString(MR.strings.discover_apply_saved_list))
                }
            }
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier.testTag("discover-saved-list-up-${list.id}"),
            ) {
                Icon(Icons.Default.ArrowUpward, contentDescription = mokoString(MR.strings.discover_move_list_up))
            }
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier.testTag("discover-saved-list-down-${list.id}"),
            ) {
                Icon(Icons.Default.ArrowDownward, contentDescription = mokoString(MR.strings.discover_move_list_down))
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("discover-saved-list-edit-${list.id}"),
            ) {
                Icon(Icons.Default.Edit, contentDescription = mokoString(MR.strings.edit))
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("discover-saved-list-delete-${list.id}"),
            ) {
                Icon(Icons.Default.Delete, contentDescription = mokoString(MR.strings.delete))
            }
        }
    }
}

private fun SavedDiscoverFilter.activeFilterCount(): Int = listOf(
    sortBy != SavedDiscoverSortBy.POPULARITY,
    sortOrder != SortOrder.Desc,
    selectedGenreId != null,
    selectedYear != null,
    selectedLanguage != null,
    minimumVoteCount != null,
    hideInLibrary,
).count { it }

private fun DiscoverCategory.icon(): ImageVector = when (this) {
    DiscoverCategory.TRENDING -> Icons.AutoMirrored.Filled.TrendingUp
    DiscoverCategory.POPULAR_MOVIES -> Icons.Default.Movie
    DiscoverCategory.UPCOMING_MOVIES -> Icons.Default.Event
    DiscoverCategory.POPULAR_SERIES -> Icons.Default.Tv
    DiscoverCategory.UPCOMING_SERIES -> Icons.Default.Event
}
