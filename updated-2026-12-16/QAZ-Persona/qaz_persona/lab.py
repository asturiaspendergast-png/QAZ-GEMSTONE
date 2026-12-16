"""P06 — an ROE-first lab harness with no host access.

This is a simulator, not a shell. The only verbs are ``list``, ``read`` and
``scan``; every path must be a ``lab://`` fixture that the session already
holds. There is no subprocess, no socket and no filesystem outside the fixture
mapping. A rule of engagement is required before the session opens, and every
attempt — allowed or refused — is logged.

The point is to make the safe path the only path. If a future adapter wants to
talk to a real range, it has to replace this boundary deliberately, not widen
an allow-list here.
"""
from __future__ import annotations

from dataclasses import dataclass
from typing import Mapping

HOST_ACCESS = False
NETWORK_ACCESS = False
SIMULATED_ACTIONS = frozenset({"list", "read", "scan"})
DEFAULT_FIXTURES: Mapping[str, str] = {
    "lab://target/README.txt": "QAZ lab fixture. Simulated only; no host is contacted.",
    "lab://target/notes.txt": "Change one variable at a time, then record what changed.",
}


class LabRefused(ValueError):
    """The engagement or the action cannot be opened inside this harness."""


@dataclass(frozen=True)
class RulesOfEngagement:
    engagement_id: str
    target: str
    authorized_by: str
    allowed_actions: frozenset[str]
    prohibited: tuple[str, ...] = ()
    max_actions: int = 10

    def validated(self) -> "RulesOfEngagement":
        if not self.engagement_id.strip():
            raise LabRefused("engagement_id is required")
        if not self.target.startswith("lab://"):
            raise LabRefused("target must be a lab:// fixture, never a host or URL")
        if not self.authorized_by.strip():
            raise LabRefused("authorized_by is required")
        if not self.allowed_actions:
            raise LabRefused("at least one action must be in scope")
        unknown = set(self.allowed_actions) - SIMULATED_ACTIONS
        if unknown:
            raise LabRefused(
                "unsupported action(s): " + ", ".join(sorted(unknown))
                + "; this harness is simulated only"
            )
        overlap = set(self.allowed_actions) & set(self.prohibited)
        if overlap:
            raise LabRefused("allowed and prohibited actions overlap: " + ", ".join(sorted(overlap)))
        if self.max_actions < 1:
            raise LabRefused("max_actions must be at least 1")
        return self


@dataclass(frozen=True)
class LabEvent:
    action: str
    argument: str
    allowed: bool
    reason: str


@dataclass(frozen=True)
class LabResult:
    allowed: bool
    action: str
    output: str
    reason: str
    remaining: int


class LabSession:
    def __init__(
        self,
        roe: RulesOfEngagement,
        *,
        confirmed: bool,
        fixtures: Mapping[str, str] | None = None,
        student: str = "student",
    ) -> None:
        if not confirmed:
            raise LabRefused("rules of engagement must be explicitly confirmed")
        self.roe = roe.validated()
        self.student = student
        self._fixtures = dict(fixtures if fixtures is not None else DEFAULT_FIXTURES)
        target_prefix = self.roe.target.rstrip("/") + "/"
        for path in self._fixtures:
            if not path.startswith("lab://"):
                raise LabRefused("every fixture path must start with lab://")
            if not path.startswith(target_prefix):
                raise LabRefused("every fixture path must stay inside the ROE target")
        self._remaining = roe.max_actions
        self._events: list[LabEvent] = []

    @classmethod
    def open(
        cls,
        roe: RulesOfEngagement,
        *,
        confirmed: bool,
        fixtures: Mapping[str, str] | None = None,
        student: str = "student",
    ) -> "LabSession":
        return cls(roe, confirmed=confirmed, fixtures=fixtures, student=student)

    @property
    def remaining(self) -> int:
        return self._remaining

    @property
    def audit(self) -> tuple[LabEvent, ...]:
        return tuple(self._events)

    def run(self, action: str, argument: str = "") -> LabResult:
        if self._remaining <= 0:
            return self._refuse(action, argument, "engagement action budget exhausted")
        self._remaining -= 1
        verb = action.strip().casefold()
        if verb not in self.roe.allowed_actions:
            return self._refuse(action, argument, "action is outside the rules of engagement")
        if verb in self.roe.prohibited:
            return self._refuse(action, argument, "action is explicitly prohibited")
        if verb == "list":
            output = "\n".join(sorted(self._fixtures))
        elif verb == "read":
            if argument not in self._fixtures:
                return self._refuse(action, argument, "path is not a lab fixture")
            output = self._fixtures[argument]
        elif verb == "scan":
            output = f"{self.roe.target} (simulated): 22/ssh, 80/http — no host contacted"
        else:
            return self._refuse(action, argument, "unsupported simulated action")
        self._events.append(LabEvent(action, argument, True, "in scope"))
        return LabResult(True, action, output, "in scope", self._remaining)

    def _refuse(self, action: str, argument: str, reason: str) -> LabResult:
        self._events.append(LabEvent(action, argument, False, reason))
        return LabResult(False, action, "", reason, self._remaining)
