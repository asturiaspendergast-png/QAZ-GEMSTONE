# Chapter Three — Orion's Spark

**Status:** prose draft, continues from [Chapter Two](CHAPTER_TWO.md) · **Spoiler:** Volume One, Chapter Three
**Artifact:** a SQLite database with its WAL file; a vendored library with one changed line.

---

## 3.1 — The Working Copy

The lab was colder after dark.

Juniper came in with snow on her shoulders and a USB drive in her coat pocket. The drive was labeled **WORKING — COPY 2** in her mother's handwriting. The original evidence card was at home, inside the cookie tin, inside the closet, behind a box of winter boots. This was a copy. It had a hash. It was allowed to travel.

She had moved the old laptop there the morning after she found it running on the floor, because the desk drawer no longer felt private.

Orion was already at terminal seven.

He had not asked whether she was okay. He had not sent a paragraph of apology. He had sent one message that afternoon:

> I have the lab until ten. Bring the hash.

She respected that more than she wanted to admit.

"You came," he said.

"You sound surprised."

"I was prepared for you to cancel because your database was emotionally unavailable."

"My database has learned boundaries."

He smiled, but it was smaller than the smile in August. They had both been through the group chat since then. The room knew it.

Juniper put the drive on the table.

"Before we start," she said. "I'm not here to be your alibi."

"I know."

"And you're not here to be my rescuer."

"I know."

"You're here because you're good at reading systems, and I need a second pair of eyes."

Orion nodded slowly. "That's better than the alternative."

"What alternative?"

"The one where you pretend you don't need anyone and then get mad when someone offers."

Juniper looked at him.

"You're not going to make this easy."

"I'm not trying to make it hard. I'm trying to be accurate."

She plugged the drive into the lab machine. The lab was isolated from the school network but connected to the campus one, which meant it was not clean. She had already decided not to open the original here. The working copy was disposable. The hash was not.

```text
$ mkdir -p ~/work/nadia
$ cp -r /media/juniper/WORKING/nadia_roe ~/work/nadia/
$ sha256sum ~/work/nadia/nadia_roe/README.txt
f3a1c8e6b2d4f7a9c1e3b5d7f9a2c4e6b8d0f2a4c6e8b1d3f5a7c9e0b2d4f6a8  README.txt
$ stat -c '%y %n' ~/work/nadia/nadia_roe/README.txt
2026-03-12 18:04:11.000 -0400 /home/bridge/jbreeze/work/nadia/nadia_roe/README.txt
```

"Working copy," Orion said. "Good."

"I'm not an idiot."

"I didn't say you were."

"You were thinking it."

"I was thinking that the last time you opened this, you used `-maxdepth 2`."

Juniper stopped.

She had used `-maxdepth 2` in Chapter Two. She had listed the files under `nadia_roe` and stopped when the list looked complete. It had looked complete because she had told it where to stop.

"So did you find something?" she asked.

"I found what you didn't list."

He turned the terminal toward her.

```text
$ find nadia_roe -maxdepth 4 -type f -printf '%s\t%p\n' | sort -n
668     nadia_roe/school_board_emails/2026-02-19.eml
711     nadia_roe/school_board_emails/2026-03-02.eml
812     nadia_roe/README.txt
902     nadia_roe/school_board_emails/2026-03-11.eml
1904    nadia_roe/interview_2026-03-14.txt
4021    nadia_roe/dispositions.csv
32768   nadia_roe/db/bellwether.db-shm
3563520 nadia_roe/db/bellwether.db
8589312 nadia_roe/db/bellwether.db-wal
```

There it was.

A database. Three files. The first pass had stopped one directory above it.

Juniper felt the floor shift under her.

"I looked at the folder," she said. "I read the README. I read the transcript."

"You read the files you could see. You didn't list the directory."

"I did list the directory."

"You listed the top level."

She looked at the screen. The `db` directory had been there the whole time. She had not seen it because she had asked a question with a boundary and then treated the answer as the whole world.

"That's a bad habit," she said.

"It's a human habit."

"Don't be generous. I'm angry at myself."

"Then be angry at the command, not the person who typed it."

She looked at him.

"That's the most Orion thing you've ever said."

"I've been practicing."

## 3.2 — The Database in the Wall

They copied the database and its two companions into a working folder.

