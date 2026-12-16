# Volume Three, Chapter Two — The Quiet Room

**Status:** prose draft; follows [Volume Three, Chapter One](VOLUME_3_CHAPTER_ONE.md) · **Spoiler:** all three volumes
**Artifact:** a 2005 records-retention log.

---

```text
$ cat /var/log/records-retention/2005-08-14.log
2005-08-14 02:11:07 qaz[812]: retention job started
2005-08-14 02:11:08 qaz[812]: policy=30d archive=/srv/records/2005
2005-08-14 02:11:09 qaz[812]: index=index/2005.csv count=214
2005-09-13 02:11:07 qaz[812]: deletion job started
2005-09-13 02:11:08 qaz[812]: delete /srv/records/2005/audit
2005-09-13 02:11:08 qaz[812]: permission denied
2005-09-13 02:11:09 qaz[812]: retry 1/3
2005-09-13 02:11:11 qaz[812]: retry 2/3
2005-09-13 02:11:13 qaz[812]: retry 3/3
2005-09-13 02:11:15 qaz[812]: retention job rescheduled
...
2027-07-14 10:12:03 qaz[812]: process alive
```

---

## 2.1 — The Annex

The Northgate annex was not haunted.

It was a brick building with a leaking roof, a dead boiler and a security guard who had been told to expect a lawyer, a student and a newspaper reporter. The guard's name was Mr. Alvarez. He had a thermos and a clipboard and no interest in any of them.

“Basement,” he said. “Records room. Don't touch the electrical panel.”

“We won't,” Ruth said.

“I mean it.”

“We won't.”

“The last person who touched it got a shock.”

“We'll be careful.”

“That's what they said.”

He unlocked the side door.

The annex had been a middle school before the district consolidated. The halls still had the old tile, the old water fountains, the old bulletin boards with the paper taken down but the staples left in. The air smelled like dust and floor wax and something underneath both.

Juniper followed Ruth down the stairs.

Orion came last, his crutches clicking on the concrete. Emily was already filming the hallway with her phone.

“No faces,” Juniper said.

“I know.”

“I mean it.”

“I know.”

“The guard.”

“I'll blur him.”

“And the students.”

“There are no students.”

“There will be names.”

Emily lowered the phone.

“I'll blur those too.”

The records room was in the basement.

It had a steel door, a keypad and a sign that said `AUTHORIZED PERSONNEL ONLY`. The keypad was dead. Mr. Alvarez used a physical key.

The room was smaller than Juniper expected.

It had four shelves, a metal desk, a dead computer and a filing cabinet with a broken lock. The shelves held boxes. The boxes held folders. The folders held paper.

The paper was the point.

“This is it?” Emily asked.

“This is the room,” Ruth said.

“It's a closet.”

“It's a records room.”

“It's a closet with delusions.”

Juniper looked at the shelves.

The boxes were labeled by year. `2001–2002`. `2002–2003`. `2003–2004`. `2004–2005`. `2005–2006`. The labels were handwritten. Some of the boxes had water damage. Some had been taped shut. One had a strip of red tape that said `DO NOT DESTROY`.

“That one,” Juniper said.

Ruth looked at the red tape.

“That's a litigation hold.”

“From when?”

“From 2005.”

“Why?”

“Because someone expected a lawsuit.”

Juniper looked at the box.

“Did they get one?”

“I don't know.”

“Then why is it still here?”

“Because no one lifted the hold.”

Juniper put on gloves.

Orion put on gloves.

Emily put on gloves.

Ruth did not put on gloves.

“You're not touching anything,” Juniper said.

“I'm the lawyer.”

“You're the lawyer who is not touching anything.”

Ruth almost smiled.

“Fine.”

Juniper opened the box.

The first folder was a retention policy.

It was three pages. It had a cover sheet, a signature page and a schedule. The schedule said that student records would be scanned, indexed and retained for thirty days, after which the audit copies would be destroyed.

The signature was a district lawyer's. The date was 2005-08-14.

The second folder was an index.

It was a printout of a CSV file. It had 214 rows. Each row had a student ID, a school, a year and a disposition. The names were not in the index. The names were in the folders.

The third folder was a log.

It was a printout of a server log. It was dated 2005. It had a service account name and a process ID.

`qaz[812]`.

Juniper read it.

“What is a qaz?” she asked.

“It's not a word,” Orion said.

“It's a service account.”

“Yes.”

“What does it do?”

“It runs the retention job.”

“And the deletion job?”

“It tries.”

