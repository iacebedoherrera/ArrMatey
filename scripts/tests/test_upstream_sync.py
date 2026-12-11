from __future__ import annotations

import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from urllib.parse import parse_qs, urlsplit

from scripts.sync_upstream import SyncFailure, UpstreamSync, synchronize


def git(cwd: Path, *args: str) -> str:
    result = subprocess.run(
        ["git", "-C", str(cwd), *args],
        text=True,
        capture_output=True,
        check=True,
    )
    return result.stdout.strip()


class FakeGitHubAPI:
    def __init__(self) -> None:
        self.pull_requests: list[dict] = []
        self.create_calls = 0
        self.update_calls = 0
        self.query_calls = 0

    def request(self, method: str, path: str, payload: dict | None = None):
        route = urlsplit(path)
        if method == "GET" and route.path.endswith("/pulls"):
            query = parse_qs(route.query)
            if query.get("head") != ["example:sync/upstream-main"]:
                raise AssertionError("La consulta de PR debe filtrar la rama head exacta.")
            if query.get("base") != ["custom"] or query.get("state") != ["open"]:
                raise AssertionError("La consulta de PR debe filtrar base custom y estado abierto.")
            self.query_calls += 1
            return list(self.pull_requests)
        if method == "POST" and route.path.endswith("/pulls"):
            self.create_calls += 1
            number = 17
            repository = "example/ArrMatey"
            pull_request = {
                **(payload or {}),
                "number": number,
                "html_url": f"https://github.com/{repository}/pull/{number}",
                "head": {
                    "ref": "sync/upstream-main",
                    "repo": {"full_name": repository},
                },
                "base": {"ref": "custom", "repo": {"full_name": repository}},
            }
            self.pull_requests = [pull_request]
            return pull_request
        if method == "PATCH" and "/pulls/" in route.path:
            self.update_calls += 1
            number = int(route.path.rsplit("/", 1)[1])
            pull_request = next(pr for pr in self.pull_requests if pr["number"] == number)
            pull_request.update(payload or {})
            return pull_request
        raise AssertionError(f"Llamada API inesperada: {method} {path}")


class FailingGitHubAPI:
    def request(self, method: str, path: str, payload: dict | None = None):
        raise RuntimeError("fallo de conexión\r\ntexto adicional")


