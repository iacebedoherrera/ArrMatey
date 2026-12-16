import json
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import Mock, call, patch

from scripts.android_language_relaunch_test import (
    EVIDENCE_DIRECTORY,
    PACKAGE,
    SELECT_EVIDENCE,
    SPANISH,
    TEST_CLASS,
    TEST_RUNNER,
    VERIFY_EVIDENCE,
    AndroidDevice,
    InstrumentationPhaseError,
    evidence_identity,
    main,
    process_identity_from_stat,
    validate_language_evidence,
    wait_for_process,
)


def phase_evidence(phase: str, pid: int, start_time_ticks: int) -> dict:
    return {
        "phase": phase,
        "pid": pid,
        "start_time_ticks": start_time_ticks,
        "selected_language": SPANISH,
        "visible_labels": ["App language", SPANISH],
    }


class AndroidProcessEvidenceTest(unittest.TestCase):
    def test_reads_process_start_time_from_stat_even_when_command_name_contains_parentheses(self):
        identity = process_identity_from_stat("123", "123 (arrmatey (dev)) R " + " ".join(str(i) for i in range(1, 25)))

        self.assertEqual(identity, ("123", "19"))

    def test_requires_the_expected_phase_and_a_valid_process_identity(self):
        self.assertEqual(
            evidence_identity(phase_evidence("selectSpanish", 123, 456), "selectSpanish"),
            ("123", "456"),
        )
        with self.assertRaisesRegex(RuntimeError, "fase"):
            evidence_identity(phase_evidence("verifyPersistedSpanish", 123, 456), "selectSpanish")
        with self.assertRaisesRegex(RuntimeError, "identidad válida"):
            evidence_identity({"phase": "selectSpanish"}, "selectSpanish")

    def test_requires_visible_spanish_and_saved_value_in_both_phases(self):
        evidence = phase_evidence("verifyPersistedSpanish", 321, 654)

        self.assertEqual(
            validate_language_evidence(evidence, "verifyPersistedSpanish"),
            ("321", "654"),
        )
        evidence["selected_language"] = "English"
        with self.assertRaisesRegex(AssertionError, "no confirmó"):
            validate_language_evidence(evidence, "verifyPersistedSpanish")


