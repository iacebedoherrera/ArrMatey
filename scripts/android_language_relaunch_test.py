#!/usr/bin/env python3
"""Exercise Android app-language selection across a real process relaunch."""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import subprocess
import sys
import time
import uuid
import xml.etree.ElementTree as ET
from datetime import datetime, timezone
from pathlib import Path


PACKAGE = "com.dnfapps.arrmatey.dev"
ACTIVITY = f"{PACKAGE}/com.dnfapps.arrmatey.MainActivity"
LANGUAGE_CHOICES = ("System default", "Español (España)", "English")
DEVICE_UI_XML = "/data/local/tmp/am05-language-relaunch-window.xml"
UI_XML_DIAGNOSTIC_LIMIT = 240


class UiHierarchyError(RuntimeError):
    pass


class UiHierarchyUnavailableError(UiHierarchyError):
    def __init__(self, diagnostic: str) -> None:
        content = diagnostic.strip() or "<sin salida del volcado>"
        self.content_excerpt = content[:UI_XML_DIAGNOSTIC_LIMIT]
        if len(content) > UI_XML_DIAGNOSTIC_LIMIT:
            self.content_excerpt += "…"
        super().__init__(
            f"la jerarquía UI todavía no está disponible: {self.content_excerpt!r}",
        )


class UiHierarchyParseError(UiHierarchyError):
    def __init__(self, raw_xml: str, parse_error: ET.ParseError) -> None:
        content = raw_xml.strip()
        if not content:
            content_excerpt = "<vacío>"
        else:
            content_excerpt = content[:UI_XML_DIAGNOSTIC_LIMIT]
            if len(content) > UI_XML_DIAGNOSTIC_LIMIT:
                content_excerpt += "…"

        self.content_excerpt = content_excerpt
        super().__init__(
            f"la jerarquía UI no es XML válido ({parse_error}); "
            f"contenido recibido: {content_excerpt!r}",
        )


class AndroidDevice:
    def adb(
        self,
        *args: str,
        check: bool = True,
        timeout: int = 45,
        include_stderr: bool = False,
    ) -> str:
        result = subprocess.run(
            ["adb", *args],
            check=False,
            capture_output=True,
            text=True,
            timeout=timeout,
        )
        output = result.stdout.strip()
        stderr = result.stderr.strip()
        if check and result.returncode:
            raise RuntimeError(
                f"adb {' '.join(args)} failed ({result.returncode}): "
                f"{stderr or output}"
            )
        return output or (stderr if include_stderr else "")

    def shell(
        self,
        *args: str,
        check: bool = True,
        timeout: int = 45,
        include_stderr: bool = False,
    ) -> str:
        return self.adb(
            "shell",
            *args,
            check=check,
            timeout=timeout,
            include_stderr=include_stderr,
        )

    def dump_ui(self) -> ET.Element:
        self.shell("rm", "-f", DEVICE_UI_XML)
        try:
            dump_output = self.shell(
                "uiautomator",
                "dump",
                "--compressed",
                DEVICE_UI_XML,
                timeout=60,
                include_stderr=True,
            )
        except RuntimeError as error:
            if "failed (137)" not in str(error):
                raise
            logcat = self.shell("logcat", "-d", "-t", "200", check=False)
            relevant_lines = [
                line
                for line in logcat.splitlines()
                if any(marker in line for marker in ("AndroidRuntime", "StackOverflowError", "lowmemorykiller"))
            ]
            diagnostic = "\n".join(relevant_lines[-8:]) or "<sin errores relevantes en logcat>"
            raise RuntimeError(
                f"{error}; diagnóstico de logcat: {diagnostic[:UI_XML_DIAGNOSTIC_LIMIT]}",
            ) from error
        try:
            self.shell("test", "-s", DEVICE_UI_XML)
        except RuntimeError as error:
            content = (dump_output or "").strip()[:UI_XML_DIAGNOSTIC_LIMIT] or "<vacío>"
            lower_output = dump_output.lower()
            if (
                not dump_output.strip()
                or "null root node" in lower_output
                or "could not get idle state" in lower_output
            ):
                raise UiHierarchyUnavailableError(f"{dump_output}; {error}") from error
            raise RuntimeError(
                f"uiautomator no creó un volcado legible en {DEVICE_UI_XML}; "
                f"salida del volcado: {content!r}; {error}",
            ) from error

        raw_xml = self.adb("exec-out", "cat", DEVICE_UI_XML)
        if raw_xml.lstrip().startswith("cat:"):
            content = raw_xml.strip()[:UI_XML_DIAGNOSTIC_LIMIT]
            if len(raw_xml.strip()) > UI_XML_DIAGNOSTIC_LIMIT:
                content += "…"
            raise RuntimeError(f"No se pudo leer el volcado UI de {DEVICE_UI_XML}: {content}")
        try:
            return ET.fromstring(raw_xml)
        except ET.ParseError as error:
            raise UiHierarchyParseError(raw_xml, error) from error

    def screenshot(self, path: Path) -> None:
        result = subprocess.run(
            ["adb", "exec-out", "screencap", "-p"],
            check=True,
            capture_output=True,
            timeout=30,
        )
        path.write_bytes(result.stdout)


