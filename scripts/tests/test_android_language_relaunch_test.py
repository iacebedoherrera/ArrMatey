import unittest
import xml.etree.ElementTree as ET
from unittest.mock import Mock, call, patch

from scripts.android_language_relaunch_test import (
    AndroidDevice,
    DEVICE_UI_XML,
    UI_XML_DIAGNOSTIC_LIMIT,
    UiHierarchyUnavailableError,
    UiHierarchyParseError,
    app_language_is_selected,
    label_is_visible,
    wait_for,
)


class AppLanguageRelaunchSemanticsTest(unittest.TestCase):
    def test_reads_selection_from_separate_compose_labels(self):
        root = ET.fromstring(
            '<hierarchy><node><node text="App language"/><node text="Español (España)"/></node></hierarchy>',
        )

        self.assertTrue(app_language_is_selected(root, "Español (España)"))

    def test_reads_selection_from_combined_compose_label(self):
        root = ET.fromstring('<hierarchy><node text="App language, Español (España)"/></hierarchy>')

        self.assertTrue(app_language_is_selected(root, "Español (España)"))

    def test_does_not_accept_a_different_selected_language(self):
        root = ET.fromstring(
            '<hierarchy><node><node text="App language"/><node text="English"/></node></hierarchy>',
        )

        self.assertFalse(app_language_is_selected(root, "Español (España)"))


