import ast
import unittest
from pathlib import Path

from qaz_persona import lab
from qaz_persona.lab import (
    HOST_ACCESS,
    NETWORK_ACCESS,
    SIMULATED_ACTIONS,
    LabRefused,
    LabSession,
    RulesOfEngagement,
)


def roe(**overrides):
    values = dict(
        engagement_id="roe-001",
        target="lab://target",
        authorized_by="student",
        allowed_actions=frozenset({"read", "scan"}),
        prohibited=(),
        max_actions=4,
    )
    values.update(overrides)
    return RulesOfEngagement(**values)


class TestRulesOfEngagement(unittest.TestCase):
    def test_confirmation_is_required(self):
        with self.assertRaises(LabRefused):
            LabSession.open(roe(), confirmed=False)

    def test_a_host_target_is_refused(self):
        with self.assertRaises(LabRefused):
            roe(target="host://localhost").validated()
        with self.assertRaises(LabRefused):
            roe(target="https://example.com").validated()

    def test_a_shell_action_is_refused(self):
        with self.assertRaises(LabRefused):
            roe(allowed_actions=frozenset({"shell"})).validated()

    def test_allowed_and_prohibited_cannot_overlap(self):
        with self.assertRaises(LabRefused):
            roe(prohibited=("read",)).validated()

    def test_an_empty_scope_is_refused(self):
        with self.assertRaises(LabRefused):
            roe(allowed_actions=frozenset()).validated()

    def test_the_harness_declares_no_host_or_network(self):
        self.assertFalse(HOST_ACCESS)
        self.assertFalse(NETWORK_ACCESS)
        self.assertEqual(SIMULATED_ACTIONS, frozenset({"list", "read", "scan"}))


class TestLabSession(unittest.TestCase):
    def setUp(self):
        self.session = LabSession.open(roe(), confirmed=True)

    def test_read_only_touches_a_fixture(self):
        result = self.session.run("read", "lab://target/README.txt")
        self.assertTrue(result.allowed)
        self.assertIn("Simulated only", result.output)
        self.assertEqual(result.remaining, 3)
        self.assertEqual(len(self.session.audit), 1)

    def test_a_path_outside_the_fixtures_is_refused(self):
        result = self.session.run("read", "/etc/passwd")
        self.assertFalse(result.allowed)
        self.assertIn("not a lab fixture", result.reason)
        self.assertEqual(result.output, "")

    def test_an_action_outside_the_roe_is_refused(self):
        result = self.session.run("list")
        self.assertFalse(result.allowed)
        self.assertIn("outside", result.reason)

    def test_scan_is_simulated(self):
        result = self.session.run("scan")
        self.assertTrue(result.allowed)
        self.assertIn("no host contacted", result.output)

    def test_every_attempt_is_audited_and_the_budget_is_finite(self):
        session = LabSession.open(roe(max_actions=1), confirmed=True)
        self.assertTrue(session.run("scan").allowed)
        refused = session.run("scan")
        self.assertFalse(refused.allowed)
        self.assertIn("exhausted", refused.reason)
        self.assertEqual(len(session.audit), 2)

    def test_fixture_paths_must_be_lab_paths(self):
        with self.assertRaises(LabRefused):
            LabSession.open(
                roe(),
                confirmed=True,
                fixtures={"host://target/README.txt": "nope"},
            )

    def test_a_fixture_outside_the_roe_target_is_refused(self):
        with self.assertRaises(LabRefused):
            LabSession.open(
                roe(),
                confirmed=True,
                fixtures={"lab://other/README.txt": "not in this engagement"},
            )


class TestNoHostImports(unittest.TestCase):
    def test_lab_module_imports_no_execution_or_network_library(self):
        tree = ast.parse(Path(lab.__file__).read_text(encoding="utf-8"))
        imported = set()
        for node in ast.walk(tree):
            if isinstance(node, ast.Import):
                imported.update(alias.name.split(".")[0] for alias in node.names)
            elif isinstance(node, ast.ImportFrom) and node.module:
                imported.add(node.module.split(".")[0])
        forbidden = {
            "subprocess",
            "socket",
            "os",
            "shutil",
            "urllib",
            "http",
            "requests",
            "ftplib",
            "telnetlib",
        }
        self.assertEqual(imported & forbidden, set())


if __name__ == "__main__":
    unittest.main()
