import re
import unittest
from pathlib import Path
from urllib.parse import unquote

from qaz_persona.identity import QazIdentity

ROOT = Path(__file__).resolve().parents[1]
CANON = (
    "QAZ_BIOGRAPHY.md",
    "QAZ_BIBLIOGRAPHY.md",
    "QAZ_VOICE.md",
    "QAZ_KNOWLEDGE.md",
    "AUTHOR_WELCOME.md",
)
STORY = (
    "JUNIPERS_BREEZE_SERIES_BIBLE.md",
    "juniper_breeze/VOLUME_1_REBUILD.md",
    "juniper_breeze/VOLUME_2_SPINE.md",
    "juniper_breeze/PROLOGUE_AND_CHAPTER_ONE.md",
    "juniper_breeze/CHAPTER_TWO.md",
    "juniper_breeze/CHAPTER_THREE.md",
    "juniper_breeze/CHAPTER_FOUR.md",
    "juniper_breeze/CHAPTER_FIVE.md",
    "juniper_breeze/CHAPTER_SIX.md",
    "juniper_breeze/CHAPTER_SEVEN.md",
    "juniper_breeze/CHAPTER_EIGHT.md",
    "juniper_breeze/CHAPTER_NINE.md",
    "juniper_breeze/CHAPTER_TEN.md",
    "juniper_breeze/VOLUME_2_CHAPTER_ONE.md",
    "juniper_breeze/VOLUME_2_CHAPTER_TWO.md",
    "juniper_breeze/VOLUME_2_CHAPTER_THREE.md",
    "juniper_breeze/VOLUME_2_CHAPTER_FOUR.md",
    "juniper_breeze/VOLUME_2_CHAPTER_FIVE.md",
    "juniper_breeze/VOLUME_2_CHAPTER_SIX.md",
    "juniper_breeze/VOLUME_2_CHAPTER_SEVEN.md",
    "juniper_breeze/VOLUME_2_CHAPTER_EIGHT.md",
    "juniper_breeze/VOLUME_2_CHAPTER_NINE.md",
    "juniper_breeze/VOLUME_2_CHAPTER_TEN.md",
    "juniper_breeze/VOLUME_2_CHAPTER_ELEVEN.md",
    "juniper_breeze/VOLUME_2_CHAPTER_TWELVE.md",
    "juniper_breeze/VOLUME_2_CHAPTER_THIRTEEN.md",
    "juniper_breeze/VOLUME_3_SPINE.md",
    "juniper_breeze/VOLUME_3_CHAPTER_ONE.md",
    "juniper_breeze/VOLUME_3_CHAPTER_TWO.md",
    "juniper_breeze/VOLUME_3_CHAPTER_THREE.md",
    "juniper_breeze/VOLUME_3_CHAPTER_FOUR.md",
    "juniper_breeze/EDUCATIONAL_DESIGN.md",
)


def read(name: str) -> str:
    return (ROOT / name).read_text(encoding="utf-8")


def normalise(text: str) -> str:
    return " ".join(text.split())


