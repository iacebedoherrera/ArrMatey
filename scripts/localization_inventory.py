#!/usr/bin/env python3
"""Generate a reproducible inventory of MOKO resources and UI string literals."""

from __future__ import annotations

import argparse
import re
import sys
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict
from pathlib import Path

from validate_localization_catalogs import placeholder_signature

KOTLIN_CALL = re.compile(
    r"\b(?:Text|Button|OutlinedButton|FilledTonalButton|TextButton|AlertDialog|"
    r"DropdownMenuItem|AssistChip|FilterChip|InputChip|TooltipBox|Snackbar|"
    r"BasicTextField|TextField|OutlinedTextField|SearchBar)\s*\(\s*(\"(?:\\.|[^\"\\])*\")"
)
KOTLIN_LABEL = re.compile(
    r"\b(?:contentDescription|label|placeholder|title|subtitle|supportingText|"
    r"headlineContent|text)\s*=\s*(\"(?:\\.|[^\"\\])*\")"
)
SWIFT_CALL = re.compile(
    r"\b(?:Text|Label|Button|Picker|Section|TextField|SecureField|Link)\s*"
    r"\(\s*(\"(?:\\.|[^\"\\])*\")"
)
SWIFT_LABEL = re.compile(
    r"\.(?:navigationTitle|accessibilityLabel|accessibilityHint|alert|confirmationDialog)\s*"
    r"\(\s*(\"(?:\\.|[^\"\\])*\")"
)
FORMAT_PLACEHOLDER = re.compile(r"%(?:\d+\$)?[-+# 0,(<]*\d*(?:\.\d+)?[diuoxXfFeEgGaAcCs]")
NON_TRANSLATABLE = re.compile(
    r"^(?:https?://|[a-zA-Z][a-zA-Z0-9+.-]*://|www\.|mailto:|/|[A-Za-z]:\\|"
    r"#[0-9A-Fa-f]{3,8}$|[-+]?\d+(?:\.\d+)?$)"
)
CODE_LIKE = re.compile(r"^(?:[A-Za-z][A-Za-z0-9]*[_./-][A-Za-z0-9_./-]*|[A-Z0-9_]{2,})$")
GENERATED_END = "<!-- Fin del inventario generado -->"
LEGACY_IMPLEMENTATION_HEADING = "\n## Implementación de la preferencia de idioma en AM-05\n"


def classify_literal(value: str) -> str:
    if "$" in value or "\\(" in value or FORMAT_PLACEHOLDER.search(value):
        return "texto mixto con interpolación"
    if NON_TRANSLATABLE.match(value) or CODE_LIKE.match(value):
        return "dato dinámico/ID/URL"
    return "candidato estático traducible"


def _literal_candidates(path: Path, root: Path, platform: str, patterns: tuple[re.Pattern, ...]):
    candidates = {}
    try:
        source = path.read_text(encoding="utf-8")
    except (OSError, UnicodeDecodeError):
        return []
    for pattern in patterns:
        for match in pattern.finditer(source):
            literal = match.group(1)
            value = literal[1:-1]
            if not value.strip():
                continue
            line = source.count("\n", 0, match.start()) + 1
            classification = classify_literal(value)
            candidates[(line, value)] = {
                "platform": platform,
                "path": path.relative_to(root).as_posix(),
                "line": line,
                "classification": classification,
                "value": value.replace("|", "\\|").replace("\n", " "),
            }
    return list(candidates.values())


