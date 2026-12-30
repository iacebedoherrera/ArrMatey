import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


GENERATOR = Path(__file__).resolve().parents[1] / "localization_inventory.py"


class LocalizationInventoryTest(unittest.TestCase):
    def test_regeneration_replaces_inventory_and_preserves_implementation_notes(self):
        manual_notes = (
            "\n## Implementación de la preferencia de idioma en AM-05\n\n"
            "La preferencia se guarda en DataStore.\n\n"
            "## Evidencia adicional\n\n"
            "Esta sección se edita a mano.\n"
        )
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            output = root / "inventory.md"
            output.write_text("# Inventario anterior\n" + manual_notes, encoding="utf-8")
            resources = root / "shared/src/commonMain/moko-resources/base"
            resources.mkdir(parents=True)
            (resources / "plurals.xml").write_text("<resources />", encoding="utf-8")
            strings = resources / "strings.xml"
            command = [sys.executable, str(GENERATOR), "--root", str(root), "--output", output.name]
            marker = "\n<!-- Fin del inventario generado -->\n"

            for key in ("first_key", "next_key"):
                with self.subTest(key=key):
                    strings.write_text(
                        f'<resources><string name="{key}">Hello</string></resources>',
                        encoding="utf-8",
                    )
                    subprocess.run(command, check=True, capture_output=True)
                    generated, boundary, notes = output.read_text(encoding="utf-8").partition(marker)
                    self.assertEqual(marker, boundary)
                    self.assertEqual(manual_notes, notes)
                    self.assertIn(f"`{key}`", generated)
                    self.assertNotIn("Inventario anterior", generated)

            self.assertNotIn("`first_key`", generated)
