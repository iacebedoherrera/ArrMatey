package com.dnfapps.arrmatey.notifications

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

internal class FcmInstallationHttpException(val statusCode: Int) : IOException("FCM installation request failed with HTTP $statusCode")

internal interface FcmInstallationEndpoint {
    fun enroll(
        relayBaseUrl: String,
        enrollmentKey: String,
        installationId: String,
        managementCredential: String,
        token: String,
    )

    fun rotate(
        relayBaseUrl: String,
        installationId: String,
        managementCredential: String,
        token: String,
    )

    fun revoke(
        relayBaseUrl: String,
        installationId: String,
        managementCredential: String,
    )
}

internal class FcmInstallationClient : FcmInstallationEndpoint {
    override fun enroll(
        relayBaseUrl: String,
        enrollmentKey: String,
        installationId: String,
        managementCredential: String,
        token: String,
    ) {
        requireValidInstallationId(installationId)
        requireValidManagementCredential(managementCredential)
        requireValidRegistrationToken(token)
        request(
            relayBaseUrl = relayBaseUrl,
            path = "/fcm/installations",
            method = "POST",
            bearerCredential = enrollmentKey,
            body = JSONObject()
                .put("installationId", installationId)
                .put("managementCredential", managementCredential)
                .put("token", token)
                .toString(),
        )
    }

    override fun rotate(
        relayBaseUrl: String,
        installationId: String,
        managementCredential: String,
        token: String,
    ) {
        requireValidInstallationId(installationId)
        requireValidManagementCredential(managementCredential)
        requireValidRegistrationToken(token)
        request(
            relayBaseUrl = relayBaseUrl,
            path = "/fcm/installations/$installationId",
            method = "PUT",
            bearerCredential = managementCredential,
            body = JSONObject().put("token", token).toString(),
        )
    }

    override fun revoke(
        relayBaseUrl: String,
        installationId: String,
        managementCredential: String,
    ) {
        requireValidInstallationId(installationId)
        requireValidManagementCredential(managementCredential)
        request(
            relayBaseUrl = relayBaseUrl,
            path = "/fcm/installations/$installationId",
            method = "DELETE",
            bearerCredential = managementCredential,
        )
    }

    private fun request(
        relayBaseUrl: String,
        path: String,
        method: String,
        bearerCredential: String,
        body: String? = null,
    ) {
        val baseUrl = normalizeFcmRelayBaseUrl(relayBaseUrl)
        val connection = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONNECT_TIMEOUT_MILLIS
            readTimeout = READ_TIMEOUT_MILLIS
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $bearerCredential")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }

        try {
            if (body != null) {
                connection.outputStream.use { output -> output.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val statusCode = connection.responseCode
            if (statusCode !in 200..299) throw FcmInstallationHttpException(statusCode)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val CONNECT_TIMEOUT_MILLIS = 10_000
        const val READ_TIMEOUT_MILLIS = 20_000
    }
}

internal fun normalizeFcmRelayBaseUrl(value: String): String {
    val uri = URI.create(value.trim())
    val loopback = uri.host in LOOPBACK_HOSTS
    require(uri.scheme.equals("https", ignoreCase = true) || (uri.scheme.equals("http", ignoreCase = true) && loopback)) {
        "FCM relay must use HTTPS except on loopback"
    }
    require(!uri.host.isNullOrBlank() && uri.userInfo == null && uri.query == null && uri.fragment == null) {
        "Invalid FCM relay URL"
    }
    return uri.toASCIIString().trimEnd('/')
}

private fun requireValidInstallationId(value: String) {
    require(value.matches(INSTALLATION_ID_PATTERN)) { "Invalid FCM installation id" }
}

private fun requireValidManagementCredential(value: String) {
    require(value.matches(MANAGEMENT_CREDENTIAL_PATTERN)) { "Invalid FCM installation credential" }
}

private fun requireValidRegistrationToken(value: String) {
    require(value.isNotBlank() && value.length <= MAX_FCM_TOKEN_CHARS && value.none { it.isWhitespace() || Character.isISOControl(it) })
}

private const val MAX_FCM_TOKEN_CHARS = 4096
private val INSTALLATION_ID_PATTERN = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
private val MANAGEMENT_CREDENTIAL_PATTERN = Regex("[A-Za-z0-9_-]{43}")
private val LOOPBACK_HOSTS = setOf("localhost", "127.0.0.1", "::1")
