import json
import tempfile
import unittest
from pathlib import Path

from qaz_persona.academy import (
    Academy,
    CurriculumError,
    LessonIndex,
    Track,
)


def _document() -> dict:
    return {
        "tracks": [
            {
                "id": "programming",
                "modules": [
                    {
                        "id": "PROG-L0-01",
                        "level": "L0",
                        "lessons": [
                            {
                                "id": "PROG-L0-01-01",
                                "title": "Everyday Algorithms",
                                "prereqs": [],
                                "deep": "qaz_academy/lessons/programming/PROG-L0-01-01.md",
                                "tags": ["algorithms"],
                            },
                            {
                                "id": "PROG-L0-01-02",
                                "title": "Pseudocode",
                                "prereqs": ["PROG-L0-01-01"],
                                "deep": "qaz_academy/lessons/programming/PROG-L0-01-02.md",
                                "tags": ["pseudocode"],
                            },
                        ],
                    }
                ],
            },
            {
                "id": "science",
                "modules": [
                    {
                        "id": "SCI-L0-01",
                        "level": "L0",
                        "lessons": [
                            {
                                "id": "SCI-L0-01-01",
                                "title": "Observe",
                                "prereqs": [],
                                "deep": "qaz_academy/lessons/science/SCI-L0-01-01.md",
                            }
                        ],
                    }
                ],
            },
        ]
    }