```text
$ mkdir -p ~/work/db
$ cp nadia_roe/db/bellwether.db* ~/work/db/
$ sha256sum ~/work/db/bellwether.db*
9c1e3b5d7f9a2c4e6b8d0f2a4c6e8b1d3f5a7c9e0b2d4f6a8c1e3b5d7f9a2c4e  bellwether.db
4e6b8d0f2a4c6e8b1d3f5a7c9e0b2d4f6a8c1e3b5d7f9a2c4e6b8d0f2a4c6e8b1  bellwether.db-shm
2a4c6e8b1d3f5a7c9e0b2d4f6a8c1e3b5d7f9a2c4e6b8d0f2a4c6e8b1d3f5a7c9  bellwether.db-wal
```

"Don't delete the WAL," Orion said. "And don't open the database from the evidence card."

"I know."

"I'm saying it out loud so the room knows."

The lab was empty except for them and a projector that hummed even when it was off.

Juniper opened the database read-only.

```text
$ sqlite3 -uri 'file:/home/bridge/jbreeze/work/db/bellwether.db?mode=ro'
SQLite version 3.45.1 2024-01-30 16:01:20
Enter ".help" for usage hints.
sqlite> .tables
dispositions  ingest_runs  scores  students
```

Four tables. No names. No addresses. No photographs. Just rows.

```text
sqlite> .schema students
CREATE TABLE students (
  student_id TEXT PRIMARY KEY,
  cohort TEXT NOT NULL,
  score REAL NOT NULL,
  disposition TEXT NOT NULL,
  updated_at TEXT NOT NULL
);
```

"That's it?" Orion said.

"That's the whole machine. A number with a student attached."

She counted the rows.

```text
sqlite> SELECT COUNT(*) FROM students;
18422
```

Eighteen thousand four hundred and twenty-two.

The number was familiar. Chapter Two's access log had said `rows=18422`. She had read it as a quantity. Here it was as people.

She grouped them by disposition.

```text
sqlite> .mode column
sqlite> .headers on
sqlite> SELECT disposition, COUNT(*) AS n
   ...> FROM students
   ...> GROUP BY disposition
   ...> ORDER BY n DESC;
disposition         n
-----------------  -----
none               17216
counseling_referral  402
transferred          188
records_hold          97
alternative          61
unknown               43
review               415
```

Juniper looked at the numbers for a while.

"One thousand two hundred and six students got something other than `none`," she said.

"One thousand two hundred and six decisions."

"Or six hundred and sixty-three times a model made a guess and a person signed it."

Orion leaned closer to the screen.

"What's `ingest_runs`?"

She opened the schema.

```text
sqlite> .schema ingest_runs
CREATE TABLE ingest_runs (
  run_id TEXT PRIMARY KEY,
  started_at TEXT NOT NULL,
  source_host TEXT NOT NULL,
  rows_in INTEGER NOT NULL,
  rows_out INTEGER NOT NULL,
  operator TEXT NOT NULL
);
```

"Every time the system pulled data in," she said. "Where it came from. Who ran it."

She queried the most recent runs.

```text
sqlite> SELECT run_id, started_at, rows_in, rows_out, operator
   ...> FROM ingest_runs
   ...> ORDER BY started_at DESC
   ...> LIMIT 5;
run_id        started_at            rows_in  rows_out  operator
------------  --------------------  -------  --------  ---------------------
6f1c2a9e...   2026-03-14T02:13:07Z  18422    1206      svc_bellwether_ingest
...
```

"`svc_bellwether_ingest`," Orion read. "A service account."

"Not a person."

"Not a person with a name, anyway."

Juniper sat back. The chair creaked.

"The dispositions table has 1,206 rows," she said. "The students table has 18,422. The run says 18,422 in and 1,206 out."

"So the system didn't just score everyone. It filtered them."

"It selected the ones it wanted to move."

Orion was quiet for a moment.

"Can you see the source host?"

She had not selected that column. She had been looking at the shape of the thing, not the door.

She ran the query again.

```text
sqlite> SELECT run_id, started_at, source_host, operator
   ...> FROM ingest_runs
   ...> ORDER BY started_at DESC
   ...> LIMIT 3;
run_id        started_at            source_host                                  operator
------------  --------------------  -------------------------------------------  ---------------------
6f1c2a9e...   2026-03-14T02:13:07Z  bellwether-ingest-01.northstar.internal      svc_bellwether_ingest
...
```

The hostname sat on the screen like a piece of furniture that had not been there a second ago.

`bellwether-ingest-01.northstar.internal`.

"Northstar's internal network," Juniper said.

"Not a cloud vendor. Not a district server. An internal host."

"Bellwether was supposed to be a pilot. A dashboard. A vendor product."

"That's a machine with a name and a room."

Juniper wrote the hostname in her notebook. Then she underlined it twice.

"Maybe it's a staging server," Orion said. "A test box. A old hostname in a config."

"Maybe."

"You don't believe that."

