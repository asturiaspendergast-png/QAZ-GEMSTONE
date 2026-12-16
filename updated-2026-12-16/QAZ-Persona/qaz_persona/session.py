"""P02 core — a one-to-one QAZ session, and the ports a terminal binds to it.

The StitchRIP binding is a separate integration (the main repository's
``vera_bishop/limbs/qaz.py``). This object is the behaviour that binding calls:
an opening, a turn, a check-in, an optional lab engagement and the lesson the
student is working on.

Three deliberate properties:

* **Off by default.** The ROE-first lab is a simulator, but even a simulator
  only opens when the host explicitly enables it *and* an ROE is attached. The
  owner decided the persona may tutor plus run the lab; the owner did not decide
  that the lab runs unasked. ``QazSession.lab_enabled`` is False until a caller
  says otherwise.
* **No wall clock, no randomness.** The session is a counter and a policy, so the
  same turns produce the same transcript.
* **Ports, not imports.** ``MemoryPort`` and ``CurriculumPort`` are protocols. The
  persona repo never imports Vera, and the codex is reached through a small
  object the host supplies.
"""
from __future__ import annotations

from dataclasses import dataclass, field
from typing import Any, Mapping, Protocol, Sequence

from .academy import LessonIndex, Track
from .identity import QazIdentity
from .lab import LabResult, LabSession, RulesOfEngagement
from .teaching import TeachingError, TeachingLesson, TeachingSession, TeachingTurn
from .tutor import CurriculumPort, LessonRef, TutorMove, TutorPolicy, TutorTurn

_TEACHING = frozenset(
    {
        TutorMove.DIAGNOSE,
        TutorMove.HINT,
        TutorMove.PARTIAL,
        TutorMove.DEMONSTRATE,
        TutorMove.CHALLENGE,
    }
)


class MemoryPort(Protocol):
    """What a session needs from a memory store. The host owns the scope."""

    def sources(self) -> Sequence[str]: ...


class ScopedMemoryPort(Protocol):
    """A memory store that refuses a scope it does not own."""

    def assert_scope(self, scope: str) -> str: ...


@dataclass
class SessionState:
    student: str = "student"
    attempts: int = 0
    turns: int = 0
    last_move: TutorMove | None = None
    track_position: int = 0
    lab_enabled: bool = False


@dataclass
class QazSession:
    student: str = "student"
    identity: QazIdentity = field(default_factory=QazIdentity)
    tutor: TutorPolicy | None = None
    roe: RulesOfEngagement | None = None
    memory: MemoryPort | None = None
    curriculum: LessonIndex | None = None
    lab: LabSession | None = None
    teaching: TeachingSession | None = None
    state: SessionState = field(init=False)
    transcript: list[TutorTurn] = field(default_factory=list)

    def __post_init__(self) -> None:
        self.tutor = self.tutor or TutorPolicy(self.identity)
        self.state = SessionState(student=self.student)

    # ---------------------------------------------------------------- opening
    def opening(self) -> str:
        return f"{self.identity.introduction()} {self.tutor.first_question()}"

    def scope(self) -> str:
        from .scopes import QAZ_SCOPE

        return QAZ_SCOPE

    # ------------------------------------------------------------------- turn
    def say(self, message: str, *, lesson: LessonRef | None = None) -> TutorTurn:
        if lesson is None and self.curriculum is not None:
            lesson = self.curriculum.find(message) or self.curriculum.next_lesson()
        turn = self.tutor.respond(
            message,
            attempts=self.state.attempts,
            lesson=lesson,
            roe=self.roe,
            lab_enabled=self.state.lab_enabled,
        )
        if turn.move in _TEACHING:
            self.state.attempts += 1
        self.state.turns += 1
        self.state.last_move = turn.move
        self.transcript.append(turn)
        return turn

    def check_in(self, topic: str = "the exercise") -> str:
        return self.identity.check_in(self.state.attempts, topic)

    # -------------------------------------------------------------------- lab
    def attach_roe(self, roe: RulesOfEngagement) -> None:
        """Attach an engagement. Attaching one does not enable the lab."""
        self.roe = roe

    def enable_lab(self, *, enabled: bool = True) -> bool:
        """The owner's switch. False by default, and only an explicit call sets it."""
        self.state.lab_enabled = bool(enabled)
        if not enabled:
            self.lab = None
        return self.state.lab_enabled

    @property
    def lab_enabled(self) -> bool:
        return self.state.lab_enabled

    def open_lab(self, *, confirmed: bool) -> LabSession:
        """Open the simulator only when enabled *and* an ROE exists."""
        if not self.state.lab_enabled:
            raise PermissionError(
                "the QAZ lab is disabled by default; the owner must enable it "
                "explicitly before any lab action"
            )
        if self.roe is None:
            raise PermissionError("no rules of engagement attached; the lab will not open")
        self.lab = LabSession.open(self.roe, confirmed=confirmed, student=self.state.student)
        return self.lab

    def lab_action(self, action: str, argument: str = "") -> LabResult:
        if self.lab is None:
            raise PermissionError("the lab is not open; enable it and attach an ROE first")
        return self.lab.run(action, argument)

    # -------------------------------------------------------------- curriculum
    def next_lesson(self) -> LessonRef | None:
        if self.curriculum is None:
            return None
        return self.curriculum.next_lesson()

    def track(self) -> Track | None:
        return self.curriculum.track if self.curriculum else None

    # --------------------------------------------------------------- teaching
    def teach(self, lesson: TeachingLesson) -> TeachingTurn:
        """Open an authored lesson and return its first turn (a worked example)."""
        self.teaching = TeachingSession(lesson)
        return self.teaching.begin()

    def answer(self, text: str) -> TeachingTurn:
        """Answer the current practice or check item; a worked example must advance."""
        if self.teaching is None:
            raise TeachingError("no lesson is open; call teach() first")
        return self.teaching.answer(text)

    # ---------------------------------------------------------------- evidence
    def status(self) -> Mapping[str, Any]:
        return {
            "student": self.state.student,
            "turns": self.state.turns,
            "attempts": self.state.attempts,
            "last_move": self.state.last_move.value if self.state.last_move else None,
            "lab_enabled": self.state.lab_enabled,
            "roe": self.roe.engagement_id if self.roe else None,
            "track": self.curriculum.track.track if self.curriculum else None,
            "track_steps": len(self.curriculum.track.steps) if self.curriculum else 0,
            "lesson": self.teaching.lesson.id if self.teaching else None,
        }


__all__ = [
    "CurriculumPort",
    "LessonIndex",
    "MemoryPort",
    "QazSession",
    "ScopedMemoryPort",
    "SessionState",
]