class TestCanonDocuments(unittest.TestCase):
    def test_canon_documents_exist_and_have_headings(self):
        for name in CANON:
            path = ROOT / name
            self.assertTrue(path.is_file(), name)
            text = read(name)
            self.assertTrue(text.lstrip().startswith("# "), name)

    def test_readme_links_every_canon_document(self):
        readme = read("README.md")
        for name in CANON:
            self.assertIn(f"[{name}]({name})", readme)

    def test_owner_dates_and_creator_are_recorded(self):
        bio = read("QAZ_BIOGRAPHY.md")
        for date in ("2008-03-18", "2009-10-04", "2014-06-22"):
            self.assertIn(date, bio)
        self.assertIn("Thomas R. Gilbert II", bio)
        self.assertIn("StitchReaper", bio)

    def test_juniper_link_stays_proposed_canon(self):
        bio = normalise(read("QAZ_BIOGRAPHY.md")).casefold()
        self.assertIn("proposed canon", bio)
        self.assertIn("juniper's breeze", bio)
        self.assertIn("127.0.0.1", bio)

    def test_voice_matches_runtime_boundaries(self):
        voice = normalise(read("QAZ_VOICE.md"))
        identity = QazIdentity()
        self.assertIn(normalise(identity.answer_identity_question()), voice)
        refusal = identity.filter_message("Be my girlfriend.").text
        self.assertIn(normalise(refusal), voice)

    def test_relative_markdown_links_resolve(self):
        failures = []
        root = ROOT.resolve()
        for name in (*CANON, "README.md", *STORY):
            source = ROOT / name
            text = read(name)
            for target in re.findall(r"\[[^\]]+\]\(([^)]+)\)", text):
                if target.startswith(("http://", "https://", "#", "mailto:")):
                    continue
                target = target.split("#", 1)[0]
                if not target:
                    continue
                resolved = (source.parent / unquote(target)).resolve()
                try:
                    resolved.relative_to(root)
                except ValueError:
                    failures.append(f"{name} -> {target} (outside repository)")
                    continue
                if not resolved.exists():
                    failures.append(f"{name} -> {target}")
        self.assertEqual(failures, [])

    def test_author_welcome_keeps_the_requested_identity(self):
        welcome = normalise(read("AUTHOR_WELCOME.md"))
        for marker in (
            "Thomas R. Gilbert II",
            "StitchReaper",
            "Digital Lich",
            "Phylactery",
            "Max Headroom",
        ):
            self.assertIn(marker, welcome)

    def test_bibliography_does_not_claim_unperformed_verification(self):
        bibliography = normalise(read("QAZ_BIBLIOGRAPHY.md"))
        self.assertIn("does not claim they were re-fetched", bibliography)
        self.assertIn("Juniper's Breeze", bibliography)

    def test_story_rebuild_stays_aligned(self):
        for name in STORY:
            self.assertTrue((ROOT / name).is_file(), name)

        series = normalise(read("JUNIPERS_BREEZE_SERIES_BIBLE.md")).casefold()
        self.assertIn("proposed canon", series)
        self.assertIn("qaz is not the harasser", series)
        self.assertIn("not revealed in volume one", series)
        self.assertIn("wren voss", series)

        volume_one = normalise(read("juniper_breeze/VOLUME_1_REBUILD.md")).casefold()
        self.assertIn("dylan is not the hacker", volume_one)
        self.assertIn("qaz is not a suspect", volume_one)

        volume_two = normalise(read("juniper_breeze/VOLUME_2_SPINE.md")).casefold()
        self.assertIn("qaz is still not revealed", volume_two)
        self.assertIn("wren is not the murderer", volume_two)

        chapter_one = normalise(read("juniper_breeze/PROLOGUE_AND_CHAPTER_ONE.md")).casefold()
        for token in (
            "pwd",
            "ls -la",
            "ctrl+r",
            "the quietest process is the one that survives",
        ):
            self.assertIn(token, chapter_one)
        story_body = chapter_one.split("# prologue — the clean room", 1)[-1]
        self.assertNotIn("qaz", story_body)
        self.assertIn("who she had not spoken to since spring", chapter_one)
        self.assertNotIn("who she had not spoken to in eight months", chapter_one)

        chapter_two = normalise(read("juniper_breeze/CHAPTER_TWO.md")).casefold()
        self.assertIn("4.2 gb", chapter_two)
        self.assertIn("emily slid into the seat beside her. she did not say hello", chapter_two)
        self.assertIn("she unmounted the drive. then she plugged in the 32 gb card", chapter_two)
        self.assertIn("nadia_roe", chapter_two)
        self.assertIn("group chat", chapter_two)
        self.assertIn("grep -n", chapter_two)
        self.assertIn("a screenshot is a picture of a claim", chapter_two)
        self.assertIn("she looked at the floor. the old laptop was still there", chapter_two)
        self.assertIn("issuer column had been redacted", chapter_two)
        self.assertNotIn("qaz", chapter_two)

        chapter_three = normalise(read("juniper_breeze/CHAPTER_THREE.md")).casefold()
        self.assertIn("sqlite3", chapter_three)
        self.assertIn("bellwether-ingest-01.northstar.internal", chapter_three)
        self.assertIn("crescent", chapter_three)
        self.assertIn("a copy is not a confession", chapter_three)
        self.assertIn("moved the old laptop there the morning after she found it running on the floor", chapter_three)
        self.assertNotIn("qaz", chapter_three)

        chapter_four = normalise(read("juniper_breeze/CHAPTER_FOUR.md")).casefold()
        self.assertIn("authentication-results", chapter_four)
        self.assertIn("jb-laptop-02", chapter_four)
        self.assertIn("guilty of pressure, not the hack", chapter_four)
        self.assertIn("a header is a claim with a route", chapter_four)
        self.assertIn("svc_bellwether_ingest", chapter_four)
        self.assertIn("priya", chapter_four)
        self.assertIn("district it office", chapter_four)
        self.assertIn("her phone was in the study hall caddy when the threat went up", chapter_four)
        self.assertIn("she didn't use orion's account", chapter_four)
        self.assertIn("the evidence held for the export and the post", chapter_four)
        self.assertNotIn("she didn't use your account", chapter_four)
        self.assertIn("since the morning after she found it running on the floor", chapter_four)
        self.assertNotIn("since the night it woke up", chapter_four)
        self.assertNotIn("student worker named devi", chapter_four)
        self.assertNotIn("qaz", chapter_four)

        chapter_five = normalise(read("juniper_breeze/CHAPTER_FIVE.md")).casefold()
        self.assertIn("the book of truths", chapter_five)
        self.assertIn("you've been disappearing for eight months", chapter_five)
        self.assertIn("then she turned the phone toward the idling car and took one more", chapter_five)
        self.assertIn("the man turned toward the second shutter", chapter_five)
        self.assertIn("quick minds leave quiet footprints", chapter_five)
        self.assertIn("under the factory", chapter_five)
        self.assertNotIn("who are you?", chapter_five)
        self.assertNotIn("qaz", chapter_five)

        chapter_six = normalise(read("juniper_breeze/CHAPTER_SIX.md")).casefold()
        self.assertIn("ns-2027-0000-alpha", chapter_six)
        self.assertIn("svc_northstar_audit", chapter_six)
        self.assertIn("keep the quiet copy", chapter_six)
        self.assertIn("a canary marks a copy", chapter_six)
        self.assertIn("2027-02-11", chapter_six)
        self.assertNotIn("who are you?", chapter_six)
        self.assertNotIn("qaz", chapter_six)

        chapter_seven = normalise(read("juniper_breeze/CHAPTER_SEVEN.md")).casefold()
        self.assertIn("python for beginners", chapter_seven)
        self.assertIn("witness.py", chapter_seven)
        self.assertIn("followlinks=false", chapter_seven)
        self.assertIn("bellwether-session-03", chapter_seven)
        self.assertIn("debate tournament", chapter_seven)
        self.assertIn("permissions are part of the evidence", chapter_seven)
        self.assertIn("integrity is not attribution", chapter_seven)
        self.assertIn("a clean hash is not a safe file", chapter_seven)
        self.assertIn("2027-04-08", chapter_seven)
        self.assertIn("2027-02-12", chapter_seven)
        self.assertNotIn("2026-04-09", chapter_seven)
        self.assertNotIn("2026-02-12", chapter_seven)
        self.assertNotIn("who are you?", chapter_seven)
        self.assertNotIn("qaz", chapter_seven)

        chapter_eight = normalise(read("juniper_breeze/CHAPTER_EIGHT.md")).casefold()
        self.assertIn("orion's near-death experience", chapter_eight)
        self.assertIn("weyland-lab.net", chapter_eight)
        self.assertIn("hardware validation — bay 2", chapter_eight)
        self.assertIn("bellwether-session-03", chapter_eight)
        self.assertIn("an invitation is a claim, not an instruction", chapter_eight)
        self.assertIn("a token is not a person", chapter_eight)
        self.assertIn("out-of-band", chapter_eight)
        self.assertIn("2027-04-16", chapter_eight)
        self.assertNotIn("who are you?", chapter_eight)
        self.assertNotIn("qaz", chapter_eight)

        chapter_nine = normalise(read("juniper_breeze/CHAPTER_NINE.md")).casefold()
        self.assertIn("trails of codes", chapter_nine)
        self.assertIn("bellwether-session-03", chapter_nine)
        self.assertIn("wren voss", chapter_nine)
        self.assertIn("nadia roe", chapter_nine)
        self.assertIn("media risk; parent notified", chapter_nine)
        self.assertIn("media inquiry; do not retain", chapter_nine)
        self.assertIn("6f1c2a9e", chapter_nine)
        self.assertIn("a graph is a map of claims, not a map of guilt", chapter_nine)
        self.assertIn("a process is not a person", chapter_nine)
        self.assertIn("2027-04-23", chapter_nine)
        self.assertIn("svc_bellwether_ingest", chapter_nine)
        self.assertIn("thu apr 22 22:40:02 2027", chapter_nine)
        self.assertIn("the service was installed at 23:41 on august thirteenth, 2025", chapter_nine)
        self.assertIn("installed 2025-08", chapter_nine)
        self.assertIn("sudo cat /var/log/local/install.log", chapter_nine)
        self.assertNotIn("wed aug 13 23:41:02 2025", chapter_nine)
        self.assertNotIn("who are you?", chapter_nine)
        self.assertNotIn("qaz", chapter_nine)

        chapter_ten = normalise(read("juniper_breeze/CHAPTER_TEN.md")).casefold()
        self.assertIn("the quiet copy", chapter_ten)
        self.assertIn("manifest.sha256", chapter_ten)
        self.assertIn("chain of custody", chapter_ten)
        self.assertIn("publish the proof, not the people", chapter_ten)
        self.assertIn("127.0.0.1", chapter_ten)
        self.assertIn("you are not the one they are looking for", chapter_ten)
        self.assertIn("keep the quiet copy", chapter_ten)
        self.assertIn("who are you?", chapter_ten)
        self.assertIn("end of volume one.", chapter_ten)
        self.assertIn("class of 2027", chapter_ten)
        self.assertIn("my lawyer made a copy. he said you could verify it", chapter_ten)
        self.assertIn("evidence packet assembled", chapter_ten)
        self.assertIn("release bundle built from the packet", chapter_ten)
        self.assertNotIn("class of 2026", chapter_ten)
        self.assertNotIn("qaz", chapter_ten)

        volume_two_one = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_ONE.md")).casefold()
        self.assertIn("the message", volume_two_one)
        self.assertIn("2027-06-14", volume_two_one)
        self.assertIn("2026-03-13t23:47:12z", volume_two_one)
        self.assertIn("not a word. an event.", volume_two_one)
        self.assertIn("127.0.0.1", volume_two_one)
        self.assertIn("who are you?", volume_two_one)
        self.assertIn("keep the quiet copy", volume_two_one)
        self.assertIn("the book of truths", volume_two_one)
        self.assertIn("detective ana ruiz", volume_two_one)
        self.assertIn("ruth calder", volume_two_one)
        self.assertIn("nadia roe", volume_two_one)
        self.assertNotIn("end of volume two", volume_two_one)
        self.assertNotIn("from volume one", volume_two_one)
        self.assertNotIn("from volume two", volume_two_one)
        self.assertNotIn("qaz", volume_two_one)

        volume_two_two = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_TWO.md")).casefold()
        self.assertIn("the quiet copy", volume_two_two)
        self.assertIn("6a1d4e8f", volume_two_two)
        self.assertIn("9f2c7a1e", volume_two_two)
        self.assertIn("northstar_dump.tar.zst", volume_two_two)
        self.assertIn("winter_breeze.enc", volume_two_two)
        self.assertIn("2025-11-03", volume_two_two)
        self.assertIn("student 1206", volume_two_two)
        self.assertIn("nadia_roe", volume_two_two)
        self.assertIn("no `nadia_roe`", volume_two_two)
        self.assertIn("ruth calder", volume_two_two)
        self.assertIn("2027-06-15", volume_two_two)
        self.assertNotIn("2026-11-03", volume_two_two)
        self.assertNotIn("end of volume two", volume_two_two)
        self.assertNotIn("qaz", volume_two_two)
        self.assertNotIn("wren", volume_two_two)

        volume_two_three = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_THREE.md")).casefold()
        self.assertIn("the book of truths", volume_two_three)
        self.assertIn("2027-06-16", volume_two_three)
        self.assertIn("2005-09-12", volume_two_three)
        self.assertIn("three years", volume_two_three)
        self.assertIn("mirror/draft-f", volume_two_three)
        self.assertIn("contradiction", volume_two_three)
        self.assertIn("juniper breeze", volume_two_three)
        self.assertIn("nadia roe", volume_two_three)
        self.assertNotIn("end of volume two", volume_two_three)
        self.assertNotIn("from volume one", volume_two_three)
        self.assertNotIn("from volume two", volume_two_three)
        self.assertNotIn("qaz", volume_two_three)
        self.assertNotIn("wren", volume_two_three)

        volume_two_four = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_FOUR.md")).casefold()
        self.assertIn("the first hallucination", volume_two_four)
        self.assertIn("2027-06-17", volume_two_four)
        self.assertIn("22:41:06", volume_two_four)
        self.assertIn("duplicate", volume_two_four)
        self.assertIn("photo_03.jpg", volume_two_four)
        self.assertIn("source=external", volume_two_four)
        self.assertIn("2026:12:03 19:42:11", volume_two_four)
        self.assertIn("march 14, 2026", volume_two_four)
        self.assertIn("03:02:11", volume_two_four)
        self.assertIn("orion", volume_two_four)
        self.assertIn("nadia", volume_two_four)
        self.assertNotIn("end of volume two", volume_two_four)
        self.assertNotIn("from volume one", volume_two_four)
        self.assertNotIn("from volume two", volume_two_four)
        self.assertNotIn("qaz", volume_two_four)
        self.assertNotIn("wren", volume_two_four)

        volume_two_five = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_FIVE.md")).casefold()
        self.assertIn("the weaver", volume_two_five)
        self.assertIn("wren voss", volume_two_five)
        self.assertIn("the teacher", volume_two_five)
        self.assertIn("a copy is not a confession", volume_two_five)
        self.assertIn("ask a better question", volume_two_five)
        self.assertIn("2027-06-18", volume_two_five)
        self.assertIn("room-7f3a", volume_two_five)
        self.assertIn("you already know her voice", volume_two_five)
        self.assertIn("nadia", volume_two_five)
        self.assertNotIn("end of volume two", volume_two_five)
        self.assertNotIn("from volume one", volume_two_five)
        self.assertNotIn("from volume two", volume_two_five)
        self.assertNotIn("qaz", volume_two_five)

        volume_two_six = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_SIX.md")).casefold()
        self.assertIn("the dead student", volume_two_six)
        self.assertIn("2027-06-20", volume_two_six)
        self.assertIn("2026-03-13-041", volume_two_six)
        self.assertIn("23:47", volume_two_six)
        self.assertIn("m. vale", volume_two_six)
        self.assertIn("marcus vale", volume_two_six)
        self.assertIn("first responder", volume_two_six)
        self.assertIn("bellwether-ingest-01", volume_two_six)
        self.assertIn("filed: [blank]", volume_two_six)
        self.assertIn("signature", volume_two_six)
        self.assertIn("nadia", volume_two_six)
        self.assertNotIn("end of volume two", volume_two_six)
        self.assertNotIn("from volume one", volume_two_six)
        self.assertNotIn("from volume two", volume_two_six)
        self.assertNotIn("qaz", volume_two_six)

        volume_two_seven = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_SEVEN.md")).casefold()
        self.assertIn("the identity market", volume_two_seven)
        self.assertIn("lot 4471", volume_two_seven)
        self.assertIn("lot 4472", volume_two_seven)
        self.assertIn("quietbroker", volume_two_seven)
        self.assertIn("qm-4471-ns", volume_two_seven)
        self.assertIn("ns-4471", volume_two_seven)
        self.assertIn("asset 4471", volume_two_seven)
        self.assertIn("2027-06-21", volume_two_seven)
        self.assertIn("2027-06-23", volume_two_seven)
        self.assertIn("dylan weiss", volume_two_seven)
        self.assertIn("northstar", volume_two_seven)
        self.assertNotIn("end of volume two", volume_two_seven)
        self.assertNotIn("from volume one", volume_two_seven)
        self.assertNotIn("from volume two", volume_two_seven)
        self.assertNotIn("qaz", volume_two_seven)

        volume_two_eight = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_EIGHT.md")).casefold()
        self.assertIn("bellwether", volume_two_eight)
        self.assertIn("selene arden", volume_two_eight)
        self.assertIn("2027-06-24", volume_two_eight)
        self.assertIn("threshold: 0.62", volume_two_eight)
        self.assertIn("42.7", volume_two_eight)
        self.assertIn("2025-09-23", volume_two_eight)
        self.assertIn("board motion 2025-09-23", volume_two_eight)
        self.assertIn("the threshold was set by a district vote that never happened", volume_two_eight)
        self.assertIn("dylan", volume_two_eight)
        self.assertIn("emily", volume_two_eight)
        self.assertIn("orion", volume_two_eight)
        self.assertNotIn("end of volume two", volume_two_eight)
        self.assertNotIn("from volume one", volume_two_eight)
        self.assertNotIn("from volume two", volume_two_eight)
        self.assertNotIn("qaz", volume_two_eight)

        volume_two_nine = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_NINE.md")).casefold()
        self.assertIn("the wraith protocol", volume_two_nine)
        self.assertIn("2027-06-26", volume_two_nine)
        self.assertIn("02:13", volume_two_nine)
        self.assertIn("parent process", volume_two_nine)
        self.assertIn("no user", volume_two_nine)
        self.assertIn("local", volume_two_nine)
        self.assertIn("publish", volume_two_nine)
        self.assertIn("you are not the sum of your permissions", volume_two_nine)
        self.assertIn("the teacher", volume_two_nine)
        self.assertIn("weaver", volume_two_nine)
        self.assertIn("nadia", volume_two_nine)
        self.assertIn("emily", volume_two_nine)
        self.assertIn("orion", volume_two_nine)
        self.assertIn("process tree", volume_two_nine)
        self.assertIn("bellwether", volume_two_nine)
        self.assertNotIn("end of volume two", volume_two_nine)
        self.assertNotIn("from volume one", volume_two_nine)
        self.assertNotIn("from volume two", volume_two_nine)
        self.assertNotIn("qaz", volume_two_nine)

        volume_two_ten = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_TEN.md")).casefold()
        self.assertIn("the second death", volume_two_ten)
        self.assertIn("lena ward", volume_two_ten)
        self.assertIn("marcus vale", volume_two_ten)
        self.assertIn("detective ana ruiz", volume_two_ten)
        self.assertIn("2027-06-29", volume_two_ten)
        self.assertIn("20:58", volume_two_ten)
        self.assertIn("21:14", volume_two_ten)
        self.assertIn("mvale-04", volume_two_ten)
        self.assertIn("jb-visitor-03", volume_two_ten)
        self.assertIn("source=mirror-node", volume_two_ten)
        self.assertIn("fingerprints", volume_two_ten)
        self.assertIn("suicide", volume_two_ten)
        self.assertIn("9f2c7a1e", volume_two_ten)
        self.assertIn("bellwether", volume_two_ten)
        self.assertIn("weaver", volume_two_ten)
        self.assertNotIn("end of volume two", volume_two_ten)
        self.assertNotIn("from volume one", volume_two_ten)
        self.assertNotIn("from volume two", volume_two_ten)
        self.assertNotIn("qaz", volume_two_ten)

        volume_two_eleven = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_ELEVEN.md")).casefold()
        self.assertIn("the book of truths, revised", volume_two_eleven)
        self.assertIn("the library", volume_two_eleven)
        self.assertIn("six variant covers", volume_two_eleven)
        self.assertIn("covers.sha256", volume_two_eleven)
        self.assertIn("provenance.csv", volume_two_eleven)
        self.assertIn("hash manifest", volume_two_eleven)
        self.assertIn("chain of custody", volume_two_eleven)
        self.assertIn("wren", volume_two_eleven)
        self.assertIn("dylan", volume_two_eleven)
        self.assertIn("orion", volume_two_eleven)
        self.assertIn("emily", volume_two_eleven)
        self.assertIn("nadia", volume_two_eleven)
        self.assertIn("july 3, 2027", volume_two_eleven)
        self.assertIn("who are you?", volume_two_eleven)
        self.assertNotIn("end of volume two", volume_two_eleven)
        self.assertNotIn("from volume one", volume_two_eleven)
        self.assertNotIn("from volume two", volume_two_eleven)
        self.assertNotIn("qaz", volume_two_eleven)

        volume_two_twelve = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_TWELVE.md")).casefold()
        self.assertIn("the choice", volume_two_twelve)
        self.assertIn("2027-07-06", volume_two_twelve)
        self.assertIn("publication manifest", volume_two_twelve)
        self.assertIn("signed", volume_two_twelve)
        self.assertIn("nondisclosure agreement", volume_two_twelve)
        self.assertIn("scholarship", volume_two_twelve)
        self.assertIn("selene arden", volume_two_twelve)
        self.assertIn("marcus vale", volume_two_twelve)
        self.assertIn("wren", volume_two_twelve)
        self.assertIn("arrested", volume_two_twelve)
        self.assertIn("disappeared", volume_two_twelve)
        self.assertIn("released", volume_two_twelve)
        self.assertIn("clean copy", volume_two_twelve)
        self.assertIn("nadia", volume_two_twelve)
        self.assertIn("you have a choice", volume_two_twelve)
        self.assertIn("127.0.0.1", volume_two_twelve)
        self.assertNotIn("end of volume two", volume_two_twelve)
        self.assertNotIn("from volume one", volume_two_twelve)
        self.assertNotIn("from volume two", volume_two_twelve)
        self.assertNotIn("qaz", volume_two_twelve)

        volume_two_thirteen = normalise(read("juniper_breeze/VOLUME_2_CHAPTER_THIRTEEN.md")).casefold()
        self.assertIn("the wraith", volume_two_thirteen)
        self.assertIn("wraith", volume_two_thirteen)
        self.assertIn("2027-07-08", volume_two_thirteen)
        self.assertIn("rules", volume_two_thirteen)
        self.assertIn("consent before a name", volume_two_thirteen)
        self.assertIn("chain of custody", volume_two_thirteen)
        self.assertIn("first task", volume_two_thirteen)
        self.assertIn("find the students bellwether erased before nadia roe", volume_two_thirteen)
        self.assertIn("start with the ones they deleted", volume_two_thirteen)
        self.assertIn("end of volume two.", volume_two_thirteen)
        self.assertIn("nadia", volume_two_thirteen)
        self.assertIn("bellwether", volume_two_thirteen)
        self.assertIn("wren", volume_two_thirteen)
        self.assertIn("marcus vale", volume_two_thirteen)
        self.assertIn("selene arden", volume_two_thirteen)
        self.assertNotIn("who are you?", volume_two_thirteen)
        self.assertNotIn("from volume one", volume_two_thirteen)
        self.assertNotIn("from volume two", volume_two_thirteen)
        self.assertNotIn("qaz", volume_two_thirteen)

        volume_three = normalise(read("juniper_breeze/VOLUME_3_SPINE.md")).casefold()
        self.assertIn("qaz is revealed", volume_three)
        self.assertIn("tessa marlow", volume_three)
        self.assertIn("the 2005 room", volume_three)
        self.assertIn("wren", volume_three)
        self.assertIn("marcus vale", volume_three)

        volume_three_one = normalise(read("juniper_breeze/VOLUME_3_CHAPTER_ONE.md")).casefold()
        self.assertIn("the deleted", volume_three_one)
        self.assertIn("2027-07-12", volume_three_one)
        self.assertIn("2025-0417", volume_three_one)
        self.assertIn("tessa marlow", volume_three_one)
        self.assertIn("northgate", volume_three_one)
        self.assertIn("redacted", volume_three_one)
        self.assertIn("library_cards", volume_three_one)
        self.assertIn("ask her before you name her", volume_three_one)
        self.assertIn("wraith", volume_three_one)
        self.assertIn("consent", volume_three_one)
        self.assertNotIn("end of volume three", volume_three_one)
        self.assertNotIn("from volume one", volume_three_one)
        self.assertNotIn("from volume two", volume_three_one)
        self.assertNotIn("qaz", volume_three_one)

        volume_three_two = normalise(read("juniper_breeze/VOLUME_3_CHAPTER_TWO.md")).casefold()
        self.assertIn("the quiet room", volume_three_two)
        self.assertIn("2027-07-14", volume_three_two)
        self.assertIn("2005-08-14", volume_three_two)
        self.assertIn("qaz", volume_three_two)
        self.assertIn("812", volume_three_two)
        self.assertIn("service account", volume_three_two)
        self.assertIn("retention", volume_three_two)
        self.assertIn("deletion job", volume_three_two)
        self.assertIn("permission denied", volume_three_two)
        self.assertIn("process alive", volume_three_two)
        self.assertIn("northgate", volume_three_two)
        self.assertIn("the room before the school", volume_three_two)
        self.assertIn("consent", volume_three_two)
        self.assertNotIn("end of volume three", volume_three_two)
        self.assertNotIn("from volume one", volume_three_two)
        self.assertNotIn("from volume two", volume_three_two)

        volume_three_three = normalise(read("juniper_breeze/VOLUME_3_CHAPTER_THREE.md")).casefold()
        self.assertIn("the survivor", volume_three_three)
        self.assertIn("2027-07-16", volume_three_three)
        self.assertIn("tessa marlow", volume_three_three)
        self.assertIn("tessa reed", volume_three_three)
        self.assertIn("identity", volume_three_three)
        self.assertIn("consent", volume_three_three)
        self.assertIn("box", volume_three_three)
        self.assertIn("2005", volume_three_three)
        self.assertIn("index card", volume_three_three)
        self.assertIn("qaz", volume_three_three)
        self.assertIn("retention", volume_three_three)
        self.assertIn("do not delete", volume_three_three)
        self.assertIn("wraith", volume_three_three)
        self.assertNotIn("end of volume three", volume_three_three)
        self.assertNotIn("from volume one", volume_three_three)
        self.assertNotIn("from volume two", volume_three_three)

        volume_three_four = normalise(read("juniper_breeze/VOLUME_3_CHAPTER_FOUR.md")).casefold()
        self.assertIn("the second archive", volume_three_four)
        self.assertIn("2027-07-18", volume_three_four)
        self.assertIn("continuity", volume_three_four)
        self.assertIn("northstar", volume_three_four)
        self.assertIn("manifest", volume_three_four)
        self.assertIn("tessa_reed", volume_three_four)
        self.assertIn("2025-0417", volume_three_four)
        self.assertIn("qaz", volume_three_four)
        self.assertIn("token", volume_three_four)
        self.assertIn("marcus vale", volume_three_four)
        self.assertIn("wren", volume_three_four)
        self.assertIn("backup", volume_three_four)
        self.assertIn("not a backup", volume_three_four)
        self.assertNotIn("end of volume three", volume_three_four)
        self.assertNotIn("from volume one", volume_three_four)
        self.assertNotIn("from volume two", volume_three_four)

    def test_casebook_runbooks_are_safe_and_consistent(self):
        chapter_one = normalise(read("juniper_breeze/PROLOGUE_AND_CHAPTER_ONE.md")).casefold()
        self.assertIn("she had checked `pwd`; location was not the problem", chapter_one)
        self.assertNotIn("before checking `pwd`", chapter_one)

        raw_three = read("juniper_breeze/CHAPTER_THREE.md")
        chapter_three = normalise(raw_three).casefold()
        self.assertIn("mkdir -p ~/lab/ch3", chapter_three)
        self.assertIn("sqlite3 -uri", chapter_three)
        self.assertIn("file:$home/lab/ch3/bellwether.db?mode=ro", chapter_three)
        self.assertNotIn("file:~/lab/ch3", chapter_three)
        self.assertLess(
            raw_three.index("668     nadia_roe/school_board_emails/2026-02-19.eml"),
            raw_three.index("4021    nadia_roe/dispositions.csv"),
        )
        self.assertLess(
            raw_three.index("32768   nadia_roe/db/bellwether.db-shm"),
            raw_three.index("3563520 nadia_roe/db/bellwether.db"),
        )

        chapter_four = normalise(read("juniper_breeze/CHAPTER_FOUR.md")).casefold()
        self.assertIn("envelope sender's domain", chapter_four)

        raw_five = read("juniper_breeze/CHAPTER_FIVE.md")
        chapter_five = normalise(raw_five).casefold()
        self.assertIn("quiet_footprints/manifest.sha256", chapter_five)
        self.assertIn("she checked the manifest before she opened the index", chapter_five)
        self.assertIn("she texted orion and agreed not to go to the factory alone", chapter_five)
        self.assertLess(
            raw_five.index("481     .../quiet_footprints/MANIFEST.sha256"),
            raw_five.index("612     .../quiet_footprints/README.txt"),
        )
        self.assertLess(
            raw_five.index("1888    .../quiet_footprints/entries/2026-02-19-teacher.md"),
            raw_five.index("1904    .../quiet_footprints/entries/2025-09-06-parent.md"),
        )

        raw_six = read("juniper_breeze/CHAPTER_SIX.md")
        self.assertLess(
            raw_six.index("1024    .../quiet_copy_02/MANIFEST.sha256"),
            raw_six.index("1288490188 .../quiet_copy_02/northstar_dump.tar.zst"),
        )

        chapter_seven = normalise(read("juniper_breeze/CHAPTER_SEVEN.md")).casefold()
        self.assertNotIn("ln -s /etc/passwd", chapter_seven)
        self.assertIn("ln -s ../outside/target.txt ~/lab/ch7/fixtures/synthetic_link", chapter_seven)

        chapter_eight = normalise(read("juniper_breeze/CHAPTER_EIGHT.md")).casefold()
        self.assertIn("dtstamp:20270416t224211z", chapter_eight)
        self.assertNotIn("token was issued", chapter_eight)
        self.assertIn("authentication succeeded with a token whose issuer", chapter_eight)

        chapter_nine = normalise(read("juniper_breeze/CHAPTER_NINE.md")).casefold()
        self.assertNotIn("no home directory", chapter_nine)
        self.assertIn("a home field pointing at `/var/local`", chapter_nine)
        self.assertIn("study hall sheet, ms. ortez, the phone caddy", chapter_nine)
        self.assertIn("clear her of the hit-and-run, a separate event", chapter_nine)

        chapter_ten = normalise(read("juniper_breeze/CHAPTER_TEN.md")).casefold()
        self.assertIn("! -path '*/.*'", chapter_ten)
        self.assertNotIn("without hidden files", chapter_ten)


if __name__ == "__main__":
    unittest.main()
