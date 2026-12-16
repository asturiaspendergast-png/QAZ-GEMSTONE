# Chapter Seven — Python for Beginners

**Status:** prose draft, continues from [Chapter Six](CHAPTER_SIX.md) · **Spoiler:** Volume One, Chapter Seven
**Artifact:** a lab handout with a deliberately broken verifier; a permission table; a manifest hash.

---

## 7.1 — The Broken Example

The windows in Halstead 214 had been painted shut sometime before Juniper was born.

The rain did not care. It came down the glass in long, wavering lines and turned the parking lot into a sheet of gray light. The radiator under the window knocked twice, then settled into its usual wheeze. The projector hummed. Somewhere in the ceiling, a fan turned over and over, doing nothing.

Ms. Rivera wrote on the whiteboard:

```text
INTEGRITY
not truth
```

She capped the marker and turned around.

“Who can tell me the difference?”

The class looked at her.

There were nineteen students in CS 121, most of them first-years, most of them awake, none of them willing to answer a question before the second cup of coffee. Alex Cho sat at the front table with his laptop open and his sleeves pushed up. He had the easy posture of someone who had never been surprised by a grade. Beside him, Mateo Ruiz was already lost in the handout. Orion sat in the back row, notebook open, pen still.

Juniper sat at the side table with a mug that said **WORLD’S OKAYEST TUTOR** in chipped blue letters. She had bought it herself. The joke was not funny, which was why she liked it.

“Anyone,” Ms. Rivera said.

Alex raised two fingers without looking up from his screen.

“Yes, Alex.”

“A hash tells you the bytes did not change. It doesn’t tell you the bytes were true.”

“Or that they were safe,” Ms. Rivera said. “Or that the person who wrote them had the right to. Or that the file you are looking at is the file you think you are looking at. Integrity is a narrow promise. Provenance is the story of where the file came from and who touched it. Today we practice the first. The second is harder.”

She walked to the table and picked up a stack of handouts.

“Which is why today’s example is wrong.”

She passed them down the rows.

Juniper took one.

```text
BINARY HIGH / WEYLAND COLLEGE
CS 121 — FILE INTEGRITY LAB
Spring 2027 · Ms. Rivera

The verifier below is wrong in at least four ways.
Find them. Do not run it on live data.

import hashlib
import os

def fingerprint(path):
    with open(path, "r") as f:
        text = f.read()
    return hashlib.sha256(text.encode()).hexdigest()

root = "fixtures"
for name in os.listdir(root):
    path = os.path.join(root, name)
    print(fingerprint(path), path)
```

“Four ways,” Ms. Rivera said. “Maybe more. Work in pairs. Do not open anything outside the fixture directory. Do not run it on your home folder. Do not run it on the school drive. If you are about to type a path and you feel clever, stop.”

A chair scraped. Someone laughed.

Juniper read the code twice.

It was wrong in a way that felt personal.

The first bug was the text mode. `open(path, "r")` did not give you the bytes on disk. It gave you a decoded string, with newline translation and whatever encoding Python guessed from the platform. On Linux, a file with Windows line endings would come back with the `\r` stripped. On a different system, it might not. The hash would change without the disk changing. A verifier that cried wolf was worse than no verifier at all.

The second bug was `os.listdir`. It listed one level. A directory inside `fixtures` would be passed to `open`, which would raise `IsADirectoryError`, or skipped, depending on how the student handled it. A verifier that only checked the files it could see was a lock on the front door of a house with no back wall.

The third bug was the symlink. The fixture tree had one. Juniper could see it from where she sat: a small blue arrow next to `passwd_link`. The broken code would follow it out of the directory and hash whatever it found. In the lab, that was a harmless system file. On a real machine, it could hash a credential store, a socket, a device, or a file that changed every second. A verifier should not leave the tree just because a link asked it to.

The fourth bug was quieter.

The code hashed the file and nothing else.

It did not record the mode. It did not record the owner. It did not record the size, the type, or the time. It did not record whether the file was a regular file or a pipe. It did not record whether the directory was writable by anyone who happened to be passing through. It produced a fingerprint without a hand.

“You have the face,” Ms. Rivera said. “Where is the rest of the body?”

Alex looked up.

“Text mode,” he said. “`listdir` is not recursive. It follows symlinks.”

“Three.”

“And it doesn’t check permissions.”

“Four.”

Alex turned in his chair.

“Juniper.”

She looked at him.

“You’re the tutor,” he said. “What’d we miss?”

