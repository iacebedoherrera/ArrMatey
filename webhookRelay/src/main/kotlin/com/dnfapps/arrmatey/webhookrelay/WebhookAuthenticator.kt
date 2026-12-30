package com.dnfapps.arrmatey.webhookrelay

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64

object WebhookAuthenticator {
    private const val MAX_HEADER_LENGTH = 8_192

    fun matches(authorization: String?, instance: WebhookInstance): Boolean {
        if (authorization == null || authorization.length > MAX_HEADER_LENGTH) return false
        val encoded = authorization.trim().takeIf { it.startsWith("Basic ", ignoreCase = true) }?.substringAfter(' ')
            ?: return false
        val actual = try {
            Base64.getDecoder().decode(encoded)
        } catch (_: IllegalArgumentException) {
            return false
        }
        val expected = "${instance.username}:${instance.password}".toByteArray(StandardCharsets.UTF_8)
        return MessageDigest.isEqual(actual, expected)
    }
}
