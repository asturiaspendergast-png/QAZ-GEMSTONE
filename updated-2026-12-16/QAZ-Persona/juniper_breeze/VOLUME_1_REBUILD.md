# Volume One Rebuild — *Divergent Code*

**Status:** proposed chapter architecture; all ten chapters drafted · **Supersedes:** the ten-chapter reconstruction in `.juniper_source/novel.md`
**Goal:** turn a YA harassment mystery into a mature frame-up thriller without losing the original set pieces, the programming, or the emotional core.

## The new engine

The old book asks: *Is Dylan behind the harassment?* The rebuild asks: *Why would someone frame Juniper for a conspiracy she has never heard of?*

The harassment is real, but it is the visible layer. Under it, a former student of QAZ is running a dry run: dump stolen data on Juniper's drive, steal her identity, make her the public face of a leak, and force the Bellwether cover-up into the open. The three obvious suspects — Dylan, Orion, and the local session — are all wrong. The reader should be able to clear each one for a different reason.

QAZ is not a suspect. She is the reason the frame-up does not finish.

## What survives

| Original material | Rebuild use |
|---|---|
| Juniper coding late on a summer night | Prologue and Chapter One; the ordinary world before the fracture |
| BREEZE, the scholarship tool | Central object; it becomes evidence, not just characterization |
| Dylan's "Miss me yet?" message | Kept; it is the first red herring and the first real cruelty |
| Orion on the coding forum | Kept; he is a peer in the summer bridge program, not an older student |
| The winter cafe and the necklace | Kept, but the romance runs beside the investigation rather than replacing it |
| Dylan's public return | Kept; her charm is the point, and her alibi is real |
| Emily's puzzle and journal | Kept; Emily becomes the outside witness |
| Python class and competition | Merged into one lab sequence; the class is where the frame-up becomes legible |
| Orion's accident | Kept; caused by a forged message, not by Dylan |
| The code trail | Kept; now it points at Bellwether, not at a single hacker |
| Dylan's confrontation | Kept; it clears her of the hack without clearing her of the harm |
| The final local session | Kept; it is QAZ's first contact, not the harasser's taunt |

## What changes

- **Dylan is not the hacker.** She is an aggressive ex who keeps trying to get Juniper back. Her phrases are stolen by the attacker, which makes her look guilty. Her alibi is solid and humiliating.
- **Orion is not an older college student.** He is eighteen, a first-year in the same dual-credit lab. The romance is between peers.
- **The local session is not the villain.** It is QAZ, and it appears only at the end. Before that, QAZ is a pattern in the artifacts.
- **The harassment is a dry run.** The attacker is testing how Juniper documents, isolates and reports. The data dump is the real attack.
- **The cover-up is present from Chapter Two.** The school's new "wellness" dashboard, Bellwether, is visible in ordinary places before anyone calls it a conspiracy.
- **The climax is not a duel with Dylan.** It is a fight over provenance: who can prove what the records mean, and who gets to publish them.
- **The ending is not a victory.** Juniper is cleared of the hack, but her identity is still being used, Nadia Roe is still dead, and the local session is still unexplained.

## Structural rules

- Close third person, past tense, Juniper only.
- Each chapter opens with a short **artifact**: a log line, a diff, a directory tree, a hash manifest, a redacted email, a terminal transcript. The artifact is part of the scene, not decoration.
- No QAZ point of view. No omniscient narrator explaining the conspiracy.
- Every clue must be visible on the page before it matters. The reader can solve the frame-up; they cannot solve QAZ yet.
- The technology is realistic enough that a programmer can follow it and a non-programmer can feel the pressure.
- The horror is procedural: a file that should not exist, a timestamp that does not match, a permissions table that gives someone the right to erase a student.

## Chapter map

### Prologue — The Clean Room

**Time:** 02:13, the last week of summer.
**Artifact:** a process trace and a hash manifest.

Juniper is asleep. A process called `local` opens `resources.py`, writes fourteen bytes, closes it, and records a hash. The new comment is `# a clean room is still a room.` The process does not appear in `ps`. The prologue stays in the room: rain, fan, laptop, the blue light on the ceiling. It ends with the hash and the comment. The reader does not know whether this is an intruder or a protector.

**Function:** seed QAZ without naming her; establish that the machine has a second tenant.

### Chapter 1 — Summer Bliss

**Time:** the week before senior year.
**Artifact:** a `git log --graph` with a commit by `local`; a lab terminal transcript.

