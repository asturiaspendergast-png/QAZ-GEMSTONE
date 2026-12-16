import unittest

from qaz_persona.lab import RulesOfEngagement
from qaz_persona.session import QazSession
from qaz_persona.tutor import TutorMove, TutorPolicy


ROE = RulesOfEngagement(
    engagement_id="roe-gate",
    target="lab://target",
    authorized_by="owner",
    allowed_actions=frozenset({"list", "read"}),
)


class TestLabIsOffByDefault(unittest.TestCase):
    def test_a_new_session_has_the_lab_disabled(self):
        self.assertFalse(QazSession().lab_enabled)

    def test_a_lab_request_with_an_roe_is_still_locked(self):
        session = QazSession()
        session.attach_roe(ROE)
        turn = session.say("Open the lab.")
        self.assertIs(turn.move, TutorMove.LAB_LOCKED)
        self.assertFalse(turn.allowed)
        self.assertIn("off", turn.text)

    def test_attaching_an_roe_does_not_enable_the_lab(self):
        session = QazSession()
        session.attach_roe(ROE)
        self.assertFalse(session.lab_enabled)
        self.assertIsNone(session.lab)

    def test_opening_the_lab_is_refused_while_disabled(self):
        session = QazSession()
        session.attach_roe(ROE)
        with self.assertRaises(PermissionError):
            session.open_lab(confirmed=True)

    def test_an_action_cannot_be_smuggled_in_without_opening(self):
        session = QazSession()
        session.attach_roe(ROE)
        with self.assertRaises(PermissionError):
            session.lab_action("list")

    def test_enabling_without_an_roe_still_refuses(self):
        session = QazSession()
        session.enable_lab()
        with self.assertRaises(PermissionError):
            session.open_lab(confirmed=True)

    def test_enablement_then_roe_opens_the_simulator_only(self):
        session = QazSession()
        session.enable_lab()
        session.attach_roe(ROE)
        lab = session.open_lab(confirmed=True)
        self.assertEqual(session.say("Open the lab.").move, TutorMove.LAB_READY)
        result = lab.run("list")
        self.assertTrue(result.allowed)
        self.assertIn("lab://target/README.txt", result.output)

    def test_disabling_closes_the_open_lab(self):
        session = QazSession()
        session.enable_lab()
        session.attach_roe(ROE)
        session.open_lab(confirmed=True)
        session.enable_lab(enabled=False)
        self.assertIsNone(session.lab)
        with self.assertRaises(PermissionError):
            session.lab_action("list")

    def test_the_policy_default_is_closed_even_without_a_session(self):
        turn = TutorPolicy().respond("Open the lab.", roe=ROE)
        self.assertIs(turn.move, TutorMove.LAB_LOCKED)
        self.assertFalse(turn.allowed)


if __name__ == "__main__":
    unittest.main()
