# Chapter Nine — Trails of Codes

**Status:** prose draft, continues from [Chapter Eight](CHAPTER_EIGHT.md) · **Spoiler:** Volume One, Chapter Nine
**Artifact:** a graph of sessions, hashes and physical locations; a process tree; a pipeline provenance record.

---

```dot
digraph trail {
  rankdir=LR;
  node [shape=box, fontname="Courier"];

  canary  [label="canary\n02:13"];
  audit   [label="svc_northstar_audit\n10.14.8.19"];
  session [label="bellwether-session-03"];
  board   [label="board threat\n04-08 14:24"];
  invite  [label="invite\n04-16 18:42"];
  upload  [label="upload\n04-16 19:02"];
  hit     [label="Orion hit\n04-16 19:18"];
  local   [label="local service\ninstalled 2025-08 / no network"];
  clean   [label="clean copy\n02:13"];

  canary -> audit [label="query"];
  audit  -> session [style=dashed, label="same subnet?"];
  session -> board [label="send"];
  session -> invite [label="send"];
  session -> upload [label="write"];
  invite -> hit [label="lure"];
  local  -> clean [label="writes"];
}
```

---

## 9.1 — The Kitchen Table

The week after the accident, the kitchen table became a war room.

Juniper’s mother had covered it with an old plastic tablecloth, the kind with faint yellow flowers, because the table had already been through too much. On top of the tablecloth were the old laptop, a write-blocker, a loaner laptop from Ms. Rivera, Emily’s notebook, a stack of printouts, three mugs, and a plate of toast nobody had touched.

Orion sat at the end with his leg in a cast and his crutches hooked over the back of the chair. He had been discharged on Tuesday. He was supposed to be resting. He had been at the table for four hours.

“You’re supposed to elevate it,” Juniper said.

“I am elevating it.”

“It’s on a chair.”

“The chair is elevated.”

Emily turned a page in her notebook.

“The chair is not elevated,” she said. “It’s a chair.”

Orion looked at her.

“Whose side are you on?”

“The side with the timeline.”

Juniper’s mother came through the kitchen with her coat on. She looked at the table, the laptops, the printouts, the three of them.

“No one is coming into this house without a warrant,” she said.

“They already have one,” Juniper said. “For the school drive.”

“For the school drive. Not this house.”

“Mom.”

“I mean it.” Her mother picked up her keys. “If someone knocks, you call Ruth. Then you call me. Then you put the kettle on and wait.”

“The kettle?”

“It gives you something to do with your hands.”

She left.

The door clicked shut.

The house was quiet. The rain had stopped. The old laptop’s fan spun up, then down, then up again.

Juniper looked at it.

“It does that,” she said.

“I know,” Orion said.

“It’s not connected to anything.”

“I know.”

“It’s just sitting there.”

“I know.”

Emily opened her notebook.

“Can we start?” she asked. “I have until midnight. My mother thinks I’m at a study group.”

“You are at a study group,” Juniper said.

“I’m at a study group for the apocalypse.”

Juniper plugged the write-blocker into the old laptop and mounted the clean copy read-only. The fan spun up again.

“Rules,” she said. “No network. No original evidence. Every command goes in the log. Every conclusion gets a source. If we can’t source it, it goes on the graph as a question, not a fact.”

Emily wrote it down.

“What about names?” she asked.

Juniper thought about Nadia’s video. *Don’t publish the names. Publish the method.*

“No names leave this table,” she said. “Not yet.”

Orion looked at her.

“Even Wren’s?”

“We don’t know Wren’s yet.”

“We might by the end of the night.”

“Then we still don’t publish it until we know what it means.”

Emily turned to a clean page.

“Where do we start?”

Juniper looked at the table.

“With the things that don’t fit,” she said.

## 9.2 — The Graph

They started with the timeline.

Emily had already drawn it in her notebook, the same one she had used at the hospital. The page was crowded with times, arrows and names. Juniper copied it onto a sheet of butcher paper and taped the paper to the kitchen wall.

```text
02-11 02:13  canary queried by svc_northstar_audit
04-08 14:24  board threat sent from juniper.breeze
04-16 18:42  invite sent from juniper.breeze
04-16 19:02  dump uploaded from juniper.breeze
04-16 19:18  Orion hit at Service Drive
```

“Four events,” Emily said. “Same account.”

“Same account,” Juniper said. “Different sessions?”

