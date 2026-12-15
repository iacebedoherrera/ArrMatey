import unittest
import xml.etree.ElementTree as ET

from scripts.android_language_relaunch_test import app_language_is_selected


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


if __name__ == "__main__":
    unittest.main()