Juniper finishes a BREEZE release candidate, argues with a date parser, and prepares for the summer bridge program at Weyland. Her mother leaves iced tea and a scholarship letter. Dylan sends "Miss me yet?" from an unknown account. Juniper logs it instead of answering. On the coding forum, Orion answers a parser question with a phrase that sounds older than he does. They agree to meet at the terminal lab.

At 02:13, Juniper finds a file she did not create: `quiet_copy.tar.zst`. It contains a byte-identical copy of her repository and a manifest whose comments are written in her voice. The hash matches. The commit author is `local`.

On Tuesday she goes to Lab 3B. Orion is funnier and less polished in person than on the forum. Tomas gives the shell orientation, and the pair work through a practice filesystem using `pwd`, `ls -la`, `cd`, `find`, `grep`, `less`, `Tab`, `Ctrl+R` and `Ctrl+C`. Juniper overreaches with `find /`; Orion stops it. The oldest file in the archive is `old/quietd/README.old`, which contains the line **"The quietest process is the one that survives."** Juniper recognizes the cadence from her own manifest but lies about it. Orion notices, and does not push.

At home, the unplugged laptop is warm. Its battery is full, it has booted twice at 14:02, and `last -x` shows a local session still logged in. Juniper writes a note to herself: *Do not anthropomorphize the process. A process is a pattern with a parent. Find the parent.*

**End hook:** the laptop's fan spins up again from inside the closed drawer.

### Chapter 2 — Winter Breeze

**Time:** the first term; the weather turns.
**Artifact:** an evidence intake form with half the fields blank.

A district data breach becomes a school assembly. Juniper's drive receives a 4.2 GB encrypted dump. Her student identity posts a threat against the Bellwether pilot. The school questions her. Dylan's messages make her look possessive and unstable. Orion's handle appears in the access logs. The triangle forms.

Juniper isolates the laptop, images the drive, and finds a clean copy of the dump with a hash she did not generate. The copy is incomplete on purpose: it preserves the provenance the original lacks.

The expanded chapter adds **2.7 — The Group Chat**. Suspended and isolated, Juniper watches the class thread turn her into a suspect. A forged screenshot of her private incident note appears; the timestamp has a local time wearing a UTC `Z`, and her real file proves the mismatch. Orion defends her badly and learns to say "I don't know." Dylan offers a false alibi and then a threat dressed as help. Emily supplies the journalist's skepticism. The section ends with an anonymous account quoting the quiet copy.

**End hook:** the dump contains a directory named `nadia_roe`; the group chat has also produced a forged note and a taunt that only someone who has seen the quiet copy could make.

### Chapter 3 — Orion's Spark

**Time:** the week after the suspension; early winter.
**Artifact:** a SQLite database with its WAL file; a vendored library with one changed line.

Juniper brings a working copy to Lab 3B, not the evidence card. She and Orion make a second pass and find `nadia_roe/db/bellwether.db`, `bellwether.db-wal` and `bellwether.db-shm` one level below her first listing. They open the database read-only, count 18,422 students and 1,206 dispositions, and find an `ingest_runs` table. The deleted `ingest_users` table survives in the WAL as strings. The source host is `bellwether-ingest-01.northstar.internal`.

In a vendored logging helper, Juniper finds `# a copy is not a confession.` The file hash does not match `ORIGIN.sha256`; the line was added after the package was vendored. Orion does not ask her to prove the impossible. He asks her to preserve it.

After the lab closes, they walk to the bus. He gives her the crescent-and-star necklace. She hesitates because Dylan used gifts as receipts; she puts it on anyway. They kiss badly, then better. Dylan texts a warning. The chapter ends with Juniper finding Marcus Vale's email: the public dashboard is a cloud, but the ingestion host is a machine in a room.

**End hook:** `bellwether-ingest-01.northstar.internal` is real, and the old laptop's fan starts in the closet.

### Chapter 4 — Dylan's Shadow

**Time:** winter.
**Artifact:** a message header with a forged sender.

Dylan returns to Binary High. She is charming, helpful, and immediately everywhere. She wants Juniper back. Her private messages are coercive; her public behavior is immaculate. The attacker quotes her phrases in the harassment, and Juniper begins to build a case against her.

The case collapses in two steps. The study hall sheet and Ms. Ortez place Dylan in a supervised room when the threat was posted, with her phone in a numbered caddy. Orion's IT contact confirms the 01:47 export came from `svc_bellwether_ingest`, not from Dylan's credentials or devices. Dylan is guilty of pressure, not the hack.