"I believe a database that was supposed to be a dashboard has an ingestion server with a service account and a name we were never given."

She looked at the screen.

"And I believe someone tried to delete the table that would have told us who used it."

Orion frowned. "What table?"

She had not told him yet. She opened a second terminal and ran `strings` against the WAL.

```text
$ strings ~/work/db/bellwether.db-wal | grep -iE 'ingest|user|host' | head -20
ingest_users
svc_bellwether_ingest
bellwether-ingest-01.northstar.internal
...
```

The table was not in `.tables`. It was not in the schema. It existed only in the write-ahead log, in the pages SQLite had not yet overwritten.

"There was a users table," Orion said.

"There was a users table."

"Someone deleted it."

"Someone deleted the table. They didn't delete the log."

Orion looked at her.

"That's the first thing that's made me feel like we're not crazy."

"We're not crazy. We're late."

## 3.3 — The Quiet Library

They took a break at nine.

The coffee machine was still broken. Orion had brought a thermos and two paper cups. The coffee was too strong and had a faint taste of burnt sugar. Juniper drank it because it was warm and because he had brought it.

They sat on the floor with their backs against the table.

"You should tell me what happened at your house," he said.

Juniper looked at the cup.

"The laptop booted itself."

"While you were out?"

"While it was unplugged. In a drawer. It logged in as `local` and verified the copy."

Orion did not say anything for a moment.

"That's not a remote session," he said.

"No."

"That's not someone on the network."

"No."

"That's something on the machine."

"Yes."

He looked at the ceiling.

"Okay," he said.

"Okay?"

"I'm not going to tell you it's impossible. I'm going to tell you it's bad."

"That's a very scientific response."

"I'm trying."

She almost smiled.

"Thank you."

"For what?"

"For not making me prove it before you believed it."

Orion turned the cup in his hands.

"I believe that you saw what you saw," he said. "I don't know what it means. That's different."

"I know."

"It's also the only honest version."

Juniper looked at him. The lab lights made his face look tired. He had been at the lab since six. He had not asked her to leave.

"I have to show you something," she said.

She opened her laptop and went to the BREEZE repository. It was the new laptop, the one she had bought after the old one started waking up. The repository was a clean clone. She had not opened the old one in days.

She searched for a phrase.

```text
$ grep -RIn 'confession' .
vendor/quietlog/__init__.py:3:# a copy is not a confession.
```

She opened the file.

```python
# quietlog — a small logging helper
# a copy is not a confession.
# keep the original.
```

"That's the line," Orion said.

"It's the line from my manifest."

"Maybe the maintainer likes it."

"That's what I thought."

She opened the package's origin file.

```text
$ cat vendor/quietlog/ORIGIN.sha256
6b8d0f2a4c6e8b1d3f5a7c9e0b2d4f6a8c1e3b5d7f9a2c4e6b8d0f2a4c6e8b1  quietlog-0.4.2.tar.gz
$ sha256sum vendor/quietlog/__init__.py
9d3f5a7c9e0b2d4f6a8c1e3b5d7f9a2c4e6b8d0f2a4c6e8b1d3f5a7c9e0b2d4
```

The hashes did not match.

Orion leaned over.

"The file was modified after you vendored it."

"Or before."

"Before, the origin hash would match. It doesn't."

Juniper stared at the two strings. The difference was not a story. It was a fact. Someone had opened her dependency and changed it.

"Who edits a logging library?" Orion asked.

"Someone who wants to leave a message."

"Or someone who wants you to think that."

"That's the problem."

She closed the laptop.

"The local process isn't a ghost," she said. "It writes files. It edits code. It boots a machine. It knows my idioms."

"It knows your voice."

"No. It knows a voice I recognize."

Orion looked at her.

"You've seen it more than once."

"Yes."

"Are you going to tell me where?"

Juniper thought about the prologue. The cursor moving. The manifest. The line in the lab README. The laptop waking in the drawer. The same cadence everywhere.

"I don't know where it comes from," she said. "I know it's been in my machine since August. I know it made a copy of BREEZE before I did. I know it's editing my dependencies. I know it doesn't show up in `ps`."

"That's a list of facts."

"Yes."

"What's the theory?"

"I don't have one."

"Good."

She looked at him.

"You're not going to tell me to go to the police?"

"With what? A hash mismatch and a laptop that woke up?"

"They'd take the laptop."

"They'd take the laptop and give you a form. You'd lose the only clean copy you have."

Juniper nodded.

"That's what I thought."

"I'm not saying don't go. I'm saying don't go empty."

He stood up and offered her a hand. She took it.

"Come on," he said. "Let's finish the database."

