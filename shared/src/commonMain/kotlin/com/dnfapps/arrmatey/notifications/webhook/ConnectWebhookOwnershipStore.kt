package com.dnfapps.arrmatey.notifications.webhook

interface ConnectWebhookOwnershipStore {
    fun get(instanceId: Long): ConnectWebhookOwnership?

    fun save(ownership: ConnectWebhookOwnership)

    fun clear(instanceId: Long)
}