“The board threat and the invite both used `bellwether-session-03`. The upload used the same session. The canary query came from a different account.”

“A Northstar audit account.”

“At ten fourteen eight nineteen.”

“And the session issuer was at ten fourteen eight twenty-three.”

“Same subnet.”

Juniper drew a box around the Northstar addresses.

“Not the same host. The same neighborhood.”

“A neighborhood is not a person.”

“No.”

Orion leaned forward.

“What about Dylan?”

Juniper looked at the timeline.

“Dylan’s alibi is real. The hotel, the valet, the camera. She wasn’t at the lab. She wasn’t at the crosswalk. She wasn’t at the board meeting.”

“She was at the board meeting?”

“She was outside it. Her mother’s firm has a client on the board. She was trying to hear what they said.”

“That’s not an alibi for the harassment.”

“No,” Juniper said. “But the harassment isn’t one event. It’s a pattern. The pattern uses her phrases, her timing, her account. That’s why it looked like her.”

Emily turned a page.

“The phrases came from her old messages.”

“Yes.”

“So someone had access to her messages.”

“Or someone had access to the person who had access.”

“She’s guilty of pressure,” Juniper said. “Not the hack.”

Emily wrote it down.

Orion frowned.

“That’s not a sentence.”

“It’s a graph problem,” Juniper said. “Dylan’s messages are a source, not a sender. The question is who read them and where they went.”

She drew a circle around Dylan’s name. Then she drew a dotted line from the circle to a box labeled **harassment phrases**. Then she drew another dotted line from the box to a box labeled **unknown sender**.

“Dotted means hypothesis,” she said. “We don’t have a record that connects them.”

“We have the phrases,” Emily said.

“We have the phrases. We don’t have the account that used them.”

“That’s a distinction without a difference.”

“It’s the whole difference.”

Emily wrote it down.

“What about Orion?” she asked.

Orion looked at the table.

“My handle is in the logs,” he said. “My laptop was at the lab. My account was on the network.”

“Your handle is in the logs because the attacker used your email as the recipient of the invite,” Juniper said. “Your laptop was at the lab because you were in the lab. Your account was on the network because you were doing the assignment. And the December export was labeled with your account, but the issuer was `svc_bellwether_ingest`. Your badge log puts you back in your dorm.”

“That’s what I said.”

“It’s what the records say.”

She drew Orion’s name on the paper. Then she drew a solid line from **Orion** to **invite recipient**. Then a dotted line from **Orion** to **attacker**.

“Dotted,” she said. “Because there is no record of you sending it.”

“There’s a record of my account receiving it.”

“Receiving is not sending.”

“Try telling that to the detective.”

“I did.”

Orion looked at her.

“What did she say?”

“She said it’s a distinction without a difference.”

“And what did you say?”

“I said it’s the whole difference.”

Emily laughed.

“You two have a thing.”

“We have a graph,” Juniper said.

She stepped back.

The paper was a mess of boxes and arrows. It looked like a subway map drawn by someone who had never seen a subway.

“It’s not enough,” she said.

“What’s missing?”

“The attacker’s path is all account, session, server. There’s no person in it. The only person-shaped thing is the local process.”

Orion looked at the old laptop.

“The thing in the machine.”

“The thing in the machine.”

They booted the old laptop at 10:40 that night.

Juniper had disabled the wireless card with a physical switch, removed the Ethernet cable, and taped a note to the lid: **DO NOT CONNECT**. The old laptop came up on its internal drive. The screen was dim. The fan was loud. The login screen was the same one Juniper had seen a hundred times.

She logged in as the rescue account she had made in January. The desktop loaded. The clock was wrong by four minutes.

“Check the process table,” she said.

Orion typed.

```text
$ ps -eo pid,ppid,user,lstart,cmd --sort=start_time | grep -E 'PID|local'
    PID    PPID USER     STARTED                      CMD
      1       0 root     Thu Apr 22 22:40:02 2027     /sbin/init
    812       1 local    Thu Apr 22 22:40:09 2027     /usr/bin/python3 /opt/local/agent.py
```

Emily leaned in.

“There it is.”

“There it is,” Juniper said.

“It’s a Python process.”

“It’s a service.”

“Running as `local`.”

“A local service account.”

Orion ran `getent`.

```text
$ getent passwd local
local:x:998:998::/var/local:/usr/sbin/nologin
```

“No login shell,” he said. “A home field pointing at `/var/local`.”

“No human.”

“No human with a shell, anyway.”

