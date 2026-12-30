package com.dnfapps.arrmatey.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dnfapps.arrmatey.discover.model.DiscoverCategory
import com.dnfapps.arrmatey.discover.model.DiscoverFilterState
import com.dnfapps.arrmatey.discover.model.SavedDiscoverList
import com.dnfapps.arrmatey.discover.model.toDiscoverFilterState
import com.dnfapps.arrmatey.seerr.api.model.Genre
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.utils.mokoString
import kotlinx.coroutines.flow.StateFlow

@Composable
fun DiscoverSavedListEditorDialog(
    existingList: SavedDiscoverList?,
    getGenresForCategory: (DiscoverCategory) -> StateFlow<List<Genre>>,
    onDismissRequest: () -> Unit,
    onSave: (String, DiscoverCategory, DiscoverFilterState, SavedDiscoverList?) -> Unit,
) {
    var name by remember(existingList?.id) { mutableStateOf(existingList?.name.orEmpty()) }
    var source by remember(existingList?.id) {
        mutableStateOf(existingList?.scope?.source ?: DiscoverCategory.POPULAR_MOVIES)
    }
    var filterState by remember(existingList?.id) {
        mutableStateOf(existingList?.filter?.toDiscoverFilterState() ?: DiscoverFilterState())
    }
    var sourceMenuExpanded by remember { mutableStateOf(false) }
    var filterSheetVisible by remember { mutableStateOf(false) }
    val genres by remember(source) { getGenresForCategory(source) }.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                mokoString(
                    if (existingList == null) MR.strings.discover_create_list else MR.strings.discover_edit_list,
                ),
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text(mokoString(MR.strings.discover_list_name)) },
                    modifier = Modifier.fillMaxWidth().testTag("discover-saved-list-name"),
                    singleLine = true,
                )
                Column {
                    Text(mokoString(MR.strings.discover_list_source))
                    TextButton(
                        onClick = { sourceMenuExpanded = true },
                        enabled = existingList == null,
                        modifier = Modifier.testTag("discover-saved-list-source"),
                    ) {
                        Text(mokoString(source.title))
                    }
                    DropdownMenu(
                        expanded = sourceMenuExpanded,
                        onDismissRequest = { sourceMenuExpanded = false },
                    ) {
                        DiscoverCategory.entries.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(mokoString(category.title)) },
                                onClick = {
                                    source = category
                                    filterState = DiscoverFilterState()
                                    sourceMenuExpanded = false
                                },
                                modifier = Modifier.testTag("discover-saved-list-source-${category.name.lowercase()}"),
                            )
                        }
                    }
                }
                TextButton(
                    onClick = { filterSheetVisible = true },
                    modifier = Modifier.testTag("discover-saved-list-edit-filters"),
                ) {
                    Text(mokoString(MR.strings.filter_and_sort))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name.trim(), source, filterState, existingList) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("discover-saved-list-save"),
            ) {
                Text(mokoString(MR.strings.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(mokoString(MR.strings.cancel))
            }
        },
    )

    if (filterSheetVisible) {
        DiscoverCategoryFilterSheet(
            filterState = filterState,
            genres = genres,
            onFilterStateChanged = { filterState = it },
            onResetFilterState = { filterState = DiscoverFilterState() },
            onDismissRequest = { filterSheetVisible = false },
        )
    }
}
