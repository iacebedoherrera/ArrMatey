#!/usr/bin/env python3
"""Avanza el espejo de upstream y su rama de revisión sin forzar referencias."""

from __future__ import annotations

import argparse
import json
import os
import subprocess
import sys
from pathlib import Path
from urllib.parse import urlparse


SYNC_BRANCH = "sync/upstream-main"
MAIN_REF = "refs/heads/main"
CUSTOM_REF = "refs/remotes/origin/custom"
SYNC_REF = f"refs/heads/{SYNC_BRANCH}"


class SyncFailure(RuntimeError):
    def __init__(self, phase: str, message: str, upstream_sha: str = "") -> None:
        super().__init__(message)
        self.phase = phase
        self.upstream_sha = upstream_sha


def _git(repo: Path, *args: str, check: bool = True) -> subprocess.CompletedProcess[str]:
    result = subprocess.run(
        ["git", "-C", str(repo), *args],
        text=True,
        capture_output=True,
        check=False,
        env={**os.environ, "GIT_TERMINAL_PROMPT": "0"},
    )
    if check and result.returncode:
        raise RuntimeError(f"falló git {args[0]} (código {result.returncode})")
    return result


def _write_output(name: str, value: str) -> None:
    output_path = os.environ.get("GITHUB_OUTPUT")
    if output_path:
        with Path(output_path).open("a", encoding="utf-8") as output:
            output.write(f"{name}={value}\n")


def _set_phase(phase: str, upstream_sha: str = "") -> None:
    _write_output("failure_phase", phase)
    if upstream_sha:
        _write_output("upstream_sha", upstream_sha)


def _is_ancestor(repo: Path, ancestor: str, descendant: str) -> bool:
    return _git(
        repo, "merge-base", "--is-ancestor", ancestor, descendant, check=False
    ).returncode == 0


def _remote_ref_exists(repo: Path, remote: str, ref: str) -> bool:
    result = _git(repo, "ls-remote", "--heads", remote, ref, check=False)
    if result.returncode:
        raise RuntimeError("No se pudo consultar la rama remota.")
    return bool(result.stdout.strip())


def _push_ref(repo: Path, origin_url: str, refspec: str, phase: str, repository: str) -> None:
    parsed = urlparse(origin_url)
    if parsed.hostname == "github.com":
        if not os.environ.get("GH_TOKEN"):
            raise SyncFailure(phase, "No está disponible el token de instalación de GitHub App.")
        if not repository or "/" not in repository:
            raise SyncFailure(phase, "No está disponible el nombre del repositorio de GitHub.")
        push_url = f"https://github.com/{repository}.git"
        result = _git(repo, "push", push_url, refspec, check=False)
    else:
        result = _git(repo, "push", "origin", refspec, check=False)
    if result.returncode:
        raise SyncFailure(
            phase,
            "GitHub rechazó la actualización fast-forward; no se intentó forzar la referencia.",
        )


def _has_workflow_changes(repo: Path, old_sha: str, new_sha: str) -> bool:
    if old_sha == new_sha:
        return False
    result = _git(
        repo,
        "log",
        "--format=",
        "--name-only",
        f"{old_sha}..{new_sha}",
        "--",
        ".github/workflows",
    )
    return any(line.strip() for line in result.stdout.splitlines())


def _check_mergeability(repo: Path, custom_sha: str, upstream_sha: str) -> bool:
    if _is_ancestor(repo, upstream_sha, custom_sha):
        return False
    merge = _git(repo, "merge-tree", "--write-tree", custom_sha, upstream_sha, check=False)
    if merge.returncode == 0:
        return False
    if merge.returncode == 1:
        return True
    raise SyncFailure(
        "check-custom-merge",
        "No se pudo comprobar si upstream/main puede integrarse con custom.",
        upstream_sha,
    )


def _query_open_pr(
    repo: Path,
    repository: str,
    sync_sha: str,
    phase: str,
) -> dict[str, str] | None:
    owner = repository.split("/", 1)[0]
    prs_result = subprocess.run(
        [
            "gh",
            "api",
            "--method",
            "GET",
            f"repos/{repository}/pulls",
            "-f",
            "state=open",
            "-f",
            "base=custom",
            "-f",
            f"head={owner}:{SYNC_BRANCH}",
            "-F",
            "per_page=100",
        ],
        text=True,
        capture_output=True,
        check=False,
        env={**os.environ, "GH_PROMPT_DISABLED": "1"},
    )
    if prs_result.returncode:
        raise SyncFailure(phase, "No se pudo consultar la PR de sincronización.", sync_sha)
    prs = json.loads(prs_result.stdout)
    matching = [
        pr
        for pr in prs
        if pr.get("state") == "open"
        and pr.get("head", {}).get("ref") == SYNC_BRANCH
        and pr.get("base", {}).get("ref") == "custom"
        and (pr.get("head", {}).get("repo") or {}).get("full_name") == repository
        and (pr.get("base", {}).get("repo") or {}).get("full_name") == repository
    ]
    if len(matching) > 1:
        raise SyncFailure(
            phase,
            "Hay más de una PR abierta desde sync/upstream-main; requiere revisión manual.",
            sync_sha,
        )
    if not matching:
        return None
    pr = matching[0]
    return {"number": str(pr["number"]), "url": str(pr["html_url"])}


