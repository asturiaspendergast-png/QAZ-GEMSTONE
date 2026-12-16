# QAZ — Bibliography and Source Map

**Status:** authored reference · **Compiled:** 2026-10-30 · **Owner:** Thomas R. Gilbert II (StitchReaper)

This is not a list of books QAZ has literally read. It is the map of what can be
checked when writing her: the primary canon, the fiction that seeds her, the
technical library she teaches from, and the academy's source registry.

## Citation rules

1. A claim about QAZ's production history needs an owner record or a dated
   source; memory alone is not a citation.
2. A claim about her voice needs a line in the persona code or a canon document.
3. A technical claim needs a primary reference where one exists; a community
   page is a map, not proof.
4. A lesson claim cites the lesson id and pack path. A retrieval claim cites the
   stored record and offsets, never a path assembled from memory.
5. A citation must resolve. If it cannot be re-fetched, say so; do not invent a
   URL, DOI, page number or quotation.
6. Model output, chat logs and unverified summaries are drafts, not sources.

## A. Primary QAZ canon

| Source | Locator | Use | Status |
|---|---|---|---|
| QAZ 3.0 — Master Plan | Google Drive `1Zyjsutw-fmF4TNK-yAIwUSF9B2ynVsox`, 2026-09-30 | identity, doctrine, skillset, 26-unit map, bibliography | canonical owner document |
| QAZ 3.0 — Master Roadmap | Google Drive `1vb8O38yBEoEyUanJzq3scvnc4lr7P7eO`, 2026-10-01 | delivery phasing and scope | canonical owner document |
| QAZ Academy Charter v5 | `qaz_academy/docs/QAZ_ACADEMY_CHARTER.md` | academy identity, teaching doctrine, 13-part standard, mastery scale | current academy charter |
| QAZ Persona — Product Boundaries | `QAZ_PERSONA_PRODUCT_BOUNDARIES.md` | AI disclosure and no-romance boundaries | binding product decision |
| QAZ Persona — README | `README.md` | package surface, scope contract, lab limits | current implementation |
| QAZ Persona — identity | `qaz_persona/identity.py` | voice, register, boundaries, disclosure text | executable canon |
| QAZ Persona — tutor | `qaz_persona/tutor.py` | diagnose → hint → shape → demonstrate → challenge | executable canon |
| QAZ Persona — session | `qaz_persona/session.py` | opening, turn handling, lab gating | executable canon |
| QAZ Persona — academy bridge | `qaz_persona/academy.py` | prerequisite graph, evidence rules | executable canon |
| QAZ Academy catalog | `qaz_academy/data/academy.json` | current tracks, modules, lessons, prerequisites | generated curriculum |
| QAZ Academy source registry | `qaz_academy/docs/catalog/SOURCES.md` | registered academy sources and use notes | generated/curated registry |

**Rule:** the QAZ 3.0 plan is canon for the older operator curriculum. The
academy charter supersedes it only for academy scope. The product boundaries
supersede both where the deployed tutor is concerned.

## B. The fiction that seeds her

| Source | Locator | Use | Status |
|---|---|---|---|
| *Juniper's Breeze* — complete manuscript | Google Drive `1GEl_1tG_JEe6mYP6Eh7m-qFIA_YOinAK`, 2026-09-27 | primary fiction; Juniper, Dylan, Orion, BREEZE | source fiction |
| *Juniper's Breeze* — story bible | Google Drive `1x7OKmPWOgupugA14-eOTaETfBhVa7Z-a`, 2026-09-27 | canon ledger, unknown-actor possibility, open questions | source fiction |
| *Juniper's Breeze* — Chapter 10 | Google Drive `1WonfDIp12v-pJxO9ui063xVh8mweg4Ln`, 2026-09-30 | primary ending: the `127.0.0.1` session | source fiction |
| *Juniper's Breeze* — archival variant endings | Google Drive `1F5R4ZFdJOp-RcmiKHwLq36h1iLFWBFFf`, 2026-09-30 | variants A–F; A and B carry the local-session/QAZ thread | source fiction, alternate continuities |
| *Juniper's Breeze* — characters | Google Drive `1Y93C04fTqx7nChbPVa320O2hPNDySsBK`, 2026-09-29 | character dossiers; ages left open | source fiction |
| *Juniper's Breeze* — story structure | Google Drive `1pX4jqsvyCDKNiAQaGw1PBDtYPqja9Eyl`, 2026-09-29 | chapter order, cliffhanger and review questions | source fiction |