There was nothing mean in his voice. That was the problem. He said it the way people said *you’re the one who knows about this*, as if the last four months had not happened, as if her name had not been in a district incident report, as if the whole room had not been briefed on the canary by someone who was not supposed to talk.

“Text mode,” Juniper said.

“I said text mode.”

“You said it like it was a typo.”

Ms. Rivera folded her arms.

“Explain it,” she said.

Juniper stood. She did not mean to stand. Her body had decided before her brain caught up.

“A file is not a string,” she said. “It’s bytes. When you open it in text mode, Python decodes those bytes into characters. That means it has to make decisions: what encoding, what newline, what to do with invalid data. If you hash the decoded string, you’re hashing Python’s interpretation of the file. Not the file.”

Mateo frowned.

“But if it’s all ASCII, does it matter?”

“Today it doesn’t. Tomorrow someone saves a file with a smart quote or a Windows newline, and the hash changes while the content looks identical. Or the reverse: two different byte sequences decode to the same text, and the verifier says they match. You’re not checking the disk. You’re checking a story the disk told Python.”

“That’s the lesson,” Ms. Rivera said. “A verifier must hash bytes. If you want to inspect the text, decode it separately, after you have preserved the bytes. Never let the convenience of a string erase the evidence of the file.”

Alex wrote something down.

Juniper sat.

Her hands were shaking. She put them around the mug.

“You okay?” Orion texted.

She looked at the back row.

He was watching her, not his screen.

> fine

> you stood up

> I know

> that was good

She did not answer. She did not know how to explain that being good at something had started to feel like standing in a lit window.

Ms. Rivera tapped the whiteboard.

“The fourth bug is the one that will get you in trouble in the real world,” she said. “A hash is a fingerprint. A fingerprint does not tell you whether the hand had permission to open the door. Permissions are part of the evidence. Ownership is part of the evidence. The directory is part of the evidence. If you hash a file in a world-writable folder, you have proved that the bytes matched for one second. You have not proved that anyone should trust them.”

She looked around the room.

“That is the project. Build a verifier that records enough to answer a better question than *did it change*. The handout is due Friday. The working tool is due at the end of the month. You will demo it in class. No live data. No school systems. No excuses.”

The radiator knocked.

“Questions?”

Alex raised his hand.

“Can we use a library?”

“You can use the standard library. You can use anything already installed. You cannot install a package that does the thinking for you. I want to see your decisions.”

“Can we use a database?”

“For the manifest?”

“For the dashboard.”

“There is no dashboard.”

Alex smiled.

“There could be.”

“There could be a lot of things,” Ms. Rivera said. “The project is a verifier, not a product launch.”

The class laughed.

Juniper did not.

She was already thinking about the fixture tree, the symlink, the permissions, the way a file could be correct and still be a lie.

## 7.2 — The Peer Tutor

Ms. Rivera asked her to stay after class.

The room emptied. Ms. Rivera closed the door.

She was fifty-something, with short gray hair and a denim jacket that had a small burn mark on the left cuff. She had spent twelve years as a systems administrator before she started teaching, and she still moved through a room like she was checking the exits.

“Sit,” she said.

Juniper sat.

“I have a peer tutor position,” Ms. Rivera said. “Twelve hours a week. Paid. You would run the lab hours, help with the handout, and keep your hands inside the sandbox.”

Juniper looked at the whiteboard.

“You know what happened.”

“I read the incident report.”

“Then you know I’m not supposed to be on the school network.”

“You’re not supposed to be on the production network. This is an isolated teaching lab. Different subnet. Different rules. I checked.”

“With who?”

“The district IT office. They were very clear that you are not to have admin, not to touch the grade system, and not to work unsupervised with student data. I agreed to all three.”

Juniper looked at her.

“Why?”

“Because you explain text mode without making a first-year feel like a waste of time. That is rarer than a good programmer.”

“That’s not an answer.”

“It’s the one I have.”

Juniper thought about the lawyer’s bills on the kitchen table. She thought about her mother working double shifts and pretending not to be tired. She thought about the canary, the staging log, the clean copy in the cookie tin, and the way every useful thing she had done in the last four months had also made her look more guilty.

“Okay,” she said.

“Okay what?”

“Okay, I’ll take the job.”

“Good.”

Ms. Rivera opened a drawer and took out a lanyard.

It was gray, with a small white card that said **PEER TUTOR — HALSTEAD 214**. No photo. No barcode. No access to anything that mattered.