class TestAcademy(unittest.TestCase):
    def test_loads_tracks_and_lessons_from_the_document(self):
        academy = Academy.from_document(_document())
        self.assertEqual(academy.track_ids(), ("programming", "science"))
        self.assertEqual(len(academy.lessons), 3)
        lesson = academy.get("PROG-L0-01-02")
        self.assertEqual(lesson.prereqs, ("PROG-L0-01-01",))
        self.assertEqual(lesson.module, "PROG-L0-01")

    def test_ordering_puts_prerequisites_before_dependents(self):
        academy = Academy.from_document(_document())
        ordered = [item.id for item in academy.ordered("programming")]
        self.assertEqual(ordered, ["PROG-L0-01-01", "PROG-L0-01-02"])

    def test_dependents_and_missing_confidence(self):
        academy = Academy.from_document(_document())
        self.assertEqual(
            academy.dependents("PROG-L0-01-01", track="programming"), ("PROG-L0-01-02",)
        )
        with self.assertRaises(CurriculumError):
            academy.get("PROG-L9-99-99")

    def test_unknown_prerequisite_fails_closed(self):
        document = _document()
        document["tracks"][0]["modules"][0]["lessons"][1]["prereqs"] = ["PROG-L0-09-99"]
        academy = Academy.from_document(document)
        with self.assertRaises(CurriculumError) as caught:
            academy.personal_track()
        self.assertIn("PROG-L0-09-99", str(caught.exception))

    def test_a_prerequisite_cycle_fails_closed(self):
        document = _document()
        lessons = document["tracks"][0]["modules"][0]["lessons"]
        lessons[0]["prereqs"] = ["PROG-L0-01-02"]
        academy = Academy.from_document(document)
        with self.assertRaises(CurriculumError) as caught:
            academy.ordered("programming")
        self.assertIn("cycle", str(caught.exception))

    def test_unknown_completed_id_is_refused_not_ignored(self):
        academy = Academy.from_document(_document())
        with self.assertRaises(CurriculumError):
            academy.personal_track(completed=["PROG-L7-77-77"])

    def test_completed_prerequisites_are_skipped_and_named(self):
        academy = Academy.from_document(_document())
        track = academy.personal_track(completed=["PROG-L0-01-01"], limit=5)
        self.assertEqual([step.lesson.id for step in track.steps], ["PROG-L0-01-02"])
        self.assertEqual(track.steps[0].skipped_prereqs, ("PROG-L0-01-01",))
        self.assertEqual(track.evidence, "completed")

    def test_ingested_pack_is_availability_not_mastery(self):
        academy = Academy.from_document(_document())
        sources = ["file:qaz_academy/lessons/programming/PROG-L0-01-01.md"]
        self.assertEqual(academy.available(sources), ("PROG-L0-01-01",))
        track = academy.personal_track(completed=[])
        self.assertEqual(
            [step.lesson.id for step in track.steps],
            ["PROG-L0-01-01", "PROG-L0-01-02"],
            "an ingested pack must never remove a lesson from the track",
        )

    def test_available_does_not_match_parts_or_titles(self):
        academy = Academy.from_document(_document())
        self.assertEqual(
            academy.available(["file:qaz_academy/data/academy.json#part-0001-of-0029"]), ()
        )
        self.assertEqual(academy.available(["Everyday Algorithms"]), ())

    def test_file_and_document_loading_agree_and_bad_files_are_refused(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "academy.json"
            path.write_text(json.dumps(_document()), encoding="utf-8")
            from_file = Academy.from_path(path)
            self.assertEqual([item.id for item in from_file.ordered("programming")],
                             ["PROG-L0-01-01", "PROG-L0-01-02"])
            with self.assertRaises(CurriculumError):
                Academy.from_path(Path(tmp) / "missing.json")
            path.write_text("{not json", encoding="utf-8")
            with self.assertRaises(CurriculumError):
                Academy.from_path(path)

    def test_the_real_curriculum_walk_is_complete_and_ordered(self):
        root = Path(__file__).resolve().parents[3]
        path = root / "qaz_academy" / "data" / "academy.json"
        if not path.is_file():  # pragma: no cover - only outside the main checkout
            self.skipTest("the main checkout is not beside this repository")
        academy = Academy.from_path(path)
        lessons = academy.lessons_for("programming")
        self.assertEqual(len(lessons), 101)
        ordered = [item.id for item in academy.ordered("programming")]
        self.assertEqual(len(ordered), 101)
        position = {item: index for index, item in enumerate(ordered)}
        for lesson in lessons:
            for prereq in lesson.prereqs:
                self.assertLess(position[prereq], position[lesson.id], lesson.id)


def _chunk_records(text: str, chunk: int = 40) -> list[dict]:
    """The shape ingestion writes: part/parts plus exact character offsets."""
    pieces = [text[index:index + chunk] for index in range(0, len(text), chunk)]
    records = []
    cursor = 0
    for number, piece in enumerate(pieces, start=1):
        records.append(
            {
                "source": f"file:academy/data/academy.json#part-{number:04d}-of-{len(pieces):04d}",
                "content": piece,
                "metadata": {
                    "part": number,
                    "parts": len(pieces),
                    "char_start": cursor,
                    "char_end": cursor + len(piece),
                },
            }
        )
        cursor += len(piece)
    return records


class TestAcademyFromRecords(unittest.TestCase):
    def test_the_document_is_rebuilt_from_ingested_parts(self):
        text = json.dumps(_document())
        self.assertGreater(len(text), 40, "the fixture must span several parts")
        records = _chunk_records(text)
        academy = Academy.from_records(records)
        self.assertGreater(len(academy.tracks), 1)
        self.assertEqual([item.id for item in academy.ordered("programming")],
                         ["PROG-L0-01-01", "PROG-L0-01-02"])
        self.assertIn("ingested", academy.source)

    def test_ordering_of_parts_is_not_assumed_to_be_arrival_order(self):
        text = json.dumps(_document())
        records = _chunk_records(text)[::-1]
        academy = Academy.from_records(records)
        self.assertEqual(len(academy.lessons), 3)

    def test_a_missing_part_fails_closed(self):
        records = _chunk_records(json.dumps(_document()))
        with self.assertRaises(CurriculumError) as caught:
            Academy.from_records(records[1:])
        self.assertIn("incomplete", str(caught.exception))

    def test_a_gap_in_offsets_fails_closed(self):
        records = _chunk_records(json.dumps(_document()))
        records[-1]["metadata"]["char_start"] += 5
        with self.assertRaises(CurriculumError) as caught:
            Academy.from_records(records)
        self.assertIn("gap", str(caught.exception))

    def test_a_length_mismatch_fails_closed(self):
        records = _chunk_records(json.dumps(_document()))
        records[0]["metadata"]["char_end"] += 3
        with self.assertRaises(CurriculumError) as caught:
            Academy.from_records(records)
        self.assertIn("declares", str(caught.exception))

    def test_no_ingested_parts_is_a_clear_refusal(self):
        with self.assertRaises(CurriculumError):
            Academy.from_records([{"source": "file:academy/README.md", "content": "# x"}])

    def test_a_non_part_record_is_ignored(self):
        records = _chunk_records(json.dumps(_document()))
        records.append({"source": "file:academy/lessons/a.md", "content": "# a"})
        academy = Academy.from_records(records)
        self.assertEqual(len(academy.lessons), 3)


class TestLessonIndex(unittest.TestCase):
    def setUp(self):
        self.academy = Academy.from_document(_document())

    def test_next_lesson_is_the_first_step(self):
        index = LessonIndex.for_session(self.academy)
        ref = index.next_lesson()
        self.assertIsNotNone(ref)
        self.assertEqual(ref.lesson_id, "PROG-L0-01-01")
        self.assertEqual(ref.citation, "qaz_academy/lessons/programming/PROG-L0-01-01.md")

    def test_a_stored_span_becomes_char_offsets_in_the_citation(self):
        spans = {
            "qaz_academy/lessons/programming/PROG-L0-01-01.md": {
                "source": "file:qaz_academy/lessons/programming/PROG-L0-01-01.md#part-0007-of-0029",
                "char_start": 760386,
                "char_end": 760401,
                "part": 7,
                "parts": 29,
            }
        }
        index = LessonIndex.for_session(self.academy, spans=spans)
        ref = index.next_lesson()
        self.assertEqual(ref.citation, "qaz_academy/lessons/programming/PROG-L0-01-01.md#chars-760386-760401")
        self.assertEqual((ref.part, ref.parts), (7, 29))

    def test_no_span_means_no_invented_offsets(self):
        ref = LessonIndex.for_session(self.academy).next_lesson()
        self.assertNotIn("#chars-", ref.citation)
        self.assertIsNone(ref.char_start)

    def test_find_matches_id_tag_and_words_or_returns_none(self):
        index = LessonIndex.for_session(self.academy)
        self.assertEqual(index.find("PROG-L0-01-02").lesson_id, "PROG-L0-01-02")
        self.assertEqual(index.find("pseudocode").lesson_id, "PROG-L0-01-02")
        self.assertIsNone(index.find(""))
        self.assertIsNone(index.find("quantum chromodynamics"))

    def test_a_completed_track_starts_at_the_next_lesson(self):
        index = LessonIndex.for_session(self.academy, completed=["PROG-L0-01-01"])
        self.assertEqual(index.next_lesson().lesson_id, "PROG-L0-01-02")

    def test_a_fully_completed_track_has_no_next_lesson(self):
        index = LessonIndex.for_session(
            self.academy, completed=["PROG-L0-01-01", "PROG-L0-01-02"]
        )
        self.assertIsNone(index.next_lesson())
        self.assertIsInstance(index.track, Track)


if __name__ == "__main__":
    unittest.main()
