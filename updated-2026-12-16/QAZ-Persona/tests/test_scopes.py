import unittest

from qaz_persona.scopes import (
    QAZ,
    QAZ_SCOPE,
    VERA,
    VERA_SCOPE,
    ScopePolicy,
    ScopeViolation,
)


class TestScopes(unittest.TestCase):
    def test_the_two_scopes_are_distinct(self):
        self.assertEqual(QAZ.scope, "qaz-persona")
        self.assertEqual(VERA.scope, "vera-bishop")
        self.assertNotEqual(QAZ_SCOPE, VERA_SCOPE)

    def test_qaz_cannot_write_into_veras_scope(self):
        with self.assertRaises(ScopeViolation):
            QAZ.require(VERA_SCOPE)

    def test_vera_cannot_write_into_qazs_scope(self):
        with self.assertRaises(ScopeViolation):
            VERA.require(QAZ_SCOPE)

    def test_policy_routes_each_persona_to_its_own_scope(self):
        policy = ScopePolicy()
        self.assertEqual(policy.assert_write("qaz", QAZ_SCOPE), QAZ_SCOPE)
        self.assertEqual(policy.assert_read("vera", VERA_SCOPE), VERA_SCOPE)
        with self.assertRaises(ScopeViolation):
            policy.assert_write("qaz", VERA_SCOPE)

    def test_persona_names_are_normalised(self):
        policy = ScopePolicy()
        self.assertEqual(policy.for_persona("QAZ"), QAZ)
        with self.assertRaises(ScopeViolation):
            policy.for_persona("someone-else")

    def test_the_terminal_is_shared_but_memory_is_not(self):
        self.assertTrue(ScopePolicy().shares_terminal())
        self.assertNotEqual(ScopePolicy().qaz.scope, ScopePolicy().vera.scope)


if __name__ == "__main__":
    unittest.main()
