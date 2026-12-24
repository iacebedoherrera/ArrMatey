package com.dnfapps.arrmatey.notifications

object NotificationEventKey {
    private val pattern = Regex("^(radarr|sonarr):[A-Za-z0-9._-]{1,64}:[a-f0-9]{64}$")

    fun create(
        source: String,
        remoteInstanceId: String,
        eventId: String,
    ): String = "$source:$remoteInstanceId:$eventId"

    fun isValid(value: String): Boolean = pattern.matches(value)
}