“Your account is `jbreeze-tutor`. It can read the fixture directory and write to your own lab folder. It cannot read the evidence share, the gradebook, or the mail relay. If you need something, you ask me.”

Juniper put the lanyard around her neck.

It felt like a costume. The lab became the one room where her presence made sense.

“One more thing,” Ms. Rivera said. “Alex is the other tutor. He has lab-admin through work-study. He is also a senior, a debate captain, and a person who has never met a silence he could not fill. He is not your enemy.”

“I didn’t say he was.”

“You looked at him like he was a lock you wanted to pick.”

Juniper looked at the door.

“He has access.”

“Everyone has access to something. That’s not a crime. It’s a permissions table.”

Alex was waiting in the hallway.

He had his bag over one shoulder and a paper cup in his hand. The rain had stopped. The windows along the corridor were full of white sky.

“Hey,” he said. “I’m sorry. About the canary thing.”

“Which canary thing?”

“Calling you the canary girl. In there.”

“You didn’t call me that.”

“I thought it.”

“That’s not the same.”

“I know.” He shifted his bag. “I do it. It’s a bad habit.”

“You have lab-admin,” she said.

“I have lab-admin.”

“What does that mean?”

“It means I can reset passwords for the teaching accounts, mount the fixture share, and restart the lab server. It also means every command I run is logged with my name, my badge, and the time. I have access to everything and I touch nothing. It’s a personality flaw.”

“Can you show me?”

He raised his eyebrows.

“The permissions table?”

“Yes.”

“Now?”

“Now.”

They went back into the lab. Alex logged in at the instructor station. He did not hide the screen. He turned it toward her.

```text
$ id alex.cho
uid=1042(alex.cho) gid=1042(alex.cho) groups=1042(alex.cho),2001(lab-admin)

$ namei -l /srv/lab/fixtures
drwxr-xr-x root     root     /
drwxr-xr-x root     root     /srv
drwxr-xr-x root     root     /srv/lab
drwxr-x--- root     lab-admin /srv/lab/fixtures
```

“The directory is group-readable by `lab-admin`,” Alex said. “I’m in the group. I can list it. I can read the fixtures. I cannot write to them. The tutor group can read the clean fixture and nothing else.”

“And the evidence share?”

“Not mounted on this box.”

“The mail relay?”

“Different server. Different credentials. I can read the queue log because work-study gave me a support account, but I can’t send as anyone. Everything is logged.”

Juniper looked at the screen.

“Show me the log.”

“Which one?”

“The lab access log. The night the canary was queried.”

Alex’s face changed.

“You think I did it.”

“I think you have access.”

“That’s not the same thing.”

“No,” she said. “It’s not.”

He was quiet for a moment.

Then he opened the log.

```text
$ sudo lablog --since 2027-02-10 --until 2027-02-12
2027-02-10 18:42:11  alex.cho    login   halstead-214-workstation-03
2027-02-10 18:42:19  alex.cho    logout  halstead-214-workstation-03
2027-02-11 09:14:02  alex.cho    login   halstead-214-workstation-01
2027-02-11 09:16:48  alex.cho    logout  halstead-214-workstation-01
2027-02-11 10:02:33  jbreeze-tutor login  halstead-214-workstation-02
2027-02-11 10:41:17  jbreeze-tutor logout halstead-214-workstation-02
```

“I was in Albany,” Alex said. “State debate tournament. Left at seven that night. Hotel receipt, group photo, a text from my mother at eleven forty-two asking if I remembered to eat. My badge did not swipe into this building until nine fourteen the next morning.”

Juniper read the log again.

It was boring.

That was the best thing about it.

“I’m sorry,” she said.

“Don’t be. I’d suspect me too.” He closed the terminal. “I’m not the one who put your name on a threat.”

The sentence landed between them.

“What threat?”

“The board meeting. Friday. Everyone’s talking about it.”

“That’s not a threat.”

“No,” Alex said. “But it’s going to feel like one when they start asking who authorized the canary.”

The door opened. Orion came in with two coffees and rain on his shoulders.

“Am I interrupting?” he asked.

“No,” Juniper said.

Alex picked up his bag. “I was just leaving.”

At the door, he stopped. “For what it’s worth, the verifier is a good project.”

“Don’t be nice to me because you feel sorry for me.”

“I’m not sorry for you,” Alex said. “I’m sorry for the first-years who have to read your variable names.”

He left.

Orion set the coffee in front of her. “You’re smiling.”

“I’m not.”

“You are.”