## 3.4 — The Necklace

They finished at ten.

The database had given them the hostname, the service account, the 18,422 rows, the 1,206 dispositions, and a deleted users table that existed only in the WAL. They had hashed every output. Orion had written a small Python script to export the queries as CSV, and Juniper had checked the row counts by hand because she did not trust a script she had not written.

"You're going to be impossible to work with," he said.

"I'm thorough."

"You're paranoid with documentation."

"That's the same thing."

"No. Paranoid is a mood. Documentation is a file."

She laughed.

They packed up. The lab lights clicked off in rows. The hallway was cold. Outside, snow had started again, thin and steady, the kind that did not stick to the road but made the air look full.

Orion walked her to the bus stop.

He was quiet for a block. Then he reached into his bag.

"I got you something."

Juniper stopped.

"That's a sentence I don't know how to hear."

"I know."

He took out a small box. It was not wrapped. The cardboard was soft at the corners.

"You don't have to open it," he said. "You don't have to wear it. I saw it before the group chat. I saw it in October, actually, and I didn't buy it because I thought it would be weird. Then I thought, it's already weird. So."

"You're selling this very well."

"I'm not selling it. I'm explaining it."

She opened the box.

A thin silver chain. A crescent moon. A tiny star set just outside the curve.

Juniper looked at it for a long time.

"It's beautiful," she said.

"You don't have to—"

"I know."

She took it out of the box. The metal was cold. She held it in her palm.

"Dylan used to give me things," she said.

Orion did not move.

"Nothing expensive. Small things. A book I mentioned once. A keychain. A phone case. After a while, every gift felt like a receipt. Like she was keeping track of how much I owed her."

"That's not what this is."

"I know."

"Do you?"

She looked at him.

"I'm trying to."

"That's enough."

He took the chain and turned her around. His fingers were cold against the back of her neck. He fumbled the clasp once, then got it.

"Sorry," he said. "I've never done this before."

"Put a necklace on someone?"

"Put a necklace on someone without making it a thing."

"It's already a thing."

"I know."

She turned around. The crescent sat against her collarbone.

"How does it look?"

"Like you're wearing a necklace."

"That's a terrible answer."

"I'm nervous."

"Good."

She kissed him.

It was brief and cold and a little off-center. When she pulled back, he blinked.

"That was—"

"Don't," she said.

"I was going to say nice."

"Liar."

"I was going to say we can iterate."

She laughed so hard she had to put her hand on his arm.

"You're unbearable."

"I'm accurate."

She kissed him again, longer this time. The snow moved around them. The bus came around the corner with its headlights on, and they stepped apart, and neither of them said anything about the timing.

Her phone buzzed.

Dylan.

> I heard you were at the lab with the first-year. Be careful.

Juniper looked at the message. The old fear moved in her chest, familiar and unwelcome. She did not answer. She took a screenshot, exported it, and put the phone away.

"Everything okay?" Orion asked.

"Not yet."

"Fair."

The bus doors opened.

"Thursday?" he said.

"Thursday."

She got on. He waited until the bus pulled away.

## 3.5 — The Host That Shouldn't Exist

At home, Juniper did not go to sleep.

She sat at the new laptop with the working copy of the database open. The old laptop was in the closet, inside the cookie tin, inside the box of winter boots. She had not turned it on since the night it woke up.

She opened the database read-only again.

```text
$ sqlite3 -uri 'file:/home/juniper/work/db/bellwether.db?mode=ro'
sqlite> .mode column
sqlite> .headers on
sqlite> SELECT run_id, started_at, source_host, operator
   ...> FROM ingest_runs
   ...> ORDER BY started_at DESC
   ...> LIMIT 3;
run_id        started_at            source_host                                  operator
------------  --------------------  -------------------------------------------  ---------------------
6f1c2a9e...   2026-03-14T02:13:07Z  bellwether-ingest-01.northstar.internal      svc_bellwether_ingest
...
```

She copied the hostname into her notebook, then into a text file, then into the search box of her own archive.

```text
$ grep -RIn 'bellwether-ingest-01' ~/work/nadia
nadia_roe/db/bellwether.db-wal: binary file matches
nadia_roe/school_board_emails/2026-03-02.eml:4:Subject: ingest-01 maintenance
```

She opened the email.

```text
From: Marcus Vale <m.vale@northstar-assessment.example>
To: Selene Arden <s.arden@northstar-assessment.example>
Date: Mon, 02 Mar 2026 08:14:22 -0500
Subject: ingest-01 maintenance

The pilot dashboard is public-facing. The ingestion host is not.
Keep the two separate in the district communication.

If anyone asks, the data is processed by the vendor cloud.
```