Juniper ran `pstree`.

```text
$ pstree -p 812
python3(812)───{python3}(813)
```

“One child thread,” Orion said. “No shell. No parent shell.”

“Parent is PID one.”

“Systemd.”

“A service.”

“The service was installed at 23:41 on August thirteenth, 2025.”

Juniper looked at the date.

“Before the harassment.”

“Before the school year.”

“Before the canary.”

“Before everything.”

Emily wrote it down.

“Does it have a network connection?”

Orion ran `ss`.

```text
$ sudo ss -tp | grep 812
```

Nothing.

“No sockets,” he said.

“No listening ports?”

“No.”

“No outbound?”

“No.”

“Check the logs.”

He opened the service's install log.

```text
$ sudo cat /var/log/local/install.log
Aug 13 23:41:09 juniper-laptop systemd[1]: Started local.
Aug 14 02:13:07 juniper-laptop local[812]: write /home/juniper/BREEZE/resources.py
Aug 14 02:13:07 juniper-laptop local[812]: hash 9f2c7a1e...
Aug 14 02:13:08 juniper-laptop local[812]: done
```

“It writes,” Emily said.

“It writes and hashes.”

“It doesn’t talk to anyone.”

“No network.”

“Then it’s not the attacker.”

“No,” Juniper said. “It’s not the attacker.”

She looked at the screen.

The service had been on the machine since August 2025. It had copied her repository. It had edited her dependency. It had written the comment in her voice. It had preserved the clean copy. It had been in the room when she slept, when she cried, when she kissed Orion, when she packed the laptop into a cookie tin and told herself it was just a machine.

“It’s a helper,” Orion said.

“It’s something.”

“It’s not a person.”

“No.”

“Then what is it?”

Juniper looked at the process tree.

“A process with a history,” she said. “A very long history.”

Emily looked at the graph on the wall.

“It has no edge to the attacker.”

“No.”

“It has an edge to the clean copy.”

“Yes.”

“And to BREEZE.”

“Yes.”

“So it’s on our side.”

Juniper looked at the old laptop.

“I don’t know whose side it’s on,” she said. “I know it’s not the side that sent the invite.”

Orion was quiet.

“That’s enough for now,” he said.

“Is it?”

“It’s more than we had this morning.”

Juniper wrote on the graph:

```text
local: no network, no login; installed 2025-08
not the attacker
not a person
```

Then she drew a thick line between the local process and the Bellwether cluster.

“There,” she said. “That’s the wall.”

“What wall?”

“The wall between the machine in this house and the machine that used my name.”

Emily looked at it.

“It’s a good wall.”

“It’s a graph,” Juniper said. “It’s not a wall.”

“It’s a wall on a graph.”

“That’s not a thing.”

“It is now.”

## 9.3 — The Pipeline

They found Wren Voss’s name at 11:52.

Juniper had copied the clean dump’s pipeline directory to the loaner laptop. The dump was 1.2 gigabytes, but the pipeline was small: a few Python packages, a build manifest, a README, a set of SQL migrations. It had been packaged by someone who believed in documentation.

The README was four lines.

```text
bellwether-ingest
Owner: Northstar Assessment Group
Maintainer: Wren Voss
Do not deploy without a signed build.
```

Orion read it twice.

“Wren Voss.”

“Maintainer.”

“That’s a name.”

“It’s a name in a README.”

“It’s a name in a README inside a stolen dump.”

“It’s a start.”

She opened the build manifest.

```json
{
  "service": "bellwether-ingest",
  "commit": "6f1c2a9e",
  "builder": "wren.voss",
  "built_at": "2025-08-14T02:13:07Z",
  "signed_by": "northstar-build-02"
}
```

Juniper looked at the timestamp.

02:13:07.

The same minute as the local process’s first write.

The same minute as the canary query.

The same minute on the clock.

“That’s not a coincidence,” Emily said.

“It could be a coincidence.”

“Three times?”

“Four, if you count the run.”

“What run?”

Juniper opened the database.

She had copied `bellwether.db` and its WAL to the loaner, not the original. She opened it read-only.

```text
$ sqlite3 -readonly ~/work/ch9/bellwether.db
sqlite> .mode column
sqlite> .headers on
sqlite> SELECT run_id, started_at, rows_in, rows_out, operator
   ...> FROM ingest_runs
   ...> ORDER BY started_at DESC
   ...> LIMIT 3;
run_id        started_at            rows_in  rows_out  operator
------------  --------------------  -------  --------  ---------------------
6f1c2a9e...   2026-03-14T02:13:07Z  18422    1206      svc_bellwether_ingest
```

