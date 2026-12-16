"""P05 — the prerequisite graph and the personal track, built from QAZ's own data.

The academy's structure is not re-typed here. It is read from the curriculum
document that generates the site (``qaz_academy/data/academy.json``: four tracks,
ninety-three programming lessons, every lesson carrying its ``prereqs``). The
persona repo therefore holds no second copy of the curriculum; this module is a
loader, a graph and a walker.

Two rules make the output honest.

* **Fail closed.** A prerequisite that names a lesson the document does not
  define is an error, not something to skip. So is a cycle. The walker refuses
  to emit a track it cannot justify, and says which id it could not resolve.
* **Evidence, not vibes.** A prerequisite counts as met only when the caller
  proves it with an explicit completed id. An ingested lesson pack is *not*
  proof of anything: :meth:`Academy.available` answers only "is this pack in the
  record set", and :meth:`Academy.personal_track` is the only method that
  shortens a track. The generator does not infer mastery from a conversation or
  from a stored file, and an empty evidence set means nothing is met.
"""
from __future__ import annotations

import json
from dataclasses import dataclass, field
from pathlib import Path
from typing import Any, Iterable, Mapping

from .tutor import LessonRef

#: Where the curriculum generator writes the structure. Relative on purpose:
#: a caller with a checkout elsewhere passes an explicit path.
DEFAULT_ACADEMY_PATH = Path("qaz_academy/data/academy.json")

#: The walking scope's product is the programming course, so that is the only
#: track this generator claims to order by default. Passing another track id is
#: allowed; inventing one is not.
DEFAULT_TRACK = "programming"


class CurriculumError(ValueError):
    """The curriculum document cannot justify a track, so none is emitted."""


@dataclass(frozen=True)
class Lesson:
    id: str
    title: str
    track: str
    module: str
    level: str
    prereqs: tuple[str, ...] = ()
    minutes: int = 0
    focus: str = ""
    task: str = ""
    evidence: str = ""
    deep: str = ""
    tags: tuple[str, ...] = ()

    @property
    def path(self) -> str:
        """The pack path a record set can prove, without a leading ``./``."""
        return self.deep.lstrip("./")


@dataclass(frozen=True)
class TrackStep:
    order: int
    lesson: Lesson
    prereqs: tuple[str, ...]
    skipped_prereqs: tuple[str, ...] = ()

    def to_dict(self) -> dict[str, Any]:
        return {
            "order": self.order,
            "lesson_id": self.lesson.id,
            "title": self.lesson.title,
            "module": self.lesson.module,
            "level": self.lesson.level,
            "path": self.lesson.path,
            "prereqs": list(self.prereqs),
            "skipped_prereqs": list(self.skipped_prereqs),
        }


@dataclass(frozen=True)
class Track:
    track: str
    steps: tuple[TrackStep, ...]
    satisfied: tuple[str, ...] = ()
    evidence: str = "none"

    def to_dict(self) -> dict[str, Any]:
        return {
            "track": self.track,
            "evidence": self.evidence,
            "satisfied": list(self.satisfied),
            "step_count": len(self.steps),
            "steps": [step.to_dict() for step in self.steps],
        }