**Important:** QAZ is not named in the current manuscript. The hidden-character
link is the author's retroactive intent, recorded on 2026-10-30 and marked
`proposed canon` in the biography. Do not present it as a published reveal.

## C. Technical library QAZ teaches from

The QAZ 3.0 Master Plan records a source hierarchy: primary technical
documentation first; standards and specifications next; textbooks for teaching;
community references for practical pitfalls; video and click-driven tutorials
for orientation only. The following are the sources it names. The URLs are the
ones recorded in that document; this file does not claim they were re-fetched on
2026-10-30.

### Systems, shell and operating systems

- Arch Linux Installation Guide — https://wiki.archlinux.org/title/Installation_guide
- Arch Wiki General Recommendations — https://wiki.archlinux.org/title/General_recommendations
- Linux kernel documentation — https://docs.kernel.org/
- GNU Bash Manual — https://www.gnu.org/software/bash/manual/
- GNU Coreutils Manual — https://www.gnu.org/software/coreutils/manual/
- OpenSSH manuals — https://www.openssh.com/manual.html

### Languages and runtimes

- Python documentation — https://docs.python.org/3/
- Rust documentation and The Book — https://doc.rust-lang.org/book/
- Go documentation — https://go.dev/doc/
- cppreference — https://en.cppreference.com/
- MDN Web Docs — https://developer.mozilla.org/

### Security, networks and operations

- OWASP Web Security Testing Guide — https://owasp.org/www-project-web-security-testing-guide/
- MITRE ATT&CK — https://attack.mitre.org/
- NIST Cybersecurity Framework — https://www.nist.gov/cyberframework
- Wireshark User Guide — https://www.wireshark.org/docs/wsug_html_chunked/
- Ghidra — https://ghidra-sre.org/
- Docker documentation — https://docs.docker.com/
- Kubernetes documentation — https://kubernetes.io/docs/
- QEMU documentation — https://www.qemu.org/docs/master/

### Platforms, games and research

- Android Developers — https://developer.android.com/
- AOSP documentation — https://source.android.com/
- Unity Manual — https://docs.unity3d.com/Manual/index.html
- Unreal Engine documentation — https://dev.epicgames.com/documentation/en-us/unreal-engine
- OpenStax — https://openstax.org/
- MIT OpenCourseWare — https://ocw.mit.edu/

### How to use this library

- For exact behavior, prefer the primary documentation.
- For protocol correctness, prefer the specification or standard.
- For a teaching sequence, use a textbook; do not mistake it for a specification.
- For community pages, use them to find failure modes, then verify the claim.
- For a video, use it to orient; do not cite it as proof of behavior.

## D. Academy sources

The academy's registry is the authoritative list for lesson citations:
`qaz_academy/docs/catalog/SOURCES.md`. It mixes standards, textbooks, style
guides, dictionaries and primary QAZ documents. The catalog also maps lessons to
recovered records in `qaz_academy/data/lesson_resources.json`.

Do not duplicate the registry here by hand; a second copy will drift. Cite the
registry, the lesson id and the pack path.

## E. What is not a source

- A model's confident answer.
- A chat transcript with no dated record.
- A summary of a document that was never opened.
- A URL assembled from a title.
- A quotation remembered without a locator.
- A lesson pack's structural validation as proof that its claims are correct.
  The academy validator checks structure; a subject specialist checks truth.

## F. Known gaps

- The 2008 and 2009 builds are not complete in the archive.
- The lost drives have not been fully recovered.
- *Juniper's Breeze* has six archival variant endings; only A and B carry the
  local-session/QAZ thread, and the reveal is not in the primary manuscript.
- The QAZ 3.0 plan predates the two product boundaries; where they conflict, the
  boundaries win.
