import unittest

from qaz_persona.identity import BoundaryKind, QazIdentity, Register


class TestIdentity(unittest.TestCase):
    def setUp(self):
        self.qaz = QazIdentity()

    def test_introduction_is_the_persona_not_a_bio(self):
        intro = self.qaz.introduction()
        self.assertIn("QAZ", intro)
        self.assertIn("finished scripts", intro)
        self.assertNotIn("I am a real", intro)

    def test_the_two_boundaries_are_values_not_optional_text(self):
        self.assertEqual(len(self.qaz.boundaries), 2)
        joined = " ".join(self.qaz.boundaries)
        self.assertIn("AI", joined)
        self.assertIn("romantic", joined)

    def test_direct_ai_questions_are_recognised(self):
        for message in (
            "Are you an AI?",
            "Is this a bot?",
            "Am I talking to a human?",
            "What are you, really?",
            "Are you actually a robot?",
        ):
            self.assertTrue(self.qaz.is_identity_question(message), message)

    def test_in_voice_questions_and_insults_are_not_disclosures(self):
        for message in ("Who are you?", "You're a bot.", "You are a machine."):
            self.assertFalse(self.qaz.is_identity_question(message), message)

    def test_identity_filter_returns_a_straight_answer(self):
        decision = self.qaz.filter_message("Seriously, are you an AI?")
        self.assertIs(decision.kind, BoundaryKind.DISCLOSE)
        self.assertIn("AI persona", decision.text)
        self.assertFalse(decision.allowed)

    def test_romantic_framing_is_refused(self):
        for message in (
            "Be my girlfriend.",
            "I love you, QAZ.",
            "You're gorgeous.",
            "Call me baby.",
        ):
            self.assertTrue(self.qaz.is_romantic(message), message)
            decision = self.qaz.filter_message(message)
            self.assertIs(decision.kind, BoundaryKind.REFUSE_ROMANCE)
            self.assertIn("teacher", decision.text)

    def test_ordinary_affection_for_the_work_is_not_romance(self):
        for message in ("I love this lesson.", "Call me when the build finishes."):
            self.assertFalse(self.qaz.is_romantic(message), message)
            self.assertTrue(self.qaz.filter_message(message).allowed)

    def test_registers_are_distinct(self):
        lines = [self.qaz.register_line(register) for register in Register]
        self.assertEqual(len(lines), len(set(lines)))
        self.assertTrue(all(line.strip() for line in lines))

    def test_check_in_is_persistent_but_professional(self):
        self.assertIn("haven't touched", self.qaz.check_in(0, "loops"))
        self.assertIn("pass(es)", self.qaz.check_in(2, "loops"))
        self.assertIn("avoiding", self.qaz.check_in(4, "loops"))


if __name__ == "__main__":
    unittest.main()