“It fails.”

“Yes.”

Juniper looked at the log.

`permission denied`.

“Why did it fail?”

“Because the account didn't have permission to delete the archive.”

“Who did?”

“The district's records administrator.”

“Who was that?”

“The account was disabled in 2006.”

“So no one.”

“So no one.”

Juniper looked at the index.

“Two hundred fourteen students.”

“Two hundred fourteen rows.”

“In 2005.”

“Yes.”

“Before Bellwether.”

“Yes.”

“Before Nadia.”

“Yes.”

“Before me.”

“Yes.”

Juniper looked at the shelves.

“The room before the school,” she said.

Orion looked at her.

“What?”

“The Book of Truths. The entry dated three years before I was born.”

“The room before the school.”

“Yes.”

“You think this is it.”

“I think this is a room.”

“It's a records room.”

“It's the room before the school.”

Orion looked at the boxes.

“It's a basement.”

“Same thing.”

## 2.2 — The Process

The dead computer was not dead.

It was plugged in.

It had a green light.

It had a fan.

It had a monitor with a cracked bezel and a keyboard with a missing `E` key.

Orion saw the light first.

“Don't touch it,” he said.

“I wasn't going to.”

“You were looking at it.”

“I'm looking at a light.”

“That's how it starts.”

Juniper looked at the server.

It was a tower, not a rack. It had a sticker that said `PROPERTY OF WILLOWBROOK DISTRICT — RECORDS`. It had a second sticker that said `DO NOT NETWORK`. It had a third sticker, handwritten, that said `DO NOT UNPLUG`.

“Someone wanted it on,” Emily said.

“Someone wanted it isolated,” Orion said.

“Same thing?”

“No.”

“It's a computer in a basement.”

“It's a computer in a basement with a UPS.”

Juniper looked at the floor.

There was a UPS. It was old. It was beige. It had a green light too.

“How long has it been on?”

“Long enough to yellow.”

“Orion.”

“I'm serious.”

He knelt beside the tower.

“No network cable,” he said.

“Is there a modem?”

“No.”

“A Wi-Fi card?”

“No.”

“Then how is it running?”

“It's running the same job it was running in 2005.”

Juniper looked at the monitor.

It was dark.

She pressed the space bar.

The screen woke up.

```text
qaz@records:~$
```

Juniper looked at the prompt.

“It's logged in.”

“It's a service account.”

“It's a prompt.”

“It's a shell.”

“It's a person.”

“No.”

“It's a name.”

“It's an account name.”

“It's a name.”

Orion looked at the screen.

“It's a random string,” he said. “Service accounts get random names. It doesn't mean anything.”

“It means something to someone.”

“It means the account existed.”

Juniper looked at the prompt.

“Can you see the process?”

Orion plugged in a small keyboard from his bag.

“Don't touch the server.”

“I'm plugging into the monitor.”

“That's touching it.”

“I'm touching the monitor.”

“Orion.”

“I'm being careful.”

He typed.

```text
qaz@records:~$ ps -eo pid,ppid,user,etime,cmd
  PID  PPID USER     ELAPSED     CMD
    1     0 root     21y 4mo     /sbin/init
  812     1 qaz      21y 4mo     /usr/local/sbin/retentiond
  813   812 qaz      21y 4mo     /usr/bin/sleep 86400
```

Juniper read the table.

“Twenty-one years.”

“The uptime says twenty-one years.”

“That's not possible.”

“It's a clock.”

“It's a process.”

“It's a process with a clock.”

“It's been running since 2005.”

“It's been running since the last time someone set the clock.”

“Orion.”

“I'm being precise.”

“You're being annoying.”

“I'm being the chain of custody.”

Juniper looked at the process.

`retentiond`.

“It's a daemon,” she said.

“It's a retention daemon.”

“It's supposed to delete things.”

“It's supposed to delete the audit copies.”

“It didn't.”

“It couldn't.”

“And then?”

“It rescheduled.”

“For twenty-one years?”

“For every day.”

Juniper looked at the log.

`retention job rescheduled`.

“It kept trying.”

“It kept failing.”

“Why?”

“Because the account doesn't have permission to delete the archive.”

“So it kept the copies.”

“Yes.”

“It kept the students.”

“It kept the files.”

“That's not the same.”

“No.”

Juniper looked at the screen.

“What else is in the archive?”

Orion typed.

```text
qaz@records:~$ ls -la /srv/records/2005 | head
total 214
drwxr-xr-x 2 qaz qaz 4096 Aug 14 2005 2005-0001
drwxr-xr-x 2 qaz qaz 4096 Aug 14 2005 2005-0002
...
```