class WaitForUiHierarchyTest(unittest.TestCase):
    def test_dump_ui_clears_previous_file_and_uses_device_local_temporary_path(self):
        device = AndroidDevice()

        with (
            patch.object(
                device,
                "shell",
                side_effect=["", f"UI hierchary dumped to: {DEVICE_UI_XML}", ""],
            ) as shell,
            patch.object(device, "adb", return_value="<hierarchy />") as adb,
        ):
            root = device.dump_ui()

        self.assertEqual(root.tag, "hierarchy")
        self.assertEqual(DEVICE_UI_XML, "/data/local/tmp/am05-language-relaunch-window.xml")
        self.assertEqual(
            shell.call_args_list,
            [
                call("rm", "-f", DEVICE_UI_XML),
                call("uiautomator", "dump", "--compressed", DEVICE_UI_XML, timeout=60, include_stderr=True),
                call("test", "-s", DEVICE_UI_XML),
            ],
        )
        adb.assert_called_once_with("exec-out", "cat", DEVICE_UI_XML)

    def test_dump_ui_reports_dump_failure_output_without_reading_stale_xml(self):
        device = AndroidDevice()
        dump_output = f"uiautomator dump failed for {DEVICE_UI_XML}"

        with (
            patch.object(
                device,
                "shell",
                side_effect=["", dump_output, RuntimeError("file is missing")],
            ) as shell,
            patch.object(device, "adb") as adb,
        ):
            with self.assertRaises(RuntimeError) as raised:
                device.dump_ui()

        self.assertIn(dump_output, str(raised.exception))
        self.assertIn("file is missing", str(raised.exception))
        adb.assert_not_called()
        self.assertEqual(shell.call_count, 3)

    def test_dump_ui_reports_transport_error_instead_of_treating_it_as_xml(self):
        device = AndroidDevice()
        transport_error = f"cat: {DEVICE_UI_XML}: Transport endpoint is not connected"

        with (
            patch.object(device, "shell", return_value=""),
            patch.object(device, "adb", return_value=transport_error),
        ):
            with self.assertRaises(RuntimeError) as raised:
                device.dump_ui()

        self.assertIn("Transport endpoint is not connected", str(raised.exception))
        self.assertNotIsInstance(raised.exception, UiHierarchyParseError)

    def test_dump_ui_uses_compressed_hierarchy_and_captures_diagnostics_after_sigkill(self):
        device = AndroidDevice()

        with patch.object(
            device,
            "shell",
            side_effect=[
                "",
                RuntimeError(f"adb shell uiautomator dump {DEVICE_UI_XML} failed (137): "),
                "E AndroidRuntime: java.lang.StackOverflowError",
            ],
        ) as shell:
            with self.assertRaises(RuntimeError) as raised:
                device.dump_ui()

        self.assertIn("failed (137)", str(raised.exception))
        self.assertIn("StackOverflowError", str(raised.exception))
        self.assertEqual(
            shell.call_args_list,
            [
                call("rm", "-f", DEVICE_UI_XML),
                call("uiautomator", "dump", "--compressed", DEVICE_UI_XML, timeout=60, include_stderr=True),
                call("logcat", "-d", "-t", "200", check=False),
            ],
        )

    def test_dump_ui_classifies_null_root_as_transient_unavailability(self):
        device = AndroidDevice()

        with patch.object(
            device,
            "shell",
            side_effect=[
                "",
                "ERROR: null root node returned by UiTestAutomationBridge.",
                RuntimeError("file is missing"),
            ],
        ):
            with self.assertRaises(UiHierarchyUnavailableError) as raised:
                device.dump_ui()

        self.assertIn("null root node", str(raised.exception))

    def test_adb_can_return_stderr_for_successful_commands_when_requested(self):
        device = AndroidDevice()
        stderr = "ERROR: null root node returned by UiTestAutomationBridge."

        with patch(
            "scripts.android_language_relaunch_test.subprocess.run",
            return_value=Mock(
                stdout="",
                stderr=stderr,
                returncode=0,
            ),
        ):
            output = device.shell("uiautomator", "dump", include_stderr=True)

        self.assertEqual(output, stderr)

    def test_dump_ui_identifies_empty_hierarchy_output(self):
        device = AndroidDevice()

        with patch.object(device, "shell"), patch.object(device, "adb", return_value=""):
            with self.assertRaises(UiHierarchyParseError) as raised:
                device.dump_ui()

        self.assertEqual(raised.exception.content_excerpt, "<vacío>")
        self.assertIn("no es XML válido", str(raised.exception))

    def test_dump_ui_retains_truncated_content_for_parse_errors(self):
        raw_output = "not XML " * 100
        device = AndroidDevice()

        with patch.object(device, "shell"), patch.object(device, "adb", return_value=raw_output):
            with self.assertRaises(UiHierarchyParseError) as raised:
                device.dump_ui()

        self.assertIn("not XML", str(raised.exception))
        self.assertIn("…", raised.exception.content_excerpt)
        self.assertLessEqual(len(raised.exception.content_excerpt), UI_XML_DIAGNOSTIC_LIMIT + 1)

    def test_wait_for_retries_transient_invalid_hierarchy_until_match(self):
        device = Mock()
        screen = ET.fromstring('<hierarchy><node text="Open navigation menu"/></hierarchy>')
        device.dump_ui.side_effect = [
            UiHierarchyParseError("loading", ET.ParseError("no element found")),
            screen,
        ]

        with (
            patch(
                "scripts.android_language_relaunch_test.time.monotonic",
                side_effect=[0.0, 0.1, 0.2],
            ),
            patch("scripts.android_language_relaunch_test.time.sleep"),
        ):
            result = wait_for(
                device,
                lambda root: label_is_visible(root, "Open navigation menu"),
                "el menú de navegación",
                timeout=1,
            )

        self.assertIs(result, screen)
        self.assertEqual(device.dump_ui.call_count, 2)

    def test_wait_for_retries_when_android_has_not_exposed_the_active_root_yet(self):
        device = Mock()
        screen = ET.fromstring('<hierarchy><node text="Open navigation menu"/></hierarchy>')
        device.dump_ui.side_effect = [UiHierarchyUnavailableError("null root node"), screen]

        with (
            patch(
                "scripts.android_language_relaunch_test.time.monotonic",
                side_effect=[0.0, 0.1, 0.2],
            ),
            patch("scripts.android_language_relaunch_test.time.sleep"),
        ):
            result = wait_for(
                device,
                lambda root: label_is_visible(root, "Open navigation menu"),
                "el inicio",
                timeout=1,
            )

        self.assertIs(result, screen)
        self.assertEqual(device.dump_ui.call_count, 2)

    def test_wait_for_times_out_with_last_invalid_hierarchy_and_never_matches_it(self):
        device = Mock()
        invalid_output = "not XML " * 100
        device.dump_ui.side_effect = UiHierarchyParseError(
            invalid_output,
            ET.ParseError("syntax error: line 1, column 0"),
        )

        with (
            patch(
                "scripts.android_language_relaunch_test.time.monotonic",
                side_effect=[0.0, 0.1, 0.5, 1.1],
            ),
            patch("scripts.android_language_relaunch_test.time.sleep"),
        ):
            with self.assertRaises(AssertionError) as raised:
                wait_for(device, lambda _root: True, "la pantalla inicial", timeout=1)

        diagnostic = str(raised.exception)
        self.assertIn("Tiempo agotado esperando la pantalla inicial", diagnostic)
        self.assertIn("último error de jerarquía", diagnostic)
        self.assertIn("syntax error: line 1, column 0", diagnostic)
        self.assertIn("not XML", diagnostic)
        self.assertIn("…", diagnostic)
        self.assertEqual(device.dump_ui.call_count, 2)


if __name__ == "__main__":
    unittest.main()
