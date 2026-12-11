from __future__ import annotations

import os
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import scripts.upstream_sync as upstream_sync
from scripts.upstream_sync import SyncFailure, synchronize


def git(cwd: Path, *args: str) -> str:
    result = subprocess.run(
        ["git", "-C", str(cwd), *args],
        text=True,
        capture_output=True,
        check=True,
    )
    return result.stdout.strip()


class UpstreamSyncTests(unittest.TestCase):
    def setUp(self) -> None:
        self.temp = tempfile.TemporaryDirectory(prefix="arrmatey-upstream-test-")
        self.root = Path(self.temp.name)
        self.origin = self.root / "origin.git"
        self.upstream = self.root / "upstream.git"
        self.seed = self.root / "seed"
        self.repo = self.root / "repo"

        subprocess.run(["git", "init", "--bare", "--initial-branch=main", str(self.origin)], check=True)
        subprocess.run(["git", "init", "--bare", "--initial-branch=main", str(self.upstream)], check=True)
        subprocess.run(["git", "init", "--initial-branch=main", str(self.seed)], check=True)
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
        subprocess.run(["git", "clone", str(self.origin), str(self.repo)], check=True)
        git(self.repo, "remote", "add", "upstream", str(self.upstream))

    def tearDown(self) -> None:
        self.temp.cleanup()

    def advance_upstream(self, contents: str = "upstream\n") -> str:
        (self.seed / "shared.txt").write_text(contents, encoding="utf-8")
        git(self.seed, "add", "shared.txt")
        git(self.seed, "commit", "-m", "upstream update")
        sha = git(self.seed, "rev-parse", "HEAD")
        git(self.seed, "push", "upstream", f"{sha}:refs/heads/main")
        return sha

    def origin_sha(self, ref: str) -> str:
        return git(self.seed, "ls-remote", "origin", ref).split()[0]

    def test_fast_forward_updates_main_and_sync_branch_without_touching_custom(self) -> None:
        upstream_sha = self.advance_upstream()
        result = synchronize(self.repo, str(self.upstream), dry_run=False)

        self.assertEqual(self.origin_sha("refs/heads/main"), upstream_sha)
        self.assertEqual(self.origin_sha("refs/heads/sync/upstream-main"), upstream_sha)
        self.assertEqual(self.origin_sha("refs/heads/custom"), self.base_sha)
        self.assertEqual(result["upstream_sha"], upstream_sha)

    def test_divergence_stops_before_changing_main(self) -> None:
        upstream_sha = self.advance_upstream()
        git(self.seed, "checkout", "--detach", self.base_sha)
        (self.seed / "other.txt").write_text("unrelated\n", encoding="utf-8")
        git(self.seed, "add", "other.txt")
        git(self.seed, "commit", "-m", "divergent main")
        divergent_sha = git(self.seed, "rev-parse", "HEAD")
        git(self.seed, "push", "origin", f"{divergent_sha}:refs/heads/test-divergent")
        git(
            self.origin,
            "update-ref",
            "refs/heads/main",
            divergent_sha,
            self.base_sha,
        )

        with self.assertRaises(SyncFailure) as raised:
            synchronize(self.repo, str(self.upstream), dry_run=False)

        self.assertEqual(raised.exception.phase, "preflight-fast-forward")
        self.assertEqual(self.origin_sha("refs/heads/main"), divergent_sha)
        self.assertNotEqual(self.origin_sha("refs/heads/main"), upstream_sha)

    def test_custom_conflict_keeps_custom_unchanged_after_main_advances(self) -> None:
        upstream_sha = self.advance_upstream("upstream version\n")
        git(self.seed, "push", "origin", f"{self.base_sha}:refs/heads/sync/upstream-main")
        custom = self.root / "custom"
        subprocess.run(["git", "clone", str(self.origin), str(custom)], check=True)
        git(custom, "checkout", "--detach", self.base_sha)
        git(custom, "checkout", "-b", "custom-change")
        git(custom, "config", "user.name", "ArrMatey test")
        git(custom, "config", "user.email", "arrmatey-test@example.invalid")
        (custom / "shared.txt").write_text("custom version\n", encoding="utf-8")
        git(custom, "add", "shared.txt")
        git(custom, "commit", "-m", "custom change")
        custom_sha = git(custom, "rev-parse", "HEAD")
        git(custom, "push", "origin", f"{custom_sha}:refs/heads/custom")

        with self.assertRaises(SyncFailure) as raised:
            synchronize(self.repo, str(self.upstream), dry_run=False)

        self.assertEqual(raised.exception.phase, "check-custom-merge")
        self.assertEqual(self.origin_sha("refs/heads/main"), upstream_sha)
        self.assertEqual(self.origin_sha("refs/heads/sync/upstream-main"), self.base_sha)
        self.assertEqual(self.origin_sha("refs/heads/custom"), custom_sha)

    def test_workflow_changes_stop_before_writing_refs(self) -> None:
        self.advance_upstream()
        workflows = self.seed / ".github" / "workflows"
        workflows.mkdir(parents=True)
        (workflows / "new.yml").write_text("name: New workflow\n", encoding="utf-8")
        git(self.seed, "add", ".github/workflows/new.yml")
        git(self.seed, "commit", "-m", "add upstream workflow")
        git(self.seed, "push", "upstream", "main")

        with self.assertRaises(SyncFailure) as raised:
            synchronize(self.repo, str(self.upstream), dry_run=False)

        self.assertEqual(raised.exception.phase, "workflow-permission-preflight")
        self.assertEqual(self.origin_sha("refs/heads/main"), self.base_sha)
        self.assertIsNone(self._origin_ref("refs/heads/sync/upstream-main"))
        self.assertEqual(self.origin_sha("refs/heads/custom"), self.base_sha)

    def test_dry_run_does_not_update_remote_refs(self) -> None:
        self.advance_upstream()
        before_main = self.origin_sha("refs/heads/main")

        result = synchronize(self.repo, str(self.upstream), dry_run=True)

        self.assertEqual(self.origin_sha("refs/heads/main"), before_main)
        self.assertIsNone(self._origin_ref("refs/heads/sync/upstream-main"))
        self.assertEqual(result["dry_run"], "true")

    def test_repeated_sync_reuses_one_open_pull_request(self) -> None:
        upstream_sha = self.advance_upstream()
        state = {"created": False, "create_calls": 0}

        def find_pr(*_args, **_kwargs):
            if not state["created"]:
                return None
            return {"number": "17", "url": "https://github.com/example/ArrMatey/pull/17"}

        real_run = subprocess.run

        def run_with_fake_gh(command, *args, **kwargs):
            if command[0] == "gh":
                if command[1:3] == ["pr", "create"]:
                    state["create_calls"] += 1
                    state["created"] = True
                    return subprocess.CompletedProcess(command, 0, stdout="created\n", stderr="")
                raise AssertionError(f"gh inesperado: {command}")
            return real_run(command, *args, **kwargs)

        with patch.dict(
            os.environ,
            {
                "GITHUB_REPOSITORY": "example/ArrMatey",
                "GITHUB_REF": "",
                "GH_TOKEN": "test-token",
            },
        ), patch.object(upstream_sync, "_query_open_pr", side_effect=find_pr), patch(
            "scripts.upstream_sync.subprocess.run", side_effect=run_with_fake_gh
        ):
            first = synchronize(self.repo, str(self.upstream), dry_run=False)
            second = synchronize(self.repo, str(self.upstream), dry_run=False)

        self.assertEqual(state["create_calls"], 1)
        self.assertEqual(first["pr_number"], "17")
        self.assertEqual(second["pr_number"], "17")
        self.assertEqual(self.origin_sha("refs/heads/main"), upstream_sha)
        self.assertEqual(self.origin_sha("refs/heads/sync/upstream-main"), upstream_sha)
        self.assertEqual(self.origin_sha("refs/heads/custom"), self.base_sha)

    def _origin_ref(self, ref: str) -> str | None:
        result = git(self.seed, "ls-remote", "origin", ref)
        return result.split()[0] if result else None


if __name__ == "__main__":
    unittest.main()