@dataclass(frozen=True)
class Academy:
    """One parsed curriculum document. Immutable, so a track cannot mutate it."""

    tracks: Mapping[str, tuple[str, ...]]
    lessons: Mapping[str, Lesson]
    order: tuple[str, ...]
    source: str = ""

    @classmethod
    def from_path(cls, path: str | Path = DEFAULT_ACADEMY_PATH) -> "Academy":
        resolved = Path(path)
        if not resolved.is_file():
            raise CurriculumError(f"curriculum document not found: {resolved}")
        try:
            document = json.loads(resolved.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError) as exc:
            raise CurriculumError(f"curriculum document is not readable JSON: {exc}") from exc
        return cls.from_document(document, source=str(resolved))

    @classmethod
    def from_records(
        cls,
        records: Iterable[Mapping[str, Any]],
        *,
        suffix: str = "data/academy.json",
    ) -> "Academy":
        """Rebuild the curriculum from the codex's own chunked record set.

        The generated document is 3.4 MB, so ingestion stores it as parts, each
        carrying ``part``/``parts`` and its exact ``char_start``/``char_end``.
        This reads those parts back and refuses anything short of the whole
        document: a missing part, a duplicate, or a gap in the offsets is an
        error, because a track derived from half a curriculum would be a quiet
        lie. Nothing here reads the file on disk.
        """
        chunks: list[tuple[int, int, int, int, str, str]] = []
        for record in records:
            source = str(record.get("source", ""))
            if "#part-" not in source or not source.split(":", 1)[-1].split("#", 1)[0].endswith(suffix):
                continue
            meta = record.get("metadata", {}) or {}
            if not isinstance(meta, Mapping):
                continue
            try:
                part = int(meta.get("part"))
                parts = int(meta.get("parts"))
                start = int(meta.get("char_start"))
                end = int(meta.get("char_end"))
            except (TypeError, ValueError):
                continue
            chunks.append((part, parts, start, end, source, str(record.get("content", ""))))
        if not chunks:
            raise CurriculumError(
                f"no ingested {suffix} parts in the record set; ingest the academy first"
            )
        chunks.sort(key=lambda item: item[0])
        expected = chunks[0][1]
        numbers = [item[0] for item in chunks]
        if numbers != list(range(1, expected + 1)):
            raise CurriculumError(
                f"{suffix} is incomplete: expected parts 1..{expected}, "
                f"found {numbers}"
            )
        cursor = 0
        text_parts: list[str] = []
        for _part, _parts, start, end, source, content in chunks:
            if start != cursor:
                raise CurriculumError(
                    f"{suffix} has a gap at {source}: part starts at {start}, expected {cursor}"
                )
            if end - start != len(content):
                raise CurriculumError(
                    f"{suffix} part {source} stores {len(content)} characters "
                    f"but declares {end - start}"
                )
            text_parts.append(content)
            cursor = end
        try:
            document = json.loads("".join(text_parts))
        except json.JSONDecodeError as exc:
            raise CurriculumError(
                f"the reassembled {suffix} is not valid JSON: {exc}"
            ) from exc
        return cls.from_document(document, source=f"ingested:{suffix}")

    @classmethod
    def from_document(cls, document: Mapping[str, Any], *, source: str = "") -> "Academy":
        raw_tracks = document.get("tracks")
        if not isinstance(raw_tracks, list) or not raw_tracks:
            raise CurriculumError("curriculum document has no tracks")
        tracks: dict[str, tuple[str, ...]] = {}
        lessons: dict[str, Lesson] = {}
        order: list[str] = []
        for track in raw_tracks:
            track_id = str(track.get("id", "")).strip()
            if not track_id:
                raise CurriculumError("a track has no id")
            if track_id in tracks:
                raise CurriculumError(f"track {track_id!r} is defined twice")
            ids: list[str] = []
            for module in track.get("modules", []) or []:
                module_id = str(module.get("id", "")).strip()
                level = str(module.get("level", "")).strip()
                for lesson in module.get("lessons", []) or []:
                    lesson_id = str(lesson.get("id", "")).strip()
                    if not lesson_id:
                        raise CurriculumError(f"a lesson in {module_id or track_id} has no id")
                    if lesson_id in lessons:
                        raise CurriculumError(f"lesson {lesson_id!r} is defined twice")
                    prereqs = lesson.get("prereqs", []) or []
                    if not isinstance(prereqs, list):
                        raise CurriculumError(f"lesson {lesson_id!r} has malformed prereqs")
                    lessons[lesson_id] = Lesson(
                        id=lesson_id,
                        title=str(lesson.get("title", "")).strip(),
                        track=track_id,
                        module=module_id,
                        level=level,
                        prereqs=tuple(str(item).strip() for item in prereqs),
                        minutes=int(lesson.get("minutes", 0) or 0),
                        focus=str(lesson.get("focus", "")).strip(),
                        task=str(lesson.get("task", "")).strip(),
                        evidence=str(lesson.get("evidence", "")).strip(),
                        deep=str(lesson.get("deep", "")).strip(),
                        tags=tuple(str(item) for item in lesson.get("tags", []) or []),
                    )
                    ids.append(lesson_id)
                    order.append(lesson_id)
            tracks[track_id] = tuple(ids)
        if not lessons:
            raise CurriculumError("curriculum document defines no lessons")
        return cls(tracks=tracks, lessons=lessons, order=tuple(order), source=source)

    # ------------------------------------------------------------ inspection
    def track_ids(self) -> tuple[str, ...]:
        return tuple(self.tracks)

    def lessons_for(self, track: str) -> tuple[Lesson, ...]:
        if track not in self.tracks:
            raise CurriculumError(
                f"unknown track {track!r}; the document defines {', '.join(self.tracks)}"
            )
        return tuple(self.lessons[lesson_id] for lesson_id in self.tracks[track])

    def get(self, lesson_id: str) -> Lesson:
        try:
            return self.lessons[lesson_id]
        except KeyError as exc:
            raise CurriculumError(f"lesson {lesson_id!r} is not in the curriculum") from exc

    def dependents(self, lesson_id: str, *, track: str | None = None) -> tuple[str, ...]:
        """Lessons that name ``lesson_id`` as a prerequisite, in document order."""
        self.get(lesson_id)
        return tuple(
            item.id
            for item in (self.lessons_for(track) if track else self.lessons.values())
            if lesson_id in item.prereqs
        )

    def unmet(self, lesson_id: str) -> tuple[str, ...]:
        return self.get(lesson_id).prereqs

    def _require_known_prereqs(self, track: str) -> None:
        missing = sorted(
            {
                prereq
                for item in self.lessons_for(track)
                for prereq in item.prereqs
                if prereq not in self.lessons
            }
        )
        if missing:
            raise CurriculumError(
                "prerequisite(s) not defined by the curriculum document: " + ", ".join(missing)
            )

    def ordered(self, track: str = DEFAULT_TRACK) -> tuple[Lesson, ...]:
        """Prerequisites first, then document order. Refuses an unsatisfiable graph."""
        self._require_known_prereqs(track)
        place = {lesson_id: index for index, lesson_id in enumerate(self.tracks[track])}
        state: dict[str, int] = {}
        emitted: list[Lesson] = []

        def visit(lesson_id: str, chain: tuple[str, ...]) -> None:
            mark = state.get(lesson_id, 0)
            if mark == 2:
                return
            if mark == 1:
                cycle = " -> ".join((*chain, lesson_id))
                raise CurriculumError(f"prerequisite cycle: {cycle}")
            state[lesson_id] = 1
            for prereq in sorted(self.lessons[lesson_id].prereqs, key=lambda item: place[item]):
                visit(prereq, (*chain, lesson_id))
            state[lesson_id] = 2
            emitted.append(self.lessons[lesson_id])

        for lesson_id in self.tracks[track]:
            visit(lesson_id, ())
        return tuple(emitted)

    # -------------------------------------------------------------- evidence
    def available(self, sources: Iterable[str]) -> tuple[str, ...]:
        """Lesson ids whose pack is present in the ingested record set.

        This answers *can I cite it*, never *has the student done it*. An
        ingested lesson pack proves the material exists; it says nothing about
        mastery. Conflating the two would empty the track on the first ingest,
        which is exactly the mistake this docstring exists to prevent.

        A source is the label the codex stored for a file, for example
        ``file:qaz_academy/lessons/programming/PROG-L0-01-01.md``. Nothing is
        matched by title or topic word.
        """
        labels = {str(source).strip() for source in sources if str(source).strip()}
        found: set[str] = set()
        for lesson in self.lessons.values():
            path = lesson.path
            if not path:
                continue
            if any(
                label == path or label.endswith("/" + path) or label.endswith(":" + path)
                for label in labels
            ):
                found.add(lesson.id)
        return tuple(item for item in self.order if item in found)

    def personal_track(
        self,
        *,
        track: str = DEFAULT_TRACK,
        completed: Iterable[str] = (),
        limit: int | None = None,
    ) -> Track:
        """An ordered track that skips prerequisites the caller has proved met.

        ``completed`` is the only source of proof, and it is the caller's
        explicit list. It is validated: an id outside the curriculum is a caller
        bug and is refused rather than ignored. An unproven prerequisite is kept
        as a step, never assumed.
        """
        if limit is not None and limit < 1:
            raise CurriculumError("limit must be at least 1")
        proven = {str(item).strip() for item in completed if str(item).strip()}
        unknown = sorted(proven - set(self.lessons))
        if unknown:
            raise CurriculumError("completed lesson id(s) not in the curriculum: " + ", ".join(unknown))

        ordered = self.ordered(track)
        steps: list[TrackStep] = []
        for lesson in ordered:
            if lesson.id in proven:
                continue
            steps.append(
                TrackStep(
                    order=len(steps) + 1,
                    lesson=lesson,
                    prereqs=lesson.prereqs,
                    skipped_prereqs=tuple(item for item in lesson.prereqs if item in proven),
                )
            )
            if limit is not None and len(steps) >= limit:
                break
        evidence = "completed" if proven else "none"
        return Track(
            track=track,
            steps=tuple(steps),
            satisfied=tuple(item for item in self.order if item in proven),
            evidence=evidence,
        )