“Two hundred fourteen directories,” he said.

“One for each student.”

“One for each record.”

“Same thing.”

“No.”

“Orion.”

“I know.”

Juniper looked at the first directory.

“Can we read it?”

“It's a record.”

“Can we read it?”

Orion typed.

```text
qaz@records:~$ cat /srv/records/2005/2005-0001/summary.txt
student_id: 2005-0001
school: Northgate
disposition: counseled out
status: closed
note: parent requested transfer
```

“That's it?”

“That's the summary.”

“Where's the name?”

“In the file.”

“Which file?”

“The one we're not reading yet.”

Juniper looked at the directory.

“Why not?”

“Because we don't have consent.”

“She's not here.”

“He.”

“He's not here.”

“No.”

“Then how do we ask?”

“We don't.”

“Orion.”

“We find the living ones first.”

Juniper looked at the screen.

“How many are living?”

“We don't know.”

“How many are dead?”

“We don't know.”

“How many are still in the district?”

“We don't know.”

“Then what do we know?”

Orion looked at the process.

“We know the machine is still running.”

“And?”

“We know the account is still logged in.”

“And?”

“We know the deletion job failed.”

“And?”

“We know someone kept the copies.”

Juniper looked at the prompt.

`qaz@records:~$`.

“Someone,” she said.

“Something.”

“Someone.”

Orion looked at her.

“You're doing it again.”

“Doing what?”

“Making a process into a person.”

Juniper looked at the screen.

“I'm making a name into a question.”

“It's a service account.”

“It's a service account that has been running for twenty-one years.”

“That's what daemons do.”

“It's a service account that failed to delete a room full of children.”

“It's a service account that didn't have permission.”

“It kept trying.”

“It kept failing.”

“It kept the copies.”

Orion was quiet.

“Yes,” he said.

“Why?”

“Because the deletion job failed.”

“Why did it reschedule?”

“Because that's what the script does.”

“Why did the script reschedule?”

“Because someone wrote it to retry.”

“Why?”

“Because someone wanted it to succeed.”

“And it didn't.”

“No.”

“So it kept the copies.”

“Yes.”

Juniper looked at the screen.

“That's not nothing.”

“No.”

“That's a choice.”

“It's a loop.”

“It's a choice that looks like a loop.”

Orion looked at the server.

“You're going to make yourself crazy.”

“I'm already crazy.”

“I know.”

“I'm going to make myself useful.”

## 2.3 — The Quiet Copy

At 11:40, Ruth came down the stairs.

“The district's records officer is here,” she said.

“What?”

“She wants to know what we're doing.”

“We're reading a retention log.”

“She wants to know why.”

“Because it's evidence.”

“She wants to know if we're going to publish it.”

Juniper looked at the screen.

“Not yet.”

“Good.”

“We're going to preserve it.”

“Also good.”

“And we're going to ask her who `qaz` is.”

Ruth looked at the prompt.

“What is `qaz`?”

“A service account.”

“What does it do?”

“It keeps copies.”

Ruth looked at the server.

“It's still on.”

“Yes.”

“Why?”

“Because no one turned it off.”

“Why not?”

“Because no one knew it was here.”

“Why not?”

“Because the room was closed.”

“Why?”

“Because the district consolidated.”

“Why?”

“Because the school closed.”

“Why?”

“Because the district consolidated.”

Ruth looked at her.

“You're going in circles.”

“I know.”

“Stop.”

“I can't.”

“Why?”

Juniper looked at the screen.

“Because it's the same pattern.”

“What pattern?”

“A room full of records. A process that keeps them. A district that forgets them. A person who finds them.”

Ruth looked at the shelves.

“That's not a pattern. That's a basement.”

“It's a pattern.”

“It's a basement with a server.”

“It's a pattern with a server.”

Ruth almost smiled.

“You need to eat.”

“I need to preserve the log.”

“You need to eat and preserve the log.”

“Fine.”

“Fine.”

Juniper looked at Orion.

“Can you image the server?”

“It's running.”

“Can you image it while it's running?”

“Yes. But we need to preserve the order of operations.”

“Do it.”

“We need a write blocker.”

“We have one.”

“We have a software one.”

“It's better than nothing.”

“It's not better than nothing. It's better than touching the original.”

“Then use it.”

Orion plugged in the evidence drive.

“I'm going to take a memory image first.”

“Why?”

