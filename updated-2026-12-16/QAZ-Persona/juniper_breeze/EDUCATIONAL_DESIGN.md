# Educational Design — The *Juniper's Breeze* Casebook

**Status:** proposed · **Purpose:** make the novel usable as a QAZ Academy narrative casebook without turning it into a textbook.

## The principle

The story comes first. The lesson is what the reader learns by watching Juniper solve a problem under pressure. Nothing stops for a lecture. If a concept cannot be demonstrated inside a scene, it does not belong in that chapter.

The casebook has three layers:

1. **The novel** — a mature thriller read for plot and character.
2. **The artifact** — a terminal transcript, diff, log, manifest or diagram that is part of the scene.
3. **The field note** — an optional page after the chapter that names the concept and offers a safe local exercise.

A reader can ignore layers two and three and still get a complete novel. A student can use them to learn the machine.

## One chapter, one concept

| Chapter | Concept | Artifact | What the reader can check |
|---|---|---|---|
| Prologue | processes and file writes | process trace | which process wrote the file, and when |
| One | version control, tests and shell navigation | `git log --graph`, test output, lab transcript | whether the commit is reproducible; whether a path is where you think it is |
| Two | disk imaging, hashing and chat-log triage | hash manifest, exported chat | whether two copies are the same evidence; whether a screenshot's timestamp is internally consistent |
| Three | SQLite, WAL files and metadata | database rows, WAL strings, file metadata | which rows survive, and which host they point to |
| Four | email headers, authentication and device labels | raw message header, sign-in alert | whether the sender is who the display name says; whether the device is the device it claims to be |
| Five | static mirrors and dead drops | scanned journal page, local site mirror, physical map | whether the mirror matches its manifest, and whether the digital trail matches the physical one |
| Six | authorized canaries and staging logs | canary record, staging access log | which account touched the canary, and which door it opened |
| Seven | Python, permissions and integrity | broken lab handout, permission table, manifest output | whether the bytes and metadata still match the recorded manifest, and whether the manifest itself is independent |
| Eight | calendar invites and session tokens | forged `.ics`, token mint log | whether organizer, sender and session issuer agree, and where the token was minted |
| Nine | graph analysis, process trees and timelines | session graph, process tree, pipeline provenance | which edges have records, and which are still hypotheses |
| Ten | chain of custody, redaction and publication | release bundle, manifest | whether the published copy is complete, minimal and verifiable |

## Artifact rules

- An artifact is 8–24 lines. It must be readable in one screen.
- Commands are real and correctly spelled. Output is plausible, not magical.
- Redactions are visible. A black bar is a clue, not decoration.
- The artifact never explains itself. Juniper or another character interprets it in prose.
- If an artifact would spoil a later chapter, it is incomplete on purpose.
- No invented CVEs, no fake vendor advisories, no fake citations.

## The safe lab

The field notes use the same boundary as QAZ Academy's lab:

- local only;
- no host access;
- no network access;
- synthetic data;
- explicit rules of engagement;
- the lab is off until the learner enables it.

A field note can say "reproduce this in the provided VM" and list the commands. It cannot say "scan the school network" or "find a real target." The story can be dark; the classroom cannot be unsafe.

## Mature-content gate

The novel is mature. The casebook is not automatically mature.

- Use artifacts and situations, not the novel's most disturbing passages, in younger classrooms.
- A lesson can use the Bellwether dashboard without the murder scene.
- A lesson can use the identity market without the stalking content.
- Every excerpt carries a content note and a chapter coordinate.

## Visual design

- Graph paper margins for field notes.
- Monospace only for machine output, never for prose.
- Redaction bars, paper clips, school ID cards, transit maps.
- Graph-like displays drawn as text: process trees, session graphs, timeline bars, hash tables.
- No neon cyberpunk clip art. The aesthetic is a case file that has been rained on.

## QAZ Academy integration

The casebook is narrative material, not curriculum code.

- `qaz_academy` can read a casebook manifest by path, the same way it reads teaching scripts.
- `qaz_persona` can hold the story canon, but the runtime persona does not ingest the novel into prompts.
- The academy owns lessons; the persona owns voice and boundaries; the novel owns story.
- A future `juniper_breeze/casebook.json` can map chapters to lesson IDs and artifact files. That file does not exist yet.

## Assessment ideas

- **Find the mismatch:** two timestamps, one timezone.
- **Verify the copy:** compare two hashes and decide which is evidence.
- **Draw the graph:** turn a session log into a node-and-edge diagram.
- **Name the fallacy:** a pattern is not a person.
- **Write the incident note:** what happened, what was touched, what is missing.
- **Design the honeypot:** what would you bait, and what would you refuse to collect?

The last question matters most. QAZ's lessons are not only about capability. They are about what you refuse to do with it.
