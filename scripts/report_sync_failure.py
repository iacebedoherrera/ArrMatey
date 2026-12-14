#!/usr/bin/env python3
"""Crea o actualiza la incidencia común de fallos de AM-04."""

from __future__ import annotations

import json
import os
import re
import sys
from datetime import datetime, timezone
from urllib.error import HTTPError, URLError
from urllib.parse import quote, urlsplit
from urllib.request import Request, urlopen


MARKER = "<!-- arrmatey-upstream-sync-report -->"
ISSUE_TITLE = "AM-04: fallo de sincronización upstream"
API_VERSION = "2026-03-10"
MAX_HISTORY_RUNS = 40
MAX_ISSUE_BODY_LENGTH = 48_000
RUN_MARKER_PATTERN = re.compile(r"<!-- arrmatey-upstream-sync-run:([a-zA-Z0-9_-]+) -->")
REPOSITORY_PATTERN = re.compile(r"^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
SHA_PATTERN = re.compile(r"^[0-9a-fA-F]{7,64}$")
RUN_ID_PATTERN = re.compile(r"^[1-9][0-9]*$")
ISSUE_NUMBER_PATTERN = re.compile(r"^[1-9][0-9]*$")


class GitHubAPI:
    def __init__(self, token: str, api_url: str) -> None:
        parsed = urlsplit(api_url)
        if parsed.scheme != "https" or not parsed.netloc:
            raise ValueError("GITHUB_API_URL debe ser una URL HTTPS válida")
        self.api_url = api_url.rstrip("/")
        self.token = token

    def request(self, method: str, path: str, payload: dict | None = None):
        data = None if payload is None else json.dumps(payload).encode("utf-8")
        request = Request(
            f"{self.api_url}{path}",
            data=data,
            method=method,
            headers={
                "Accept": "application/vnd.github+json",
                "Authorization": f"Bearer {self.token}",
                "Content-Type": "application/json",
                "User-Agent": "ArrMatey-upstream-sync-reporter",
                "X-GitHub-Api-Version": API_VERSION,
            },
        )
        try:
            with urlopen(request, timeout=30) as response:
                content = response.read()
        except HTTPError as error:
            raise RuntimeError(f"GitHub API respondió HTTP {error.code}") from None
        except URLError as error:
            raise RuntimeError(f"No se pudo contactar con GitHub API: {error.reason}") from None
        if not content:
            return None
        return json.loads(content.decode("utf-8"))


def markdown_code(value: str) -> str:
    """Protege texto externo con delimitadores largos y espacios de padding."""
    safe_value = value.replace("\r", " ").replace("\n", " ")
    longest_run = max((len(run) for run in re.findall(r"`+", safe_value)), default=0)
    fence = "`" * (longest_run + 1)
    return f"{fence} {safe_value} {fence}"


def canonical_repository_url(repository: str) -> str:
    owner, name = repository.split("/", 1)
    return f"https://github.com/{quote(owner, safe='')}/{quote(name, safe='')}"


def canonical_workflow_url(repository: str, value: str) -> str | None:
    """Acepta solo una URL de ejecución de este repo y reconstruye su forma canónica."""
    parsed = urlsplit(value)
    if (
        parsed.scheme != "https"
        or parsed.hostname != "github.com"
        or parsed.username
        or parsed.password
    ):
        return None
    repository_url = canonical_repository_url(repository)
    prefix = f"/{repository_url.removeprefix('https://github.com/')}/actions/runs/"
    match = re.fullmatch(re.escape(prefix) + r"([1-9][0-9]*)(?:/attempts/[1-9][0-9]*)?/?", parsed.path)
    if not match:
        return None
    return f"{repository_url}/actions/runs/{match.group(1)}"


def canonical_pull_request_url(repository: str, number: str, value: str) -> str | None:
    """Deriva el enlace de PR del repo y un número verificado, nunca inserta una URL recibida."""
    if ISSUE_NUMBER_PATTERN.fullmatch(number):
        return f"{canonical_repository_url(repository)}/pull/{number}"

    parsed = urlsplit(value)
    if (
        parsed.scheme != "https"
        or parsed.hostname != "github.com"
        or parsed.username
        or parsed.password
    ):
        return None
    repository_url = canonical_repository_url(repository)
    prefix = f"/{repository_url.removeprefix('https://github.com/')}/pull/"
    match = re.fullmatch(re.escape(prefix) + r"([1-9][0-9]*)/?", parsed.path)
    if not match:
        return None
    return f"{repository_url}/pull/{match.group(1)}"


def repository_matches(value: str | None, expected: str) -> bool:
    return isinstance(value, str) and value.casefold() == expected.casefold()


def verified_ci_context(
    api: GitHubAPI,
    repository_path: str,
    repository: str,
    run_id: str,
) -> dict[str, str]:
    if not RUN_ID_PATTERN.fullmatch(run_id):
        raise ValueError("WORKFLOW_RUN_ID debe ser un identificador numérico positivo")

    run = api.request("GET", f"{repository_path}/actions/runs/{run_id}")
    if not isinstance(run, dict):
        raise ValueError("La API de Actions no devolvió una ejecución válida")
    if not repository_matches((run.get("repository") or {}).get("full_name"), repository):
        raise ValueError("La ejecución no pertenece al repositorio esperado")
    if not repository_matches((run.get("head_repository") or {}).get("full_name"), repository):
        raise ValueError("La rama de la ejecución no procede de este repositorio")
    if run.get("conclusion") != "failure":
        raise ValueError("La ejecución de CI no terminó con fallo")
    if run.get("event") != "pull_request":
        raise ValueError("La ejecución de CI no procede de una PR")
    if run.get("head_branch") != "sync/upstream-main":
        raise ValueError("La ejecución no corresponde a sync/upstream-main")

    expected_workflows = {
        "Android CI": ".github/workflows/android.yml",
        "iOS CI": ".github/workflows/ios.yml",
    }
    workflow_name = run.get("name", "")
    workflow_path = run.get("path", "").split("@", 1)[0]
    if expected_workflows.get(workflow_name) != workflow_path:
        raise ValueError("La ejecución no pertenece a Android CI o iOS CI")

    upstream_sha = run.get("head_sha", "")
    if not SHA_PATTERN.fullmatch(upstream_sha):
        raise ValueError("La ejecución no contiene un SHA upstream válido")

    associated_prs = run.get("pull_requests")
    if not isinstance(associated_prs, list) or not associated_prs:
        raise ValueError("La ejecución no está asociada a una PR")

    matching_prs = []
    for associated_pr in associated_prs:
        if not isinstance(associated_pr, dict):
            continue
        number = str(associated_pr.get("number", ""))
        if not ISSUE_NUMBER_PATTERN.fullmatch(number):
            continue
        pull_request = api.request("GET", f"{repository_path}/pulls/{number}")
        if not isinstance(pull_request, dict):
            continue
        head = pull_request.get("head") or {}
        base = pull_request.get("base") or {}
        if (
            pull_request.get("number") == int(number)
            and head.get("ref") == "sync/upstream-main"
            and base.get("ref") == "custom"
            and repository_matches((head.get("repo") or {}).get("full_name"), repository)
            and repository_matches((base.get("repo") or {}).get("full_name"), repository)
        ):
            matching_prs.append(pull_request)

    if len(matching_prs) != 1:
        raise ValueError("No se encontró una única PR válida de sync/upstream-main hacia custom")

    pull_request = matching_prs[0]
    pr_number = str(pull_request["number"])
    return {
        "phase": workflow_name,
        "upstream_sha": upstream_sha,
        "workflow_url": f"{canonical_repository_url(repository)}/actions/runs/{run_id}",
        "workflow_run_id": run_id,
        "pr_number": pr_number,
        "pr_url": f"{canonical_repository_url(repository)}/pull/{pr_number}",
    }


def issue_body(
    repository: str,
    report_kind: str,
    phase: str,
    upstream_sha: str,
    workflow_url: str,
    pr_number: str,
    pr_url: str,
    workflow_run_id: str = "",
) -> str:
    sha = upstream_sha if SHA_PATTERN.fullmatch(upstream_sha) else "no disponible"
    safe_workflow_url = canonical_workflow_url(repository, workflow_url)
    run_id = workflow_run_id if RUN_ID_PATTERN.fullmatch(workflow_run_id) else ""
    if not run_id and safe_workflow_url:
        match = re.search(r"/actions/runs/([1-9][0-9]*)$", safe_workflow_url)
        run_id = match.group(1) if match else ""
    run_id = run_id or "unknown"
    safe_pr_url = canonical_pull_request_url(repository, pr_number, pr_url)
    workflow_link = (
        f"[Ver ejecución](<{safe_workflow_url}>)"
        if safe_workflow_url
        else "No disponible"
    )
    if pr_number.isdigit() and safe_pr_url:
        pr_link = f"[PR #{pr_number}](<{safe_pr_url}>)"
    else:
        pr_link = "No asociada"
    kind_label = "sincronización upstream" if report_kind == "sync" else "CI de sincronización"
    reported_at = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC")
    return "\n".join(
        [
            MARKER,
            "## Fallo de automatización AM-04",
            "",
            f"Se detectó un fallo en {kind_label}.",
            "",
            f"<!-- arrmatey-upstream-sync-run:{run_id} -->",
            f"### Ejecución {run_id}",
            f"- **Fase:** {markdown_code(phase or 'no disponible')}",
            f"- **Commit upstream:** {markdown_code(sha)}",
            f"- **Ejecución:** {workflow_link}",
            f"- **Pull request:** {pr_link}",
            f"- **Último reporte:** {reported_at}",
        ]
    )


def find_existing_issue(api: GitHubAPI, repository_path: str) -> dict | None:
    closed_match = None
    for page in range(1, 101):
        issues = api.request(
            "GET",
            f"{repository_path}/issues?state=all&sort=updated&direction=desc&per_page=100&page={page}",
        )
        if not issues:
            break
        for issue in issues:
            if (
                issue.get("pull_request")
                or issue.get("title") != ISSUE_TITLE
                or (issue.get("user") or {}).get("login") != "github-actions[bot]"
                or MARKER not in (issue.get("body") or "")
            ):
                continue
            if issue.get("state") == "open":
                return issue
            if closed_match is None:
                closed_match = issue
        if len(issues) < 100:
            break
    return closed_match


def merge_issue_body(existing_body: str, report_body: str) -> str:
    """Añade cada ejecución una vez y limita el historial al tamaño permitido."""
    report_match = RUN_MARKER_PATTERN.search(report_body)
    if not report_match:
        return report_body
    report_section = report_body[report_match.start() :].strip()
    if MARKER not in existing_body:
        return report_body

    report_run_id = report_match.group(1)
    existing_matches = list(RUN_MARKER_PATTERN.finditer(existing_body))
    if not existing_matches:
        return report_body

    header = existing_body[: existing_matches[0].start()].rstrip()
    header = header.removesuffix("---").rstrip()
    sections: list[tuple[str, str]] = []
    for index, match in enumerate(existing_matches):
        has_next = index + 1 < len(existing_matches)
        end = existing_matches[index + 1].start() if has_next else len(existing_body)
        section = existing_body[match.start() : end].strip()
        if has_next:
            section = section.removesuffix("---").rstrip()
        sections.append((match.group(1), section))

    for index, (run_id, _) in enumerate(sections):
        if run_id == report_run_id:
            sections[index] = (report_run_id, report_section)
            break
    else:
        sections.append((report_run_id, report_section))

    sections = sections[-MAX_HISTORY_RUNS:]
    body = f"{header}\n\n---\n\n" + "\n\n---\n\n".join(
        section for _, section in sections
    )
    while len(body) > MAX_ISSUE_BODY_LENGTH and len(sections) > 1:
        sections.pop(0)
        body = f"{header}\n\n---\n\n" + "\n\n---\n\n".join(
            section for _, section in sections
        )
    return body


def upsert_issue(api: GitHubAPI, repository_path: str, report_body: str) -> tuple[dict, str]:
    existing = find_existing_issue(api, repository_path)
    if existing:
        merged_body = merge_issue_body(existing.get("body") or "", report_body)
        if merged_body == existing.get("body") and existing.get("state") == "open":
            return existing, "sin cambios"
        result = api.request(
            "PATCH",
            f"{repository_path}/issues/{existing['number']}",
            {"title": ISSUE_TITLE, "body": merged_body, "state": "open"},
        )
        return result, "actualizada"

    result = api.request(
        "POST", f"{repository_path}/issues", {"title": ISSUE_TITLE, "body": report_body}
    )
    return result, "creada"


def main() -> int:
    token = os.environ.get("GH_TOKEN", "")
    repository = os.environ.get("GITHUB_REPOSITORY", "")
    report_kind = os.environ.get("REPORT_KIND", "sync")
    phase = os.environ.get("FAILURE_PHASE", "")
    upstream_sha = os.environ.get("UPSTREAM_SHA", "")
    workflow_url = os.environ.get("WORKFLOW_URL", "")
    pr_number = os.environ.get("PR_NUMBER", "")
    pr_url = os.environ.get("PR_URL", "")
    workflow_run_id = os.environ.get("WORKFLOW_RUN_ID", "")
    api_url = os.environ.get("GITHUB_API_URL", "https://api.github.com")

    if not token:
        print("Falta GH_TOKEN para reportar el fallo.", file=sys.stderr)
        return 2
    if not REPOSITORY_PATTERN.fullmatch(repository) or any(
        part in {".", ".."} for part in repository.split("/", 1)
    ):
        print("GITHUB_REPOSITORY no tiene el formato esperado.", file=sys.stderr)
        return 2
    if report_kind not in {"sync", "ci"}:
        print("REPORT_KIND debe ser 'sync' o 'ci'.", file=sys.stderr)
        return 2

    owner, name = repository.split("/", 1)
    repository_path = f"/repos/{quote(owner)}/{quote(name)}"

    try:
        api = GitHubAPI(token, api_url)
        if report_kind == "ci":
            ci_context = verified_ci_context(api, repository_path, repository, workflow_run_id)
            phase = ci_context["phase"]
            upstream_sha = ci_context["upstream_sha"]
            workflow_url = ci_context["workflow_url"]
            pr_number = ci_context["pr_number"]
            pr_url = ci_context["pr_url"]
            workflow_run_id = ci_context["workflow_run_id"]

        body = issue_body(
            repository,
            report_kind,
            phase,
            upstream_sha,
            workflow_url,
            pr_number,
            pr_url,
            workflow_run_id,
        )
        result, action = upsert_issue(api, repository_path, body)
    except (RuntimeError, ValueError, KeyError) as error:
        print(f"No se pudo reportar el fallo en GitHub: {error}", file=sys.stderr)
        return 1

    issue_url = f"{canonical_repository_url(repository)}/issues/{result['number']}"
    print(f"Incidencia AM-04 {action}: #{result['number']} {issue_url}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
