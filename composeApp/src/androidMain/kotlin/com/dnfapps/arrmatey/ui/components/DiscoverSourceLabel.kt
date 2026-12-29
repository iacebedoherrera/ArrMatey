package com.dnfapps.arrmatey.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.utils.mokoString

@Composable
fun DiscoverSourceLabel(
    label: String? = null,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label ?: mokoString(MR.strings.discover_source_tmdb_seerr),
        modifier = modifier.testTag("discover-source-label"),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
