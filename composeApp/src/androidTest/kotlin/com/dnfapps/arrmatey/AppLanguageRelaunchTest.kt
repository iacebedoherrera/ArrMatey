package com.dnfapps.arrmatey

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Process
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dnfapps.arrmatey.features.ReleaseNotes
import com.dnfapps.arrmatey.model.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class AppLanguageRelaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun selectSpanish() {
        openHomeIfOnboardingIsVisible()
        dismissReleaseNotesIfVisible()
        openLanguageSettings()

        composeRule.onNodeWithText(APP_LANGUAGE_LABEL).performClick()
        composeRule.onNodeWithText(SPANISH_LANGUAGE_LABEL).performClick()
        waitForText(SPANISH_LANGUAGE_LABEL)
        assertLanguageSettingVisible()

        writePhaseEvidence(
            phase = "selectSpanish",
            screenshotFileName = "selectSpanish.png",
            visibleLabels = observedLanguageSettingLabels(),
        )
    }

    @Test
    fun verifyPersistedSpanish() {
        waitForNavigationMenu()
        openLanguageSettings()
        assertLanguageSettingVisible()

        writePhaseEvidence(
            phase = "verifyPersistedSpanish",
            screenshotFileName = "verifyPersistedSpanish.png",
            visibleLabels = observedLanguageSettingLabels(),
        )
    }

    private fun openHomeIfOnboardingIsVisible() {
        composeRule.waitUntil(timeoutMillis = UI_WAIT_TIMEOUT_MILLIS) {
            hasText(ONBOARDING_SKIP_LABEL) || hasContentDescription(OPEN_NAVIGATION_MENU_LABEL)
        }
        if (hasText(ONBOARDING_SKIP_LABEL)) {
            composeRule.onNodeWithText(ONBOARDING_SKIP_LABEL).performClick()
            waitForNavigationMenu()
        }
        waitForNavigationMenu()
    }

    private fun dismissReleaseNotesIfVisible() {
        if (!hasText(ReleaseNotes.latestUpdate.version)) return

        composeRule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitUntil(timeoutMillis = UI_WAIT_TIMEOUT_MILLIS) {
            !hasText(ReleaseNotes.latestUpdate.version)
        }
        waitForNavigationMenu()
    }

    private fun openLanguageSettings() {
        composeRule.onNodeWithContentDescription(OPEN_NAVIGATION_MENU_LABEL).performClick()
        composeRule.onNodeWithText(SETTINGS_LABEL).performClick()
        composeRule.onNodeWithText(USER_INTERFACE_LABEL).performClick()
        waitForText(APP_LANGUAGE_LABEL)
    }

    private fun assertLanguageSettingVisible() {
        composeRule.onNodeWithText(USER_INTERFACE_LABEL).assertIsDisplayed()
        composeRule.onNodeWithText(APP_LANGUAGE_LABEL).assertIsDisplayed()
        composeRule.onNodeWithText(SPANISH_LANGUAGE_LABEL).assertIsDisplayed()
    }

    private fun observedLanguageSettingLabels(): List<String> = listOf(
        USER_INTERFACE_LABEL,
        APP_LANGUAGE_LABEL,
        SPANISH_LANGUAGE_LABEL,
    ).map { expectedLabel ->
        composeRule
            .onNodeWithText(expectedLabel)
            .fetchSemanticsNode()
            .config
            .getOrElse(SemanticsProperties.Text) { emptyList() }
            .firstOrNull { it.text == expectedLabel }
            ?.text
            ?: error("El nodo Compose visible no expone el texto esperado: $expectedLabel")
    }

    private fun writePhaseEvidence(
        phase: String,
        screenshotFileName: String,
        visibleLabels: List<String>,
    ) {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        val process = targetProcessIdentity(targetContext)
        val evidenceDirectory = File(targetContext.filesDir, EVIDENCE_DIRECTORY)
        check(evidenceDirectory.mkdirs() || evidenceDirectory.isDirectory) {
            "No se pudo crear el directorio de evidencia de idioma: $evidenceDirectory"
        }

        val screenshotFile = File(evidenceDirectory, screenshotFileName)
        val screenshot =
            InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
                ?: error("No se pudo capturar la pantalla Android para $phase")
        check(
            FileOutputStream(screenshotFile).use { output ->
                screenshot.compress(Bitmap.CompressFormat.PNG, 100, output)
            },
        ) {
            "No se pudo guardar la captura de pantalla para $phase"
        }

        val evidence =
            JSONObject()
                .put("phase", phase)
                .put("pid", process.pid)
                .put("start_time_ticks", process.startTimeTicks)
                .put("visible_labels", JSONArray(visibleLabels))
                .put("selected_language", SPANISH_LANGUAGE_LABEL)
                .put("storage_code", AppLanguage.SpanishEs.storageCode)
                .put("screenshot", screenshotFileName)
        File(evidenceDirectory, "$phase.json").writeText(evidence.toString())
    }

    private fun targetProcessIdentity(targetContext: Context): TargetProcessIdentity {
        val targetUid = targetContext.applicationInfo.uid
        val pid =
            if (Process.myUid() == targetUid) {
                Process.myPid()
            } else {
                val processName = targetContext.applicationInfo.processName ?: targetContext.packageName
                targetContext
                    .getSystemService(ActivityManager::class.java)
                    .runningAppProcesses
                    ?.firstOrNull { it.processName == processName }
                    ?.pid
                    ?: error("No se encontró el proceso de la aplicación objetivo ($processName)")
            }
        val stat = File("/proc/$pid/stat").readText()
        val fieldsAfterCommand = stat.substringAfterLast(')').trim().split(WHITESPACE)
        val startTimeTicks =
            fieldsAfterCommand
                .getOrNull(PROC_STAT_START_TIME_INDEX)
                ?.toLongOrNull()
                ?: error("No se pudo leer start_time_ticks del proceso Android $pid")

        return TargetProcessIdentity(pid = pid, startTimeTicks = startTimeTicks)
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = UI_WAIT_TIMEOUT_MILLIS) { hasText(text) }
    }

    private fun waitForNavigationMenu() {
        composeRule.waitUntil(timeoutMillis = UI_WAIT_TIMEOUT_MILLIS) {
            hasContentDescription(OPEN_NAVIGATION_MENU_LABEL)
        }
    }

    private fun hasText(text: String) = composeRule
        .onAllNodesWithText(text)
        .fetchSemanticsNodes(atLeastOneRootRequired = false)
        .isNotEmpty()

    private fun hasContentDescription(description: String) = composeRule
        .onAllNodesWithContentDescription(description)
        .fetchSemanticsNodes(atLeastOneRootRequired = false)
        .isNotEmpty()

    private data class TargetProcessIdentity(
        val pid: Int,
        val startTimeTicks: Long,
    )

    private companion object {
        const val APP_LANGUAGE_LABEL = "App language"
        const val EVIDENCE_DIRECTORY = "am05-language-relaunch"
        const val OPEN_NAVIGATION_MENU_LABEL = "Open navigation menu"
        const val ONBOARDING_SKIP_LABEL = "Skip"
        const val SETTINGS_LABEL = "Settings"
        const val SPANISH_LANGUAGE_LABEL = "Español (España)"
        const val UI_WAIT_TIMEOUT_MILLIS = 30_000L
        const val USER_INTERFACE_LABEL = "User Interface"
        const val PROC_STAT_START_TIME_INDEX = 19
        val WHITESPACE = Regex("\\s+")
    }
}
