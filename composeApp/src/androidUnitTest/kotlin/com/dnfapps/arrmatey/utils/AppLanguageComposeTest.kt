package com.dnfapps.arrmatey.utils

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.dnfapps.arrmatey.model.AppLanguage
import com.dnfapps.arrmatey.model.AppLanguageLocalization
import com.dnfapps.arrmatey.ui.components.SettingsGroup
import com.dnfapps.arrmatey.ui.screens.settings.AppLanguageSelectorItem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class AppLanguageComposeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun languageChangeRecomposesResourcesAndPreservesFormState() {
        val language = mutableStateOf(AppLanguage.English)
        val recompositions = AtomicInteger()

        AppLanguageLocalization.apply(AppLanguage.English)
        composeRule.setContent {
            CompositionLocalProvider(
                LocalAppLanguage provides language.value,
                LocalInspectionMode provides true,
            ) {
                MaterialTheme {
                    var formValue by remember { mutableStateOf("") }
                    SideEffect { recompositions.incrementAndGet() }

                    Column {
                        SettingsGroup(
                            items =
                                listOf(
                                    AppLanguageSelectorItem(language.value) { selectedLanguage ->
                                        AppLanguageLocalization.apply(selectedLanguage)
                                        language.value = selectedLanguage
                                    },
                                ),
                        )
                        TextField(
                            value = formValue,
                            onValueChange = { formValue = it },
                            modifier = Modifier.testTag("language-form-field"),
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("English").assertExists()
        composeRule.onNodeWithTag("language-form-field").performTextInput("retained value")
        composeRule.waitForIdle()
        val recompositionsBeforeChange = recompositions.get()

        composeRule.onNodeWithText("App language").performClick()
        composeRule.onNodeWithText("Español (España)").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Español (España)").assertExists()
        composeRule.onNodeWithText("App language").assertExists()
        composeRule.onNodeWithTag("language-form-field").assertTextEquals("retained value")
        assertTrue(recompositions.get() > recompositionsBeforeChange)
    }
}
