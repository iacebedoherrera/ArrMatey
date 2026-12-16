#!/usr/bin/env python3
"""Verify app-language persistence through real Android process relaunches."""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import subprocess
import sys
import time
import uuid
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


PACKAGE = "com.dnfapps.arrmatey.dev"
ACTIVITY = f"{PACKAGE}/com.dnfapps.arrmatey.MainActivity"
TEST_RUNNER = f"{PACKAGE}.test/androidx.test.runner.AndroidJUnitRunner"
TEST_CLASS = "com.dnfapps.arrmatey.AppLanguageRelaunchTest"
SPANISH = "Español (España)"
EVIDENCE_DIRECTORY = "files/am05-language-relaunch"
SELECT_EVIDENCE = f"{EVIDENCE_DIRECTORY}/selectSpanish.json"
VERIFY_EVIDENCE = f"{EVIDENCE_DIRECTORY}/verifyPersistedSpanish.json"
INSTRUMENTATION_TIMEOUT_SECONDS = 420
DIAGNOSTIC_LIMIT = 4_000
INSTRUMENTATION_EXCERPT_LIMIT = 1_000
ARTIFACT_EXCERPT_LIMIT = 600
DIAGNOSTIC_CAPTURE_TIMEOUT_SECONDS = 30


class InstrumentationPhaseError(RuntimeError):
    def __init__(self, phase: str, message: str, artifacts: dict[str, dict[str, Any]]):
        super().__init__(message)
        self.phase = phase
        self.artifacts = artifacts


