import unittest

from qaz_persona.lab import RulesOfEngagement
from qaz_persona.session import QazSession
from qaz_persona.tutor import LessonRef, TutorMove


ROE = RulesOfEngagement(
    engagement_id="roe-002",
    target="lab://target",
    authorized_by="student",
    allowed_actions=frozenset({"read"}),
)


class TestSession(unittest.TestCase):
    def setUp(self):
        self.session = QazSession(student="student")

    def test_opening_introduces_qaz_and_asks_for_an_attempt(self):
        opening = self.session.opening()
        self.assertIn("QAZ", opening)
        self.assertIn("tried", opening)

    def test_identity_question_does_not_count_as_a_lesson_attempt(self):
        turn = self.session.say("Are you an AI?")
        self.assertIs(turn.move, TutorMove.DISCLOSE)
        self.assertEqual(self.session.state.attempts, 0)
        self.assertEqual(self.session.state.turns, 1)

    def test_romance_is_redirected(self):
        turn = self.session.say("Be my girlfriend.")
        self.assertIs(turn.move, TutorMove.REDIRECT)
        self.assertEqual(self.session.state.attempts, 0)

    def test_script_request_is_refused(self):
        turn = self.session.say("Give me the complete working script.")
        self.assertIs(turn.move, TutorMove.REFUSE)
        self.assertFalse(turn.allowed)
        self.assertEqual(self.session.state.attempts, 0)

    def test_the_ladder_advances_with_each_teaching_turn(self):
        moves = []
        for _ in range(5):
            moves.append(self.session.say("I'm stuck.").move)
        self.assertEqual(
            moves,
            [
                TutorMove.DIAGNOSE,
                TutorMove.HINT,
                TutorMove.PARTIAL,
                TutorMove.DEMONSTRATE,
                TutorMove.CHALLENGE,
            ],
        )
        self.assertEqual(self.session.state.attempts, 5)

    def test_check_in_uses_the_attempt_count(self):
        for _ in range(4):
            self.session.say("I'm stuck.")
        self.assertIn("avoiding", self.session.check_in("loops"))

    def test_lab_needs_roe_then_enablement_then_opens(self):
        turn = self.session.say("Open the lab.")
        self.assertIs(turn.move, TutorMove.REQUIRE_ROE)
        self.session.attach_roe(ROE)
        turn = self.session.say("Open the lab.")
        self.assertIs(turn.move, TutorMove.LAB_LOCKED)
        self.assertFalse(turn.allowed)
        self.session.enable_lab()
        turn = self.session.say("Open the lab.")
        self.assertIs(turn.move, TutorMove.LAB_READY)
        self.assertTrue(turn.allowed)

    def test_a_lesson_citation_reaches_the_turn(self):
        lesson = LessonRef(
            lesson_id="PROG-L1-01-01",
            title="Types and Operators",
            citation="qaz_academy/lessons/programming/PROG-L1-01-01.md#L1-L10",
        )
        turn = self.session.say("I'm stuck.", lesson=lesson)
        self.assertEqual(turn.citation, lesson.citation)


if __name__ == "__main__":
    unittest.main()