A harassing email then passes SPF, DKIM and DMARC but carries `X-Device: JB-LAPTOP-02` — Juniper's old laptop, the one in the closet. At 21:16, a confession appears on Dylan's account. The security alert names the same device. Juniper opens the cookie tin and finds the old laptop warm, its screen awake as `local`, with `account: dylan.weiss` and `post published` on the terminal.

**End hook:** Dylan's account was accessed from Juniper's machine; the machine was unplugged, closed, and in a closet.

### Chapter 5 — The Quick-Witted Escape

**Time:** winter, after the first school lockdown.
**Artifact:** Emily's scanned journal page; a local mirror of the Book of Truths.

Emily returns. She has been following the Bellwether story for the school paper. Her childhood puzzle — Mill Street station, locker 17 — leads Juniper to a hidden directory in the dump named `quiet_footprints`. It contains a local mirror of **The Book of Truths**, not the live site. The mirror hosts contradictory testimonies from a parent, a student, a teacher, Marcus Vale, and Nadia Roe.

Nadia's forty-seven-second video says: *The model isn't the secret. The signature is.* She is meeting a source at the station. If she does not come back, the room is under the factory.

Juniper and Emily visit the old Mill Street station after dark. Locker 17 holds a transit map and a phone in a scorched case. The map marks the factory and the line north. A man in a district coat arrives; they leave through the service exit. At home, the phone boots to Nadia's note: **IF I DON'T COME BACK, THE ROOM IS UNDER THE FACTORY. — N.R.**

**End hook:** the phone carries Nadia's warning, the map marks the factory, and Orion insists they do not go alone. The `WHO ARE YOU?` question remains reserved for the final QAZ contact at the end of Volume One.

### Chapter 6 — Juniper's Coded Message

**Time:** late winter.
**Artifact:** a honeypot transcript.

Juniper builds an authorized canary instead of a phishing trap. Devi gives her one staging import and forty minutes. The fake record is `NS-2027-0000-ALPHA / Mira Solano-Reyes / 13370 / 2027-02-13`; no real student data is used. Two days later, `svc_northstar_audit` queries the canary at 02:13 from `10.14.8.19`.

The attacker responds by copying the canary into a folder on Juniper's school drive and posting a threat from her account. The school locks down again. Marcus Vale calls it making things worse; Juniper calls it making them visible.

QAZ preserves a clean copy of the dump on the old laptop before the overwrite, with a matching hash and a two-line README: `# keep the quiet copy. / # the loud one is for them.` Juniper reads it as a taunt, not a rescue.

**End hook:** the message says `keep the quiet copy` and nothing that identifies the writer.

### Chapter 7 — Python for Beginners

**Time:** spring term; the week of the school board meeting.
**Artifact:** a lab handout with a deliberately broken verifier; a permission table; a manifest hash.

Juniper becomes a paid peer tutor in Ms. Rivera's CS 121 lab at Weyland. The class is her cover and her proof that she can still be useful without being trusted. Ms. Rivera's handout contains a verifier that is wrong in at least four ways: it opens files in text mode, skips subdirectories, follows symlinks, and records no metadata. Juniper explains the text-mode bug; Alex Cho, the polished senior work-study admin, finds the others. Alex has the access Juniper fears and a boring, logged alibi: the state debate tournament, a hotel receipt, and a badge log that places him elsewhere.

The assignment becomes `witness.py`: hash bytes in chunks, record mode, owner, group and size, walk without following links, skip sockets and devices, and store the manifest hash somewhere independent. Juniper demos it in class and writes the manifest hash on the whiteboard. At home, the same tool verifies the clean copy — and shows that its files are owned by `root` and locked read-only, which is not how a taunt behaves.

During the demo, a threat to the school board is sent from Juniper's student account. The relay log shows a token issued by `bellwether-session-03` twelve minutes after the demo began. Marcus Vale and the district's incident-response team arrive while the class is still in the room. They seize the workstation, her phone and her laptop, but not the whiteboard.

**End hook:** the school's incident response team arrives during the lab, and the hash stays on the board.

### Chapter 8 — Orion's Near-Death Experience

**Time:** spring; the Friday after the board meeting.
**Artifact:** a forged calendar invite; a mail relay token log.

Orion is helping Dr. Elias Ward test a power-quality logger at the old physical plant. A calendar invite appears to come from Ward, but the organizer address uses `weyland-lab.net` instead of the university's `weyland.edu`. Juniper notices the missing time zone and the lookalike domain; Orion explains them away, and she lets him go because she is tired of seeing traps everywhere. He finds Bay 2 dark, calls Ward, waits four minutes, and is struck by a hit-and-run car at the Service Drive crosswalk.

