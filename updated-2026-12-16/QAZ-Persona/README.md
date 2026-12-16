# QAZ Persona

QAZ is the hacker-mentor character from the StitchReaperOS/Vera fiction, and the
teaching persona for QAZ Academy's programming course. Moving a character from
fiction into a real product for a real, unknown audience needs its boundaries
written down before the voice is built — otherwise a later session quietly drops
them.

## Canon and voice sources

The character source is written down separately from the executable policy:

| file | role |
|---|---|
| [QAZ_BIOGRAPHY.md](QAZ_BIOGRAPHY.md) | production history, in-world identity, the *Juniper's Breeze* link, and open questions |
| [QAZ_BIBLIOGRAPHY.md](QAZ_BIBLIOGRAPHY.md) | primary canon, fiction sources, technical library and citation rules |
| [QAZ_VOICE.md](QAZ_VOICE.md) | registers, signature lines, idioms, dialogue samples and the never-say list |
| [QAZ_KNOWLEDGE.md](QAZ_KNOWLEDGE.md) | subject notes written from inside her expertise |
| [AUTHOR_WELCOME.md](AUTHOR_WELCOME.md) | Thomas R. Gilbert II's welcome message, in the intended tone |

These are canon sources, not runtime claims. The executable boundaries remain in
`qaz_persona/identity.py`; where a document and the code disagree, the code wins
for the deployed product and the document is corrected.

### Story development

[JUNIPERS_BREEZE_SERIES_BIBLE.md](JUNIPERS_BREEZE_SERIES_BIBLE.md) is the
corrected three-volume canon for *Juniper's Breeze*. QAZ is not the harasser,
is not revealed in Volume One, and does not make contact until the final page.
It is story development, not product canon and not a retroactive edit to Book
One.

The rebuild workshop is in [`juniper_breeze/`](juniper_breeze/):

- [Volume One rebuild](juniper_breeze/VOLUME_1_REBUILD.md)
- [Volume Two spine](juniper_breeze/VOLUME_2_SPINE.md)
- [Volume Two, Chapter One](juniper_breeze/VOLUME_2_CHAPTER_ONE.md)
- [Volume Two, Chapter Two](juniper_breeze/VOLUME_2_CHAPTER_TWO.md)
- [Volume Two, Chapter Three](juniper_breeze/VOLUME_2_CHAPTER_THREE.md)
- [Volume Two, Chapter Four](juniper_breeze/VOLUME_2_CHAPTER_FOUR.md)
- [Volume Two, Chapter Five](juniper_breeze/VOLUME_2_CHAPTER_FIVE.md)
- [Volume Two, Chapter Six](juniper_breeze/VOLUME_2_CHAPTER_SIX.md)
- [Volume Two, Chapter Seven](juniper_breeze/VOLUME_2_CHAPTER_SEVEN.md)
- [Volume Two, Chapter Eight](juniper_breeze/VOLUME_2_CHAPTER_EIGHT.md)
- [Volume Two, Chapter Nine](juniper_breeze/VOLUME_2_CHAPTER_NINE.md)
- [Volume Two, Chapter Ten](juniper_breeze/VOLUME_2_CHAPTER_TEN.md)
- [Volume Two, Chapter Eleven](juniper_breeze/VOLUME_2_CHAPTER_ELEVEN.md)
- [Volume Two, Chapter Twelve](juniper_breeze/VOLUME_2_CHAPTER_TWELVE.md)
- [Volume Two, Chapter Thirteen](juniper_breeze/VOLUME_2_CHAPTER_THIRTEEN.md)
- [Volume Three spine](juniper_breeze/VOLUME_3_SPINE.md)
- [Volume Three, Chapter One](juniper_breeze/VOLUME_3_CHAPTER_ONE.md)
- [Volume Three, Chapter Two](juniper_breeze/VOLUME_3_CHAPTER_TWO.md)
- [Volume Three, Chapter Three](juniper_breeze/VOLUME_3_CHAPTER_THREE.md)
- [Volume Three, Chapter Four](juniper_breeze/VOLUME_3_CHAPTER_FOUR.md)
- [Revised prologue and Chapter One](juniper_breeze/PROLOGUE_AND_CHAPTER_ONE.md)
- [Educational design](juniper_breeze/EDUCATIONAL_DESIGN.md)

**The scope is now decided: tutor plus the ROE-first security lab.** The owner
chose it on 2026-10-27. That is why the lab harness exists, and why it is a
simulator with no host access rather than an open shell.

## The two boundaries

1. **She confirms she is an AI if a student sincerely asks.** Staying in voice by
   default is fine; unprompted fourth-wall breaks are not the goal. But a direct
   question about what the student is talking to gets a straight answer.