“I’m thinking about variable names.”

They stood by the window. The parking lot was still wet. The trees along the drive had started to green.

“Ms. Rivera offered me the tutoring job,” Juniper said.

“You took it.”

“How do you know?”

“Because you’re wearing the lanyard.”

She looked down.

“It’s a costume.”

“It’s a job.” He took her hand. “It’s a room where no one is accusing you of anything.”

“For twelve hours a week.”

“That’s twelve more than zero.”

She leaned into him.

“The board meeting is Friday.”

“I know.”

“Emily wants to publish the canary log.”

“What do you want?”

“I want to publish the whole thing. The canary, the staging account, the clean copy. I want someone to look at it and say, *this is not a student, this is a system*.”

“Then why don’t you?”

“Because every time I show someone a piece of the truth, the attacker uses it to make a bigger lie.”

Orion was quiet.

“Then show them something they can’t turn into a lie,” he said.

“What’s that?”

“I don’t know. You’re the tutor.”

She looked at him.

“That’s terrible advice.”

“It’s honest advice.”

“That’s not the same thing.”

“No,” he said. “It’s better.”

## 7.3 — The Public Build

She built the tool at night, in the lab, with the door locked and the blinds down.

She called it `witness.py`.

It was not a pretty name. It was not a product. It was a small, stubborn program that did four things: it walked a tree without following links, it hashed bytes in chunks, it recorded the metadata that made the bytes meaningful, and it refused to pretend those four things were the same as truth.

The first version was twelve lines.

The second version was sixty.

The third version had tests.

She had opened her student mail before class to check whether the lawyer had sent the revised statement. She had not closed it. That was the kind of ordinary mistake the attacker did not need to create. They only needed to find it.

```text
$ tree -a fixtures
fixtures
├── clean
│   ├── notes.md
│   └── roster.csv
├── dirty
│   └── roster.csv
├── passwd_link -> /etc/passwd
└── socket
```

The symlink was Alex’s idea.

“Put one in,” he said. “If your verifier follows it, it should fail loudly. If it ignores it, it should say so. The worst thing is silence.”

The socket was Ms. Rivera’s idea.

“Not every file is a file,” she said. “If your tool tries to read a socket, it will hang. If it tries to hash a device, it will never finish. Make it say *I skipped this, and here is why*.”

Juniper wrote the walker first.

```python
def fingerprint(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(65536), b""):
            digest.update(chunk)
    return digest.hexdigest()
```

No text mode. No `read()`. No encoding. Just bytes, in pieces, until the file ended.

Then she wrote the record. It used `lstat` so a symlink was recorded and not followed. It stored the relative POSIX path, the file type, the mode bits, the owner and group IDs, the size and the digest. Sockets and devices were skipped with a reason. The walk used `os.walk(root, followlinks=False)` and sorted every level, so the manifest would be stable.

```text
skip fixtures/socket: not a regular file
```

Ms. Rivera read the code on Tuesday.

“You record the uid and gid,” she said.

“Yes.”

“Why?”

“Because who can write the file is part of whether the hash means anything.”

“What about ACLs?”

“I don’t handle them yet.”

“Then say that in the README.”

“I will.”

“What about extended attributes?”

“I don’t handle those either.”

“Say that too.”

“I will.”

“What about the manifest itself?”

Juniper looked at the screen.

“The manifest is a file.”

“Yes.”

“The attacker can change the manifest.”

“Yes.”

“So I hash the manifest and keep the hash somewhere else.”

“Where?”

Juniper thought about it.

“The whiteboard.”

Ms. Rivera looked at her.

“You’re serious.”

“It’s a surface the attacker can’t write to from the network.”

“It’s also a surface the custodian can erase at four thirty.”

“Then I photograph it.”

“A photograph is not a signature.”

“No,” Juniper said. “But it’s a witness.”

Ms. Rivera was quiet for a moment.

“Write that down,” she said. “Not the whiteboard part. The distinction.”

Juniper wrote it in her notebook:

```text
Integrity is not attribution.
A hash can prove the bytes changed.
It cannot prove who changed them, or why.
```

She tested it until the clean run was boring and the dirty run was specific.

At home, she ran the same tool on the clean copy.

She did not mount the old laptop’s drive read-write. She did not boot from it. She connected it through the write-blocker she had borrowed from Ms. Rivera, mounted it read-only, and checked the vendor manifest first.

```text
$ cd /mnt/old/home/juniper/quiet_copy_02
$ sha256sum -c MANIFEST.sha256
northstar_dump.tar.zst: OK
```