def inventory(root: Path) -> str:
    resource_dir = root / "shared/src/commonMain/moko-resources/base"
    resource_summary = {}
    resource_rows = []
    for filename, tag in (("strings.xml", "string"), ("plurals.xml", "plurals")):
        path = resource_dir / filename
        root_element = ET.parse(path).getroot()
        definitions = root_element.findall(tag)
        names = [entry.attrib.get("name", "") for entry in definitions]
        duplicates = sorted(name for name, count in Counter(names).items() if count > 1)
        placeholders = 0
        placeholder_keys = 0
        for entry in definitions:
            values = ["".join(entry.itertext())] if tag == "string" else ["".join(item.itertext()) for item in entry.findall("item")]
            signatures = [placeholder_signature(value) for value in values]
            placeholders += sum(len(signature) for signature in signatures)
            placeholder_keys += bool(any(signatures))
            if tag == "string":
                quantity_info = "—"
                placeholder_info = ", ".join(signatures[0]) if signatures[0] else "sin placeholders"
            else:
                item_quantities = [item.attrib.get("quantity", "?") for item in entry.findall("item")]
                quantity_info = ", ".join(item_quantities)
                placeholder_info = "; ".join(
                    f"{quantity}: {', '.join(signature) if signature else 'sin placeholders'}"
                    for quantity, signature in zip(item_quantities, signatures)
                )
            resource_rows.append((tag, entry.attrib.get("name", ""), quantity_info, placeholder_info))
        resource_summary[tag] = {
            "definitions": len(definitions),
            "unique": len(set(names)),
            "duplicates": duplicates,
            "placeholder_keys": placeholder_keys,
            "placeholders": placeholders,
        }

    candidates = []
    kotlin_root = root / "composeApp/src/androidMain/kotlin"
    swift_root = root / "iosApp/iosApp"
    kotlin_files = sorted(kotlin_root.rglob("*.kt")) if kotlin_root.exists() else []
    swift_files = sorted(swift_root.rglob("*.swift")) if swift_root.exists() else []
    for path in kotlin_files:
        candidates.extend(_literal_candidates(path, root, "Android Compose", (KOTLIN_CALL, KOTLIN_LABEL)))
    for path in swift_files:
        candidates.extend(_literal_candidates(path, root, "iOS SwiftUI", (SWIFT_CALL, SWIFT_LABEL)))
    candidates.sort(key=lambda item: (item["platform"], item["path"], item["line"], item["value"]))

    platform_counts = defaultdict(Counter)
    for candidate in candidates:
        platform_counts[candidate["platform"]][candidate["classification"]] += 1

    lines = [
        "# Inventario de internacionalización AM-05",
        "",
        "Generado por `python3 scripts/localization_inventory.py --output docs/audits/AM-05-localization-inventory.md`. "
        "El inventario es determinista; la herramienta lee el catálogo MOKO y busca literales en los argumentos de los "
        "componentes de texto conocidos de Compose y SwiftUI.",
        "Las notas que siguen al marcador de fin se conservan al regenerar el archivo.",
        "",
        "## Recursos MOKO en inglés",
        "",
        "| Tipo | Definiciones XML | Claves únicas | Claves con placeholders | Placeholders | Claves duplicadas |",
        "| --- | ---: | ---: | ---: | ---: | --- |",
    ]
    for tag, label in (("string", "Cadenas"), ("plurals", "Plurales")):
        summary = resource_summary[tag]
        duplicate_text = ", ".join(f"`{name}`" for name in summary["duplicates"]) or "—"
        lines.append(
            f"| {label} | {summary['definitions']} | {summary['unique']} | {summary['placeholder_keys']} | "
            f"{summary['placeholders']} | {duplicate_text} |"
        )
    localized_dir = root / "shared/src/commonMain/moko-resources/es"
    localized_summary = {}
    for filename, tag in (("strings.xml", "string"), ("plurals.xml", "plurals")):
        localized_path = localized_dir / filename
        if localized_path.is_file():
            localized_defs = ET.parse(localized_path).getroot().findall(tag)
            localized_names = [entry.attrib.get("name", "") for entry in localized_defs]
            localized_summary[tag] = (len(localized_defs), len(set(localized_names)))
        else:
            localized_summary[tag] = (0, 0)
    lines.extend([
        "",
        "## Recursos MOKO en español",
        "",
        "| Tipo | Definiciones XML | Claves únicas |",
        "| --- | ---: | ---: |",
    ])
    for tag, label in (("string", "Cadenas"), ("plurals", "Plurales")):
        definitions, unique = localized_summary[tag]
        lines.append(f"| {label} | {definitions} | {unique} |")
    lines.extend([
        "",
        "Los IDs repetidos de `strings.xml` se conservan en este informe porque resolver su texto efectivo requiere "
        "una decisión de producto/código fuera del inventario. El validador de catálogos compara las claves únicas y "
        "avisa de duplicados en el catálogo base; los catálogos localizados no pueden declarar claves repetidas.",
        "",
        "### Claves, cantidades plurales y placeholders",
        "",
        "| Tipo | Clave | Cantidades | Placeholders por forma |",
        "| --- | --- | --- | --- |",
    ])
    for kind, name, quantities, placeholders in sorted(resource_rows):
        lines.append(f"| {kind} | `{name}` | {quantities} | `{placeholders}` |")
    lines.extend([
        "",
        "## Literales de interfaz encontrados",
        "",
        "La clasificación es heurística. Los resultados se separan en texto estático traducible, texto mixto con "
        "interpolación (candidato a recurso con placeholders) y valores tipo ID/URL/ruta/número que se conservan "
        "como datos. Revisa manualmente cada candidato estático y mixto; elimina falsos positivos como nombres de "
        "animación, depuración o identificadores que parezcan texto. La búsqueda cubre componentes de texto "
        "conocidos en las carpetas de producción indicadas, no view models, atributos XML, componentes personalizados "
        "ni todos los constructores posibles; el inventario no afirma cobertura total del código.",
        "",
        "| Plataforma | Archivos inspeccionados | Literales encontrados | Estáticos traducibles | Mixtos con interpolación | IDs/URLs/datos |",
        "| --- | ---: | ---: | ---: | ---: | ---: |",
    ])
    for platform, files in (("Android Compose", kotlin_files), ("iOS SwiftUI", swift_files)):
        counts = platform_counts[platform]
        total = sum(counts.values())
        lines.append(
            f"| {platform} | {len(files)} | {total} | {counts['candidato estático traducible']} | "
            f"{counts['texto mixto con interpolación']} | {counts['dato dinámico/ID/URL']} |"
        )
    lines.extend([
        "",
        "### Candidatos por archivo y línea",
        "",
        "| Plataforma | Ubicación | Clase | Literal |",
        "| --- | --- | --- | --- |",
    ])
    for candidate in candidates:
        lines.append(
            f"| {candidate['platform']} | `{candidate['path']}:{candidate['line']}` | "
            f"{candidate['classification']} | `{candidate['value']}` |"
        )
    lines.extend([
        "",
        "## Cobertura del cambio AM-06",
        "",
        "AM-06 incorpora un catálogo `es` completo y recursos compartidos para textos visibles de Android Compose "
        "e iOS SwiftUI. Se migraron acciones, navegación, ajustes, filtros, estados, errores, accesibilidad, "
        "resultados dinámicos y fechas del calendario para que respeten Español (España). Los candidatos que "
        "siguen apareciendo en el inventario incluyen datos de ejemplo, nombres de animación, símbolos o valores "
        "dinámicos; esta búsqueda heurística no cubre todos los constructores ni sustituye la revisión de pantallas. "
        "La evidencia de validación y las comprobaciones físicas pendientes se registran en las notas de AM-06.",
        "",
        GENERATED_END,
        "",
    ])
    return "\n".join(lines)


def _manual_notes(previous_report: str) -> str:
    _, marker, notes = previous_report.partition(f"\n{GENERATED_END}\n")
    if marker:
        return notes
    _, heading, notes = previous_report.partition(LEGACY_IMPLEMENTATION_HEADING)
    return heading + notes


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--output", type=Path, help="Archivo Markdown de destino; por omisión escribe stdout.")
    args = parser.parse_args(argv)
    try:
        report = inventory(args.root.resolve())
        if args.output:
            output = args.root / args.output
            if output.is_file():
                report += _manual_notes(output.read_text(encoding="utf-8"))
            output.parent.mkdir(parents=True, exist_ok=True)
            output.write_text(report, encoding="utf-8")
        else:
            sys.stdout.write(report)
    except (OSError, ET.ParseError) as error:
        print(f"No se pudo generar el inventario: {error}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
