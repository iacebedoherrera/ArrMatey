from __future__ import annotations

import copy
import unittest

from scripts.report_sync_failure import (
    ISSUE_TITLE,
    MARKER,
    MAX_HISTORY_RUNS,
    RUN_MARKER_PATTERN,
    issue_body,
    upsert_issue,
    verified_ci_context,
)


class FakeGitHubAPI:
    def __init__(self) -> None:
        self.issue: dict | None = None
        self.created = 0
        self.updated = 0

    def request(self, method: str, path: str, payload: dict | None = None):
        if method == "GET" and path.endswith("/issues?state=all&sort=updated&direction=desc&per_page=100&page=1"):
            return [copy.deepcopy(self.issue)] if self.issue else []
        if method == "POST" and path.endswith("/issues"):
            self.created += 1
            self.issue = {
                "number": 41,
                "title": payload["title"],
                "body": payload["body"],
                "state": "open",
                "user": {"login": "github-actions[bot]"},
            }
            return copy.deepcopy(self.issue)
        if method == "PATCH" and path.endswith("/issues/41"):
            self.updated += 1
            self.issue.update(payload)
            return copy.deepcopy(self.issue)
        raise AssertionError(f"Solicitud GitHub inesperada: {method} {path}")


class FakeCIAPI:
    def __init__(self, run: dict, pull_request: dict) -> None:
        self.run = run
        self.pull_request = pull_request

    def request(self, method: str, path: str, payload: dict | None = None):
        if method != "GET":
            raise AssertionError(f"Solicitud GitHub inesperada: {method} {path}")
        if path.endswith("/actions/runs/9001"):
            return copy.deepcopy(self.run)
        if path.endswith("/pulls/51"):
            return copy.deepcopy(self.pull_request)
        raise AssertionError(f"Solicitud GitHub inesperada: {method} {path}")


