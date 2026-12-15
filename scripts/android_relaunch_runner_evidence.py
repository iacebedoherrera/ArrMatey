#!/usr/bin/env python3
"""Record Android runner status even when setup fails before the relaunch test."""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path
from typing import Any


def runner_evidence(
    result_path: Path,
    *,
    source_sha: str,
    ci_run_id: str,
    ci_attempt: str,
    ci_run_url: str,
    runner_outcome: str,
    runner_ref: str,
) -> dict[str, Any]:
    result: dict[str, Any] | None = None
    result_error: str | None = None
    result_present = result_path.is_file()

    if result_present:
        try:
            loaded = json.loads(result_path.read_text(encoding="utf-8"))
            if not isinstance(loaded, dict):
                result_error = "result.json no contiene un objeto JSON"
            else:
                result = loaded
        except (OSError, json.JSONDecodeError) as error:
            result_error = f"No se pudo leer result.json: {error}"

    identity_matches = bool(
        result
        and str(result.get("source_sha", "")) == source_sha
        and str(result.get("test_run_id", "")) == ci_run_id
        and str(result.get("ci_attempt", "")) == ci_attempt
    )
    test_passed = bool(result and result.get("passed") is True)
    reasons: list[str] = []

    if not result_present:
        reasons.append(
            "No se generó result.json; el relanzamiento no tiene evidencia de ejecución completa."
        )
    elif result_error:
        reasons.append(result_error)
    elif not identity_matches:
        reasons.append("result.json no coincide con el SHA, run o intento actual de CI.")
    elif not test_passed:
        reasons.append(str(result.get("failure", "La prueba de relanzamiento no pasó.")))

    if runner_outcome != "success":
        reasons.append(f"El runner Android terminó con outcome {runner_outcome!r}.")

    passed = result_present and result_error is None and identity_matches and test_passed and runner_outcome == "success"
    status = "passed" if passed else "not-confirmed" if not result_present else "failed"

    return {
        "test": "android-app-language-process-relaunch",
        "source_sha": source_sha,
        "ci_run_id": ci_run_id,
        "ci_attempt": ci_attempt,
        "ci_run_url": ci_run_url,
        "runner_ref": runner_ref,
        "runner_outcome": runner_outcome,
        "script_result_present": result_present,
        "script_execution_confirmed": identity_matches,
        "test_passed": test_passed,
        "status": status,
        "failure": "; ".join(reasons) or None,
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output-dir", type=Path, required=True)
    parser.add_argument("--source-sha", required=True)
    parser.add_argument("--ci-run-id", required=True)
    parser.add_argument("--ci-attempt", required=True)
    parser.add_argument("--ci-run-url", required=True)
    parser.add_argument("--runner-outcome", required=True)
    parser.add_argument("--runner-ref", required=True)
    args = parser.parse_args(argv)

    args.output_dir.mkdir(parents=True, exist_ok=True)
    evidence = runner_evidence(
        args.output_dir / "result.json",
        source_sha=args.source_sha,
        ci_run_id=args.ci_run_id,
        ci_attempt=args.ci_attempt,
        ci_run_url=args.ci_run_url,
        runner_outcome=args.runner_outcome,
        runner_ref=args.runner_ref,
    )
    evidence_path = args.output_dir / "runner-status.json"
    evidence_path.write_text(json.dumps(evidence, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps(evidence, indent=2, ensure_ascii=False))

    if args.runner_outcome == "success" and evidence["status"] != "passed":
        print("Android runner finished without valid relaunch evidence.", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