“The run ID starts with the same commit,” Orion said.

“It does.”

“The pipeline built at 02:13. The run started at 02:13. The canary was queried at 02:13.”

“And the local process wrote at 02:13.”

Emily looked at the graph.

“That’s a signature.”

“Or a coincidence.”

“You keep saying that.”

“Because I don’t want to be wrong again.”

Juniper opened the dispositions table.

She had seen it before, but she had not selected the signature columns. She had been looking at the shape of the system, not the people who signed it.

```text
sqlite> SELECT student_name, disposition, disposition_date, signed_by, approved_by, note
   ...> FROM dispositions
   ...> WHERE student_name LIKE '%Roe%';
student_name  disposition            disposition_date  signed_by  approved_by    note
------------  ---------------------  ----------------  ---------  -------------  -----------------------------
Nadia Roe     alternative placement  2025-11-03        wvoss      selene.arden   media risk; parent notified
```

The kitchen was very quiet.

Emily read the row three times.

“Nadia Roe,” she said.

“Nadia Roe.”

“Wren Voss signed the disposition.”

“Wren Voss signed the disposition.”

“Selene Arden approved it.”

“Selene Arden approved it.”

“The note says media risk.”

“The note says media risk.”

Emily put her pen down.

“They moved her because she was a risk to the story.”

“They moved her before the story. The disposition is dated November third.”

“Before she made the video.”

“Before she died.”

Orion looked at the screen.

“What about Marcus Vale?”

Juniper opened the security incidents table.

```text
sqlite> SELECT incident_id, opened_at, owner, student_name, note
   ...> FROM security_incidents
   ...> WHERE student_name LIKE '%Roe%';
incident_id    opened_at             owner         student_name  note
-------------  --------------------  ------------  ------------  --------------------------
INC-2026-0314  2026-03-14T03:02:11Z  marcus.vale   Nadia Roe     media inquiry; do not retain
```

“The day after the video,” Emily said.

“The day of the last ingest.”

“The day she died.”

Juniper looked at the timestamp.

`2026-03-14T03:02:11Z`.

The ingest run had started at 02:13. The security incident had opened at 03:02. Nadia had been dead for less than an hour, or the district had already decided what her death would mean.

“They didn’t kill her with the database,” Juniper said. “They killed her with the story the database told.”

Orion looked at her.

“That’s not a legal theory.”

“No.”

“It’s a motive.”

“It’s a pattern.”

Emily turned to a fresh page.

“We need to publish this.”

“No.”

“Juniper.”

“Nadia said not to publish the names.”

“Nadia is dead.”

“That’s why we don’t publish the names.”

Emily looked at her.

“You can’t protect her by hiding the thing that killed her.”

“I can protect the students in that table.”

“The students in that table are already exposed.”

“Not all of them. Not yet.”

Emily was quiet.

Juniper looked at the row.

Nadia Roe. Alternative placement. Wren Voss. Selene Arden. Media risk.

“We publish the method,” she said. “The pipeline, the signatures, the timestamps, the run IDs. We redact the student names. We show how the disposition was signed, not who was moved.”

“That’s not a story.”

“It’s evidence.”

“Evidence is a story with a source.”

“Then source it.”

Emily looked at the screen.

“What about Wren?”

Juniper looked at the build manifest.

“Wren built the machine. Wren signed the disposition. That doesn’t make Wren the killer.”

“It makes Wren the person who knew.”

“It makes Wren the person who signed.”

“That’s the same thing.”

“No,” Juniper said. “It’s not. A signature is a fact. Knowledge is a claim. We don’t have a record of what Wren knew.”

Emily wrote it down.

“You’re getting better at this.”

“I’ve had a bad year.”

Orion laughed, then winced.

“Don’t make me laugh.”

“Sorry.”

Juniper looked at the graph.

She drew a new box: **pipeline / wvoss**. She drew a line from **pipeline** to **Nadia Roe**. She drew a line from **Nadia Roe** to **disposition**. She drew a line from **disposition** to **Arden**. She drew a line from **Nadia Roe** to **Vale**.

Then she drew a dotted line from **Wren Voss** to **Book of Truths**.

“Dotted,” she said.

“Why?”

“Because we don’t have a record.”

“We have the name.”

“We have a name in a README.”