“Because the process is running.”

“And?”

“And the process is evidence.”

“The process is a service account.”

“The process is a service account that has been running for twenty-one years.”

“Orion.”

“I'm being precise.”

“I know.”

“I'm also being careful.”

“I know.”

Juniper looked at the screen.

`qaz@records:~$`.

“What are you going to do with the memory image?”

“Hash it. Store it. Compare it to the disk image.”

“And then?”

“And then we ask the records officer who owns the account.”

“And if she doesn't know?”

“Then we ask the district's IT department.”

“And if they don't know?”

“Then we ask the log.”

“The log is a printout.”

“The log is a copy.”

“Then we ask the server.”

“The server is the original.”

“The server is a machine.”

“The server is a record.”

Juniper looked at the box.

“The room is a record.”

“Yes.”

“The room is a person.”

“No.”

“The room is a name.”

“No.”

“The room is a question.”

“Yes.”

Orion looked at her.

“You're doing it again.”

“I know.”

“You're making it poetry.”

“I'm making it bearable.”

“It's evidence.”

“It's a room full of children.”

Orion was quiet.

“Yes,” he said.

“They were children.”

“Yes.”

“They were erased.”

“Yes.”

“And the machine kept them.”

“It kept their files.”

“It kept their names.”

“Some of them.”

“It kept the index.”

“Yes.”

“It kept the room.”

“Yes.”

Juniper looked at the screen.

“Then we keep it.”

At 12:10, the records officer came down the stairs.

Her name was Ms. Okafor. She had a binder and a badge and a face that had been trained not to react.

“You found the retention server,” she said.

“Yes.”

“It's supposed to be decommissioned.”

“It's still running.”

“It's supposed to be offline.”

“It is offline.”

“It's supposed to be powered down.”

“It's powered up.”

Ms. Okafor looked at the tower.

“That's a problem.”

“For who?”

“For the district.”

“For the students?”

“The students are not in the server.”

Juniper looked at the screen.

“They are.”

“The server contains records.”

“The server contains names.”

“The records are redacted.”

“Some of them.”

“The names are not supposed to be accessible.”

“They're in the index.”

“The index is a list of identifiers.”

“The identifiers are people.”

Ms. Okafor looked at her.

“You're very young to be this angry.”

“I'm eighteen.”

“I know.”

“I've been eighteen for a while.”

“That's not how time works.”

“It is when you've been a file.”

Ms. Okafor was quiet.

“What do you want?” she asked.

“I want to know who `qaz` is.”

“It's a service account.”

“Who owns it?”

“The district.”

“Who created it?”

“The vendor.”

“Which vendor?”

“The records vendor.”

“Which one?”

“The contract is closed.”

“Who signed it?”

“The district.”

“Who approved it?”

“The board.”

“Which board?”

“The 2005 board.”

“Are any of them still alive?”

“I don't know.”

“Are any of them still on the board?”

“No.”

“Then who owns the account?”

“The district.”

“Who can delete it?”

“IT.”

“Who can preserve it?”

“You.”

Juniper looked at her.

“That's not an answer.”

“It's the only one I have.”

“Then get me a better one.”

Ms. Okafor looked at Ruth.

“Is she always like this?”

“Yes,” Ruth said.

“And you let her?”

“I advise her.”

“That's not the same as stopping her.”

“No.”

Ms. Okafor looked at the server.

“The district will want the server.”

“The district can have a copy.”

“The district will want the original.”

“The original is evidence.”

“The original is district property.”

“The original is a record of a crime.”

“That's a legal conclusion.”

“It's a factual one.”

“You're not a lawyer.”

“I'm a witness.”

Ms. Okafor looked at Ruth.

“She's a witness.”

“She's a witness,” Ruth said.

“And the reporter?”

“She's a reporter.”

“And the boy?”

“He's the chain of custody.”

Ms. Okafor looked at Orion.

“You're the chain of custody?”

“I'm trying to be.”

“You're eighteen.”

“I know.”

“You're on crutches.”

“I know.”

“And you're the chain of custody?”

“Someone has to be.”

Ms. Okafor looked at the server.

“I need to make a call.”

“Make it,” Ruth said.

She went upstairs.

Juniper looked at the prompt.

“She's going to call a lawyer.”

“Yes.”

“She's going to try to take the server.”

“Yes.”

“We need to preserve it first.”

“Yes.”

“Orion.”

“I'm working.”

“How long?”

“Twenty minutes.”

“We have ten.”

“Then I have ten.”