def _open_or_create_pr(
    repo: Path,
    custom_sha: str,
    sync_sha: str,
    existing_pr: dict[str, str] | None,
) -> tuple[str, str]:
    repository = os.environ.get("GITHUB_REPOSITORY", "")
    if not repository:
        return "", ""

    _set_phase("create-pr", sync_sha)
    if existing_pr:
        return existing_pr["number"], existing_pr["url"]
    count = _git(repo, "rev-list", "--count", f"{custom_sha}..{sync_sha}").stdout.strip()
    if count == "0":
        return "", ""

    body = (
        "Sincronización automática de `upstream/main` hacia `custom`.\n\n"
        "Revisa los cambios y los checks de Android e iOS antes de integrar. "
        "Esta PR no se fusiona automáticamente."
    )
    create_result = subprocess.run(
        [
            "gh",
            "pr",
            "create",
            "--repo",
            repository,
            "--head",
            SYNC_BRANCH,
            "--base",
            "custom",
            "--title",
            "Sincronización de upstream/main hacia custom",
            "--body",
            body,
        ],
        text=True,
        capture_output=True,
        check=False,
        env={**os.environ, "GH_PROMPT_DISABLED": "1"},
    )
    if create_result.returncode:
        raise SyncFailure("create-pr", "No se pudo crear la PR de sincronización.", sync_sha)
    created_pr = _query_open_pr(repo, repository, sync_sha, "create-pr")
    if not created_pr:
        raise SyncFailure("create-pr", "GitHub no muestra la PR tras crearla.", sync_sha)
    _write_output("pr_number", created_pr["number"])
    _write_output("pr_url", created_pr["url"])
    return created_pr["number"], created_pr["url"]