Juniper read it twice.

The email was dated March 2. Nadia's interview was March 14. Nadia died in March.

The pilot dashboard was public. The ingestion host was not. The district had been told the data was processed in a vendor cloud. The email said otherwise.

She looked at the hostname again.

`bellwether-ingest-01.northstar.internal`.

It was not a cloud. It was a machine with a name, an operator, and a maintenance window. A machine someone had built in a room and then described as a cloud so no one would ask where the room was.

Juniper picked up her phone and texted Orion.

> It's not a cloud host.

He answered quickly.

> I know.

> It's a machine in a room.

> I know that too.

She looked at the necklace in the mirror. The crescent caught the light from the screen.

Then she typed:

> We need to find the room.

The cursor blinked.

On the old laptop, in the closet, inside the cookie tin, inside the box of winter boots, a fan spun up.

---

## Casebook Page — Read the Database, Keep the WAL

*Optional field note. The chapter works without it.*

### First, identify the files

```text
$ file nadia_roe/db/bellwether.db
nadia_roe/db/bellwether.db: SQLite 3.x database, last written using SQLite version 3045001
$ ls -lh nadia_roe/db/
-rw-r--r-- 1 juniper juniper 3.4M Mar 14  2026 bellwether.db
-rw-r--r-- 1 juniper juniper  32K Mar 14  2026 bellwether.db-shm
-rw-r--r-- 1 juniper juniper 8.2M Mar 14  2026 bellwether.db-wal
```

A SQLite database is not one file. The `-wal` file holds pages committed since the last checkpoint. The `-shm` file is shared memory used by readers and writers. If you copy only the `.db`, you can lose the most recent rows.

### Open read-only

```text
$ sqlite3 -uri 'file:bellwether.db?mode=ro'
sqlite> .tables
sqlite> .schema ingest_runs
sqlite> .mode column
sqlite> .headers on
sqlite> SELECT disposition, COUNT(*) AS n
   ...> FROM students
   ...> GROUP BY disposition
   ...> ORDER BY n DESC;
```

`-uri` tells the SQLite shell to interpret the `file:` prefix and the `?mode=ro` parameter as a URI, not as part of a filename.

`mode=ro` is not a suggestion. It prevents an accidental `UPDATE`, `DELETE` or schema change on a file you may need to preserve.

### Read the log when the table is gone

```text
$ strings bellwether.db-wal | grep -iE 'ingest|user|host' | head -20
```

`strings` shows printable runs in a binary file. It is not a recovery tool, and it is not proof of a full table. It is a reason to preserve the WAL and ask a better question.

### Hash before and after

```text
$ sha256sum bellwether.db*
$ stat -c '%y %n' bellwether.db*
```

Record the hash and the timestamp. If the file changes, you need to know when and why. If you cannot explain the change, you cannot explain the evidence.

### Shortcuts

| Shortcut | Use |
|---|---|
| `Tab` | complete a path or table name |
| `Ctrl+R` | search command history |
| `Ctrl+L` | clear the screen without losing scrollback |
| `Ctrl+U` | clear the line before the cursor |
| `!!` | repeat the last command |
| `!$` | reuse the last argument |

### What Juniper did right

She used a working copy, not the evidence card. She opened the database read-only. She copied the database and both sidecar files. She hashed the copy. She checked the email against the database rather than trusting either alone.

### What to refuse

- Do not open evidence on a networked lab machine when you can avoid it.
- Do not delete `-wal` or `-shm` to make a database "clean."
- Do not run `.recover` or `VACUUM` on the original.
- Do not publish student rows because the schema makes them easy to count.
- Do not treat a hostname as a location until you can verify it.

### Safe drill

Build a synthetic database. Do not use real student data.

```text
$ mkdir -p ~/lab/ch3
$ sqlite3 ~/lab/ch3/bellwether.db
sqlite> CREATE TABLE students (
   ...>   student_id TEXT PRIMARY KEY,
   ...>   score REAL,
   ...>   disposition TEXT
   ...> );
sqlite> INSERT INTO students VALUES ('S-001', 0.91, 'transferred');
sqlite> INSERT INTO students VALUES ('S-002', 0.42, 'none');
sqlite> SELECT disposition, COUNT(*) FROM students GROUP BY disposition;
sqlite> .quit
$ sqlite3 -uri "file:$HOME/lab/ch3/bellwether.db?mode=ro" '.tables'
```

### Rules

- Preserve the original. Work on a copy.
- Read-only until you have a reason to write.
- A deleted table is not gone until the pages are gone.
- A hostname is a lead. A room is a fact.
