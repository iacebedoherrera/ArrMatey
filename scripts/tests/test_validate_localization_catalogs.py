import tempfile
import unittest
from pathlib import Path

from scripts.validate_localization_catalogs import placeholder_signature, validate_catalogs


class LocalizationCatalogValidationTest(unittest.TestCase):
    def setUp(self):
        self.temporary_directory = tempfile.TemporaryDirectory()
        self.resources = Path(self.temporary_directory.name)
        self.base = self.resources / "base"
        self.locale = self.resources / "es"
        self.base.mkdir()
        self.locale.mkdir()
        self.write_catalog(
            self.base,
            '<resources><string name="welcome">Hello %1$s</string></resources>',
            '<resources><plurals name="items"><item quantity="one">%d item</item>'
            '<item quantity="other">%d items</item></plurals></resources>',
        )
        self.write_catalog(
            self.locale,
            '<resources><string name="welcome">Hola %1$s</string></resources>',
            '<resources><plurals name="items"><item quantity="one">%d elemento</item>'
            '<item quantity="other">%d elementos</item></plurals></resources>',
        )

    def tearDown(self):
        self.temporary_directory.cleanup()

    @staticmethod
    def write_catalog(directory, strings, plurals):
        (directory / "strings.xml").write_text(strings, encoding="utf-8")
        (directory / "plurals.xml").write_text(plurals, encoding="utf-8")

    def test_complete_catalog_passes(self):
        errors, warnings = validate_catalogs(self.resources)
        self.assertEqual([], errors)
        self.assertEqual([], warnings)

    def test_missing_and_additional_keys_fail(self):
        self.write_catalog(
            self.locale,
            '<resources><string name="extra">Extra</string></resources>',
            '<resources><plurals name="items"><item quantity="one">%d elemento</item>'
            '<item quantity="other">%d elementos</item></plurals></resources>',
        )
        errors, _ = validate_catalogs(self.resources)
        self.assertTrue(any("falta el recurso string welcome" in error for error in errors))
        self.assertTrue(any("recurso string extra no presente en base" in error for error in errors))

    def test_placeholder_type_and_index_mismatch_fail(self):
        self.write_catalog(
            self.locale,
            '<resources><string name="welcome">Hola %2$d</string></resources>',
            '<resources><plurals name="items"><item quantity="one">%d elemento</item>'
            '<item quantity="other">%d elementos</item></plurals></resources>',
        )
        errors, _ = validate_catalogs(self.resources)
        self.assertTrue(any("welcome: placeholders" in error for error in errors))

    def test_plural_quantity_and_placeholder_mismatch_fail(self):
        self.write_catalog(
            self.locale,
            '<resources><string name="welcome">Hola %1$s</string></resources>',
            '<resources><plurals name="items"><item quantity="one">%s elemento</item>'
            '<item quantity="few">%d elementos</item></plurals></resources>',
        )
        errors, _ = validate_catalogs(self.resources)
        self.assertTrue(any("cantidades" in error for error in errors))
        self.assertTrue(any("items[one]: placeholders" in error for error in errors))

    def test_explicit_format_indexes_allow_translation_reordering(self):
        self.assertEqual(
            placeholder_signature("%1$s, %2$d"),
            placeholder_signature("%2$d, %1$s"),
        )

    def test_escaped_percent_sign_is_not_a_placeholder(self):
        self.assertEqual(
            placeholder_signature("%1$s is %2$d%% full"),
            ("1:s", "2:d"),
        )

    def test_conflicting_base_duplicates_are_reported_but_remain_comparable(self):
        self.write_catalog(
            self.base,
            '<resources><string name="welcome">First %1$s</string>'
            '<string name="welcome">Last %1$s</string></resources>',
            '<resources><plurals name="items"><item quantity="one">%d item</item>'
            '<item quantity="other">%d items</item></plurals></resources>',
        )
        errors, warnings = validate_catalogs(self.resources)
        self.assertEqual([], errors)
        self.assertTrue(any("definiciones duplicadas" in warning for warning in warnings))


if __name__ == "__main__":
    unittest.main()