class UpstreamSyncTests(unittest.TestCase):
    def setUp(self) -> None:
        self.temp = tempfile.TemporaryDirectory(prefix="arrmatey-upstream-test-")
        self.root = Path(self.temp.name)
        self.origin = self.root / "origin.git"
        self.upstream = self.root / "upstream.git"
        self.seed = self.root / "seed"
        self.repository = self.root / "repository"

        subprocess.run(
            ["git", "init", "--bare", "--initial-branch=main", str(self.origin)],
            check=True,
            capture_output=True,
            text=True,
        )
        subprocess.run(
            ["git", "init", "--bare", "--initial-branch=main", str(self.upstream)],
            check=True,
            capture_output=True,
            text=True,
        )
        subprocess.run(
            ["git", "init", "--initial-branch=main", str(self.seed)],
            check=True,
            capture_output=True,
            text=True,
        )
        git(self.seed, "config", "user.name", "ArrMatey test")
        git(self.seed, "config", "user.email", "arrmatey-test@example.invalid")
        (self.seed / "shared.txt").write_text("base\n", encoding="utf-8")
        git(self.seed, "add", "shared.txt")
        git(self.seed, "commit", "-m", "base")
        self.base_sha = git(self.seed, "rev-parse", "HEAD")
        git(self.seed, "remote", "add", "origin", str(self.origin))
        git(self.seed, "remote", "add", "upstream", str(self.upstream))
        git(self.seed, "push", "origin", "main")
        git(self.seed, "push", "origin", f"{self.base_sha}:refs/heads/custom")
        git(self.seed, "push", "upstream", "main")
        subprocess.run(
            ["git", "clone", str(self.origin), str(self.repository)],
            check=True,
            capture_output=True,
            text=True,
        )
        git(self.repository, "remote", "add", "upstream", str(self.upstream))

    def tearDown(self) -> None:
        self.temp.cleanup()

    def advance_upstream(self, contents: str = "upstream\n", path: str = "shared.txt") -> str:
        target = self.seed / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(contents, encoding="utf-8")
        git(self.seed, "add", path)
        git(self.seed, "commit", "-m", "upstream update")
        sha = git(self.seed, "rev-parse", "HEAD")
        git(self.seed, "push", "upstream", f"{sha}:refs/heads/main")
        return sha

    def sync(
        self,
        *,
        dry_run: bool = False,
        api: FakeGitHubAPI | None = None,
        output_path: Path | None = None,
    ) -> dict[str, str]:
        environment = {
            "GITHUB_REPOSITORY": "example/ArrMatey",
            "GH_TOKEN": "test-token",
            "GITHUB_API_URL": "https://api.github.com",
        }
        if output_path is not None:
            environment["GITHUB_OUTPUT"] = str(output_path)
        return synchronize(
            self.repository,
            str(self.upstream),
            dry_run=dry_run,
            api=api,
            environment=environment,
        )

    def remote_sha(self, ref: str) -> str | None:
        result = git(self.seed, "ls-remote", "origin", ref)
        return result.split()[0] if result else None

    def test_fast_forward_updates_main_and_sync_branch_without_touching_custom(self) -> None:
        upstream_sha = self.advance_upstream()
        api = FakeGitHubAPI()
        push_commands: list[list[str]] = []
        real_run = subprocess.run

        def record_push(command, *args, **kwargs):
            if command[0] == "git" and "push" in command:
                push_commands.append(command)
            return real_run(command, *args, **kwargs)

        with patch("scripts.sync_upstream.subprocess.run", side_effect=record_push):
            result = self.sync(api=api)

        self.assertEqual(self.remote_sha("refs/heads/main"), upstream_sha)
        self.assertEqual(self.remote_sha("refs/heads/sync/upstream-main"), upstream_sha)
        self.assertEqual(self.remote_sha("refs/heads/custom"), self.base_sha)
        self.assertEqual(result["upstream_sha"], upstream_sha)
        self.assertEqual(len(push_commands), 2)
        self.assertTrue(all("--force" not in command and "-f" not in command for command in push_commands))

    def test_divergence_stops_before_changing_main(self) -> None:
        upstream_sha = self.advance_upstream()
        git(self.seed, "checkout", "--detach", self.base_sha)
        (self.seed / "diverged.txt").write_text("unrelated\n", encoding="utf-8")
        git(self.seed, "add", "diverged.txt")
        git(self.seed, "commit", "-m", "divergent mirror commit")
        divergent_sha = git(self.seed, "rev-parse", "HEAD")
        git(self.seed, "push", "origin", f"{divergent_sha}:refs/heads/divergent-test")
        git(self.origin, "update-ref", "refs/heads/main", divergent_sha, self.base_sha)

        with self.assertRaises(SyncFailure) as raised:
            self.sync(api=FakeGitHubAPI())

        self.assertEqual(raised.exception.phase, "preflight-fast-forward")
        self.assertEqual(self.remote_sha("refs/heads/main"), divergent_sha)
        self.assertNotEqual(self.remote_sha("refs/heads/main"), upstream_sha)
        self.assertIsNone(self.remote_sha("refs/heads/sync/upstream-main"))
        self.assertEqual(self.remote_sha("refs/heads/custom"), self.base_sha)

    def test_custom_conflict_advances_main_and_preserves_sync_and_custom(self) -> None:
        upstream_sha = self.advance_upstream("upstream version\n")
        git(self.seed, "push", "origin", f"{self.base_sha}:refs/heads/sync/upstream-main")
        custom_repository = self.root / "custom-work"
        subprocess.run(
            ["git", "clone", str(self.origin), str(custom_repository)],
            check=True,
            capture_output=True,
            text=True,
        )
        git(custom_repository, "checkout", "--detach", self.base_sha)
        git(custom_repository, "config", "user.name", "ArrMatey test")
        git(custom_repository, "config", "user.email", "arrmatey-test@example.invalid")
        (custom_repository / "shared.txt").write_text("custom version\n", encoding="utf-8")
        git(custom_repository, "add", "shared.txt")
        git(custom_repository, "commit", "-m", "custom change")
        custom_sha = git(custom_repository, "rev-parse", "HEAD")
        git(custom_repository, "push", "origin", f"{custom_sha}:refs/heads/custom")

        api = FakeGitHubAPI()
        with self.assertRaises(SyncFailure) as raised:
            self.sync(api=api)

        self.assertEqual(raised.exception.phase, "check-custom-merge")
        self.assertEqual(self.remote_sha("refs/heads/main"), upstream_sha)
        self.assertEqual(self.remote_sha("refs/heads/sync/upstream-main"), self.base_sha)
        self.assertEqual(self.remote_sha("refs/heads/custom"), custom_sha)
        self.assertEqual(api.create_calls, 0)

    def test_conflict_report_keeps_existing_pr_reference_without_updating_it(self) -> None:
        upstream_sha = self.advance_upstream("upstream version\n")
        git(self.seed, "push", "origin", f"{self.base_sha}:refs/heads/sync/upstream-main")
        custom_repository = self.root / "custom-work"
        subprocess.run(
            ["git", "clone", str(self.origin), str(custom_repository)],
            check=True,
            capture_output=True,
            text=True,
        )
        git(custom_repository, "checkout", "--detach", self.base_sha)
        git(custom_repository, "config", "user.name", "ArrMatey test")
        git(custom_repository, "config", "user.email", "arrmatey-test@example.invalid")
        (custom_repository / "shared.txt").write_text("custom version\n", encoding="utf-8")
        git(custom_repository, "add", "shared.txt")
        git(custom_repository, "commit", "-m", "custom change")
        custom_sha = git(custom_repository, "rev-parse", "HEAD")
        git(custom_repository, "push", "origin", f"{custom_sha}:refs/heads/custom")

        api = FakeGitHubAPI()
        api.pull_requests = [
            {
                "number": 17,
                "head": {
                    "ref": "sync/upstream-main",
                    "repo": {"full_name": "example/ArrMatey"},
                },
                "base": {
                    "ref": "custom",
                    "repo": {"full_name": "example/ArrMatey"},
                },
            }
        ]
        output_path = self.root / "github-output.txt"

        with self.assertRaises(SyncFailure):
            self.sync(api=api, output_path=output_path)

        output = output_path.read_text(encoding="utf-8")
        self.assertIn("pr_number=17\n", output)
        self.assertIn("pr_url=https://github.com/example/ArrMatey/pull/17\n", output)
        self.assertEqual(api.query_calls, 1)
        self.assertEqual(api.update_calls, 0)
        self.assertEqual(api.create_calls, 0)
        self.assertEqual(self.remote_sha("refs/heads/main"), upstream_sha)

    def test_already_merged_upstream_is_noop_without_empty_pull_request(self) -> None:
        upstream_sha = self.advance_upstream("merged upstream change\n")
        git(self.seed, "push", "origin", f"{self.base_sha}:refs/heads/sync/upstream-main")
        custom_repository = self.root / "custom-work"
        subprocess.run(
            ["git", "clone", str(self.origin), str(custom_repository)],
            check=True,
            capture_output=True,
            text=True,
        )
        git(custom_repository, "remote", "add", "upstream", str(self.upstream))
        git(custom_repository, "fetch", "upstream", "main")
        git(custom_repository, "checkout", "--detach", self.base_sha)
        git(custom_repository, "config", "user.name", "ArrMatey test")
        git(custom_repository, "config", "user.email", "arrmatey-test@example.invalid")
        git(custom_repository, "merge", "--no-ff", "-m", "merge upstream PR", "FETCH_HEAD")
        custom_sha = git(custom_repository, "rev-parse", "HEAD")
        git(custom_repository, "push", "origin", f"{custom_sha}:refs/heads/custom")
        api = FakeGitHubAPI()

        result = self.sync(api=api)

        self.assertEqual(result["already_integrated"], "true")
        self.assertEqual(result["upstream_sha"], upstream_sha)
        self.assertEqual(result["pr_number"], "")
        self.assertEqual(result["pr_url"], "")
        self.assertEqual(api.create_calls, 0)
        self.assertEqual(api.update_calls, 0)
        self.assertEqual(self.remote_sha("refs/heads/main"), upstream_sha)
        self.assertEqual(self.remote_sha("refs/heads/sync/upstream-main"), upstream_sha)
        self.assertEqual(self.remote_sha("refs/heads/custom"), custom_sha)

    def test_workflow_changes_stop_before_writing_refs(self) -> None:
        workflow_path = ".github/workflows/upstream-change.yml"
        self.advance_upstream("name: New workflow\n", workflow_path)

        with self.assertRaises(SyncFailure) as raised:
            self.sync(api=FakeGitHubAPI())

        self.assertEqual(raised.exception.phase, "workflow-permission-preflight")
        self.assertEqual(self.remote_sha("refs/heads/main"), self.base_sha)
        self.assertIsNone(self.remote_sha("refs/heads/sync/upstream-main"))
        self.assertEqual(self.remote_sha("refs/heads/custom"), self.base_sha)

    def test_workflow_changes_are_checked_when_main_was_advanced_manually(self) -> None:
        workflow_path = ".github/workflows/upstream-change.yml"
        upstream_sha = self.advance_upstream("name: New workflow\n", workflow_path)
        git(self.seed, "push", "origin", f"{upstream_sha}:refs/heads/main")
        git(self.seed, "push", "origin", f"{self.base_sha}:refs/heads/sync/upstream-main")

        with self.assertRaises(SyncFailure) as raised:
            self.sync(api=FakeGitHubAPI())

        self.assertEqual(raised.exception.phase, "workflow-permission-preflight")
        self.assertEqual(self.remote_sha("refs/heads/main"), upstream_sha)
        self.assertEqual(self.remote_sha("refs/heads/sync/upstream-main"), self.base_sha)
        self.assertEqual(self.remote_sha("refs/heads/custom"), self.base_sha)

    def test_dry_run_does_not_update_refs_or_create_pull_request(self) -> None:
        self.advance_upstream()
        api = FakeGitHubAPI()

        result = self.sync(dry_run=True, api=api)

        self.assertEqual(self.remote_sha("refs/heads/main"), self.base_sha)
        self.assertIsNone(self.remote_sha("refs/heads/sync/upstream-main"))
        self.assertEqual(self.remote_sha("refs/heads/custom"), self.base_sha)
        self.assertEqual(result["dry_run"], "true")
        self.assertEqual(api.create_calls, 0)

    def test_sync_does_not_create_pull_request_after_upstream_is_integrated(self) -> None:
        upstream_sha = self.advance_upstream()
        git(self.seed, "push", "origin", f"{upstream_sha}:refs/heads/custom")
        api = FakeGitHubAPI()

        result = self.sync(api=api)

        self.assertEqual(result["upstream_sha"], upstream_sha)
        self.assertEqual(result["pr_number"], "")
        self.assertEqual(result["pr_url"], "")
        self.assertEqual(api.create_calls, 0)
        self.assertEqual(api.update_calls, 0)
        self.assertEqual(self.remote_sha("refs/heads/main"), upstream_sha)
        self.assertEqual(self.remote_sha("refs/heads/sync/upstream-main"), upstream_sha)
        self.assertEqual(self.remote_sha("refs/heads/custom"), upstream_sha)

    def test_api_runtime_failure_is_reported_with_failure_phase(self) -> None:
        self.advance_upstream()
        output_path = self.root / "github-output.txt"
        environment = {
            "GITHUB_REPOSITORY": "example/ArrMatey",
            "GH_TOKEN": "test-token",
            "GITHUB_API_URL": "https://api.github.com",
            "GITHUB_OUTPUT": str(output_path),
        }

        with self.assertRaises(SyncFailure) as raised:
            synchronize(
                self.repository,
                str(self.upstream),
                dry_run=False,
                api=FailingGitHubAPI(),
                environment=environment,
            )

        self.assertEqual(raised.exception.phase, "query-existing-pr")
        self.assertIn("failure_phase=query-existing-pr\n", output_path.read_text(encoding="utf-8"))
        self.assertEqual(self.remote_sha("refs/heads/main"), self.base_sha)
        self.assertIsNone(self.remote_sha("refs/heads/sync/upstream-main"))

    def test_github_output_values_cannot_inject_additional_lines(self) -> None:
        output_path = self.root / "github-output.txt"
        environment = {"GITHUB_OUTPUT": str(output_path)}
        sync = UpstreamSync(self.repository, str(self.upstream), False, environment=environment)
        sync.upstream_sha = "abc\r\nmalicious=value"
        sync.pr_url = "https://github.com/example/ArrMatey/pull/17\r\nmalicious=value"

        sync._write_outputs(failure_phase="github-api\r\nmalicious=value")

        lines = output_path.read_text(encoding="utf-8").splitlines()
        self.assertEqual(len(lines), 5)
        self.assertIn("upstream_sha=abc  malicious=value", lines)
        self.assertIn("pr_url=https://github.com/example/ArrMatey/pull/17  malicious=value", lines)
        self.assertIn("failure_phase=github-api  malicious=value", lines)

    def test_repeated_sync_reuses_and_updates_one_open_pull_request(self) -> None:
        first_sha = self.advance_upstream("first update\n")
        api = FakeGitHubAPI()

        first = self.sync(api=api)
        second_sha = self.advance_upstream("second update\n")
        second = self.sync(api=api)

        self.assertEqual(first["upstream_sha"], first_sha)
        self.assertEqual(second["upstream_sha"], second_sha)
        self.assertEqual(api.create_calls, 1)
        self.assertEqual(api.update_calls, 1)
        self.assertEqual(len(api.pull_requests), 1)
        self.assertEqual(second["pr_number"], "17")
        self.assertEqual(second["pr_url"], "https://github.com/example/ArrMatey/pull/17")
        self.assertEqual(self.remote_sha("refs/heads/main"), second_sha)
        self.assertEqual(self.remote_sha("refs/heads/sync/upstream-main"), second_sha)
        self.assertEqual(self.remote_sha("refs/heads/custom"), self.base_sha)


if __name__ == "__main__":
    unittest.main()
