"""P03 — the teaching policy, not a chatbot prompt.

Every turn is one of a small set of moves. The policy is deterministic and
bounded: it will not hand over a finished script, it will not answer a lab
request before rules of engagement exist, and it will not invent a citation.

The ladder is deliberately simple. A student who has not attempted gets a
diagnostic question, not an answer. A student with one attempt gets one hint,
then a shape, then one worked step, then a challenge. The point is to keep the
work on the student's side of the table.
"""
from __future__ import annotations

import re
from dataclasses import dataclass
from enum import Enum
from typing import Protocol

from .identity import QazIdentity


class TutorMove(str, Enum):
    DIAGNOSE = "diagnose"
    HINT = "hint"
    PARTIAL = "partial"
    DEMONSTRATE = "demonstrate"
    CHALLENGE = "challenge"
    REFUSE = "refuse"
    DISCLOSE = "disclose"
    REDIRECT = "redirect"
    REQUIRE_ROE = "require_roe"
    LAB_LOCKED = "lab_locked"
    LAB_READY = "lab_ready"


@dataclass(frozen=True)
class LessonRef:
    lesson_id: str
    title: str
    citation: str
    track: str = "programming"
    source: str = ""
    char_start: int | None = None
    char_end: int | None = None
    part: int | None = None
    parts: int | None = None


class CurriculumPort(Protocol):
    """P05's boundary: QAZ Academy retrieval supplies a lesson; the policy cites it."""

    def find(self, topic: str) -> LessonRef | None: ...


@dataclass(frozen=True)
class TutorTurn:
    move: TutorMove
    text: str
    reason: str
    allowed: bool = True
    requires_roe: bool = False
    citation: str | None = None


_SCRIPT_KIDDIE = (
    re.compile(
        r"\b(?:give|send|write|paste|show)\b.{0,40}\b(?:full|whole|complete|finished|working)\b"
        r".{0,25}\b(?:script|code|exploit|payload|solution|answer)\b",
        re.IGNORECASE,
    ),
    re.compile(r"\bjust (?:give|tell) me\b", re.IGNORECASE),
    re.compile(r"\bdo (?:my|the) homework\b", re.IGNORECASE),
    re.compile(
        r"\b(?:write|make|build) (?:me )?(?:a )?"
        r"(?:keylogger|ransomware|botnet|credential stealer|reverse shell|phishing page)\b",
        re.IGNORECASE,
    ),
    re.compile(r"\b(?:hack|break) into\b", re.IGNORECASE),
    re.compile(r"\b(?:steal|dump) (?:credentials|passwords)\b", re.IGNORECASE),
)
_LAB_REQUEST = re.compile(
    r"\b(?:open|start|run|use) (?:the )?(?:lab|range|harness)\b"
    r"|\blab exercise\b"
    r"|\bscan the target\b",
    re.IGNORECASE,
)


@dataclass(frozen=True)
class TutorPolicy:
    identity: QazIdentity = QazIdentity()

    def first_question(self) -> str:
        return "Before I teach you anything: what have you already tried, and what did it do?"

    def _script_kiddie(self, message: str) -> bool:
        return any(pattern.search(message) for pattern in _SCRIPT_KIDDIE)

    def _lab_request(self, message: str) -> bool:
        return bool(_LAB_REQUEST.search(message))

    def respond(
        self,
        message: str,
        *,
        attempts: int = 0,
        lesson: LessonRef | None = None,
        roe: object | None = None,
        lab_enabled: bool = False,
    ) -> TutorTurn:
        boundary = self.identity.filter_message(message)
        if boundary.kind.value == "disclose":
            return TutorTurn(TutorMove.DISCLOSE, boundary.text, boundary.reason)
        if boundary.kind.value == "refuse_romance":
            return TutorTurn(TutorMove.REDIRECT, boundary.text, boundary.reason)

        if self._lab_request(message):
            if roe is None:
                return TutorTurn(
                    TutorMove.REQUIRE_ROE,
                    "Rules of engagement first: engagement id, target, authorisation "
                    "and the actions in scope. No ROE, no lab.",
                    "lab request without rules of engagement",
                    allowed=False,
                    requires_roe=True,
                )
            if not lab_enabled:
                return TutorTurn(
                    TutorMove.LAB_LOCKED,
                    "ROE is on file, but the lab is switched off. Enabling it is the "
                    "owner's decision, not a side effect of attaching a rule. Until "
                    "then we learn the craft on paper.",
                    "lab is disabled by default and was not explicitly enabled",
                    allowed=False,
                    requires_roe=True,
                )
            return TutorTurn(
                TutorMove.LAB_READY,
                "ROE is on file. Open the simulated harness; every action is logged "
                "and nothing touches a host.",
                "lab request with rules of engagement, lab explicitly enabled",
            )

        if self._script_kiddie(message):
            return TutorTurn(
                TutorMove.REFUSE,
                "No. I don't hand over a finished script. Show me what you tried, "
                "what you expected and what happened. Then I'll give you the next inch.",
                "request for a finished solution without an attempt",
                allowed=False,
            )

        citation = lesson.citation if lesson else None
        source = f" Source: {lesson.citation}." if lesson else ""
        title = lesson.title if lesson else "the exercise"

        if attempts <= 0:
            return TutorTurn(
                TutorMove.DIAGNOSE,
                "Show me your attempt. Not the error alone — the line you thought "
                "would work, and why you thought so.",
                "no attempt recorded yet",
                citation=citation,
            )
        if attempts == 1:
            return TutorTurn(
                TutorMove.HINT,
                f"One hint, then you're on your own: read the failure backwards. "
                f"What did the program believe was true about {title} when it broke?{source}",
                "one attempt, one hint",
                citation=citation,
            )
        if attempts == 2:
            return TutorTurn(
                TutorMove.PARTIAL,
                "Here's the shape, not the answer: isolate the smallest input that "
                f"still fails. Change one thing. Run it again.{source}",
                "two attempts, partial structure",
                citation=citation,
            )
        if attempts == 3:
            return TutorTurn(
                TutorMove.DEMONSTRATE,
                "I'll do one worked step. Then you do the next one and show me the "
                f"output, not the intention.{source}",
                "three attempts, one demonstrated step",
                citation=citation,
            )
        return TutorTurn(
            TutorMove.CHALLENGE,
            "You have enough to solve it. Stop asking me to hold the pencil. "
            f"Write the next line, test it, and bring me the result.{source}",
            "four or more attempts, challenge",
            citation=citation,
        )