def process_identity_from_stat(pid: str, stat: str) -> tuple[str, str]:
    fields = stat[stat.rfind(")") + 2 :].split()
    if len(fields) <= 19:
        raise RuntimeError(f"El estado de /proc/{pid}/stat está incompleto")
    return pid, fields[19]  # Linux proc field 22: process start time.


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

    def run_instrumented_phase(self, phase: str, output_path: Path) -> str:
        if phase not in {"selectSpanish", "verifyPersistedSpanish"}:
            raise ValueError(f"Fase de instrumentation no permitida: {phase}")

        command = [
            "adb",
            "shell",
            "am",
            "instrument",
            "-w",
            "-r",
            "-e",
            "class",
            f"{TEST_CLASS}#{phase}",
            TEST_RUNNER,
        ]
        result = subprocess.run(
            command,
            check=False,
            capture_output=True,
            text=True,
            timeout=INSTRUMENTATION_TIMEOUT_SECONDS,
        )
        output = "\n".join(part.strip() for part in (result.stdout, result.stderr) if part.strip())
        output_path.write_text(output + "\n", encoding="utf-8")

        reported_test = re.search(
            rf"INSTRUMENTATION_STATUS:\s*test={re.escape(phase)}(?:\s|$)",
            output,
        )
        test_succeeded = "INSTRUMENTATION_STATUS_CODE: 0" in output
        instrumentation_succeeded = "INSTRUMENTATION_CODE: -1" in output
        if (
            result.returncode != 0
            or not reported_test
            or not test_succeeded
            or not instrumentation_succeeded
            or "FAILURES!!!" in output
        ):
            artifacts = self.capture_failure_diagnostics(output_path)
            excerpt = output[-INSTRUMENTATION_EXCERPT_LIMIT:] or "<sin salida de instrumentation>"
            details = [
                f"{name}: {artifact['path']} (guardado={artifact['saved']}); "
                f"extracto: {artifact['excerpt']}"
                for name, artifact in artifacts.items()
            ]
            message = "\n".join(
                [
                    f"La fase instrumentada {phase} no terminó correctamente "
                    f"(adb exit {result.returncode}); salida: {excerpt}",
                    *details,
                ],
            )
            if len(message) > DIAGNOSTIC_LIMIT:
                marker = "\n...[diagnóstico acotado]...\n"
                content_limit = DIAGNOSTIC_LIMIT - len(marker)
                leading_limit = content_limit // 2
                message = (
                    message[:leading_limit]
                    + marker
                    + message[-(content_limit - leading_limit) :]
                )
            raise InstrumentationPhaseError(phase, message, artifacts)
        return output

    def capture_failure_diagnostics(self, output_path: Path) -> dict[str, dict[str, Any]]:
        package_log = "files/logs/arrmatey.log"
        artifacts = (
            (
                "logcat",
                [
                    "adb",
                    "logcat",
                    "-b",
                    "main",
                    "-b",
                    "system",
                    "-b",
                    "crash",
                    "-b",
                    "events",
                    "-d",
                    "-v",
                    "threadtime",
                ],
            ),
            (
                "arrmatey_app_log",
                ["adb", "exec-out", "run-as", PACKAGE, "cat", package_log],
            ),
            (
                "activity_exit_info",
                ["adb", "shell", "dumpsys", "activity", "exit-info", PACKAGE],
            ),
            ("instrumentation_list", ["adb", "shell", "pm", "list", "instrumentation"]),
        )
        return {
            name: self._capture_failure_artifact(output_path, name, command)
            for name, command in artifacts
        }

    def _capture_failure_artifact(
        self,
        output_path: Path,
        name: str,
        command: list[str],
    ) -> dict[str, Any]:
        artifact_path = output_path.with_name(f"{output_path.stem}-{name}.txt")
        try:
            result = subprocess.run(
                command,
                check=False,
                capture_output=True,
                text=True,
                encoding="utf-8",
                errors="replace",
                timeout=DIAGNOSTIC_CAPTURE_TIMEOUT_SECONDS,
            )
            content = result.stdout or ""
            if result.stderr:
                if content and not content.endswith("\n"):
                    content += "\n"
                content += f"[adb stderr]\n{result.stderr}"
            if result.returncode:
                content = f"[comando exit {result.returncode}]\n{content}"
            if not content:
                content = "<sin salida>\n"
        except (OSError, subprocess.SubprocessError) as error:
            content = f"Captura no disponible: {type(error).__name__}: {error}"

        saved = True
        try:
            artifact_path.write_text(
                content if content.endswith("\n") else content + "\n",
                encoding="utf-8",
            )
        except OSError as error:
            saved = False
            content += f"\nNo se pudo guardar {artifact_path}: {type(error).__name__}: {error}"

        return {
            "path": str(artifact_path),
            "saved": saved,
            "excerpt": content[-ARTIFACT_EXCERPT_LIMIT:],
        }

    def read_app_evidence(self, relative_path: str) -> dict[str, Any]:
        raw = self.adb(
            "exec-out",
            "run-as",
            PACKAGE,
            "cat",
            relative_path,
            timeout=30,
        )
        try:
            evidence = json.loads(raw)
        except json.JSONDecodeError as error:
            raise RuntimeError(
                f"La evidencia privada {relative_path} no es JSON válido: "
                f"{raw[:DIAGNOSTIC_LIMIT]!r}"
            ) from error
        if not isinstance(evidence, dict):
            raise RuntimeError(f"La evidencia privada {relative_path} no es un objeto JSON")
        return evidence

    def read_app_file_bytes(self, relative_path: str) -> bytes:
        result = subprocess.run(
            ["adb", "exec-out", "run-as", PACKAGE, "cat", relative_path],
            check=False,
            capture_output=True,
            timeout=30,
        )
        if result.returncode:
            diagnostic = result.stderr.decode("utf-8", errors="replace").strip()
            raise RuntimeError(
                f"No se pudo recuperar el archivo privado {relative_path} "
                f"({result.returncode}): {diagnostic or '<sin stderr>'}"
            )
        if not result.stdout:
            raise RuntimeError(f"El archivo privado {relative_path} está vacío")
        return result.stdout

def evidence_identity(evidence: dict[str, Any], phase: str) -> tuple[str, str]:
    if evidence.get("phase") != phase:
        raise RuntimeError(
            f"La evidencia Android tiene fase {evidence.get('phase')!r}; se esperaba {phase!r}"
        )
    try:
        pid = str(int(evidence["pid"]))
        start_time_ticks = str(int(evidence["start_time_ticks"]))
    except (KeyError, TypeError, ValueError) as error:
        raise RuntimeError(f"La evidencia {phase} no contiene identidad válida del proceso") from error
    if int(pid) <= 0 or int(start_time_ticks) <= 0:
        raise RuntimeError(f"La evidencia {phase} contiene identidad de proceso no válida")
    return pid, start_time_ticks


def validate_language_evidence(evidence: dict[str, Any], phase: str) -> tuple[str, str]:
    identity = evidence_identity(evidence, phase)
    if evidence.get("selected_language") != SPANISH:
        raise AssertionError(
            f"La fase {phase} no confirmó {SPANISH!r}: "
            f"{evidence.get('selected_language')!r}"
        )
    labels = evidence.get("visible_labels")
    if not isinstance(labels, list) or not any(SPANISH in str(label) for label in labels):
        raise AssertionError(f"La fase {phase} no guardó la etiqueta visible {SPANISH!r}")
    return identity


