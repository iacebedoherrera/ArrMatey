package com.dnfapps.arrmatey.model

import platform.Foundation.NSLocale

internal actual fun currentSystemLanguageTag(): String? =
    (NSLocale.preferredLanguages.firstOrNull() as? String)
        ?: NSLocale.currentLocale.localeIdentifier