class AndroidInstrumentationTest(unittest.TestCase):
    def test_runs_the_requested_instrumented_phase_and_stores_its_complete_output(self):
        successful_output = """INSTRUMENTATION_STATUS: class=com.dnfapps.arrmatey.AppLanguageRelaunchTest
INSTRUMENTATION_STATUS: test=selectSpanish
INSTRUMENTATION_STATUS_CODE: 0
INSTRUMENTATION_RESULT: stream=\nTime: 3.2\n\nOK (1 test)
INSTRUMENTATION_CODE: -1
"""
        device = AndroidDevice()

        with tempfile.TemporaryDirectory() as temporary_directory:
            log_path = Path(temporary_directory) / "select-spanish.txt"
            with patch(
                "scripts.android_language_relaunch_test.subprocess.run",
                return_value=Mock(stdout=successful_output, stderr="", returncode=0),
            ) as run:
                output = device.run_instrumented_phase("selectSpanish", log_path)

            self.assertEqual(output, successful_output.strip())
            self.assertEqual(log_path.read_text(encoding="utf-8"), successful_output.strip() + "\n")

        run.assert_called_once_with(
            [
                "adb",
                "shell",
                "am",
                "instrument",
                "-w",
                "-r",
                "-e",
                "class",
                f"{TEST_CLASS}#selectSpanish",
                TEST_RUNNER,
            ],
            check=False,
            capture_output=True,
            text=True,
            timeout=420,
        )

    def test_rejects_success_exit_without_a_successful_junit_test_result(self):
        output = "INSTRUMENTATION_STATUS: test=verifyPersistedSpanish\nINSTRUMENTATION_CODE: -1"
        device = AndroidDevice()

        with tempfile.TemporaryDirectory() as temporary_directory:
            with patch(
                "scripts.android_language_relaunch_test.subprocess.run",
                return_value=Mock(stdout=output, stderr="", returncode=0),
            ):
                with self.assertRaisesRegex(RuntimeError, "no terminó correctamente"):
                    device.run_instrumented_phase(
                        "verifyPersistedSpanish",
                        Path(temporary_directory) / "verify.txt",
                    )

    def test_saves_full_failure_artifacts_and_adds_bounded_excerpts_to_diagnostics(self):
        crash_output = "INSTRUMENTATION_RESULT: shortMsg=Process crashed.\nINSTRUMENTATION_CODE: 0"
        full_logcat = ("old buffer entry\n" * 20_000) + "FATAL EXCEPTION: test process\n"
        command_results = [
            Mock(stdout=crash_output, stderr="", returncode=0),
            Mock(stdout=full_logcat, stderr="", returncode=0),
            Mock(stdout="java.lang.RuntimeException: app crash", stderr="", returncode=0),
            Mock(stdout="ApplicationExitInfo: crashed", stderr="", returncode=0),
            Mock(stdout="instrumentation: com.dnfapps.arrmatey.dev/androidx.test.runner.AndroidJUnitRunner", stderr="", returncode=0),
        ]
        device = AndroidDevice()

        with tempfile.TemporaryDirectory() as temporary_directory:
            phase_log = Path(temporary_directory) / "select-spanish-instrumentation.txt"
            phase_log.write_text(crash_output, encoding="utf-8")
            with patch(
                "scripts.android_language_relaunch_test.subprocess.run",
                side_effect=command_results,
            ) as run:
                with self.assertRaises(InstrumentationPhaseError) as raised:
                    device.run_instrumented_phase("selectSpanish", phase_log)

            error = raised.exception
            diagnostics = error.artifacts
            logcat = diagnostics["logcat"]
            app_log = diagnostics["arrmatey_app_log"]
            exit_info = diagnostics["activity_exit_info"]
            instrumentation_list = diagnostics["instrumentation_list"]

            self.assertEqual(Path(logcat["path"]).read_text(encoding="utf-8"), full_logcat)
            self.assertIn("java.lang.RuntimeException", Path(app_log["path"]).read_text(encoding="utf-8"))
            self.assertIn("ApplicationExitInfo", Path(exit_info["path"]).read_text(encoding="utf-8"))
            self.assertIn("androidx.test.runner.AndroidJUnitRunner", Path(instrumentation_list["path"]).read_text(encoding="utf-8"))

        self.assertEqual(error.phase, "selectSpanish")
        self.assertLessEqual(len(str(error)), 4_000)
        self.assertLessEqual(len(logcat["excerpt"]), 600)
        self.assertIn("Process crashed", str(error))
        self.assertIn("FATAL EXCEPTION", str(error))
        self.assertEqual(run.call_args_list[1].args[0], [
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
        ])
        self.assertEqual(run.call_count, 5)

    def test_failure_diagnostics_keep_instrumentation_failure_when_artifact_capture_fails(self):
        crash_output = "INSTRUMENTATION_RESULT: shortMsg=Process crashed.\nINSTRUMENTATION_CODE: 0"
        command_results = [
            Mock(stdout=crash_output, stderr="", returncode=0),
            subprocess.TimeoutExpired(cmd="adb logcat", timeout=30),
            Mock(stdout="", stderr="run-as: permission denied", returncode=1),
            OSError("adb is unavailable"),
            Mock(stdout="", stderr="", returncode=0),
        ]
        device = AndroidDevice()

        with tempfile.TemporaryDirectory() as temporary_directory:
            phase_log = Path(temporary_directory) / "verify-instrumentation.txt"
            phase_log.write_text(crash_output, encoding="utf-8")
            with patch(
                "scripts.android_language_relaunch_test.subprocess.run",
                side_effect=command_results,
            ):
                with self.assertRaises(InstrumentationPhaseError) as raised:
                    device.run_instrumented_phase("verifyPersistedSpanish", phase_log)

            error = raised.exception
            self.assertIn("TimeoutExpired", Path(error.artifacts["logcat"]["path"]).read_text(encoding="utf-8"))
            self.assertIn("permission denied", Path(error.artifacts["arrmatey_app_log"]["path"]).read_text(encoding="utf-8"))
            self.assertIn("adb is unavailable", Path(error.artifacts["activity_exit_info"]["path"]).read_text(encoding="utf-8"))

        self.assertIn("Process crashed", str(error))
        self.assertTrue(error.artifacts["arrmatey_app_log"]["saved"])

    def test_main_writes_bounded_instrumentation_artifacts_to_result_json_on_failure(self):
        artifacts = {
            "logcat": {
                "path": "select-spanish-instrumentation-logcat.txt",
                "saved": True,
                "excerpt": "FATAL EXCEPTION",
            },
        }
        failure = InstrumentationPhaseError(
            "selectSpanish",
            "La fase instrumentada selectSpanish falló; FATAL EXCEPTION",
            artifacts,
        )
        fake_device = Mock()
        fake_device.run_instrumented_phase.side_effect = failure

        with tempfile.TemporaryDirectory() as temporary_directory:
            root = Path(temporary_directory)
            apk = root / "app.apk"
            test_apk = root / "app-test.apk"
            output = root / "evidence"
            apk.write_bytes(b"debug apk")
            test_apk.write_bytes(b"instrumentation apk")
            arguments = [
                "android_language_relaunch_test.py",
                "--apk",
                str(apk),
                "--test-apk",
                str(test_apk),
                "--output-dir",
                str(output),
                "--source-sha",
                "source-sha",
            ]

            with (
                patch("scripts.android_language_relaunch_test.AndroidDevice", return_value=fake_device),
                patch("scripts.android_language_relaunch_test.sys.argv", arguments),
                patch("builtins.print"),
            ):
                with self.assertRaises(InstrumentationPhaseError):
                    main()

            result = json.loads((output / "result.json").read_text(encoding="utf-8"))

        self.assertIn("FATAL EXCEPTION", result["failure"])
        self.assertEqual(
            result["instrumentation_failure"],
            {"phase": "selectSpanish", "artifacts": artifacts},
        )

    def test_rejects_unknown_instrumented_phase(self):
        with self.assertRaisesRegex(ValueError, "no permitida"):
            AndroidDevice().run_instrumented_phase("initializePreferences", Path("ignored"))

    def test_reads_phase_evidence_from_the_debug_app_private_files(self):
        expected = phase_evidence("selectSpanish", 123, 456)
        device = AndroidDevice()

        with patch.object(device, "adb", return_value=json.dumps(expected)) as adb:
            evidence = device.read_app_evidence(SELECT_EVIDENCE)

        self.assertEqual(evidence, expected)
        adb.assert_called_once_with(
            "exec-out",
            "run-as",
            PACKAGE,
            "cat",
            SELECT_EVIDENCE,
            timeout=30,
        )
        self.assertEqual(VERIFY_EVIDENCE, f"{EVIDENCE_DIRECTORY}/verifyPersistedSpanish.json")

    def test_reads_screenshot_bytes_without_decoding_them_as_text(self):
        png = b"\x89PNG\r\n\x1a\nimage-bytes"
        device = AndroidDevice()

        with patch(
            "scripts.android_language_relaunch_test.subprocess.run",
            return_value=Mock(stdout=png, stderr=b"", returncode=0),
        ) as run:
            screenshot = device.read_app_file_bytes(f"{EVIDENCE_DIRECTORY}/selectSpanish.png")

        self.assertEqual(screenshot, png)
        run.assert_called_once_with(
            ["adb", "exec-out", "run-as", PACKAGE, "cat", f"{EVIDENCE_DIRECTORY}/selectSpanish.png"],
            check=False,
            capture_output=True,
            timeout=30,
        )