def app_process_identity(device: AndroidDevice) -> tuple[str, str] | None:
    output = device.shell("pidof", PACKAGE, check=False)
    if not output:
        return None
    pid = output.split()[0]
    stat = device.shell("cat", f"/proc/{pid}/stat")
    return process_identity_from_stat(pid, stat)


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


def serializable_identity(identity: tuple[str, str]) -> dict[str, str]:
    return {"pid": identity[0], "start_time_ticks": identity[1]}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--test-apk", type=Path, required=True)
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
    result: dict[str, Any] = {
        "test": "android-app-language-process-relaunch",
        "run_kind": run_kind,
        "test_run_id": test_run_id,
        "ci_attempt": args.ci_attempt,
        "source_sha": args.source_sha,
        "apk_source_sha": args.apk_source_sha or args.source_sha,
        "apk_source_run_id": args.apk_source_run_id,
        "apk_sha256": hashlib.sha256(args.apk.read_bytes()).hexdigest(),
        "test_apk_sha256": hashlib.sha256(args.test_apk.read_bytes()).hexdigest(),
        "package": PACKAGE,
        "language": SPANISH,
        "started_at_utc": datetime.now(timezone.utc).isoformat(),
        "passed": False,
    }
    device = AndroidDevice()

    try:
        device.adb("wait-for-device", timeout=180)
        device.adb("install", "-r", str(args.apk.resolve()), timeout=180)
        device.adb("install", "-r", str(args.test_apk.resolve()), timeout=180)
        device.shell("pm", "clear", PACKAGE)
        device.shell("pm", "grant", PACKAGE, "android.permission.POST_NOTIFICATIONS", check=False)

        device.run_instrumented_phase(
            "selectSpanish",
            args.output_dir / "select-spanish-instrumentation.txt",
        )
        selected = device.read_app_evidence(SELECT_EVIDENCE)
        selection_identity = validate_language_evidence(selected, "selectSpanish")
        result["selection_before_relaunch"] = selected
        result["process_during_selection"] = serializable_identity(selection_identity)
        before_screenshot = device.read_app_file_bytes(
            f"{EVIDENCE_DIRECTORY}/selectSpanish.png",
        )
        if not before_screenshot.startswith(b"\x89PNG\r\n\x1a\n"):
            raise RuntimeError("La fase selectSpanish no guardó un PNG válido")
        (args.output_dir / "before-relaunch-settings.png").write_bytes(before_screenshot)

        # Start ArrMatey outside instrumentation so the coordinator can prove
        # that this real process disappears after force-stop.
        device.adb("shell", "am", "start", "-W", "-n", ACTIVITY, timeout=90)
        before_identity = wait_for_process(device, should_exist=True)
        if before_identity is None:
            raise AssertionError("La app no tenía un proceso activo antes del cierre")
        result["process_before_relaunch"] = serializable_identity(before_identity)
        device.shell("am", "force-stop", PACKAGE)
        stopped_identity = wait_for_process(device, should_exist=False)
        if stopped_identity is not None:
            raise AssertionError("El proceso seguía activo después de force-stop")
        result["process_stopped"] = True

        device.run_instrumented_phase(
            "verifyPersistedSpanish",
            args.output_dir / "verify-persisted-spanish-instrumentation.txt",
        )
        restored = device.read_app_evidence(VERIFY_EVIDENCE)
        after_identity = validate_language_evidence(restored, "verifyPersistedSpanish")
        if after_identity == before_identity:
            raise AssertionError("La fase posterior reutilizó el proceso detenido")
        if after_identity == selection_identity:
            raise AssertionError("La app conservó el proceso que seleccionó el idioma")
        result["selection_after_relaunch"] = restored
        result["process_after_relaunch"] = serializable_identity(after_identity)
        after_screenshot = device.read_app_file_bytes(
            f"{EVIDENCE_DIRECTORY}/verifyPersistedSpanish.png",
        )
        if not after_screenshot.startswith(b"\x89PNG\r\n\x1a\n"):
            raise RuntimeError("La fase verifyPersistedSpanish no guardó un PNG válido")
        (args.output_dir / "after-relaunch-settings.png").write_bytes(after_screenshot)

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
        if isinstance(error, InstrumentationPhaseError):
            result["instrumentation_failure"] = {
                "phase": error.phase,
                "artifacts": error.artifacts,
            }
        (args.output_dir / "result.json").write_text(
            json.dumps(result, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )
        print(json.dumps(result, indent=2, ensure_ascii=False), file=sys.stderr)
        raise


if __name__ == "__main__":
    raise SystemExit(main())