def visible_strings(root: ET.Element) -> set[str]:
    return {
        value.strip()
        for node in root.iter()
        for value in (node.attrib.get("text", ""), node.attrib.get("content-desc", ""))
        if value.strip()
    }


def try_dump_ui(device: AndroidDevice) -> tuple[ET.Element | None, UiHierarchyError | None]:
    try:
        return device.dump_ui(), None
    except UiHierarchyError as error:
        return None, error


def last_hierarchy_diagnostic(error: UiHierarchyError | None) -> str:
    if error is None:
        return ""
    return f"; último error de jerarquía: {error}"


def label_is_visible(root: ET.Element, label: str) -> bool:
    return any(label == value or label in value for value in visible_strings(root))


def all_choices_visible(root: ET.Element) -> bool:
    labels = visible_strings(root)
    return all(any(choice == value or choice in value for value in labels) for choice in LANGUAGE_CHOICES)


def bounds(node: ET.Element) -> tuple[int, int, int, int] | None:
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.attrib.get("bounds", ""))
    return tuple(map(int, match.groups())) if match else None


def tap_label(device: AndroidDevice, label: str, timeout: float = 25) -> ET.Element:
    deadline = time.monotonic() + timeout
    last_root: ET.Element | None = None
    last_hierarchy_error: UiHierarchyError | None = None
    while time.monotonic() < deadline:
        root, hierarchy_error = try_dump_ui(device)
        if hierarchy_error is not None:
            last_hierarchy_error = hierarchy_error
            time.sleep(0.5)
            continue
        assert root is not None
        last_root = root
        parent_by_id = {id(child): parent for parent in root.iter() for child in parent}
        candidates: list[tuple[int, int, int, tuple[int, int, int, int]]] = []

        for node in root.iter():
            text = node.attrib.get("text", "").strip()
            description = node.attrib.get("content-desc", "").strip()
            if label not in (text, description):
                continue

            clickable = node
            while clickable.attrib.get("clickable") != "true" and id(clickable) in parent_by_id:
                clickable = parent_by_id[id(clickable)]
            if clickable.attrib.get("clickable") != "true":
                clickable = node

            click_bounds = bounds(clickable) or bounds(node)
            if click_bounds is None:
                continue

            subtree_strings = visible_strings(clickable)
            match_rank = 0 if text == label or description == label else 1
            area = (click_bounds[2] - click_bounds[0]) * (click_bounds[3] - click_bounds[1])
            candidates.append((len(subtree_strings), match_rank, area, click_bounds))

        if candidates:
            _, _, _, (left, top, right, bottom) = min(candidates)
            if right > left and bottom > top:
                device.shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))
                return root

        # A device may expose a combined Compose semantics label instead of
        # separate text nodes. Tap the matching combined node's bounds.
        if last_root is not None:
            for node in last_root.iter():
                combined = " ".join((node.attrib.get("text", ""), node.attrib.get("content-desc", "")))
                click_bounds = bounds(node)
                if label in combined and click_bounds:
                    left, top, right, bottom = click_bounds
                    device.shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))
                    return root
        device.shell("input", "swipe", "540", "1550", "540", "650", "350")
        time.sleep(0.5)

    strings = sorted(visible_strings(last_root)) if last_root is not None else []
    raise AssertionError(
        f"No se encontró el control Android {label!r}; visibles: {strings}"
        f"{last_hierarchy_diagnostic(last_hierarchy_error)}",
    )


