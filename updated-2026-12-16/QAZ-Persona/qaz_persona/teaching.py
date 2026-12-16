"""P07 — lesson delivery from an authored script, not from improvisation.

The tutor policy decides *how much* help a student gets. This module decides
*what* is taught, in what order, and what counts as a correct answer. The script
lives in QAZ Academy (``qaz_academy/data/teaching/<lesson>.json``) and is read by
path, exactly as the curriculum is read in :mod:`qaz_persona.academy`: the
persona repository never imports the academy, and the academy never imports the
persona. Neither repository is merged into the other.

The session is deterministic and fail-closed:

* a script must name a lesson, a track, a level and a citation, and carry at
  least one worked example, two practice items and one mastery check;
* every item that expects an answer carries at least one accepted answer;
* a wrong answer shows that item's hint and does not advance the session;
* a worked example is read, not answered — advancing is the only move.

Nothing here invents content. A missing or malformed script raises
:class:`TeachingError`, and the caller has no lesson to teach.
"""
from __future__ import annotations

import json
import re
from dataclasses import dataclass
from pathlib import Path
from typing import Any, Mapping

#: Relative to the workspace root, like ``academy.DEFAULT_ACADEMY_PATH``.
DEFAULT_TEACHING_DIR = Path("qaz_academy/data/teaching")
SCHEMA_VERSION = 1


class TeachingError(ValueError):
    """A teaching script cannot be loaded, or a turn is used out of order."""


def normalise_answer(text: str) -> str:
    """Case- and whitespace-tolerant, and blind to spaces around a fraction bar."""
    collapsed = " ".join(str(text).strip().casefold().split())
    return re.sub(r"\s*/\s*", "/", collapsed)


@dataclass(frozen=True)
class WorkedExample:
    prompt: str
    steps: tuple[str, ...]
    answer: str


@dataclass(frozen=True)
class PracticeItem:
    prompt: str
    answers: tuple[str, ...]
    hint: str = ""

    def accepts(self, text: str) -> bool:
        return normalise_answer(text) in {normalise_answer(item) for item in self.answers}


@dataclass(frozen=True)
class TeachingLesson:
    id: str
    title: str
    track: str
    level: str
    citation: str
    opening: str
    worked: tuple[WorkedExample, ...]
    practice: tuple[PracticeItem, ...]
    check: PracticeItem

    @classmethod
    def from_dict(cls, data: Mapping[str, Any]) -> "TeachingLesson":
        if int(data.get("schema", 0)) != SCHEMA_VERSION:
            raise TeachingError(f"unsupported teaching-script schema {data.get('schema')!r}")
        for key in ("id", "title", "track", "level", "citation", "opening"):
            if not str(data.get(key, "")).strip():
                raise TeachingError(f"teaching script has no {key}")

        worked: list[WorkedExample] = []
        for item in data.get("worked", []) or []:
            prompt = str(item.get("prompt", "")).strip()
            steps = tuple(
                str(step).strip() for step in item.get("steps", []) or [] if str(step).strip()
            )
            answer = str(item.get("answer", "")).strip()
            if not prompt or not steps or not answer:
                raise TeachingError("a worked example needs a prompt, steps and an answer")
            worked.append(WorkedExample(prompt, steps, answer))
        if not worked:
            raise TeachingError("a teaching script needs at least one worked example")

        practice = tuple(_practice(item, "practice") for item in data.get("practice", []) or [])
        if len(practice) < 2:
            raise TeachingError("a teaching script needs at least two practice items")
        check = _practice(data.get("check", {}) or {}, "check")
        if not check.hint:
            raise TeachingError("the mastery check needs a hint")

        return cls(
            id=str(data["id"]).strip(),
            title=str(data["title"]).strip(),
            track=str(data["track"]).strip(),
            level=str(data["level"]).strip(),
            citation=str(data["citation"]).strip(),
            opening=str(data["opening"]).strip(),
            worked=tuple(worked),
            practice=practice,
            check=check,
        )

    @classmethod
    def from_path(cls, path: str | Path) -> "TeachingLesson":
        source = Path(path)
        try:
            raw = json.loads(source.read_text(encoding="utf-8"))
        except FileNotFoundError as exc:
            raise TeachingError(f"teaching script not found: {source}") from exc
        except json.JSONDecodeError as exc:
            raise TeachingError(f"teaching script is not valid JSON ({source}): {exc}") from exc
        if not isinstance(raw, dict):
            raise TeachingError(f"teaching script root must be an object: {source}")
        return cls.from_dict(raw)