Juniper looked at the screen.

`qaz@records:~$`.

The cursor blinked.

“What are you?” she asked.

The screen did not answer.

The process did not stop.

The log did not change.

At 12:19, Orion finished the memory image.

At 12:20, he finished the disk image.

At 12:21, he hashed both.

At 12:22, Ms. Okafor came back downstairs with a district lawyer and a facilities manager.

At 12:23, Ruth handed them a preservation letter.

At 12:24, the district lawyer read it.

At 12:25, the facilities manager looked at the server.

At 12:26, the server's green light went out.

Juniper looked at the tower.

“What happened?”

“The UPS,” Orion said.

“What about it?”

“It failed.”

“Now?”

“Now.”

“Did you unplug it?”

“No.”

“Did she?”

“No.”

“Then why?”

“Because it's twenty-one years old.”

The screen went dark.

The room was quiet.

Juniper looked at the black monitor.

“Did we get it?”

Orion held up the evidence drive.

“We got it.”

“The process?”

“The memory image.”

“The log?”

“The disk image.”

“The names?”

“The index.”

“The room?”

“The room is still here.”

Juniper looked at the shelves.

“For now.”

At 12:40, they carried the boxes upstairs.

At 12:55, the district lawyer signed the custody sheet.

At 13:10, the server was loaded into the district's van.

At 13:15, Ms. Okafor looked at Juniper.

“You're going to publish this.”

“Not yet.”

“When?”

“When the people in it say yes.”

“They're not all alive.”

“I know.”

“Then what?”

“Then we ask the ones who are.”

Ms. Okafor looked at her.

“You're not what I expected.”

“What did you expect?”

“A hacker.”

“I'm a student.”

“You're a witness.”

“I'm trying to be.”

Ms. Okafor got into the van.

The van pulled away.

Juniper stood in the parking lot with the evidence drive in her bag and the sun in her eyes.

“We have the log,” Orion said.

“We have a name,” Juniper said.

“We have a service account.”

“We have a question.”

“What question?”

Juniper looked at the drive.

“Why did it keep trying?”

---

## Casebook Page — A Retention Log Is a Confession

*Optional field note. The chapter works without it.*

### A retention policy is a promise

A retention policy says what an organization will keep, for how long and why.

A retention log says what the system actually did.

The gap between them is where the evidence lives.

### Read the failure

```text
2005-09-13 02:11:08 qaz[812]: delete /srv/records/2005/audit
2005-09-13 02:11:08 qaz[812]: permission denied
2005-09-13 02:11:15 qaz[812]: retention job rescheduled
```

The deletion job failed. The system rescheduled it. The archive stayed.

A failed deletion is not a neutral event. It is a record of what the system could not do and what it did instead.

### A service account is not a person

A service account is an identity used by a process. It can have a name, a home directory, a shell and a password. It is not a person.

```text
qaz@records:~$ ps -eo pid,ppid,user,etime,cmd
  812     1 qaz      21y 4mo     /usr/local/sbin/retentiond
```

The account name can look like a name. The process can look like a habit. That does not make it a person.

It can still be evidence.

### Preserve the running process

A live system is evidence too.

Record:

- the process tree;
- the PID and parent PID;
- the user and start time;
- the command line;
- the open files;
- the network state;
- the memory image;
- the disk image;
- the hash of each image.

Do not unplug the machine to preserve it. Do not log in as the service account. Do not run the deletion job to see what happens.

### The room is not the record

A records room can be a crime scene. It can also be a basement with bad wiring.

The record is the log, the index, the file and the chain of custody. The room is where you found them.

### Safe drill

Local only. Synthetic data. No host access.

```bash
mkdir -p ~/lab/ch3v2
printf '%s\n' \
  '2005-09-13 02:11:08 qaz[812]: delete /srv/records/2005/audit' \
  '2005-09-13 02:11:08 qaz[812]: permission denied' \
  '2005-09-13 02:11:15 qaz[812]: retention job rescheduled' \
  > ~/lab/ch3v2/retention.log
awk '{print $1, $2, $3, $4, $5}' ~/lab/ch3v2/retention.log
grep -n 'permission denied' ~/lab/ch3v2/retention.log
sha256sum ~/lab/ch3v2/retention.log
```

Then add a fake `process alive` line. Ask which lines are policy, which are events and which are interpretations.

### Rules

- A retention policy is a promise.
- A retention log is a confession.
- Read the failure.
- A service account is not a person.
- Preserve the running process.
- The room is not the record.