“It’s a start.”

Juniper looked at the graph.

“It’s a start,” she said.

## 9.4 — The Publication

They worked until two in the morning.

Emily wrote the article. Juniper built the evidence packet. Orion checked the timestamps. The rain came back around midnight. The old laptop’s fan spun up and down. The house settled.

At 2:13, Emily’s phone buzzed.

She looked at it.

Then she looked at Juniper.

“What?” Juniper asked.

“The Book of Truths.”

“The mirror?”

“The live site.”

Juniper stood up.

“You’re on the live site?”

“I have a monitor. It alerts when the index changes. I don’t browse it. I just watch the manifest.”

“Emily.”

“It’s a public index. It’s not illegal to watch a public index.”

“It’s the dark web.”

“It’s a website.”

Juniper held out her hand.

Emily gave her the phone.

The page was plain, gray, almost ugly. It looked like a library catalog that had been left in the rain. At the top, a new entry:

```text
THE BOOK OF TRUTHS
NEW ENTRY — 2027-04-23 02:13

Nadia Roe — the room under the factory

posted_by: juniper.breeze
hash: 9f2c7a1e...
```

Juniper stared at it.

“That’s my name.”

“That’s your handle.”

“I didn’t post it.”

“I know.”

“I didn’t post it, Emily.”

“I know.”

The entry was open. The text was Nadia’s file: the video, the disposition data, the names, the dates, the room under the factory. It was everything they had just agreed not to publish.

The hash was the hash of the clean copy.

The timestamp was 02:13.

“They used the clean copy,” Juniper said.

“They used your name.”

“They used the clean copy and my name.”

“How?”

Juniper looked at the graph on the wall.

The line from **local** to **clean**. The line from **clean** to **Book of Truths**. The dotted line from **Wren** to **Book of Truths**.

“The clean copy was on the old laptop,” she said. “The old laptop was in this house. The only network connection in this house is my mother’s router.”

“Which is password-protected.”

“Which is password-protected.”

“And the old laptop was offline.”

“It was offline when we looked.”

“Juniper.”

“I know.”

She looked at the old laptop. The screen was dark. The fan was still.

“The hash is the same,” she said. “The file is ours.”

“The file is Nadia’s.”

“The file is Nadia’s. The copy is ours.”

Emily’s phone buzzed again.

A message from an unknown number:

> The room is under the factory. They know you have the copy.

Juniper looked at the clock.

2:13.

The doorbell rang.

No one moved.

The doorbell rang again.

Juniper looked at Orion. He was already reaching for his crutches. Emily put her phone face down on the table.

“Don’t answer it,” Orion said.

“It’s the police,” Juniper said.

“How do you know?”

“Because they’re the only ones who ring twice.”

She went to the door.

The warrant had been signed at 11:40 that night. The publication had given them a reason to serve it.

Detective Ana Ruiz was standing on the porch with a folded paper in her hand and rain on her coat. Behind her were two uniformed officers and a woman Juniper had never seen.

“Juniper Breeze,” Ruiz said. “I have a warrant for your arrest.”

Juniper looked at the paper.

Then she looked back at the kitchen.

The graph was still on the wall. The old laptop was still on the table. Emily’s phone was still glowing.

“For what?” Juniper asked.

Ruiz looked tired.

“Unauthorized disclosure of protected student records,” she said. “And obstruction of a murder investigation.”

Juniper heard Orion’s crutches hit the floor.

“She didn’t post it,” he said.

Ruiz looked at him.

“The account says she did.”

“The account is a door,” Juniper said.

Ruiz’s face did not change.

“Then you’d better show me the hand,” she said.

She held out the warrant.

Juniper took it.

The rain came down.

---

## Casebook Page — Graph the Record, Not the Story

*Optional field note. The chapter works without it.*

### A graph is a set of claims

A graph has nodes and edges. A node is a thing: a person, an account, a host, a file, a time. An edge is a claim about how two things connect.

```dot
digraph trail {
  rankdir=LR;
  node [shape=box];
  canary  [label="canary\n02:13"];
  audit   [label="audit account\n10.14.8.19"];
  session [label="session-03"];
  board   [label="board threat\n04-08 14:24"];
  invite  [label="invite\n04-16 18:42"];
  upload  [label="upload\n04-16 19:02"];
  local   [label="local service\nno network"];
  clean   [label="clean copy\n02:13"];

  canary -> audit [label="query"];
  audit  -> session [style=dashed, label="same subnet?"];
  session -> board [label="send"];
  session -> invite [label="send"];
  session -> upload [label="write"];
  local  -> clean [label="writes"];
}
```