Then she built her own manifest, with metadata, and checked the tree against it.

```text
$ python ~/lab/ch7/witness.py build . --out /tmp/quiet_copy_02.json
witness: wrote /tmp/quiet_copy_02.json
witness: 3 files, 0 symlinks, 0 skipped

$ python ~/lab/ch7/witness.py check . --manifest /tmp/quiet_copy_02.json
OK      README.txt
OK      northstar_dump.tar.zst
OK      MANIFEST.sha256
manifest: OK
```

The dump was 1.2 gigabytes. The hash matched the manifest. The manifest matched the line in her notebook. The README was still two lines.

But the permissions were wrong.

```text
$ stat -c '%A %U:%G %s %n' \
    /mnt/old/home/juniper/quiet_copy_02/*
-r--r--r-- root:root 612 README.txt
-r--r--r-- root:root 1288490188 northstar_dump.tar.zst
-r--r--r-- root:root 1024 MANIFEST.sha256
```

The files were owned by `root`.

The directory was `dr-xr-xr-x`.

Read-only. No write bit for anyone. Execute was set so the directory could be traversed. The copy had been made before the overwrite, and then it had been locked.

Juniper sat back.

A taunt did not need to be read-only.

A taunt did not need a hash.

She wrote in her notebook:

```text
The clean copy is protected.
That is not the same as trustworthy.
But it is not nothing.
```

Then she closed the notebook and went to class.

The demo was supposed to be simple.

Alex went first.

He had built a small web dashboard with a progress bar and a table of green checkmarks. It was clean, fast, and entirely beside the point. Ms. Rivera let him finish, then asked the only question that mattered.

“What does it prove?”

“That the files match the manifest.”

“What doesn’t it prove?”

Alex looked at the screen.

“That the manifest is the right one.”

“Good.”

He sat down.

Juniper plugged her laptop into the projector.

The terminal filled the screen.

“This is `witness.py`,” she said. “It records bytes and metadata. It does not follow symlinks. It does not read sockets. It does not tell you whether a file is safe. It tells you whether the file you have is the file you recorded.”

She ran the build.

```text
$ python witness.py build fixtures --out manifest.json
witness: wrote manifest.json
witness: 5 files, 1 symlink, 2 skipped

$ sha256sum manifest.json
5b1e7c3a9d2f4e6b8c0a1d3f5e7b9c2a4d6f8e0b1c3a5d7f9e2b4c6a8d0f1e3b  manifest.json
```

She wrote the hash on the whiteboard.

```text
manifest.json
5b1e7c3a9d2f4e6b8c0a1d3f5e7b9c2a4d6f8e0b1c3a5d7f9e2b4c6a8d0f1e3b
2027-04-08 14:12
```

“Why the board?” Mateo asked.

“Because the manifest is on the laptop,” Juniper said. “If someone changes the files, they can change the manifest too. The board is somewhere else.”

“Someone could change the board.”

“Then they’re in the room.”

“Someone could change the photo.”

“Then they’re in the room with the photo.”

“That’s not a security model.”

“No,” she said. “It’s a witness. A security model would need a signature, a trusted timestamp, and an offline copy. This is a classroom. We’re practicing the first step.”

Ms. Rivera nodded.

“Integrity is not attribution,” she said. “Say it back.”

The class said it back.

Juniper ran the check.

```text
$ python witness.py check fixtures --manifest manifest.json
OK      clean/notes.md
OK      clean/roster.csv
OK      dirty/roster.csv
OK      passwd_link -> /etc/passwd
SKIP    socket (not a regular file)
manifest: OK
```

“Now I change one byte,” she said.

She opened the dirty roster and added a line.

```text
$ printf '2,Grace\n' >> fixtures/dirty/roster.csv
$ python witness.py check fixtures --manifest manifest.json
CHANGED dirty/roster.csv
        size   18 -> 26
        sha256 3f7a1c9e... -> 9c2e4b7d...
manifest: FAILED
```

“The file changed,” she said. “The tool noticed. It does not know who changed it. It does not know whether the change was authorized. It only knows the bytes and the metadata no longer match the record.”

“What if the attacker changes the manifest too?” Alex asked.

“Then the manifest hash on the board no longer matches.”

“What if they change the board?”

“Then we have a different problem.”

“What if they change the photo?”

“Then we have a witness problem.”

“What if they change the witness?”

Juniper looked at him.

“Then we’re back to people,” she said. “Which is why people have to be part of the record.”