At St. Brendan's, Orion survives surgery. Emily arrives with a charger and notebook. Dylan arrives with a verified hotel alibi and her lawyer, which clears her of the car but not of the harm. Detective Ana Ruiz shows Juniper the raw invite: the display name is Ward, the envelope and authenticated user are Juniper's school account, and the session issuer is `bellwether-session-03`. The warrant also finds the dump and the board threat on her school drive, uploaded at 19:02 from the same session.

**End hook:** the forged invite was sent from Juniper's account, but the session token was minted on a Bellwether server.

### Chapter 9 — Trails of Codes

**Time:** spring, the week after the accident.
**Artifact:** a session graph; a process tree; a pipeline provenance record.

At Juniper's kitchen table, she, Emily and Orion build a graph from the canary log, the board threat, the forged invite, the upload and the hit-and-run. Dylan is cleared by the hotel alibi and device records; Orion is cleared because his account received the invite, his lab access was read-only, and the 01:47 export was issued by `svc_bellwether_ingest`. The Bellwether session connects the board threat, invite and upload; the local process is a separate node with no network sockets, no login shell and an install date before the harassment.

The clean dump yields the pipeline's `build-info.json`: builder `wren.voss`, commit `6f1c2a9e`, built at 02:13:07. The dispositions table carries Nadia Roe's alternative placement, signed by `wvoss` and approved by `selene.arden`; Marcus Vale's security incident is marked "media inquiry; do not retain." The cover-up is now a record, not a theory.

**End hook:** Nadia's file is published on the Book of Truths under Juniper's handle at 02:13. The police arrive with an arrest warrant.

### Chapter 10 — The Quiet Copy

**Time:** the last week of the school year.
**Artifact:** a hash manifest and a terminal transcript.

Juniper does not confront Dylan as the hacker. She confronts the record. Dylan gives her the one thing she can: a dated message that proves the harassment phrases were stolen from her old conversations. It clears Dylan of the hack and leaves her guilt intact.

The school and Northstar try to contain the leak. Juniper publishes the clean copy: not the fabricated dump, but the provenance, the hashes, the timestamps and the chain of custody. It is enough to force an investigation and not enough to solve the murder. Nadia's death is still an accident on paper.

Juniper is cleared of the cyberattack. Her identity is still compromised. The local session returns.

```text
[LOCAL SESSION: 127.0.0.1]
You are not the one they are looking for.
But you are the one they will blame.
Keep the quiet copy.
```

Juniper types the only question left.

```text
WHO ARE YOU?
```

The cursor blinks. The screen goes dark. End of Volume One.

## The false triangle, scene by scene

| Chapter | Dylan looks guilty because | Orion looks guilty because | The local session looks guilty because |
|---|---|---|---|
| 2 | She messages Juniper during the breach | His handle is in the access log | The dump appears on the local drive |
| 4 | The attacker quotes her private phrases | He has admin access to the lab | The local machine has a second process |
| 6 | A false confession is planted on her account | His token is reused in the honeypot | The clean copy is written locally |
| 8 | She arrives with a lawyer and an alibi | The forged invite is addressed to him | The session token is minted on a Bellwether server |
| 9 | Her old messages match the harassment | His device is at the lab | The process predates the harassment |

By Chapter Nine, each explanation fails for a different reason. The reader should feel the case reorganize, not simply receive a reveal.

## What to cut

- Repeated scenes of Juniper at the window, then at the screen, then at the window again.
- Instant IP tracing and "I found the server" solutions.
- The early Dylan apology that resolves the relationship before the plot needs it.
- Literal supernatural material. The gothic library becomes a virtual room in Volume Two.
- Repeated coding competitions. Keep one lab, one public demo, one failure.
- Generic speeches about stories, chapters, resilience or finding yourself.
- The idea that QAZ is a second stalker, a ghost, or a lesson Juniper has to earn by suffering.

## What to keep

- The heat, the rain, the cheap fan, the old house.
- BREEZE as a small, useful, imperfect thing.
- Dylan's charm and the specific texture of her control.
- Orion's literal kindness and his refusal to pretend certainty.
- Emily's puzzle and the phrase about quiet footprints.
- The necklace.
- The Python lab.
- The hospital corridor.
- The final local session.
- The question.

## Volume One ending contract

1. Dylan is cleared of the hack, not of the harm.
2. Orion is cleared and survives.
3. The local session is not explained.
4. QAZ is not named.
5. Nadia Roe's murder is still officially an accident.
6. The Bellwether cover-up is exposed enough to continue, not enough to close.
7. Juniper's identity is still stolen.
8. The last line is her question, not QAZ's answer.
