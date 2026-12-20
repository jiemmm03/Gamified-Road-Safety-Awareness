package com.example.gamifiedroadsafetyawareness.ui

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Wraps [content] in a Context and Configuration whose resources are overridden to [languageCode] — every
 * `stringResource()` call inside resolves against that locale and recomposes instantly when
 * [languageCode] changes, with no Activity recreation (which would blow away RoadSafetyApp's
 * in-memory navigation stack).
 */
@Composable
fun ProvideLocalizedContext(languageCode: String, content: @Composable () -> Unit) {
    val baseContext = LocalContext.current
    val baseConfiguration = androidx.compose.ui.platform.LocalConfiguration.current
    val localizedContext = remember(baseContext, baseConfiguration, languageCode) {
        val locale = Locale.forLanguageTag(languageCode)
        Locale.setDefault(locale)
        val configuration = Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        LocalizedContextWrapper(baseContext, baseContext.createConfigurationContext(configuration))
    }
    val localizedConfiguration = remember(localizedContext) {
        localizedContext.resources.configuration
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfiguration
    ) {
        content()
    }
}

/**
 * The Activity's own context with only its resources (strings, configuration) swapped for the
 * chosen language.
 *
 * A context made by createConfigurationContext() alone is not linked to the Activity, so anything
 * that looks for the Activity through LocalContext failed: rememberLauncherForActivityResult threw
 * "No ActivityResultRegistryOwner was provided" (the ID verification crash), and startActivity from
 * the export buttons had no Activity to start from. Wrapping keeps the Activity reachable.
 */
private class LocalizedContextWrapper(base: Context, private val localized: Context) : ContextWrapper(base) {
    override fun getResources(): Resources = localized.resources
    override fun getAssets(): AssetManager = localized.assets
}