@dataclass
class LessonIndex:
    """``CurriculumPort`` over a derived track, so a turn cites the next lesson.

    The citation is the lesson id plus its pack path and the character span the
    codex stored for that pack when it is known. Nothing is invented: a topic
    with no match returns ``None`` and the tutor's turn carries no citation.
    """

    academy: Academy
    track: Track
    spans: Mapping[str, Mapping[str, Any]] = field(default_factory=dict)

    @classmethod
    def for_session(
        cls,
        academy: Academy,
        *,
        track: str = DEFAULT_TRACK,
        completed: Iterable[str] = (),
        sources: Iterable[str] = (),
        spans: Mapping[str, Mapping[str, Any]] | None = None,
        limit: int | None = None,
    ) -> "LessonIndex":
        """Index the whole derived track; ``sources`` only decides what is citable.

        ``sources`` is passed to :meth:`Academy.available`; it never advances the
        track. A track is only shortened by ``completed``.
        """
        derived = academy.personal_track(track=track, completed=completed, limit=limit)
        return cls(academy=academy, track=derived, spans=dict(spans or {}))

    def next_lesson(self) -> LessonRef | None:
        if not self.track.steps:
            return None
        return self.ref_for(self.track.steps[0].lesson)

    def ref_for(self, lesson: Lesson) -> LessonRef:
        span = self.spans.get(lesson.path, {})
        citation = lesson.path
        char_start = span.get("char_start")
        char_end = span.get("char_end")
        if isinstance(char_start, int) and isinstance(char_end, int):
            citation = f"{lesson.path}#chars-{char_start}-{char_end}"
        return LessonRef(
            lesson_id=lesson.id,
            title=lesson.title,
            citation=citation,
            track=lesson.track,
            source=str(span.get("source", "")),
            char_start=char_start if isinstance(char_start, int) else None,
            char_end=char_end if isinstance(char_end, int) else None,
            part=span.get("part") if isinstance(span.get("part"), int) else None,
            parts=span.get("parts") if isinstance(span.get("parts"), int) else None,
        )

    def find(self, topic: str) -> LessonRef | None:
        """Match a lesson already on this student's track by id, tag or words."""
        needle = " ".join(topic.split()).casefold().strip()
        if not needle:
            return None
        candidates = [step.lesson for step in self.track.steps] or list(self.academy.lessons.values())
        for lesson in candidates:
            if lesson.id.casefold() == needle:
                return self.ref_for(lesson)
        for lesson in candidates:
            haystack = " ".join((lesson.title, " ".join(lesson.tags))).casefold()
            if needle in haystack:
                return self.ref_for(lesson)
        words = {word for word in needle.replace("-", " ").split() if len(word) > 3}
        if not words:
            return None
        for lesson in candidates:
            haystack = " ".join((lesson.title, lesson.focus, " ".join(lesson.tags))).casefold()
            if words & set(haystack.replace("-", " ").split()):
                return self.ref_for(lesson)
        return None
