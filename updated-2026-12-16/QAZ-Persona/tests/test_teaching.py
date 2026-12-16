"""Lesson delivery: the script is the curriculum, the session never invents a step."""
import unittest
from pathlib import Path

from qaz_persona.session import QazSession
from qaz_persona.teaching import (
    TeachingError,
    TeachingLesson,
    TeachingSession,
    normalise_answer,
)

SCRIPT = {
    "schema": 1,
    "id": "MATH-L0-04-01",
    "title": "Equivalent Fractions",
    "track": "mathematics",
    "level": "L0",
    "citation": "file:qaz_academy/lessons/mathematics/MATH-L0-04-01.md",
    "opening": "A fraction can be renamed without changing its value.",
    "worked": [
        {
            "prompt": "Write 2/3 with denominator 12.",
            "steps": ["3 x 4 = 12.", "2 x 4 = 8.", "2/3 = 8/12."],
            "answer": "8/12",
        }
    ],
    "practice": [
        {"prompt": "3/5 = ?/20", "answers": ["12", "12/20"], "hint": "Multiply by 4."},
        {"prompt": "Simplify 15/25.", "answers": ["3/5"], "hint": "Divide by 5."},
    ],
    "check": {
        "prompt": "Name a fraction equivalent to 7/8.",
        "answers": ["14/16", "21/24"],
        "hint": "Multiply both parts by the same number.",
    },
}


class TeachingLessonTest(unittest.TestCase):
    def test_a_complete_script_loads(self):
        lesson = TeachingLesson.from_dict(SCRIPT)
        self.assertEqual(lesson.id, "MATH-L0-04-01")
        self.assertEqual(len(lesson.worked), 1)
        self.assertEqual(len(lesson.practice), 2)

    def test_a_script_without_practice_is_refused(self):
        data = dict(SCRIPT, practice=[])
        with self.assertRaises(TeachingError):
            TeachingLesson.from_dict(data)

    def test_an_item_without_an_accepted_answer_is_refused(self):
        data = dict(SCRIPT)
        data["practice"] = [{"prompt": "x", "answers": [], "hint": "h"}]
        with self.assertRaises(TeachingError):
            TeachingLesson.from_dict(data)

    def test_answer_normalisation_ignores_spacing_and_case(self):
        self.assertEqual(normalise_answer("  3 / 4 "), "3/4")
        self.assertTrue(TeachingLesson.from_dict(SCRIPT).practice[0].accepts(" 12/20 "))


class TeachingSessionTest(unittest.TestCase):
    def setUp(self):
        self.session = TeachingSession(TeachingLesson.from_dict(SCRIPT))

    def test_it_opens_with_the_worked_example_and_the_citation(self):
        turn = self.session.begin()
        self.assertEqual(turn.kind, "worked")
        self.assertIn("2/3 = 8/12", turn.text)
        self.assertEqual(turn.citation, SCRIPT["citation"])
        self.assertFalse(turn.expects_answer)

    def test_a_worked_example_cannot_be_answered(self):
        self.session.begin()
        with self.assertRaises(TeachingError):
            self.session.answer("8/12")

    def test_a_wrong_answer_shows_the_hint_and_does_not_advance(self):
        self.session.begin()
        self.session.advance()
        before = self.session.status()["step"]
        turn = self.session.answer("13")
        self.assertFalse(turn.correct)
        self.assertIn("Multiply by 4", turn.text)
        self.assertEqual(self.session.status()["step"], before)
        self.assertEqual(self.session.status()["wrong"], 1)

    def test_a_correct_answer_advances_and_the_lesson_completes(self):
        self.session.begin()
        self.session.advance()
        self.assertTrue(self.session.answer("12").correct)
        self.assertTrue(self.session.answer("3/5").correct)
        final = self.session.answer("14/16")
        self.assertTrue(final.correct)
        self.assertTrue(final.done)
        self.assertEqual(self.session.status()["correct"], 3)
        self.assertTrue(self.session.status()["done"])

    def test_the_mastery_check_accepts_any_listed_equivalent(self):
        self.session.begin()
        self.session.advance()
        self.session.answer("12")
        self.session.answer("3/5")
        self.assertTrue(self.session.answer("21/24").correct)


class RealTeachingScriptTest(unittest.TestCase):
    def test_every_real_script_runs_to_completion(self):
        root = Path(__file__).resolve().parents[3]
        directory = root / "qaz_academy" / "data" / "teaching"
        if not directory.is_dir():
            self.skipTest("the main checkout is not beside this repository")
        scripts = sorted(directory.glob("*.json"))
        self.assertTrue(scripts)
        for path in scripts:
            with self.subTest(script=path.name):
                lesson = TeachingLesson.from_path(path)
                self.assertEqual(lesson.track, "mathematics")
                items = {item.prompt: item for item in (*lesson.practice, lesson.check)}
                session = TeachingSession(lesson)
                session.begin()
                while not session.done:
                    turn = session.current()
                    if turn.kind == "worked":
                        session.advance()
                        continue
                    self.assertTrue(turn.expects_answer)
                    session.answer(items[turn.prompt].answers[0])
                self.assertEqual(session.status()["correct"], len(lesson.practice) + 1)


class SessionTeachingTest(unittest.TestCase):
    def test_a_session_opens_a_lesson_and_answers_against_it(self):
        session = QazSession(student="student")
        turn = session.teach(TeachingLesson.from_dict(SCRIPT))
        self.assertEqual(turn.kind, "worked")
        session.answer if False else None
        with self.assertRaises(TeachingError):
            session.answer("8/12")
        session.teaching.advance()
        self.assertTrue(session.answer("12").correct)
        self.assertEqual(session.status()["lesson"], "MATH-L0-04-01")


if __name__ == "__main__":
    unittest.main()