The room was quiet.

Then the speakers under the projector chimed.

It was a small sound, the same notification tone the district used for attendance and emergency alerts. A toast slid into the corner of the screen:

```text
Message sent
To: Board of Education
2027-04-08 14:24
```

Juniper did not move.

The toast faded.

She opened the mail tab.

It was already logged in. Her student account. Her name in the corner. The sent folder was open.

```text
From: juniper.breeze@students.willowbrook.k12
To: board@willowbrook.k12
Cc: marcus.vale@northstar-assessments.com
Subject: Friday

You approved the pilot. You know what it did.
I have the addresses. I have the dates.
Friday, 5 p.m. Publish the disposition data or I publish yours.
```

The class read it on the projector.

No one spoke.

Juniper’s phone buzzed against the table.

Then the classroom phone rang.

Ms. Rivera picked it up.

She listened.

Her face did not change, which was how Juniper knew.

“Stay where you are,” Ms. Rivera said. “Do not touch the workstation.”

She hung up.

“Juniper.”

“I didn’t send it.”

“I know.”

“The mail tab was open. I didn’t touch it.”

“I know.”

“The timestamp is fourteen twenty-four. I was running the demo.”

“I know.”

“Then why are you looking at me like that?”

Ms. Rivera looked at the door.

“Because they’re here.”

## 7.4 — Incident Response

They came in without knocking.

Marcus Vale was first. He wore the same dark coat, the same patient expression, the same careful hands. Behind him were two people in district IT lanyards and a woman with a leather folio and the flat, expensive calm of a lawyer.

“Ms. Breeze,” Vale said. “Step away from the keyboard.”

Juniper did not move.

“I didn’t send it.”

“Step away from the keyboard.”

“She was presenting,” Ms. Rivera said. “The projector was on. The whole class saw the timestamp.”

Vale looked at the projector.

The sent message was still on the screen.

“The whole class saw a message sent from her account,” he said. “That is not the same thing.”

“It’s a timestamp,” Alex said.

Vale turned.

“Mr. Cho.”

“The mail tab was in the background. Her terminal was full-screen. She was typing a command when the notification appeared.”

“You were watching her hands?”

“I was watching the demo.”

“You’re the lab-admin.”

“I’m the other tutor.”

“You have access.”

“I have access to the lab. Not her mail. Not her account. And every command I run is logged.”

Vale looked at him for a moment.

“We’ll check.”

“Good,” Alex said. “Check mine first.”

The woman with the folio stepped forward.

“My name is Claire Danforth. I’m counsel for the district. We need everyone to remain in the room. Do not touch the workstations. Do not use your phones. Do not discuss what you saw with anyone outside this room.”

“You can’t tell students not to talk,” Emily said from the doorway.

Everyone turned.

She was standing there with her press badge and her notebook. Her hair was wet. She had run from the newsroom.

“Ms.—”

“I’m not recording,” Emily said. “I’m taking notes. There’s a difference.”

“There is an active investigation.”

“Then you should keep good records.”

Vale looked at Juniper.

“This is not helping.”

“She’s not wrong,” Juniper said.

“Ms. Breeze.”

“You keep saying my name like it’s a warning. It’s my name. I know it.”

The lawyer opened the folio.

“The district is going to preserve the workstation, the projector, Ms. Breeze’s phone, and Ms. Breeze’s laptop. Ms. Rivera, we need your lesson plan, the handout, and the roster for this class.”

“You can have the handout,” Ms. Rivera said. “The roster is a student record. You can have it with a subpoena or a parent call.”

“This is a security incident.”

“This is a classroom.”

They looked at each other.

“The board meeting is tomorrow,” Vale said. “The district has reason to believe the threat is connected to the Bellwether material.”

“Of course it’s connected,” Juniper said. “That’s the point. Whoever sent it wanted you to look at me, not at the pilot.”

“You expect me to believe someone is framing you.”

“I expect you to look at the log.”

“We will.”

“Then look at the right one.”

Vale nodded at one of the IT staff.

The man sat down at the instructor station and opened a terminal. Alex stepped back. Ms. Rivera stepped forward.

“Read-only,” she said. “This is a teaching lab. You do not get to write to my machine.”

The man looked at Vale.

“Read-only,” Vale said.

The man typed.

Juniper watched his hands.

He opened the mail relay log.

