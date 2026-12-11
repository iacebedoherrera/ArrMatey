#!/usr/bin/env python3
"""Sincroniza upstream/main con el espejo y prepara una PR revisable."""

from __future__ import annotations

import json
import os
import re
import subprocess
import sys
from dataclasses import dataclass
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import quote, urlencode, urlsplit
from urllib.request import Request, urlopen


REPOSITORY_PATTERN = re.compile(r"^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
SHA_PATTERN = re.compile(r"^[0-9a-f]{40,64}$")
SYNC_BRANCH = "sync/upstream-main"
SYNC_REF = f"refs/heads/{SYNC_BRANCH}"


class GitHubAPIError(RuntimeError):
    def __init__(self, status: int, message: str) -> None:
        super().__init__(message)
        self.status = status


class GitHubAPI:
    """Cliente REST pequeño que nunca incluye credenciales en los errores."""

    def __init__(self, token: str, api_url: str = "https://api.github.com") -> None:
        parsed = urlsplit(api_url)
        if parsed.scheme != "https" or not parsed.netloc:
            raise ValueError("GITHUB_API_URL debe ser una URL HTTPS válida")
        self.api_url = api_url.rstrip("/")
        self.token = token

    def request(self, method: str, path: str, payload: dict | None = None):
        body = None if payload is None else json.dumps(payload).encode("utf-8")
        request = Request(
            f"{self.api_url}{path}",
            data=body,
            method=method,
            headers={
                "Accept": "application/vnd.github+json",
                "Authorization": f"Bearer {self.token}",
                "Content-Type": "application/json",
                "User-Agent": "ArrMatey-upstream-sync",
                "X-GitHub-Api-Version": "2022-11-28",
            },
        )
        try:
            with urlopen(request, timeout=30) as response:
                content = response.read()
        except HTTPError as error:
            raise GitHubAPIError(error.code, f"GitHub API respondió HTTP {error.code}") from None
        except URLError as error:
            raise RuntimeError(f"No se pudo contactar con GitHub API: {error.reason}") from None
        if not content:
            return None
        return json.loads(content.decode("utf-8"))


@dataclass
class SyncFailure(RuntimeError):
    phase: str
    message: str
    upstream_sha: str = ""
    pr_number: str = ""
    pr_url: str = ""

    def __str__(self) -> str:
        return self.message


class UpstreamSync:
    def __init__(
        self,
        repository: Path,
        upstream_url: str,
        dry_run: bool,
        api: GitHubAPI | None = None,
        environment: dict[str, str] | None = None,
    ) -> None:
        self.repository = repository.resolve()
        self.upstream_url = upstream_url
        self.dry_run = dry_run
        self.environment = os.environ if environment is None else environment
        self.api = api
        self.upstream_sha = ""
        self.pr_number = ""
        self.pr_url = ""
        self.phase = "preflight"

    def _git(self, *args: str, phase: str | None = None) -> str:
        result = subprocess.run(
            ["git", "-C", str(self.repository), *args],
            text=True,
            capture_output=True,
            check=False,
        )
        if result.returncode:
            operation = phase or self.phase
            raise SyncFailure(operation, f"Falló una operación Git durante {operation}.", self.upstream_sha)
        return result.stdout.strip()

    def _git_result(self, *args: str) -> subprocess.CompletedProcess[str]:
        return subprocess.run(
            ["git", "-C", str(self.repository), *args],
            text=True,
            capture_output=True,
            check=False,
        )

    def _ensure_upstream_remote(self) -> None:
        result = self._git_result("remote", "get-url", "upstream")
        if result.returncode:
            self._git("remote", "add", "upstream", self.upstream_url)
            return
        if result.stdout.strip() != self.upstream_url:
            raise SyncFailure(
                "preflight-remotes",
                "El remoto upstream configurado no coincide con UPSTREAM_URL.",
                self.upstream_sha,
            )

    def _fetch_ref(self, remote: str, ref: str, *, optional: bool = False) -> str:
        listed = self._git("ls-remote", "--heads", remote, ref, phase="fetch-refs")
        if not listed:
            if optional:
                return ""
            raise SyncFailure("fetch-refs", f"No se encontró la referencia {ref} en {remote}.", self.upstream_sha)
        try:
            sha = listed.split()[0].lower()
        except (IndexError, AttributeError):
            raise SyncFailure("fetch-refs", f"La referencia {ref} de {remote} no es válida.", self.upstream_sha) from None
        if not SHA_PATTERN.fullmatch(sha):
            raise SyncFailure("fetch-refs", f"La referencia {ref} de {remote} no contiene un SHA válido.", self.upstream_sha)
        self._git("fetch", "--no-tags", remote, ref, phase="fetch-refs")
        fetched_sha = self._git("rev-parse", "FETCH_HEAD", phase="fetch-refs").lower()
        if fetched_sha != sha:
            raise SyncFailure("fetch-refs", f"La referencia {ref} de {remote} cambió durante la lectura.", self.upstream_sha)
        return sha

    def _is_ancestor(self, older: str, newer: str) -> bool:
        result = self._git_result("merge-base", "--is-ancestor", older, newer)
        if result.returncode == 0:
            return True
        if result.returncode == 1:
            return False
        raise SyncFailure("preflight-fast-forward", "No se pudo comprobar la relación entre las referencias.", self.upstream_sha)

    def _changed_workflow_paths(self, base_sha: str, target_sha: str) -> list[str]:
        result = self._git_result(
            "diff",
            "--name-only",
            "--diff-filter=ACDMRT",
            base_sha,
            target_sha,
            "--",
            ".github/workflows/",
        )
        if result.returncode:
            raise SyncFailure(
                "workflow-permission-preflight",
                "No se pudieron comprobar los cambios de workflows.",
                self.upstream_sha,
            )
        return [line for line in result.stdout.splitlines() if line]

    def _custom_merge_is_clean(self, custom_sha: str) -> bool:
        result = self._git_result("merge-tree", "--write-tree", custom_sha, self.upstream_sha)
        if result.returncode == 0:
            return True
        if result.returncode == 1:
            return False
        raise SyncFailure(
            "check-custom-merge",
            "No se pudo evaluar la integración de upstream con custom.",
            self.upstream_sha,
        )

    def _push_fast_forward(self, sha: str, ref: str, phase: str) -> None:
        self._git("push", "--porcelain", "origin", f"{sha}:{ref}", phase=phase)

    def _repository_path(self) -> tuple[str, str, str]:
        repository = self.environment.get("GITHUB_REPOSITORY", "")
        if not REPOSITORY_PATTERN.fullmatch(repository) or any(
            part in {".", ".."} for part in repository.split("/", 1)
        ):
            raise SyncFailure("github-api", "GITHUB_REPOSITORY no tiene el formato esperado.", self.upstream_sha)
        owner, name = repository.split("/", 1)
        return repository, f"/repos/{quote(owner)}/{quote(name)}", owner

    def _api(self) -> GitHubAPI:
        if self.api is not None:
            return self.api
        token = self.environment.get("GH_TOKEN", "")
        if not token:
            raise SyncFailure("github-api", "Falta GH_TOKEN para crear o actualizar la Pull Request.", self.upstream_sha)
        return GitHubAPI(token, self.environment.get("GITHUB_API_URL", "https://api.github.com"))

    def _find_pull_requests(self, api: GitHubAPI, repository_path: str, owner: str) -> list[dict]:
        query = urlencode({"state": "open", "head": f"{owner}:{SYNC_BRANCH}", "base": "custom", "per_page": "100"})
        result = api.request("GET", f"{repository_path}/pulls?{query}")
        if not isinstance(result, list):
            raise SyncFailure("github-api", "GitHub API no devolvió una lista de Pull Requests.", self.upstream_sha)
        return [
            pull_request
            for pull_request in result
            if isinstance(pull_request, dict)
            and (pull_request.get("head") or {}).get("ref") == SYNC_BRANCH
            and (pull_request.get("base") or {}).get("ref") == "custom"
            and isinstance(
                ((pull_request.get("head") or {}).get("repo") or {}).get("full_name"), str
            )
            and ((pull_request.get("head") or {}).get("repo") or {})["full_name"].casefold()
            == self.environment.get("GITHUB_REPOSITORY", "").casefold()
            and isinstance(
                ((pull_request.get("base") or {}).get("repo") or {}).get("full_name"), str
            )
            and ((pull_request.get("base") or {}).get("repo") or {})["full_name"].casefold()
            == self.environment.get("GITHUB_REPOSITORY", "").casefold()
        ]

    def _record_pull_request_reference(self, pull_request: dict, repository: str) -> None:
        number = str(pull_request.get("number", ""))
        if not number.isdigit():
            raise SyncFailure(
                "github-api",
                "La Pull Request abierta no contiene un número válido.",
                self.upstream_sha,
            )
        encoded_repository = "/".join(quote(part, safe="") for part in repository.split("/", 1))
        self.pr_number = number
        self.pr_url = f"https://github.com/{encoded_repository}/pull/{number}"

    def _ensure_pull_request(
        self,
        api: GitHubAPI,
        repository: str,
        repository_path: str,
        owner: str,
        existing: list[dict],
    ) -> None:
        if len(existing) > 1:
            raise SyncFailure(
                "github-api",
                "Hay más de una Pull Request abierta para sync/upstream-main; se requiere revisión manual.",
                self.upstream_sha,
            )

        short_sha = self.upstream_sha[:12]
        title = f"Sincronizar upstream/main ({short_sha})"
        body = "\n".join(
            [
                "Actualización automática de `upstream/main` para revisión humana.",
                "",
                f"- Commit upstream: `{self.upstream_sha}`",
                "- Rama estable: `custom`",
                "- La automatización no fusiona esta Pull Request.",
            ]
        )
        if existing:
            pull_request = existing[0]
            number = str(pull_request.get("number", ""))
            if not number.isdigit():
                raise SyncFailure("github-api", "La Pull Request abierta no contiene un número válido.", self.upstream_sha)
            result = api.request(
                "PATCH",
                f"{repository_path}/pulls/{number}",
                {"title": title, "body": body},
            )
        else:
            try:
                result = api.request(
                    "POST",
                    f"{repository_path}/pulls",
                    {"title": title, "body": body, "head": SYNC_BRANCH, "base": "custom"},
                )
            except GitHubAPIError as error:
                # Dos ejecuciones podrían consultar simultáneamente y competir por crear la PR.
                if error.status != 422:
                    raise
                existing = self._find_pull_requests(api, repository_path, owner)
                if len(existing) != 1:
                    raise SyncFailure("github-api", "GitHub rechazó la creación de la Pull Request.", self.upstream_sha) from None
                result = existing[0]

        if not isinstance(result, dict):
            raise SyncFailure("github-api", "GitHub API no devolvió la Pull Request creada o actualizada.", self.upstream_sha)
        self._record_pull_request_reference(result, repository)

    def _write_outputs(self, *, failure_phase: str = "") -> None:
        output_path = self.environment.get("GITHUB_OUTPUT", "")
        if not output_path:
            return
        values = {
            "dry_run": "true" if self.dry_run else "false",
            "failure_phase": failure_phase,
            "upstream_sha": self.upstream_sha,
            "pr_number": self.pr_number,
            "pr_url": self.pr_url,
        }
        with Path(output_path).open("a", encoding="utf-8") as output:
            for key, value in values.items():
                safe_value = value.replace("\r", " ").replace("\n", " ")
                output.write(f"{key}={safe_value}\n")

    def run(self) -> dict[str, str]:
        pull_request_context: tuple[GitHubAPI, str, str, str, list[dict]] | None = None
        try:
            self.phase = "preflight-remotes"
            self._ensure_upstream_remote()

            self.phase = "fetch-upstream"
            self.upstream_sha = self._fetch_ref("upstream", "refs/heads/main")

            self.phase = "fetch-origin"
            main_sha = self._fetch_ref("origin", "refs/heads/main")
            custom_sha = self._fetch_ref("origin", "refs/heads/custom")
            sync_sha = self._fetch_ref("origin", SYNC_REF, optional=True)

            if not self.dry_run:
                self.phase = "query-existing-pr"
                repository, repository_path, owner = self._repository_path()
                api = self._api()
                existing_pull_requests = self._find_pull_requests(api, repository_path, owner)
                if len(existing_pull_requests) > 1:
                    raise SyncFailure(
                        self.phase,
                        "Hay más de una Pull Request abierta para sync/upstream-main; se requiere revisión manual.",
                        self.upstream_sha,
                    )
                if existing_pull_requests:
                    self._record_pull_request_reference(existing_pull_requests[0], repository)
                pull_request_context = (
                    api,
                    repository,
                    repository_path,
                    owner,
                    existing_pull_requests,
                )

            self.phase = "preflight-fast-forward"
            if not self._is_ancestor(main_sha, self.upstream_sha):
                raise SyncFailure(
                    self.phase,
                    "origin/main no es ancestro de upstream/main; se conserva el espejo sin reescribirlo.",
                    self.upstream_sha,
                )
            if sync_sha and not self._is_ancestor(sync_sha, self.upstream_sha):
                raise SyncFailure(
                    self.phase,
                    "sync/upstream-main no es ancestro de upstream/main; se conserva la rama sin reescribirla.",
                    self.upstream_sha,
                )

            self.phase = "workflow-permission-preflight"
            workflow_paths = self._changed_workflow_paths(main_sha, self.upstream_sha)
            if sync_sha:
                workflow_paths.extend(self._changed_workflow_paths(sync_sha, self.upstream_sha))
            if workflow_paths:
                raise SyncFailure(
                    self.phase,
                    "Upstream cambió archivos de .github/workflows; la App no tiene permiso Workflows y no se actualizarán refs.",
                    self.upstream_sha,
                )

            if self.dry_run:
                self.phase = "check-custom-merge"
                already_integrated = self._is_ancestor(self.upstream_sha, custom_sha)
                if not already_integrated and not self._custom_merge_is_clean(custom_sha):
                    raise SyncFailure(
                        self.phase,
                        "La actualización upstream entra en conflicto con custom; la simulación no escribió refs.",
                        self.upstream_sha,
                    )
                result = {
                    "dry_run": "true",
                    "upstream_sha": self.upstream_sha,
                    "main_sha": main_sha,
                    "sync_sha": sync_sha,
                    "already_integrated": "true" if already_integrated else "false",
                    "pr_number": "",
                    "pr_url": "",
                }
                self._write_outputs()
                return result

            self.phase = "update-main"
            if main_sha != self.upstream_sha:
                self._push_fast_forward(self.upstream_sha, "refs/heads/main", self.phase)

            # Releer custom justo antes de comprobar el merge, para reducir la ventana de carrera.
            self.phase = "check-custom-merge"
            custom_sha = self._fetch_ref("origin", "refs/heads/custom")
            if self._is_ancestor(self.upstream_sha, custom_sha):
                self.phase = "update-sync-branch"
                if sync_sha != self.upstream_sha:
                    self._push_fast_forward(self.upstream_sha, SYNC_REF, self.phase)
                result = {
                    "dry_run": "false",
                    "upstream_sha": self.upstream_sha,
                    "main_sha": self.upstream_sha,
                    "sync_sha": self.upstream_sha,
                    "already_integrated": "true",
                    "pr_number": self.pr_number,
                    "pr_url": self.pr_url,
                }
                self._write_outputs()
                return result

            if not self._custom_merge_is_clean(custom_sha):
                raise SyncFailure(
                    self.phase,
                    "La actualización upstream entra en conflicto con custom; main puede avanzar, pero sync/upstream-main y custom permanecen intactas.",
                    self.upstream_sha,
                )

            self.phase = "update-sync-branch"
            if sync_sha != self.upstream_sha:
                self._push_fast_forward(self.upstream_sha, SYNC_REF, self.phase)

            self.phase = "github-api"
            if pull_request_context is None:
                raise SyncFailure(
                    self.phase,
                    "No se pudo preparar el contexto de la Pull Request.",
                    self.upstream_sha,
                )
            self._ensure_pull_request(*pull_request_context)
            result = {
                "dry_run": "false",
                "upstream_sha": self.upstream_sha,
                "main_sha": self.upstream_sha,
                "sync_sha": self.upstream_sha,
                "already_integrated": "false",
                "pr_number": self.pr_number,
                "pr_url": self.pr_url,
            }
            self._write_outputs()
            return result
        except SyncFailure as error:
            self._write_outputs(failure_phase=error.phase)
            raise
        except (RuntimeError, OSError, ValueError) as error:
            failure = SyncFailure(self.phase, str(error), self.upstream_sha, self.pr_number, self.pr_url)
            self._write_outputs(failure_phase=failure.phase)
            raise failure from None


def synchronize(
    repository: Path,
    upstream_url: str,
    *,
    dry_run: bool,
    api: GitHubAPI | None = None,
    environment: dict[str, str] | None = None,
) -> dict[str, str]:
    """Ejecuta una sincronización y devuelve sus valores de resumen."""
    return UpstreamSync(repository, upstream_url, dry_run, api, environment).run()


def main() -> int:
    repository = Path(os.environ.get("GITHUB_WORKSPACE", "."))
    upstream_url = os.environ.get("UPSTREAM_URL", "")
    if not upstream_url:
        print("Falta UPSTREAM_URL.", file=sys.stderr)
        return 2
    dry_run = os.environ.get("SYNC_DRY_RUN", "false").casefold() == "true"
    try:
        result = synchronize(repository, upstream_url, dry_run=dry_run)
    except SyncFailure as error:
        print(f"Falló la sincronización en {error.phase}: {error}", file=sys.stderr)
        return 1
    summary = "simulación" if result["dry_run"] == "true" else "sincronización"
    print(f"Finalizó la {summary} de upstream/main en {result['upstream_sha']}.")
    if result.get("already_integrated") == "true":
        print("upstream/main ya está integrado en custom; no se crea una Pull Request.")
    elif result["dry_run"] == "true":
        print(
            "Plan: avanzar main y sync/upstream-main a upstream/main; "
            "custom conserva su SHA y no se crea una Pull Request."
        )
    if result["pr_number"]:
        print(f"Pull Request: #{result['pr_number']} {result['pr_url']}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
