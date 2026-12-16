"""P04 — two personas, one terminal, separate memories.

QAZ and Vera may share the terminal surface. They must not share a memory
scope: a QAZ record is not a Vera percept, and a Vera percept is not a lesson
note. This module is the contract; the Vera-side adapter is deliberately not
imported here.

The contract has two halves. The persona half is :class:`ScopedMemory`, which
refuses to issue a search for a scope its persona does not own — so a clever
query cannot reach across. The Vera half is the main repository's
``vera_bishop.limbs.qaz.ScopedSearch``, which applies the same rule from the
other side. Both are proved by a test that writes records in both scopes and
then attempts the crossing read.
"""
from __future__ import annotations

from dataclasses import dataclass, field
from typing import Any, Mapping, Protocol, Sequence

QAZ_SCOPE = "qaz-persona"
VERA_SCOPE = "vera-bishop"


class ScopeViolation(ValueError):
    """A persona tried to read or write a scope it does not own."""


@dataclass(frozen=True)
class PersonaScope:
    name: str
    scope: str

    def require(self, requested: str) -> str:
        if requested != self.scope:
            raise ScopeViolation(f"{self.name} cannot use scope {requested!r}; it owns {self.scope!r}")
        return self.scope


QAZ = PersonaScope("qaz", QAZ_SCOPE)
VERA = PersonaScope("vera", VERA_SCOPE)


@dataclass(frozen=True)
class ScopePolicy:
    qaz: PersonaScope = QAZ
    vera: PersonaScope = VERA

    def for_persona(self, name: str) -> PersonaScope:
        key = name.strip().casefold()
        if key == "qaz":
            return self.qaz
        if key == "vera":
            return self.vera
        raise ScopeViolation(f"unknown persona {name!r}")

    def assert_write(self, persona: str, scope: str) -> str:
        return self.for_persona(persona).require(scope)

    def assert_read(self, persona: str, scope: str) -> str:
        return self.for_persona(persona).require(scope)

    def shares_terminal(self) -> bool:
        return True


class SearchStore(Protocol):
    """What a scoped reader needs from a codex-like store."""

    def search(self, query: str, *, scope: str, limit: int) -> Sequence[Mapping[str, Any]]: ...


@dataclass
class ScopedMemory:
    """P04's persona half: one persona, one scope, no crossing reads.

    ``search`` takes no scope argument at all. That is the point: the caller
    cannot pass the wrong one, and the store is asked for exactly the scope the
    persona owns. An attempt to use the other persona's scope is refused before
    any query runs.
    """

    store: SearchStore
    persona: PersonaScope = QAZ
    attempts: list[tuple[str, str]] = field(default_factory=list)

    def assert_scope(self, scope: str) -> str:
        return self.persona.require(scope)

    def search(self, query: str, *, limit: int = 5) -> Sequence[Mapping[str, Any]]:
        scope = self.assert_scope(self.persona.scope)
        self.attempts.append((query, scope))
        return self.store.search(query, scope=scope, limit=limit)

    def sources(self) -> Sequence[str]:
        records = self.search("qaz_academy", limit=500)
        return tuple(str(record.get("source", "")) for record in records)


@dataclass
class VeraMemory(ScopedMemory):
    """Vera's side of the same contract, for the shell's ``qaz`` builtin to check."""

    persona: PersonaScope = VERA
