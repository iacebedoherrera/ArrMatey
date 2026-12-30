package com.dnfapps.arrmatey.tmdb.api.model

import kotlinx.serialization.Serializable

@Serializable
data class TmdbChangesResponse(
    val changes: List<TmdbFieldChange> = emptyList(),
)

@Serializable
data class TmdbFieldChange(
    val key: String = "",
    val items: List<TmdbFieldChangeItem> = emptyList(),
)

@Serializable
data class TmdbFieldChangeItem(
    val time: String? = null,
)
