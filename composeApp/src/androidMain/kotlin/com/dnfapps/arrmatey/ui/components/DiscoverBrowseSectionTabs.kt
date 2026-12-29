package com.dnfapps.arrmatey.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.dnfapps.arrmatey.discover.model.DiscoverBrowseSection
import com.dnfapps.arrmatey.utils.mokoString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverBrowseSectionTabs(
    selectedSection: DiscoverBrowseSection,
    onSectionSelected: (DiscoverBrowseSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    PrimaryScrollableTabRow(
        selectedTabIndex = selectedSection.ordinal,
        modifier = modifier,
    ) {
        DiscoverBrowseSection.entries.forEach { section ->
            Tab(
                selected = section == selectedSection,
                onClick = { onSectionSelected(section) },
                modifier = Modifier.testTag("discover-section-tab-${section.name.lowercase()}"),
                text = { Text(mokoString(section.title)) },
            )
        }
    }
}