class WaitForAndroidProcessTest(unittest.TestCase):
    def test_waits_until_process_has_been_force_stopped(self):
        device = Mock()
        device.shell.side_effect = ["123", "123 (arrmatey) R " + " ".join(str(i) for i in range(1, 25)), ""]

        with (
            patch("scripts.android_language_relaunch_test.time.monotonic", side_effect=[0.0, 0.1, 0.2]),
            patch("scripts.android_language_relaunch_test.time.sleep"),
        ):
            result = wait_for_process(device, should_exist=False, timeout=1)

        self.assertIsNone(result)
        self.assertEqual(
            device.shell.call_args_list,
            [
                call("pidof", PACKAGE, check=False),
                call("cat", "/proc/123/stat"),
                call("pidof", PACKAGE, check=False),
            ],
        )


class AndroidRelaunchCoordinatorTest(unittest.TestCase):
    def test_selects_language_stops_external_process_then_verifies_instrumented_new_process(self):
        selected = phase_evidence("selectSpanish", 101, 1001)
        restored = phase_evidence("verifyPersistedSpanish", 303, 3003)
        before_relaunch = ("202", "2002")
        fake_device = Mock()
        fake_device.read_app_evidence.side_effect = [selected, restored]
        fake_device.read_app_file_bytes.side_effect = [
            b"\x89PNG\r\n\x1a\nselected",
            b"\x89PNG\r\n\x1a\nrestored",
        ]

        with tempfile.TemporaryDirectory() as temporary_directory:
            root = Path(temporary_directory)
            apk = root / "app.apk"
            test_apk = root / "app-test.apk"
            output = root / "evidence"
            apk.write_bytes(b"debug apk")
            test_apk.write_bytes(b"instrumentation apk")

            arguments = [
                "android_language_relaunch_test.py",
                "--apk",
                str(apk),
                "--test-apk",
                str(test_apk),
                "--output-dir",
                str(output),
                "--source-sha",
                "source-sha",
                "--ci-run-id",
                "1234",
                "--ci-attempt",
                "2",
            ]
            with (
                patch("scripts.android_language_relaunch_test.AndroidDevice", return_value=fake_device),
                patch(
                    "scripts.android_language_relaunch_test.wait_for_process",
                    side_effect=[before_relaunch, None],
                ) as wait,
                patch("scripts.android_language_relaunch_test.sys.argv", arguments),
                patch("builtins.print"),
            ):
                exit_code = main()

            result = json.loads((output / "result.json").read_text(encoding="utf-8"))
            before_screenshot = (output / "before-relaunch-settings.png").read_bytes()
            after_screenshot = (output / "after-relaunch-settings.png").read_bytes()

        self.assertEqual(exit_code, 0)
        self.assertTrue(result["passed"])
        self.assertTrue(result["process_stopped"])
        self.assertEqual(result["process_before_relaunch"], {"pid": "202", "start_time_ticks": "2002"})
        self.assertEqual(result["process_after_relaunch"], {"pid": "303", "start_time_ticks": "3003"})
        self.assertTrue(before_screenshot.startswith(b"\x89PNG\r\n\x1a\n"))
        self.assertTrue(after_screenshot.startswith(b"\x89PNG\r\n\x1a\n"))
        self.assertEqual(
            [call_args.args[0] for call_args in fake_device.run_instrumented_phase.call_args_list],
            ["selectSpanish", "verifyPersistedSpanish"],
        )
        self.assertEqual(wait.call_count, 2)
        fake_device.assert_has_calls(
            [
                call.shell("am", "force-stop", "com.dnfapps.arrmatey.dev"),
                call.run_instrumented_phase(
                    "verifyPersistedSpanish",
                    output / "verify-persisted-spanish-instrumentation.txt",
                ),
            ]
        )


if __name__ == "__main__":
    unittest.main()