Solid edges are supported by a record. Dashed edges are hypotheses. If you cannot name the record, the edge is dashed.

### Every edge needs a source

An edge is only as good as the log, file or testimony behind it.

| Edge | Source |
|---|---|
| canary → audit | staging access log |
| audit → session | same Northstar subnet, not yet proven |
| session → board | mail relay log |
| session → invite | mail relay log |
| session → upload | school drive log |
| local → clean | file metadata and journal |

The audit-to-session edge is dashed because the subnet is a neighborhood, not a host. A shared address range is a reason to look, not a fact.

### Clear by absence, not by vibe

Dylan is cleared of the Bellwether session by the study hall sheet, Ms. Ortez, the phone caddy and the absence of her devices from the session. The hotel camera, valet log, receipt and witnesses clear her of the hit-and-run, a separate event. The hotel alibi is not an alibi for the harassment.

Orion is cleared by records: his account received the invite; his laptop had read-only lab access; his handle appears as a recipient, not a sender. The December export was labeled `orion_p`, but the issuer was `svc_bellwether_ingest`.

Absence is not proof by itself. A suspect can be careful. But a suspect with a verified alibi, no session edge and no device edge is not the person the graph points to.

### Keep local and remote separate

A local process and a network session are different kinds of evidence.

```text
$ ps -eo pid,ppid,user,lstart,cmd --sort=start_time | grep -E 'PID|local'
    PID    PPID USER     STARTED                      CMD
      1       0 root     Thu Apr 22 22:40:02 2027     /sbin/init
    812       1 local    Thu Apr 22 22:40:09 2027     /usr/bin/python3 /opt/local/agent.py
```

`ps` without `-e` shows your session, not the whole machine. `-e` shows every process. `lstart` shows when it began. `PPID 1` means it was started by init or systemd, not by a user shell.

```text
$ getent passwd local
local:x:998:998::/var/local:/usr/sbin/nologin
$ pstree -p 812
python3(812)───{python3}(813)
$ sudo ss -tp | grep 812
```

No login shell. A home field pointing at `/var/local`. No network sockets. That does not make the process safe. It makes it local.

### Normalize time

A timeline is only useful if every timestamp is in the same frame.

- Convert to UTC before comparing.
- Keep the original time zone in the record.
- Note whether a timestamp came from a log, a file, a screenshot or a person.
- Do not round a timestamp to make a story fit.

```text
$ date -u -d '2027-04-16 18:42:11 -0400'
Fri Apr 16 22:42:11 UTC 2027
```

### Correlation is not causation

Two events at 02:13 are not the same event. A shared timestamp is a reason to ask a question, not a conclusion. A shared subnet is not a shared person. A shared phrase is not a shared author.

The graph tells you where to look. It does not tell you what happened.

### Safe drill

Local only. No network. Synthetic events.

```text
$ mkdir -p ~/lab/ch9
$ printf '%s\n' \
    'time,source,target,label,record' \
    '2027-02-11T02:13:07Z,canary,audit,query,staging.log' \
    '2027-04-08T14:24:51Z,session,board,send,mail.log' \
    '2027-04-16T18:42:11Z,session,invite,send,mail.log' \
    '2027-04-16T19:02:00Z,session,upload,write,drive.log' \
    > ~/lab/ch9/edges.csv
$ column -s, -t ~/lab/ch9/edges.csv
```

Then draw the graph by hand. Mark each edge **solid** if the record exists and **dashed** if it does not. Add one node for the local process and no network edge. Ask what the graph does not show.

### Shortcuts

| Command | Use |
|---|---|
| `ps -eo pid,ppid,user,lstart,cmd` | show every process with start time and parent |
| `pstree -p PID` | show the process tree |
| `ss -tp` | show network sockets and owning processes |
| `last -x` | show login sessions and shutdowns |
| `getent passwd USER` | show the account’s shell and home |
| `date -u -d '...'` | normalize a timestamp to UTC |
| `dot -Tsvg trail.dot -o trail.svg` | render a graph if Graphviz is installed |

### Rules

- A graph is a map of claims, not a map of guilt.
- Every edge needs a source.
- Dashed edges are questions.
- A process is not a person.
- A pattern is not a person.
- Correlation is not causation.
- A clean graph can still be wrong.
