package com.dnfapps.arrmatey.notifications.webhook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dnfapps.arrmatey.arr.api.client.ConnectNotificationClient
import com.dnfapps.arrmatey.database.InstanceRepository
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.instances.model.InstanceType
import com.dnfapps.arrmatey.instances.usecase.GetArrInstanceRepositoryUseCase
import com.dnfapps.networking.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConnectWebhookSetupState(
    val isBusy: Boolean = false,
    val targetUrl: String? = null,
    val records: List<ConnectWebhookRecord> = emptyList(),
    val ownedRecord: ConnectWebhookRecord? = null,
    val message: ConnectWebhookMessage? = null,
    val isError: Boolean = false,
)

enum class ConnectWebhookMessage {
    InvalidRelayUrl,
    CredentialsRequired,
    NoWebhookFound,
    WebhookFound,
    TestSent,
    AlreadyConfigured,
    ExistingUnchanged,
    Configured,
    CreatedNotTracked,
    NotOwned,
    Enabled,
    Disabled,
    Removed,
    RemovedNotTracked,
    ConnectionUnavailable,
    DetectBeforeTest,
    PermissionDenied,
    OperationFailed,
}

class ConnectWebhookSetupViewModel(
    private val instanceRepository: InstanceRepository,
    private val ownershipStore: ConnectWebhookOwnershipStore,
    private val getArrInstanceRepositoryUseCase: GetArrInstanceRepositoryUseCase,
) : ViewModel() {
    val instances: StateFlow<List<Instance>> =
        instanceRepository.observeAllInstances()
            .map { allInstances ->
                allInstances.filter { it.type == InstanceType.Radarr || it.type == InstanceType.Sonarr }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _states = MutableStateFlow<Map<Long, ConnectWebhookSetupState>>(emptyMap())
    val states: StateFlow<Map<Long, ConnectWebhookSetupState>> = _states.asStateFlow()

    fun savedRelayBaseUrl(instance: Instance): String =
        ownershipStore.get(instance.id)?.destinationUrl?.substringBefore("/webhooks/").orEmpty()

    fun detect(instance: Instance, relayBaseUrl: String) {
        val destinationUrl = buildConnectWebhookDestination(instance, relayBaseUrl)
        if (destinationUrl == null) {
            updateState(instance.id) {
                it.copy(targetUrl = null, message = ConnectWebhookMessage.InvalidRelayUrl, isError = true)
            }
            return
        }
        launch(instance) { client ->
            when (val result =
                ConnectWebhookManager(client).detect(
                    destinationUrl,
                    instance.getEffectiveBaseUrl(),
                    ownershipStore.get(instance.id),
                )
            ) {
                is NetworkResult.Error -> updateFailure(instance.id, result.code)
                NetworkResult.Loading -> updateState(instance.id) { it.copy(isBusy = false) }
                is NetworkResult.Success -> {
                    updateState(instance.id) {
                        it.copy(
                            isBusy = false,
                            targetUrl = destinationUrl,
                            records = result.data.records,
                            ownedRecord = result.data.ownedRecord,
                            message =
                                if (result.data.records.isEmpty()) {
                                    ConnectWebhookMessage.NoWebhookFound
                                } else {
                                    ConnectWebhookMessage.WebhookFound
                                },
                            isError = false,
                        )
                    }
                }
            }
        }
    }

    fun test(
        instance: Instance,
        relayBaseUrl: String,
        username: String,
        password: String,
    ) {
        val config = config(instance, relayBaseUrl, username, password)
        if (config == null || username.isBlank() || password.isBlank()) {
            val message =
                if (config == null) ConnectWebhookMessage.InvalidRelayUrl else ConnectWebhookMessage.CredentialsRequired
            updateState(instance.id) {
                it.copy(targetUrl = config?.destinationUrl, message = message, isError = true)
            }
            return
        }
        updateState(instance.id) { it.copy(targetUrl = config.destinationUrl) }
        launch(instance) { client ->
            when (ConnectWebhookManager(client).test(config)) {
                is NetworkResult.Error -> updateFailure(instance.id, null)
                NetworkResult.Loading -> updateState(instance.id) { it.copy(isBusy = false) }
                is NetworkResult.Success -> updateState(instance.id) {
                    it.copy(isBusy = false, message = ConnectWebhookMessage.TestSent, isError = false)
                }
            }
        }
    }

    fun testExisting(instance: Instance) {
        val record = state(instance.id).ownedRecord ?: state(instance.id).records.firstOrNull()
        if (record == null) {
            updateState(instance.id) { it.copy(message = ConnectWebhookMessage.DetectBeforeTest, isError = true) }
            return
        }
        launch(instance) { client ->
            when (ConnectWebhookManager(client).testExisting(record)) {
                is NetworkResult.Error -> updateFailure(instance.id, null)
                NetworkResult.Loading -> updateState(instance.id) { it.copy(isBusy = false) }
                is NetworkResult.Success -> updateState(instance.id) {
                    it.copy(isBusy = false, message = ConnectWebhookMessage.TestSent, isError = false)
                }
            }
        }
    }

    fun configure(
        instance: Instance,
        relayBaseUrl: String,
        username: String,
        password: String,
        consentGiven: Boolean,
    ) {
        val config = config(instance, relayBaseUrl, username, password)
        if (config == null || username.isBlank() || password.isBlank()) {
            val message =
                if (config == null) ConnectWebhookMessage.InvalidRelayUrl else ConnectWebhookMessage.CredentialsRequired
            updateState(instance.id) {
                it.copy(targetUrl = config?.destinationUrl, message = message, isError = true)
            }
            return
        }
        updateState(instance.id) { it.copy(targetUrl = config.destinationUrl) }
        launch(instance) { client ->
            when (
                val result =
                    ConnectWebhookManager(client).setup(config, consentGiven, ownershipStore.get(instance.id))
            ) {
                is NetworkResult.Error -> updateFailure(instance.id, result.code)
                NetworkResult.Loading -> updateState(instance.id) { it.copy(isBusy = false) }
                is NetworkResult.Success -> when (val setup = result.data) {
                    is ConnectWebhookSetupResult.AlreadyExists -> updateState(instance.id) {
                        it.copy(
                            isBusy = false,
                            targetUrl = config.destinationUrl,
                            records = listOf(setup.record),
                            ownedRecord = setup.record.takeIf { setup.ownedByArrMatey },
                            message =
                                if (setup.ownedByArrMatey) {
                                    ConnectWebhookMessage.AlreadyConfigured
                                } else {
                                    ConnectWebhookMessage.ExistingUnchanged
                                },
                            isError = false,
                        )
                    }
                    is ConnectWebhookSetupResult.Created -> {
                        val notificationId = setup.record.id
                        if (notificationId == null) {
                            updateState(instance.id) {
                                it.copy(
                                    isBusy = false,
                                    message = ConnectWebhookMessage.CreatedNotTracked,
                                    isError = true,
                                )
                            }
                        } else {
                            val ownership = ConnectWebhookOwnership(
                                instanceId = instance.id,
                                notificationId = notificationId,
                                serverBaseUrl = instance.getEffectiveBaseUrl().trimEnd('/'),
                                destinationUrl = setup.record.destinationUrl ?: config.destinationUrl,
                            )
                            try {
                                ownershipStore.save(ownership)
                                updateState(instance.id) {
                                    it.copy(
                                        isBusy = false,
                                        targetUrl = config.destinationUrl,
                                        records = listOf(setup.record),
                                        ownedRecord = setup.record,
                                        message = ConnectWebhookMessage.Configured,
                                        isError = false,
                                    )
                                }
                            } catch (_: Exception) {
                                updateState(instance.id) {
                                    it.copy(
                                        isBusy = false,
                                        targetUrl = config.destinationUrl,
                                        records = listOf(setup.record),
                                        ownedRecord = null,
                                        message = ConnectWebhookMessage.CreatedNotTracked,
                                        isError = true,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun setEnabled(instance: Instance, enabled: Boolean) {
        val ownership = ownershipStore.get(instance.id)
        if (ownership == null) {
            updateState(instance.id) { it.copy(message = ConnectWebhookMessage.NotOwned, isError = true) }
            return
        }
        updateState(instance.id) { it.copy(targetUrl = ownership.destinationUrl) }
        launch(instance) { client ->
            when (
                val result =
                    ConnectWebhookManager(client).setEnabled(
                        ownership,
                        instance.getEffectiveBaseUrl(),
                        enabled,
                        saveOwnershipBeforeDisable = ownershipStore::save,
                    )
            ) {
                is NetworkResult.Error -> updateFailure(instance.id, result.code)
                NetworkResult.Loading -> updateState(instance.id) { it.copy(isBusy = false) }
                is NetworkResult.Success -> {
                    if (enabled) ownershipStore.save(ownership.copy(restoreEventNames = null))
                    updateState(instance.id) {
                        it.copy(
                            isBusy = false,
                            targetUrl = result.data.destinationUrl,
                            records = listOf(result.data),
                            ownedRecord = result.data,
                            message = if (enabled) ConnectWebhookMessage.Enabled else ConnectWebhookMessage.Disabled,
                            isError = false,
                        )
                    }
                }
            }
        }
    }

    fun rollback(instance: Instance, confirmed: Boolean) {
        val ownership = ownershipStore.get(instance.id)
        if (ownership == null) {
            updateState(instance.id) { it.copy(message = ConnectWebhookMessage.NotOwned, isError = true) }
            return
        }
        updateState(instance.id) { it.copy(targetUrl = ownership.destinationUrl) }
        launch(instance) { client ->
            when (
                val result =
                    ConnectWebhookManager(client).rollback(ownership, instance.getEffectiveBaseUrl(), confirmed)
            ) {
                is NetworkResult.Error -> updateFailure(instance.id, result.code)
                NetworkResult.Loading -> updateState(instance.id) { it.copy(isBusy = false) }
                is NetworkResult.Success -> {
                    try {
                        ownershipStore.clear(instance.id)
                        updateState(instance.id) {
                            it.copy(
                                isBusy = false,
                                targetUrl = ownership.destinationUrl,
                                records = emptyList(),
                                ownedRecord = null,
                                message = ConnectWebhookMessage.Removed,
                                isError = false,
                            )
                        }
                    } catch (_: Exception) {
                        updateState(instance.id) {
                            it.copy(isBusy = false, message = ConnectWebhookMessage.RemovedNotTracked, isError = true)
                        }
                    }
                }
            }
        }
    }

    private fun config(
        instance: Instance,
        relayBaseUrl: String,
        username: String,
        password: String,
    ): ConnectWebhookConfig? {
        val destinationUrl = buildConnectWebhookDestination(instance, relayBaseUrl) ?: return null
        return ConnectWebhookConfig(
            instanceId = (instance.notificationRelayId?.takeIf(String::isNotBlank) ?: instance.id.toString()),
            instanceType = instance.type.name.lowercase(),
            serverBaseUrl = instance.getEffectiveBaseUrl().trimEnd('/'),
            destinationUrl = destinationUrl,
            username = username,
            password = password,
        )
    }

    private fun launch(
        instance: Instance,
        action: suspend (ConnectNotificationClient) -> Unit,
    ) {
        val repository = getArrInstanceRepositoryUseCase(instance.id)
        val client = repository?.client as? ConnectNotificationClient
        if (client == null) {
            updateState(instance.id) { it.copy(message = ConnectWebhookMessage.ConnectionUnavailable, isError = true) }
            return
        }
        updateState(instance.id) { it.copy(isBusy = true, message = null, isError = false) }
        viewModelScope.launch {
            try {
                action(client)
            } catch (_: Exception) {
                updateState(instance.id) {
                    it.copy(isBusy = false, message = ConnectWebhookMessage.OperationFailed, isError = true)
                }
            }
        }
    }

    private fun state(instanceId: Long): ConnectWebhookSetupState =
        _states.value[instanceId] ?: ConnectWebhookSetupState()

    private fun updateState(
        instanceId: Long,
        transform: (ConnectWebhookSetupState) -> ConnectWebhookSetupState,
    ) {
        _states.update { current ->
            current + (instanceId to transform(current[instanceId] ?: ConnectWebhookSetupState()))
        }
    }

    private fun updateFailure(instanceId: Long, code: Int?) {
        val message = if (code == 401 || code == 403) {
            ConnectWebhookMessage.PermissionDenied
        } else {
            ConnectWebhookMessage.OperationFailed
        }
        updateState(instanceId) { it.copy(isBusy = false, message = message, isError = true) }
    }
}
