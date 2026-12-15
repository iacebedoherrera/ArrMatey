import json
import tempfile
import unittest
from pathlib import Path

from scripts.android_relaunch_runner_evidence import main, runner_evidence


class AndroidRelaunchRunnerEvidenceTest(unittest.TestCase):
    def test_records_runner_failure_when_relaunch_result_is_absent(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            evidence = runner_evidence(
                Path(temporary_directory) / "result.json",
                source_sha="source-sha",
                ci_run_id="1234",
                ci_attempt="1",
                ci_run_url="https://github.com/owner/repo/actions/runs/1234",
                runner_outcome="failure",
                runner_ref="owner/action@commit",
            )

        self.assertEqual(evidence["status"], "not-confirmed")
        self.assertFalse(evidence["script_result_present"])
        self.assertFalse(evidence["script_execution_confirmed"])
        self.assertIn("No se generó result.json", evidence["failure"])

    def test_accepts_result_only_when_run_identity_and_runner_succeed(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            result_path = Path(temporary_directory) / "result.json"
            result_path.write_text(
                json.dumps(
                    {
                        "source_sha": "source-sha",
                        "test_run_id": "1234",
                        "ci_attempt": "1",
                        "passed": True,
                    }
                ),
                encoding="utf-8",
            )

            evidence = runner_evidence(
                result_path,
                source_sha="source-sha",
                ci_run_id="1234",
                ci_attempt="1",
                ci_run_url="https://github.com/owner/repo/actions/runs/1234",
                runner_outcome="success",
                runner_ref="owner/action@commit",
            )

        self.assertEqual(evidence["status"], "passed")
        self.assertTrue(evidence["script_execution_confirmed"])
        self.assertTrue(evidence["test_passed"])

    def test_rejects_result_for_a_different_run(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            result_path = Path(temporary_directory) / "result.json"
            result_path.write_text(
                json.dumps(
                    {
                        "source_sha": "other-sha",
                        "test_run_id": "other-run",
                        "ci_attempt": "1",
                        "passed": True,
                    }
                ),
                encoding="utf-8",
            )

            evidence = runner_evidence(
                result_path,
                source_sha="source-sha",
                ci_run_id="1234",
                ci_attempt="1",
                ci_run_url="https://github.com/owner/repo/actions/runs/1234",
                runner_outcome="success",
                runner_ref="owner/action@commit",
            )

        self.assertEqual(evidence["status"], "failed")
        self.assertFalse(evidence["script_execution_confirmed"])
        self.assertIn("no coincide", evidence["failure"])

    def test_success_without_relaunch_result_fails_and_publishes_status(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            output_directory = Path(temporary_directory)
            exit_code = main(
                [
                    "--output-dir",
                    str(output_directory),
                    "--source-sha",
                    "source-sha",
                    "--ci-run-id",
                    "1234",
                    "--ci-attempt",
                    "1",
                    "--ci-run-url",
                    "https://github.com/owner/repo/actions/runs/1234",
                    "--runner-outcome",
                    "success",
                    "--runner-ref",
                    "owner/action@commit",
                ]
            )

            written = json.loads((output_directory / "runner-status.json").read_text(encoding="utf-8"))

        self.assertEqual(exit_code, 1)
        self.assertEqual(written["status"], "not-confirmed")

    def test_failed_runner_still_writes_run_scoped_evidence(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            output_directory = Path(temporary_directory)
            exit_code = main(
                [
                    "--output-dir",
                    str(output_directory),
                    "--source-sha",
                    "source-sha",
                    "--ci-run-id",
                    "1234",
                    "--ci-attempt",
                    "1",
                    "--ci-run-url",
                    "https://github.com/owner/repo/actions/runs/1234",
                    "--runner-outcome",
                    "failure",
                    "--runner-ref",
                    "owner/action@commit",
                ]
            )

            written = json.loads((output_directory / "runner-status.json").read_text(encoding="utf-8"))

        self.assertEqual(exit_code, 0)
        self.assertEqual(written["status"], "not-confirmed")
        self.assertEqual(written["source_sha"], "source-sha")
        self.assertEqual(written["ci_run_url"], "https://github.com/owner/repo/actions/runs/1234")


if __name__ == "__main__":
    unittest.main()
