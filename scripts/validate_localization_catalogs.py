#!/usr/bin/env python3
"""Check MOKO locale catalogs against the English base catalog."""

from __future__ import annotations

import argparse
import re
import sys
import xml.etree.ElementTree as ET
from collections import Counter
from dataclasses import dataclass
from pathlib import Path

PLACEHOLDER = re.compile(
    r"%(?:(\d+)\$)?[-+# 0,(<]*\d*(?:\.\d+)?([diuoxXfFeEgGaAcCs])"
)


@dataclass(frozen=True)
class Resource:
    kind: str
    placeholders: tuple[tuple[str, ...], ...]
    quantities: tuple[str, ...] = ()


def placeholder_signature(value: str) -> tuple[str, ...]:
    """Return formatter arguments, preserving implicit order and explicit indexes."""
    signature: list[str] = []
    implicit_index = 0
    # printf-style %% is a literal percent sign, not an implicit %f argument.
    for match in PLACEHOLDER.finditer(value.replace("%%", "")):
        explicit_index, conversion = match.groups()
        if explicit_index:
            signature.append(f"{explicit_index}:{conversion.lower()}")
        else:
            implicit_index += 1
            signature.append(f"implicit-{implicit_index}:{conversion.lower()}")
    return tuple(sorted(signature))


def _read_catalog_file(path: Path, tag: str) -> tuple[dict[str, Resource], list[str]]:
    if not path.exists():
        return {}, []
    root = ET.parse(path).getroot()
    resources: dict[str, Resource] = {}
    duplicates: list[str] = []
    for element in root.findall(tag):
        name = element.attrib.get("name")
        if not name:
            duplicates.append(f"{path}: <{tag}> sin atributo name")
            continue
        if name in resources:
            duplicates.append(f"{path}: recurso duplicado {name}")
        if tag == "string":
            value = "".join(element.itertext())
            resources[name] = Resource("string", (placeholder_signature(value),))
        else:
            items = element.findall("item")
            quantities: list[str] = []
            signatures: list[tuple[str, ...]] = []
            for item in items:
                quantity = item.attrib.get("quantity", "")
                quantities.append(quantity)
                signatures.append(placeholder_signature("".join(item.itertext())))
            resources[name] = Resource(
                "plural",
                tuple(signatures),
                tuple(quantities),
            )
    return resources, duplicates


def load_catalog(directory: Path) -> tuple[dict[tuple[str, str], Resource], list[str]]:
    strings, string_duplicates = _read_catalog_file(directory / "strings.xml", "string")
    plurals, plural_duplicates = _read_catalog_file(directory / "plurals.xml", "plurals")
    duplicates = string_duplicates + plural_duplicates
    resources = {("string", name): value for name, value in strings.items()}
    resources.update({("plural", name): value for name, value in plurals.items()})
    return resources, duplicates


def validate_catalogs(resources_dir: Path) -> tuple[list[str], list[str]]:
    """Return (errors, warnings); the base catalog is the parity reference."""
    base_dir = resources_dir / "base"
    base, base_duplicates = load_catalog(base_dir)
    if not base:
        return [f"No se encontraron recursos base en {base_dir}"], []

    warnings = []
    if base_duplicates:
        warnings.append(
            f"El catálogo base contiene {len(base_duplicates)} definiciones duplicadas; "
            "se usa la última definición de cada tipo para la comparación."
        )
    errors: list[str] = []
    for (kind, name), resource in base.items():
        if resource.kind == "plural" and "other" not in resource.quantities:
            errors.append(f"base/{name}: falta la cantidad plural obligatoria 'other'")

    locales = sorted(
        directory
        for directory in resources_dir.iterdir()
        if directory.is_dir() and directory.name != "base"
        and any((directory / filename).exists() for filename in ("strings.xml", "plurals.xml"))
    )

    for locale_dir in locales:
        catalog, duplicates = load_catalog(locale_dir)
        errors.extend(f"{locale_dir.name}: {duplicate}" for duplicate in duplicates)
        base_keys = set(base)
        locale_keys = set(catalog)
        errors.extend(
            f"{locale_dir.name}: falta el recurso {kind} {name}"
            for kind, name in sorted(base_keys - locale_keys)
        )
        errors.extend(
            f"{locale_dir.name}: recurso {kind} {name} no presente en base"
            for kind, name in sorted(locale_keys - base_keys)
        )
        for kind, name in sorted(base_keys & locale_keys):
            expected = base[(kind, name)]
            actual = catalog[(kind, name)]
            if expected.kind == "string":
                if expected.placeholders != actual.placeholders:
                    errors.append(
                        f"{locale_dir.name}/{name}: placeholders {actual.placeholders}; "
                        f"se esperaba {expected.placeholders}"
                    )
                continue

            if Counter(expected.quantities) != Counter(actual.quantities):
                errors.append(
                    f"{locale_dir.name}/{name}: cantidades {actual.quantities}; "
                    f"se esperaba {expected.quantities}"
                )
            expected_by_quantity = dict(zip(expected.quantities, expected.placeholders))
            actual_by_quantity = dict(zip(actual.quantities, actual.placeholders))
            for quantity in sorted(set(expected_by_quantity) & set(actual_by_quantity)):
                if expected_by_quantity[quantity] != actual_by_quantity[quantity]:
                    errors.append(
                        f"{locale_dir.name}/{name}[{quantity}]: placeholders "
                        f"{actual_by_quantity[quantity]}; se esperaba {expected_by_quantity[quantity]}"
                    )

    return errors, warnings


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--resources-dir",
        type=Path,
        default=Path(__file__).resolve().parents[1] / "shared/src/commonMain/moko-resources",
        help="Directorio que contiene base/ y los catálogos localizados.",
    )
    args = parser.parse_args(argv)
    try:
        errors, warnings = validate_catalogs(args.resources_dir)
    except (OSError, ET.ParseError) as error:
        print(f"Error al leer catálogos: {error}", file=sys.stderr)
        return 2
    for warning in warnings:
        print(f"Aviso: {warning}", file=sys.stderr)
    if errors:
        for error in errors:
            print(f"Error: {error}", file=sys.stderr)
        return 1
    locales = sorted(
        directory.name
        for directory in args.resources_dir.iterdir()
        if directory.is_dir() and directory.name != "base"
        and any((directory / filename).exists() for filename in ("strings.xml", "plurals.xml"))
    )
    print(f"Catálogos válidos: base y {len(locales)} localizados ({', '.join(locales) if locales else 'ninguno'}).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
