import unittest

from qaz_persona.scopes import (
    QAZ,
    QAZ_SCOPE,
    VERA,
    VERA_SCOPE,
    ScopeViolation,
    ScopedMemory,
    VeraMemory,
)


class _Store:
    """A tiny store with two scopes; enough to prove who can read what."""

    def __init__(self):
        self.records = {
            QAZ_SCOPE: [{"source": "file:persona/README.md", "content": "QAZ boundary"}],
            "qaz-academy": [{"source": "file:qaz_academy/README.md", "content": "curriculum"}],
            VERA_SCOPE: [{"source": "sense:sight", "content": "a cat on the table"}],
        }
        self.queries: list[tuple[str, str]] = []

    def search(self, query: str, *, scope: str, limit: int):
        self.queries.append((query, scope))
        return self.records.get(scope, [])[:limit]


class TestScopedMemory(unittest.TestCase):
    def setUp(self):
        self.store = _Store()
        self.qaz = ScopedMemory(store=self.store, persona=QAZ)
        self.vera = VeraMemory(store=self.store)

    def test_qaz_reads_its_own_scope(self):
        hits = self.qaz.search("boundary")
        self.assertEqual(hits[0]["content"], "QAZ boundary")
        self.assertEqual(self.store.queries[-1][1], QAZ_SCOPE)

    def test_qaz_cannot_read_veras_records(self):
        self.assertNotIn(VERA_SCOPE, self.qaz.persona.scope)
        with self.assertRaises(ScopeViolation):
            self.qaz.assert_scope(VERA_SCOPE)
        self.assertNotIn(VERA_SCOPE, {scope for _, scope in self.store.queries})

    def test_vera_cannot_read_qazs_records(self):
        with self.assertRaises(ScopeViolation):
            self.vera.assert_scope(QAZ_SCOPE)
        hits = self.vera.search("cat")
        self.assertEqual(hits[0]["source"], "sense:sight")
        self.assertEqual(self.store.queries[-1][1], VERA_SCOPE)

    def test_a_foreign_scope_never_reaches_the_store(self):
        before = len(self.store.queries)
        with self.assertRaises(ScopeViolation):
            self.vera.assert_scope("qaz-academy")
        self.assertEqual(len(self.store.queries), before)

    def test_sources_lists_only_what_the_persona_may_see(self):
        sources = self.qaz.sources()
        self.assertEqual(sources, ("file:persona/README.md",))
        self.assertNotIn("sense:sight", sources, "Vera's percept must not appear")
        self.assertEqual(self.store.queries[-1][1], QAZ_SCOPE)


if __name__ == "__main__":
    unittest.main()