```text
$ tail -n 6 /var/log/mail/relay.log
2027-04-08 14:22:18  jbreeze-tutor  labcheck  manifest.json
2027-04-08 14:23:02  mailer         queue     message 88F2
2027-04-08 14:24:51  auth.ok        user=juniper.breeze method=token issuer=bellwether-session-03 src=10.14.8.23
2027-04-08 14:24:52  mailer         send      message 88F2 to=board@willowbrook.k12
2027-04-08 14:24:53  mailer         sent      message 88F2
2027-04-08 14:26:07  projector      notify    message 88F2
```

Juniper read the line twice.

`issuer=bellwether-session-03`.

She did not know what it meant.

She knew it was not her.

“The token was minted on a Bellwether host,” she said. “At fourteen twenty-four. Twelve minutes after the demo started.”

Vale looked at the screen.

“The log says the token was issued to your account.”

“No,” she said. “It says the token was issued *for* my account. That’s not the same thing.”

“It’s a distinction without a difference.”

“It’s the whole difference.”

The IT man moved to close the terminal.

“Wait,” Juniper said.

“Ms. Breeze.”

“Photograph the screen.”

“We have the log.”

“Photograph the screen.”

Vale looked at her.

Then he nodded.

The man took a photo with his phone.

“Now step away from the keyboard,” Vale said.

Juniper stepped away.

Her phone was on the table. Her laptop was still connected to the projector. The whiteboard was behind her, the manifest hash still in black marker, the timestamp still underneath it.

“The board stays,” Ms. Rivera said.

Vale looked at it.

“The board is evidence.”

“Then photograph it.”

“We will.”

“And don’t erase it.”

“Ms. Rivera.”

“Don’t erase it.”

Vale looked at the hash.

“What is it?”

“A witness,” Juniper said.

He did not understand.

That was all right. She did not need him to.

They took her phone. They took her laptop. They took the lab workstation’s drive, after Ms. Rivera made them log the serial number. They did not take the whiteboard. They did not take the handout. They did not take the lanyard around Juniper’s neck.

Emily stood in the doorway with her notebook open.

Orion stood beside Juniper.

“I’m calling your mother,” Ms. Rivera said.

“She’s at work.”

“Then I’ll call her at work.”

“She’ll come.”

“I know.”

Vale opened the door.

“Ms. Breeze.”

Juniper looked at him.

“The board meeting is tomorrow at six. You are not to attend.”

“I wasn’t planning to.”

“Good.”

“I was planning to watch the livestream.”

His face did not move.

“That is not funny.”

“No,” she said. “It isn’t.”

She walked out.

The corridor was full of students who had heard the intercom and the sirens and the rumor. They parted as she passed. No one spoke. A freshman holding a violin case looked at her with an expression she had seen before: not anger, not fear, just the need to put her somewhere in a story.

Juniper kept walking.

Behind her, through the lab windows, the whiteboard stayed lit.

The hash was still there.

The room was not.

---

## Casebook Page — Hash the Bytes, Check the Mode

*Optional field note. The chapter works without it.*

### A file is bytes plus metadata

A file is not a document. It is a sequence of bytes, a set of permissions, an owner, a group, a size, a type and a location. The document is what software agrees to show you.

A verifier that hashes only the bytes has checked half the file.

```text
bytes ──────> SHA-256 ──────┐
                            ├──> manifest record
mode, owner, size ──────────┘
```

A hash can tell you the bytes are the same. It cannot tell you the bytes are safe, true, authorized or complete.

### The handout’s four bugs

The broken example in class is wrong in at least four ways:

1. **Text mode.** `open(path, "r")` decodes the file and translates newlines. Hash the bytes, not the decoded string.
2. **One level only.** `os.listdir` skips subdirectories. Use a tree walk.
3. **Symlinks.** The code follows a link out of the directory. Record the link, do not read its target.
4. **No metadata.** The code records a digest with no mode, owner, size or type.

There are more: no error handling, no stable path order, no manifest hash, no distinction between a regular file and a socket.

### Hash the bytes

```python
import hashlib
from pathlib import Path

def fingerprint(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(65536), b""):
            digest.update(chunk)
    return digest.hexdigest()
```

`"rb"` means binary read. No decoding. No newline translation. The chunk size keeps memory flat when the file is larger than the machine wants to hold.

### Record the metadata