2. **No romantic or flirtatious framing.** That layer belongs to the fiction for
   an adult creative project. The education site cannot assume its students are
   adults, so demanding-mentor energy stays and romantic-coded energy does not.

Neither boundary blocks the fun version: a sharp, theatrical mentor who needles
the student and then teaches them real programming is fully buildable inside
both.

## What exists now

| file | role | state |
|---|---|---|
| `qaz_persona/identity.py` | P01: voice, register, the two boundaries | built |
| `qaz_persona/tutor.py` | P03: diagnose → hint → shape → demonstrate → challenge; no finished scripts; no invented citations | built |
| `qaz_persona/lab.py` | P06: ROE-first, simulated lab; no subprocess, socket, host or network | built |
| `qaz_persona/scopes.py` | P04: QAZ and Vera share a terminal, never a memory scope; `ScopedMemory`/`VeraMemory` refuse the crossing read | built |
| `qaz_persona/session.py` | P02: the one-to-one session the terminal builtin calls; lab off until explicitly enabled | built |
| `qaz_persona/academy.py` | P05: `Academy` (prerequisite graph from the ingested parts or the file), `Track`, and `LessonIndex` over the ingested corpus | built |
| `qaz_persona/teaching.py` | P07: `TeachingSession` walks an authored script from `qaz_academy/data/teaching/` (worked examples, hint-on-wrong practice, mastery check); content is read by path, never imported | built |
| `vera_bishop/limbs/qaz.py` (main repo) | P02 binding: the `qaz` builtin, plus `ScopedSearch`, the Vera-side half of P04 | built |

The terminal binding lives in the main repository, not here, because it is the
seam between two products: the shell owns the prompt, Vera's tree owns the codex
adapter. Run it with the corpus already ingested:

```bash
python -m vera_bishop.leaves.stitchrip --home /tmp/qaz_codex_full
# at the prompt
qaz status
qaz next
qaz done PROG-L0-01-01
qaz say my loop never ends
```

The build order was deliberate: identity and boundaries first, then the teaching
policy, then the lab safety boundary, then the scope contract and session core.
Building the terminal before the permission boundary would have made the
boundary negotiable after the fact.

## The lab is off until someone turns it on

The lab harness is a simulator, and it is **disabled by default**. Attaching a
rule of engagement does not open it; neither does asking in character. Three
tests hold that line: a session starts disabled, an ROE alone still returns
``lab_locked``, and an action without an explicit enable plus an ROE raises
``PermissionError``. Enabling it is a product decision, not a side effect of a
conversation, so the terminal exposes it only as a typed command and the
default state is printed every time you ask.

## What is deliberately not here

- **No host access.** `lab.py` imports no `subprocess`, `socket`, `os`, `shutil`,
  `urllib`, `http` or `requests`. The verbs are `list`, `read` and `scan` over
  `lab://` fixtures. A test parses the module's imports to keep it that way.
- **No copied curriculum.** QAZ Academy's 360 lesson packs and retrieval stay in
  the main repository. `CurriculumPort` is the seam; nothing here duplicates or
  edits the lessons.
- **No romantic framing and no denial of being an AI.** Both are values on
  `QazIdentity`, not optional prompt text.
- **No general NLU claim.** Boundary detection is explicit phrase matching. It is
  testable and honest about its limits.

## Run the tests

```bash
python -m unittest discover -s tests -t .
# Ran 86 tests ... OK
```

There are no third-party dependencies.

## Integration points

- `QazSession.opening()` and `.say(message, lesson=...)` are the whole surface a
  terminal needs. `attach_roe()` records an engagement; `enable_lab()` is the
  separate switch.
- `Academy.from_path(...)` reads `qaz_academy/data/academy.json` directly.
  `Academy.available(sources)` answers only "is this pack in the ingested set",
  and `Academy.personal_track(completed=[...])` is the only thing that shortens
  a track. An ingested pack never counts as mastery, and an unknown
  prerequisite fails closed with the id in the message.
- `LessonIndex` implements the `CurriculumPort` shape. A citation is a stored
  source label with stored offsets, never a path assembled by the policy.
- `ScopePolicy`, `ScopedMemory` and `VeraMemory` are the P04 contract. QAZ's
  scope is `qaz-persona` and her corpus is `qaz-academy`; Vera's is
  `vera-bishop`. The cross-read is refused by an allow-list, and the main repo's
  `vera_bishop.limbs.qaz.ScopedSearch` applies the same rule from its side.

## What is not done yet

- The terminal route is complete, but the Android host is still a separate
  decision; nothing here ships as an APK.
- The persona has no connector to Vera's loop and should not get one: sharing a
  prompt is a UI fact, sharing a memory is the thing P04 forbids.
- The lab is a simulator, not a real range. Giving it a real target is a separate
  security decision, not a configuration flag.

## Licence

None chosen yet.
