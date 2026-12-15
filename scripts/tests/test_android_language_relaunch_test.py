import unittest
import xml.etree.ElementTree as ET
from unittest.mock import Mock, patch

from scripts.android_language_relaunch_test import (
    AndroidDevice,
    UI_XML_DIAGNOSTIC_LIMIT,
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
        self.assertIn("última jerarquía inválida", diagnostic)
        self.assertIn("syntax error: line 1, column 0", diagnostic)
        self.assertIn("not XML", diagnostic)
        self.assertIn("…", diagnostic)
        self.assertEqual(device.dump_ui.call_count, 2)


if __name__ == "__main__":
    unittest.main()
