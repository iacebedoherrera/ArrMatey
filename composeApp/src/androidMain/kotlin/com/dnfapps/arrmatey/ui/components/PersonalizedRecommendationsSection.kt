package com.dnfapps.arrmatey.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dnfapps.arrmatey.discover.model.PersonalizedRecommendationsState
import com.dnfapps.arrmatey.discover.model.RecommendationFallbackReason
import com.dnfapps.arrmatey.discover.model.RecommendationReason
import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.utils.mokoString

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PersonalizedRecommendationsSection(
    state: PersonalizedRecommendationsState,
    onConsentToggle: (Boolean) -> Unit,
    onItemClick: (DiscoverResult) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = mokoString(MR.strings.discover_personalized_recommendations),
                    style = MaterialTheme.typography.titleMedium,
                )
                val profileLabel = state.profileDisplayName?.let { profileName ->
                    mokoString(MR.strings.discover_recommendation_profile, profileName)
                } ?: state.profileAccountId?.let { accountId ->
                    mokoString(MR.strings.discover_recommendation_account_id, accountId)
                }
                profileLabel?.let { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (state.canEnableConsent || state.consentEnabled) {
                TextButton(onClick = { onConsentToggle(!state.consentEnabled) }) {
                    Text(
                        text = mokoString(
                            if (state.consentEnabled) {
                                MR.strings.discover_recommendations_disable
                            } else {
                                MR.strings.discover_recommendations_enable
                            },
                        ),
                    )
                }
            }
        }

        if (!state.isPersonalized) {
            Text(
                text = mokoString(
                    if (state.isLoading) {
                        MR.strings.discover_recommendations_loading
                    } else {
                        state.fallbackReason.descriptionResource()
                    },
                ),
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (state.isLoading && state.items.isEmpty()) {
            LoadingIndicator(modifier = Modifier.padding(horizontal = 16.dp))
        } else if (state.items.isEmpty()) {
            Text(
                text = mokoString(MR.strings.discover_recommendations_empty),
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = state.items,
                    key = { recommendation -> "${recommendation.media.mediaType}_${recommendation.media.id}" },
                ) { recommendation ->
                    Column(
                        modifier = Modifier.width(120.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PosterItem(
                            item = recommendation.media,
                            modifier = Modifier.fillMaxWidth(),
                            onItemClick = onItemClick,
                        )
                        Text(
                            text = mokoString(recommendation.reason.descriptionResource()),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                }
            }
        }
    }
}

private fun RecommendationFallbackReason.descriptionResource() = when (this) {
    RecommendationFallbackReason.CONSENT_REQUIRED -> MR.strings.discover_recommendations_consent_required
    RecommendationFallbackReason.IDENTITY_UNVERIFIED -> MR.strings.discover_recommendations_identity_unverified
    RecommendationFallbackReason.HISTORY_UNAVAILABLE -> MR.strings.discover_recommendations_history_unavailable
    RecommendationFallbackReason.INSUFFICIENT_HISTORY -> MR.strings.discover_recommendations_insufficient_history
    RecommendationFallbackReason.GENERAL_CATALOG -> MR.strings.discover_recommendations_general
}

private fun RecommendationReason.descriptionResource() = when (this) {
    RecommendationReason.GENRE -> MR.strings.discover_recommendation_reason_genre
    RecommendationReason.PEOPLE -> MR.strings.discover_recommendation_reason_people
    RecommendationReason.RECENT -> MR.strings.discover_recommendation_reason_recent
    RecommendationReason.RATING -> MR.strings.discover_recommendation_reason_rating
    RecommendationReason.MATCH -> MR.strings.discover_recommendation_reason_match
    RecommendationReason.GENERAL -> MR.strings.discover_recommendation_reason_general
}
