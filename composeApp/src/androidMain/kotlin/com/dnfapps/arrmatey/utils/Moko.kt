package com.dnfapps.arrmatey.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.dnfapps.arrmatey.model.AppLanguage
import dev.icerock.moko.resources.PluralsResource
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.Plural
import dev.icerock.moko.resources.desc.PluralFormatted
import dev.icerock.moko.resources.desc.Resource
import dev.icerock.moko.resources.desc.ResourceFormatted
import dev.icerock.moko.resources.desc.StringDesc
import org.koin.compose.koinInject

val LocalAppLanguage = compositionLocalOf { AppLanguage.System }

@Composable
fun mokoString(resource: StringResource): String {
    val appLanguage = LocalAppLanguage.current
    val configuration = LocalConfiguration.current
    if (LocalInspectionMode.current) {
        val context = LocalContext.current
        return remember(resource, appLanguage, configuration, context) {
            StringDesc.Resource(resource).toString(context)
        }
    }
    val moko: MokoStrings = koinInject()
    return remember(resource, appLanguage, configuration) { moko.getString(resource) }
}

@Composable
fun mokoString(
    resource: StringResource,
    vararg formatArgs: Any,
): String {
    val appLanguage = LocalAppLanguage.current
    val configuration = LocalConfiguration.current
    if (LocalInspectionMode.current) {
        val context = LocalContext.current
        val args = formatArgs.toList()
        return remember(resource, appLanguage, configuration, args, context) {
            StringDesc.ResourceFormatted(resource, args).toString(context)
        }
    }
    val moko: MokoStrings = koinInject()
    val args = formatArgs.toList()
    return remember(resource, appLanguage, configuration, args) { moko.getString(resource, args) }
}

@Composable
fun mokoPlural(
    resource: PluralsResource,
    quantity: Int,
): String {
    val appLanguage = LocalAppLanguage.current
    val configuration = LocalConfiguration.current
    if (LocalInspectionMode.current) {
        val context = LocalContext.current
        return remember(resource, appLanguage, configuration, quantity, context) {
            StringDesc.Plural(resource, quantity).toString(context)
        }
    }
    val moko: MokoStrings = koinInject()
    return remember(resource, appLanguage, configuration, quantity) {
        moko.getPlural(resource, quantity, listOf(quantity))
    }
}

@Composable
fun mokoPlural(
    resource: PluralsResource,
    quantity: Long,
): String {
    val appLanguage = LocalAppLanguage.current
    val configuration = LocalConfiguration.current
    if (LocalInspectionMode.current) {
        val context = LocalContext.current
        return remember(resource, appLanguage, configuration, quantity, context) {
            StringDesc.Plural(resource, quantity.toInt()).toString(context)
        }
    }
    val moko: MokoStrings = koinInject()
    return remember(resource, appLanguage, configuration, quantity) {
        moko.getPlural(resource, quantity.toInt(), listOf(quantity.toInt()))
    }
}

@Composable
fun mokoPlural(
    resource: PluralsResource,
    quantity: Int,
    vararg formatArgs: Any,
): String {
    val appLanguage = LocalAppLanguage.current
    val configuration = LocalConfiguration.current
    if (LocalInspectionMode.current) {
        val context = LocalContext.current
        val args = formatArgs.toList()
        return remember(resource, appLanguage, configuration, quantity, args, context) {
            StringDesc.PluralFormatted(resource, quantity, args).toString(context)
        }
    }
    val moko: MokoStrings = koinInject()
    val args = formatArgs.toList()
    return remember(resource, appLanguage, configuration, quantity, args) {
        moko.getPlural(resource, quantity, args)
    }
}
