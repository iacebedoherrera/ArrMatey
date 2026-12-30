package com.dnfapps.arrmatey.model

import java.util.Locale

internal actual fun currentSystemLanguageTag(): String? = Locale.getDefault().toLanguageTag()