```python
import os
import stat
from pathlib import Path

def record(root: Path, path: Path) -> dict | None:
    info = path.lstat()
    rel = path.relative_to(root).as_posix()

    if stat.S_ISLNK(info.st_mode):
        return {"path": rel, "type": "symlink", "target": os.readlink(path)}

    if not stat.S_ISREG(info.st_mode):
        return None

    return {
        "path": rel,
        "type": "file",
        "mode": stat.S_IMODE(info.st_mode),
        "uid": info.st_uid,
        "gid": info.st_gid,
        "size": info.st_size,
        "sha256": fingerprint(path),
    }
```

`lstat` does not follow a symbolic link. `S_ISREG` keeps the tool from trying to hash a socket, a pipe or a device. `S_IMODE` gives you the permission bits without the file type. Relative POSIX paths keep the manifest portable and readable.

### Walk without leaving the tree

```python
for dirpath, dirnames, filenames in os.walk(root, followlinks=False):
    dirnames.sort()
    filenames.sort()
    for name in filenames:
        entry = record(root, Path(dirpath) / name)
        if entry:
            entries.append(entry)
```

`followlinks=False` stops the walk from entering a directory symlink. It does not stop a file symlink from appearing in `filenames`, which is why `record` checks `lstat` first.

### The manifest is not automatically trusted

A manifest stored beside the files can be changed beside the files. A hash of the manifest is only useful if you keep it somewhere the attacker cannot write:

- a signed commit;
- a ticket or case-management system;
- a printed copy in a sealed envelope;
- a whiteboard photographed before the demo;
- a second machine with different credentials.

The point is independence. A manifest that vouches for itself is a diary, not evidence.

### Permissions are part of the evidence

```text
$ stat -c '%A %U:%G %s %n' ~/lab/ch7/fixtures/clean/*
-rw-r--r-- juniper students 34 roster.csv
-rw-r--r-- juniper students 41 notes.md
```

Ask:

- Who can write this file?
- Who can write the directory?
- Who can replace the manifest?
- Is the file world-writable?
- Is the directory sticky?
- Are there ACLs or extended attributes the tool ignores?
- Is the file immutable?

If the directory is writable by the attacker, a matching hash proves only that the bytes matched at the moment you looked. It does not prove that the file was not replaced afterward, or that the manifest was not replaced with it.

### What the tool cannot do

- It cannot prove who changed a file.
- It cannot prove why.
- It cannot prove the file is safe to open.
- It cannot prove the tree is complete; an attacker can delete a file and update the manifest.
- It cannot replace a signature, a trusted timestamp or a chain of custody.

It can prove one narrow, useful thing: the bytes and metadata you checked are the bytes and metadata you recorded. That is enough to make a lie harder, not impossible.

### Safe drill

Local only. No network. Synthetic files.

```text
$ mkdir -p ~/lab/ch7/fixtures/clean ~/lab/ch7/fixtures/dirty
$ printf 'id,name\n1,Ada\n' > ~/lab/ch7/fixtures/clean/roster.csv
$ printf 'remember the quiet copy\n' > ~/lab/ch7/fixtures/clean/notes.md
$ cp ~/lab/ch7/fixtures/clean/roster.csv ~/lab/ch7/fixtures/dirty/roster.csv
$ mkdir -p ~/lab/ch7/outside
$ printf 'synthetic outside target\n' > ~/lab/ch7/outside/target.txt
$ ln -s ../outside/target.txt ~/lab/ch7/fixtures/synthetic_link
$ python witness.py build ~/lab/ch7/fixtures --out ~/lab/ch7/manifest.json
$ python witness.py check ~/lab/ch7/fixtures --manifest ~/lab/ch7/manifest.json
$ printf '2,Grace\n' >> ~/lab/ch7/fixtures/dirty/roster.csv
$ python witness.py check ~/lab/ch7/fixtures --manifest ~/lab/ch7/manifest.json
```

The last command should fail. The failure should name the file, the old size, the new size and the two digests. A failure that says only “verification failed” is a failure of the tool.

### Shortcuts

| Command | Use |
|---|---|
| `python -m json.tool manifest.json` | pretty-print a manifest |
| `sha256sum manifest.json` | hash the manifest itself |
| `stat -c '%A %U:%G %s %n' *` | read mode, owner, group, size and name |
| `find . -type l -ls` | list symlinks without following them |
| `diff -u old.json new.json` | show what changed in a manifest |
| `chmod 0444 file` | make a file read-only |
| `umask` | show the default permission mask |

### Rules

- Hash bytes, not decoded text.
- Record metadata with the digest.
- Never follow a symlink out of the tree.
- A manifest is not trusted because it exists.
- Integrity is not attribution.
- A clean hash is not a safe file.