class SyncFailureReportTests(unittest.TestCase):
    repository = "example/ArrMatey"
    repository_path = "/repos/example/ArrMatey"

    def report(self, run_id: str, phase: str, sha: str) -> str:
        return issue_body(
            self.repository,
            "sync",
            phase,
            sha,
            f"https://github.com/{self.repository}/actions/runs/{run_id}",
            "",
            "",
            run_id,
        )

    def test_runs_update_one_issue_and_preserve_distinct_history(self) -> None:
        api = FakeGitHubAPI()

        created, action = upsert_issue(
            api, self.repository_path, self.report("1001", "advance-main", "a" * 40)
        )
        self.assertEqual(action, "creada")
        self.assertEqual(created["number"], 41)

        updated, action = upsert_issue(
            api,
            self.repository_path,
            self.report("1002", "check-custom-merge", "b" * 40),
        )
        self.assertEqual(action, "actualizada")
        self.assertEqual(updated["number"], 41)
        self.assertEqual(api.created, 1)
        self.assertEqual(api.updated, 1)
        self.assertIn("advance-main", api.issue["body"])
        self.assertIn("check-custom-merge", api.issue["body"])
        self.assertIn("a" * 40, api.issue["body"])
        self.assertIn("b" * 40, api.issue["body"])
        self.assertIn("https://github.com/example/ArrMatey/actions/runs/1002", api.issue["body"])

    def test_repeated_run_replaces_its_section_without_duplicate_marker(self) -> None:
        api = FakeGitHubAPI()
        upsert_issue(api, self.repository_path, self.report("2001", "advance-sync", "c" * 40))

        updated, action = upsert_issue(
            api,
            self.repository_path,
            self.report("2001", "create-pr", "d" * 40),
        )

        self.assertEqual(action, "actualizada")
        self.assertEqual(updated["number"], 41)
        self.assertEqual(api.created, 1)
        self.assertEqual(api.updated, 1)
        self.assertEqual(
            [match.group(1) for match in RUN_MARKER_PATTERN.finditer(api.issue["body"])],
            ["2001"],
        )
        self.assertNotIn("advance-sync", api.issue["body"])
        self.assertIn("create-pr", api.issue["body"])
        self.assertIn(MARKER, api.issue["body"])
        self.assertEqual(api.issue["title"], ISSUE_TITLE)

    def test_closed_issue_is_reopened_even_when_report_is_identical(self) -> None:
        api = FakeGitHubAPI()
        body = self.report("3001", "advance-main", "e" * 40)
        upsert_issue(api, self.repository_path, body)
        api.issue["state"] = "closed"

        updated, action = upsert_issue(api, self.repository_path, body)

        self.assertEqual(action, "actualizada")
        self.assertEqual(updated["state"], "open")
        self.assertEqual(api.created, 1)
        self.assertEqual(api.updated, 1)

    def test_issue_history_is_bounded_and_keeps_recent_runs(self) -> None:
        api = FakeGitHubAPI()
        for run_number in range(1, MAX_HISTORY_RUNS + 6):
            upsert_issue(
                api,
                self.repository_path,
                self.report(str(4000 + run_number), f"phase-{run_number}", "f" * 40),
            )

        run_ids = [match.group(1) for match in RUN_MARKER_PATTERN.finditer(api.issue["body"])]
        self.assertLessEqual(len(run_ids), MAX_HISTORY_RUNS)
        self.assertNotIn("4001", run_ids)
        self.assertIn(str(4000 + MAX_HISTORY_RUNS + 5), run_ids)
        self.assertEqual(api.issue["body"].count("\n\n---\n\n"), len(run_ids))

    def ci_fixtures(self, name: str, path: str) -> tuple[dict, dict]:
        run = {
            "repository": {"full_name": self.repository},
            "head_repository": {"full_name": self.repository},
            "conclusion": "failure",
            "event": "pull_request",
            "head_branch": "sync/upstream-main",
            "name": name,
            "path": f"{path}@refs/heads/custom",
            "head_sha": "1" * 40,
            "pull_requests": [{"number": 51}],
        }
        pull_request = {
            "number": 51,
            "head": {
                "ref": "sync/upstream-main",
                "repo": {"full_name": self.repository},
            },
            "base": {"ref": "custom", "repo": {"full_name": self.repository}},
        }
        return run, pull_request

    def test_verified_ci_context_accepts_android_and_ios_runs(self) -> None:
        workflows = (
            ("Android CI", ".github/workflows/android.yml"),
            ("iOS CI", ".github/workflows/ios.yml"),
        )
        for name, path in workflows:
            with self.subTest(workflow=name):
                run, pull_request = self.ci_fixtures(name, path)
                context = verified_ci_context(
                    FakeCIAPI(run, pull_request),
                    self.repository_path,
                    self.repository,
                    "9001",
                )
                self.assertEqual(context["phase"], name)
                self.assertEqual(context["pr_number"], "51")
                self.assertEqual(context["upstream_sha"], "1" * 40)

    def test_verified_ci_context_rejects_untrusted_runs_and_pull_requests(self) -> None:
        mutations = (
            ("repo ajeno", lambda run, pr: run.update(repository={"full_name": "other/repo"})),
            ("head ajeno", lambda run, pr: run.update(head_repository={"full_name": "other/repo"})),
            ("evento", lambda run, pr: run.update(event="push")),
            ("rama", lambda run, pr: run.update(head_branch="custom")),
            ("workflow", lambda run, pr: run.update(path=".github/workflows/release.yml@refs/heads/custom")),
            ("base", lambda run, pr: pr["base"].update(ref="main")),
            ("PR ajena", lambda run, pr: pr["head"]["repo"].update(full_name="other/repo")),
        )
        for label, mutate in mutations:
            with self.subTest(case=label):
                run, pull_request = self.ci_fixtures("Android CI", ".github/workflows/android.yml")
                mutate(run, pull_request)
                with self.assertRaises(ValueError):
                    verified_ci_context(
                        FakeCIAPI(run, pull_request),
                        self.repository_path,
                        self.repository,
                        "9001",
                    )


if __name__ == "__main__":
    unittest.main()