def synchronize(repo: Path, upstream_url: str, dry_run: bool) -> dict[str, str]:
    phase = "validate"
    upstream_sha = ""
    try:
        if os.environ.get("GITHUB_REF") and os.environ["GITHUB_REF"] != "refs/heads/custom":
            raise SyncFailure("validate", "El flujo solo puede ejecutarse desde la rama custom.")

        origin_url = _git(repo, "remote", "get-url", "origin").stdout.strip()
        existing_remotes = _git(repo, "remote").stdout.splitlines()
        if "upstream" in existing_remotes:
            _git(repo, "remote", "set-url", "upstream", upstream_url)
        else:
            _git(repo, "remote", "add", "upstream", upstream_url)

        phase = "fetch-origin"
        _set_phase(phase)
        _git(
            repo,
            "fetch",
            "--no-tags",
            "origin",
            f"+{MAIN_REF}:refs/remotes/origin/main",
            f"+refs/heads/custom:{CUSTOM_REF}",
        )
        has_sync_branch = _remote_ref_exists(repo, "origin", SYNC_REF)
        if has_sync_branch:
            _git(
                repo,
                "fetch",
                "--no-tags",
                "origin",
                f"+{SYNC_REF}:refs/remotes/origin/{SYNC_BRANCH}",
            )

        phase = "fetch-upstream"
        _set_phase(phase)
        _git(
            repo,
            "fetch",
            "--no-tags",
            "upstream",
            "+refs/heads/main:refs/remotes/upstream/main",
        )
        main_sha = _git(repo, "rev-parse", "refs/remotes/origin/main").stdout.strip()
        custom_sha = _git(repo, "rev-parse", CUSTOM_REF).stdout.strip()
        upstream_sha = _git(repo, "rev-parse", "refs/remotes/upstream/main").stdout.strip()
        _set_phase(phase, upstream_sha)

        phase = "preflight-fast-forward"
        _set_phase(phase, upstream_sha)
        if not _is_ancestor(repo, main_sha, upstream_sha):
            raise SyncFailure(
                phase,
                "upstream/main no avanza mediante fast-forward desde origin/main; main conserva su SHA actual.",
                upstream_sha,
            )
        sync_remote_ref = f"refs/remotes/origin/{SYNC_BRANCH}"
        if has_sync_branch:
            sync_sha = _git(repo, "rev-parse", sync_remote_ref).stdout.strip()
            if not _is_ancestor(repo, sync_sha, upstream_sha):
                raise SyncFailure(
                    phase,
                    "sync/upstream-main divergió y no se puede avanzar mediante fast-forward; se conserva.",
                    upstream_sha,
                )
        else:
            sync_sha = ""

        phase = "workflow-permission-preflight"
        _set_phase(phase, upstream_sha)
        workflow_changes = _has_workflow_changes(repo, main_sha, upstream_sha)
        if sync_sha and _has_workflow_changes(repo, sync_sha, upstream_sha):
            workflow_changes = True
        if workflow_changes:
            raise SyncFailure(
                phase,
                "La actualización modifica .github/workflows y requiere permiso Workflows; no se cambió ninguna referencia.",
                upstream_sha,
            )

        repository = os.environ.get("GITHUB_REPOSITORY", "")
        if not dry_run and urlparse(origin_url).hostname == "github.com":
            phase = "app-token"
            _set_phase(phase, upstream_sha)
            if not os.environ.get("GH_TOKEN"):
                raise SyncFailure(phase, "No está disponible el token de instalación de GitHub App.", upstream_sha)
            if not repository or "/" not in repository:
                raise SyncFailure(phase, "GITHUB_REPOSITORY no tiene el formato esperado owner/repo.", upstream_sha)
            auth_result = subprocess.run(
                ["gh", "auth", "setup-git", "--hostname", "github.com"],
                text=True,
                capture_output=True,
                check=False,
                env={**os.environ, "GH_PROMPT_DISABLED": "1"},
            )
            if auth_result.returncode:
                raise SyncFailure(phase, "No se pudo preparar la autenticación Git con la GitHub App.", upstream_sha)

        existing_pr = None
        pr_number = ""
        pr_url = ""
        if not dry_run and repository:
            phase = "query-existing-pr"
            _set_phase(phase, upstream_sha)
            existing_pr = _query_open_pr(repo, repository, upstream_sha, phase)
            if existing_pr:
                pr_number = existing_pr["number"]
                pr_url = existing_pr["url"]
                _write_output("pr_number", pr_number)
                _write_output("pr_url", pr_url)

        phase = "advance-main"
        _set_phase(phase, upstream_sha)
        if main_sha != upstream_sha and not dry_run:
            _push_ref(repo, origin_url, f"{upstream_sha}:{MAIN_REF}", phase, repository)

        phase = "check-custom-merge"
        _set_phase(phase, upstream_sha)
        if _check_mergeability(repo, custom_sha, upstream_sha):
            raise SyncFailure(
                phase,
                "upstream/main tiene conflictos con custom; main puede avanzar, pero custom y sync/upstream-main se conservan y no se modifica la PR.",
                upstream_sha,
            )

        phase = "advance-sync"
        _set_phase(phase, upstream_sha)
        if sync_sha != upstream_sha and not dry_run:
            _push_ref(repo, origin_url, f"{upstream_sha}:{SYNC_REF}", phase, repository)
            sync_sha = upstream_sha
        if dry_run:
            sync_sha = upstream_sha

        if not dry_run:
            phase = "create-pr"
            _set_phase(phase, upstream_sha)
            pr_number, pr_url = _open_or_create_pr(repo, custom_sha, sync_sha, existing_pr)
        else:
            _set_phase("dry-run-complete", upstream_sha)

        return {
            "main_sha": upstream_sha if (main_sha != upstream_sha and not dry_run) else main_sha,
            "upstream_sha": upstream_sha,
            "sync_sha": sync_sha,
            "pr_number": pr_number,
            "pr_url": pr_url,
            "dry_run": str(dry_run).lower(),
        }
    except SyncFailure as error:
        _set_phase(error.phase, error.upstream_sha or upstream_sha)
        raise
    except (OSError, RuntimeError, json.JSONDecodeError) as error:
        _set_phase(phase, upstream_sha)
        raise SyncFailure(phase, f"Falló la sincronización durante la fase {phase}.", upstream_sha) from error


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path.cwd())
    parser.add_argument("--upstream-url", default=os.environ.get("UPSTREAM_URL", ""))
    parser.add_argument(
        "--dry-run",
        action="store_true",
        default=os.environ.get("DRY_RUN", "false").lower() == "true",
    )
    args = parser.parse_args()
    if not args.upstream_url:
        print("::error::Falta configurar UPSTREAM_URL.")
        _set_phase("validate")
        return 1

    try:
        result = synchronize(args.repo.resolve(), args.upstream_url, args.dry_run)
    except SyncFailure as error:
        print(f"::error title=Falló la sincronización de upstream::{error}")
        return 1

    _write_output("failure_phase", "complete")
    _write_output("upstream_sha", result["upstream_sha"])
    _write_output("sync_sha", result["sync_sha"])
    _write_output("pr_number", result["pr_number"])
    _write_output("pr_url", result["pr_url"])
    print(
        "Sincronización terminada: "
        f"simulación={result['dry_run']}, SHA upstream={result['upstream_sha']}, "
        f"PR={'creada o reutilizada' if result['pr_url'] else 'no necesaria'}"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