def _practice(data: Mapping[str, Any], label: str) -> PracticeItem:
    if not isinstance(data, Mapping):
        raise TeachingError(f"a {label} item must be an object")
    prompt = str(data.get("prompt", "")).strip()
    answers = tuple(
        str(answer).strip() for answer in data.get("answers", []) or [] if str(answer).strip()
    )
    if not prompt or not answers:
        raise TeachingError(f"a {label} item needs a prompt and at least one accepted answer")
    return PracticeItem(prompt, answers, str(data.get("hint", "")).strip())


def load_teaching_lesson(
    lesson_id: str, directory: str | Path = DEFAULT_TEACHING_DIR
) -> TeachingLesson:
    """Load ``<directory>/<lesson_id>.json``. Never falls back to nothing."""
    return TeachingLesson.from_path(Path(directory) / f"{lesson_id}.json")


@dataclass(frozen=True)
class TeachingTurn:
    """One thing the mentor says: a worked example, a prompt, or completion."""

    kind: str
    text: str
    citation: str
    prompt: str = ""
    hint: str = ""
    expects_answer: bool = False
    correct: bool | None = None
    done: bool = False


@dataclass
class TeachingSession:
    """A deterministic walk through one authored lesson."""

    lesson: TeachingLesson
    index: int = 0
    correct: int = 0
    wrong: int = 0
    done: bool = False

    def _steps(self) -> list[tuple[str, Any]]:
        steps: list[tuple[str, Any]] = [("worked", item) for item in self.lesson.worked]
        steps.extend(("practice", item) for item in self.lesson.practice)
        steps.append(("check", self.lesson.check))
        return steps

    def _turn(self, *, correct: bool | None = None, show_hint: bool = False, prefix: str = "") -> TeachingTurn:
        steps = self._steps()
        if self.done or self.index >= len(steps):
            return TeachingTurn(
                "done",
                prefix + "That is the whole lesson. Revise the worked examples, then bring one "
                "equivalent fraction you built yourself and check it by cross-multiplication.",
                self.lesson.citation,
                correct=correct,
                done=True,
            )
        kind, item = steps[self.index]
        if kind == "worked":
            body = (
                f"{self.lesson.opening}\n\n**Worked example: {item.prompt}**\n"
                + "\n".join(f"{number}. {step}" for number, step in enumerate(item.steps, 1))
                + f"\n\nAnswer: {item.answer}"
            )
            return TeachingTurn("worked", prefix + body, self.lesson.citation, prompt=item.prompt)
        text = prefix + item.prompt
        if show_hint and item.hint:
            text += f"\n\nHint: {item.hint}"
        return TeachingTurn(
            kind,
            text,
            self.lesson.citation,
            prompt=item.prompt,
            hint=item.hint,
            expects_answer=True,
            correct=correct,
        )

    def begin(self) -> TeachingTurn:
        self.index = 0
        self.correct = 0
        self.wrong = 0
        self.done = False
        return self._turn()

    def current(self) -> TeachingTurn:
        return self._turn()

    def advance(self) -> TeachingTurn:
        """Move past a worked example. Practice and check items wait for an answer."""
        if self.done:
            return self._turn()
        kind, _item = self._steps()[self.index]
        if kind != "worked":
            raise TeachingError("this step waits for an answer; use answer()")
        self.index += 1
        if self.index >= len(self._steps()):
            self.done = True
        return self._turn()

    def answer(self, text: str) -> TeachingTurn:
        if self.done:
            return self._turn()
        kind, item = self._steps()[self.index]
        if kind == "worked":
            raise TeachingError("a worked example is read, not answered; use advance()")
        if item.accepts(text):
            self.correct += 1
            self.index += 1
            if self.index >= len(self._steps()):
                self.done = True
            return self._turn(correct=True, prefix="Correct. ")
        self.wrong += 1
        return self._turn(correct=False, show_hint=True)

    def status(self) -> dict[str, Any]:
        return {
            "lesson": self.lesson.id,
            "step": self.index,
            "steps": len(self._steps()),
            "correct": self.correct,
            "wrong": self.wrong,
            "done": self.done,
        }


__all__ = [
    "DEFAULT_TEACHING_DIR",
    "PracticeItem",
    "TeachingError",
    "TeachingLesson",
    "TeachingSession",
    "TeachingTurn",
    "WorkedExample",
    "load_teaching_lesson",
    "normalise_answer",
]