def wait_for(
    device: AndroidDevice,
    predicate,
    description: str,
    timeout: float = 45,
) -> ET.Element:
    deadline = time.monotonic() + timeout
    last_root: ET.Element | None = None
    last_hierarchy_error: UiHierarchyError | None = None
    while time.monotonic() < deadline:
        root, hierarchy_error = try_dump_ui(device)
        if hierarchy_error is not None:
            last_hierarchy_error = hierarchy_error
            time.sleep(0.75)
            continue
        assert root is not None
        last_root = root
        if predicate(last_root):
            return last_root
        time.sleep(0.75)
    strings = sorted(visible_strings(last_root)) if last_root is not None else []
    raise AssertionError(
        f"Tiempo agotado esperando {description}; visibles: {strings}"
        f"{last_hierarchy_diagnostic(last_hierarchy_error)}",
    )


def app_process_identity(device: AndroidDevice) -> tuple[str, str] | None:
    output = device.shell("pidof", PACKAGE, check=False)
    if not output:
        return None
    pid = output.split()[0]
    stat = device.shell("cat", f"/proc/{pid}/stat")
    fields = stat[stat.rfind(")") + 2 :].split()
    return pid, fields[19]  # Linux proc field 22: process start time.


def wait_for_process(device: AndroidDevice, should_exist: bool, timeout: float = 30):
    deadline = time.monotonic() + timeout
    last_identity = None
    while time.monotonic() < deadline:
        last_identity = app_process_identity(device)
        if (last_identity is not None) == should_exist:
            return last_identity
        time.sleep(0.5)
    state = "running" if should_exist else "stopped"
    raise AssertionError(f"The ArrMatey process did not become {state}; last identity: {last_identity}")


def settings_language_row_labels(root: ET.Element, value: str) -> set[str]:
    parent_by_id = {id(child): parent for parent in root.iter() for child in parent}
    label_nodes = [
        node
        for node in root.iter()
        if "App language" in node.attrib.get("text", "")
        or "App language" in node.attrib.get("content-desc", "")
    ]
    value_nodes = [
        node
        for node in root.iter()
        if value in node.attrib.get("text", "") or value in node.attrib.get("content-desc", "")
    ]

    def ancestors(node: ET.Element) -> list[ET.Element]:
        result = [node]
        while id(result[-1]) in parent_by_id:
            result.append(parent_by_id[id(result[-1])])
        return result

    common_ancestors = {
        id(node): node
        for label_node in label_nodes
        for value_node in value_nodes
        for node in ancestors(label_node)
        if any(node is value_ancestor for value_ancestor in ancestors(value_node))
    }
    if common_ancestors:
        return visible_strings(min(common_ancestors.values(), key=lambda node: len(visible_strings(node))))
    return set()


def app_language_is_selected(root: ET.Element, value: str) -> bool:
    row = " ".join(settings_language_row_labels(root, value))
    return "App language" in row and value in row


