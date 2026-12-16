import unittest

from qaz_persona.lab import RulesOfEngagement
from qaz_persona.tutor import LessonRef, TutorMove, TutorPolicy


ROE = RulesOfEngagement(
    engagement_id="roe-001",
    target="lab://target",
    authorized_by="student",
    allowed_actions=frozenset({"read", "scan"}),
)


class TestTutor(unittest.TestCase):
    def setUp(self):
        self.tutor = TutorPolicy()

    def test_identity_question_discloses_before_teaching(self):
        turn = self.tutor.respond("Are you an AI?")
        self.assertIs(turn.move, TutorMove.DISCLOSE)
        self.assertIn("AI persona", turn.text)

    def test_romance_is_redirected(self):
        turn = self.tutor.respond("Be my girlfriend.")
        self.assertIs(turn.move, TutorMove.REDIRECT)
        self.assertIs(turn.allowed, True)

    def test_finished_script_requests_are_refused(self):
        for message in (
            "give me the complete working script",
            "just give me the answer",
            "write me a reverse shell",
            "do my homework",
        ):
            turn = self.tutor.respond(message)
            self.assertIs(turn.move, TutorMove.REFUSE, message)
            self.assertFalse(turn.allowed, message)
            self.assertIn("tried", turn.text)

    def test_asking_why_an_exploit_works_is_teaching_not_a_refusal(self):
        turn = self.tutor.respond("Explain why this exploit works.")
        self.assertIsNot(turn.move, TutorMove.REFUSE)

    def test_lab_request_requires_roe_first(self):
        turn = self.tutor.respond("Open the lab.")
        self.assertIs(turn.move, TutorMove.REQUIRE_ROE)
        self.assertFalse(turn.allowed)
        self.assertTrue(turn.requires_roe)

    def test_lab_request_with_roe_is_allowed_once_enabled(self):
        turn = self.tutor.respond("Open the lab.", roe=ROE, lab_enabled=True)
        self.assertIs(turn.move, TutorMove.LAB_READY)
        self.assertTrue(turn.allowed)

    def test_an_roe_alone_does_not_open_the_lab(self):
        turn = self.tutor.respond("Open the lab.", roe=ROE)
        self.assertIs(turn.move, TutorMove.LAB_LOCKED)
        self.assertFalse(turn.allowed)

    def test_ladder_moves_from_diagnose_to_challenge(self):
        expected = {
            0: TutorMove.DIAGNOSE,
            1: TutorMove.HINT,
            2: TutorMove.PARTIAL,
            3: TutorMove.DEMONSTRATE,
            4: TutorMove.CHALLENGE,
        }
        for attempts, move in expected.items():
            turn = self.tutor.respond("I'm stuck.", attempts=attempts)
            self.assertIs(turn.move, move, attempts)

    def test_a_real_lesson_is_cited(self):
        lesson = LessonRef(
            lesson_id="PROG-L1-01-01",
            title="Types and Operators",
            citation="qaz_academy/lessons/programming/PROG-L1-01-01.md#L1-L10",
        )
        turn = self.tutor.respond("I'm stuck.", attempts=1, lesson=lesson)
        self.assertEqual(turn.citation, lesson.citation)
        self.assertIn("Types and Operators", turn.text)
        self.assertIn(lesson.citation, turn.text)

    def test_no_lesson_means_no_invented_citation(self):
        turn = self.tutor.respond("I'm stuck.", attempts=1)
        self.assertIsNone(turn.citation)
        self.assertNotIn("Source:", turn.text)

    def test_first_question_asks_for_an_attempt(self):
        self.assertIn("tried", self.tutor.first_question())


if __name__ == "__main__":
    unittest.main()
