package com.dnfapps.arrmatey.utils

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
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
import androidx.compose.ui.test.performTextInput
import com.dnfapps.arrmatey.model.AppLanguage
import com.dnfapps.arrmatey.model.AppLanguageLocalization
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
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
                var formValue by remember { mutableStateOf("") }
                val label = mokoString(MR.strings.app_language)
                SideEffect { recompositions.incrementAndGet() }

                Column {
                    Text(label)
                    TextField(
                        value = formValue,
                        onValueChange = { formValue = it },
                        modifier = Modifier.testTag("language-form-field"),
                    )
                }
            }
        }

        composeRule.onNodeWithText("App language").assertExists()
        composeRule.onNodeWithTag("language-form-field").performTextInput("retained value")
        composeRule.waitForIdle()
        val recompositionsBeforeChange = recompositions.get()

        composeRule.runOnUiThread {
            AppLanguageLocalization.apply(AppLanguage.SpanishEs)
            language.value = AppLanguage.SpanishEs
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("App language").assertExists()
        composeRule.onNodeWithTag("language-form-field").assertTextEquals("retained value")
        assertTrue(recompositions.get() > recompositionsBeforeChange)
    }
}