def navigate_to_language_row(device: AndroidDevice) -> ET.Element:
    wait_for(device, lambda item: label_is_visible(item, "Open navigation menu"), "el menú de navegación")
    tap_label(device, "Open navigation menu")
    wait_for(device, lambda item: label_is_visible(item, "Settings"), "Ajustes en el menú")
    tap_label(device, "Settings")
    wait_for(device, lambda item: label_is_visible(item, "User Interface"), "Interfaz de usuario")
    tap_label(device, "User Interface")

    def visible_app_language(item: ET.Element) -> bool:
        return label_is_visible(item, "App language")

    deadline = time.monotonic() + 30
    last_hierarchy_error: UiHierarchyError | None = None
    while time.monotonic() < deadline:
        root, hierarchy_error = try_dump_ui(device)
        if hierarchy_error is not None:
            last_hierarchy_error = hierarchy_error
            time.sleep(0.5)
            continue
        assert root is not None
        if visible_app_language(root):
            return root
        device.shell("input", "swipe", "540", "1550", "540", "650", "350")
        time.sleep(0.5)
    raise AssertionError(
        "No se encontró App language en Ajustes > User Interface"
        f"{last_hierarchy_diagnostic(last_hierarchy_error)}",
    )


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--output-dir", type=Path, required=True)
    parser.add_argument("--source-sha", required=True)
    parser.add_argument("--apk-source-sha", default="")
    parser.add_argument("--apk-source-run-id", default="")
    parser.add_argument("--ci-run-id", default="")
    parser.add_argument("--ci-attempt", default="")
    args = parser.parse_args()

    args.output_dir.mkdir(parents=True, exist_ok=True)
    run_kind = "github-actions" if args.ci_run_id else "local-emulator"
    test_run_id = args.ci_run_id or str(uuid.uuid4())
    result = {
        "test": "android-app-language-process-relaunch",
        "run_kind": run_kind,
        "test_run_id": test_run_id,
        "ci_attempt": args.ci_attempt,
        "source_sha": args.source_sha,
        "apk_source_sha": args.apk_source_sha or args.source_sha,
        "apk_source_run_id": args.apk_source_run_id,
        "apk_sha256": hashlib.sha256(args.apk.read_bytes()).hexdigest(),
        "package": PACKAGE,
        "language": "Español (España)",
        "started_at_utc": datetime.now(timezone.utc).isoformat(),
        "passed": False,
    }
    device = AndroidDevice()

    try:
        device.adb("wait-for-device", timeout=180)
        device.adb("install", "-r", str(args.apk.resolve()), timeout=180)
        device.shell("pm", "clear", PACKAGE)
        device.shell("pm", "grant", PACKAGE, "android.permission.POST_NOTIFICATIONS", check=False)
        device.adb("shell", "am", "start", "-W", "-n", ACTIVITY, timeout=90)

        first_screen = wait_for(
            device,
            lambda root: label_is_visible(root, "Skip") or label_is_visible(root, "Open navigation menu"),
            "la pantalla inicial o el inicio de la aplicación",
            timeout=90,
        )
        if label_is_visible(first_screen, "Skip"):
            tap_label(device, "Skip")
            wait_for(
                device,
                lambda root: label_is_visible(root, "Open navigation menu"),
                "la pantalla principal después del onboarding",
                timeout=90,
            )

        navigate_to_language_row(device)
        tap_label(device, "App language")
        wait_for(device, all_choices_visible, "las opciones del selector de idioma")
        tap_label(device, "Español (España)")

        def spanish_selected(item: ET.Element) -> bool:
            return app_language_is_selected(item, "Español (España)") and not all_choices_visible(item)

        selected = wait_for(device, spanish_selected, "Español (España) seleccionado en Ajustes")
        before_identity = app_process_identity(device)
        if before_identity is None:
            raise AssertionError("La app no tenía un proceso activo antes del cierre")
        device.screenshot(args.output_dir / "before-relaunch-settings.png")
        ET.ElementTree(selected).write(
            args.output_dir / "before-relaunch-settings.xml",
            encoding="utf-8",
            xml_declaration=True,
        )
        result["selection_before_relaunch"] = sorted(settings_language_row_labels(selected, "Español (España)"))
        result["process_before_relaunch"] = {
            "pid": before_identity[0],
            "start_time_ticks": before_identity[1],
        }

        device.shell("am", "force-stop", PACKAGE)
        if wait_for_process(device, should_exist=False) is not None:
            raise AssertionError("El proceso seguía activo después de force-stop")
        device.adb("shell", "am", "start", "-W", "-n", ACTIVITY, timeout=90)
        after_identity = wait_for_process(device, should_exist=True)
        if after_identity == before_identity:
            raise AssertionError("La app no inició un proceso nuevo tras force-stop")
        result["process_after_relaunch"] = {
            "pid": after_identity[0],
            "start_time_ticks": after_identity[1],
        }

        restored = navigate_to_language_row(device)

        def persisted(item: ET.Element) -> bool:
            return app_language_is_selected(item, "Español (España)") and not all_choices_visible(item)

        restored = wait_for(device, persisted, "el idioma guardado después del relanzamiento")
        result["selection_after_relaunch"] = sorted(settings_language_row_labels(restored, "Español (España)"))
        device.screenshot(args.output_dir / "after-relaunch-settings.png")
        ET.ElementTree(restored).write(
            args.output_dir / "after-relaunch-settings.xml",
            encoding="utf-8",
            xml_declaration=True,
        )
        result["finished_at_utc"] = datetime.now(timezone.utc).isoformat()
        result["passed"] = True
        (args.output_dir / "result.json").write_text(
            json.dumps(result, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )
        print(json.dumps(result, indent=2, ensure_ascii=False))
        return 0
    except Exception as error:  # noqa: BLE001 - preserve partial evidence for CI artifacts.
        result["finished_at_utc"] = datetime.now(timezone.utc).isoformat()
        result["failure"] = f"{type(error).__name__}: {error}"
        (args.output_dir / "result.json").write_text(
            json.dumps(result, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )
        print(json.dumps(result, indent=2, ensure_ascii=False), file=sys.stderr)
        raise


if __name__ == "__main__":
    raise SystemExit(main())
