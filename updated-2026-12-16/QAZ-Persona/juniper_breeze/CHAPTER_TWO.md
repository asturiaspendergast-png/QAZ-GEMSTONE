# Chapter Two — Winter Breeze

**Status:** prose draft, continues from [Prologue and Chapter One](PROLOGUE_AND_CHAPTER_ONE.md) · **Spoiler:** Volume One, Chapter Two
**Artifact:** a district security-intake form with half its fields blank; an exported group chat.

---

## 2.1 — First Cold Day

Winter came to Binary High the way a system update arrives: all at once, with a notice explaining that it had been planned for weeks.

The heating system clicked inside the walls. Students carried coats into classrooms and hung them over the backs of chairs. The windows fogged during first period and stayed fogged until lunch. Outside, the sky was the color of a switched-off monitor.

The assembly was announced at 8:10.

No one explained why. The loudspeakers crackled, the principal's voice asked everyone to proceed to the gym, and the halls filled with the particular noise of four hundred teenagers pretending not to be worried.

Juniper sat near the back with her bag on her knees. Emily slid into the seat beside her. She did not say hello. She opened her notebook.

"You look like you know something," Emily said.

"I don't."

"Good. That's the only honest answer in this building."

Principal Dalton walked to the microphone. He was a tall man with a careful voice, the kind of voice that had been trained to say difficult things without making them sound difficult. Beside him stood a woman from the district office and a man Juniper had never seen before.

The man wore a dark coat and no tie. His hair was cut close. He stood by the gym exit with his hands folded, watching the students rather than the stage.

"Over the weekend," Dalton said, "the district identified unauthorized access to a limited set of records connected to the Bellwether pilot program."

The gym went quiet in a way that had nothing to do with attention.

"At this time, we have no evidence that any student's personal information was misused. We are cooperating with the vendor and with independent security consultants. We will share more information as it becomes available."

A student near the front raised her hand. "What kind of records?"

Dalton looked at the woman from the district. She leaned toward him and said something too quiet for the microphone.

"We're not able to confirm the scope at this time," Dalton said.

Juniper's hands went cold.

She knew that sentence. It was the sentence people used when they knew the scope and did not want to say it out loud. It was the sentence her mother used when the electric bill was higher than expected. It was the sentence the school used when a teacher left in the middle of the year.

Emily wrote something in her notebook and turned it toward Juniper.

*They practiced that sentence.*

Juniper nodded.

"Everyone's going to look for one person," Emily said. "There won't be one."

Juniper looked at her.

"A pattern is not a person," Emily said. "Remember that when they start acting like it is."

Juniper did not answer. Emily looked at her for a moment, then turned back to the stage.

The man by the exit was still watching.

After the assembly, the halls were loud with theories. Someone said the breach was a prank. Someone said it was a ransomware attack. Someone said Bellwether had been scoring students on their lunch balances, which was technically true, and someone else said that was impossible, which was technically false.

Juniper stopped at her locker.

The lock turned. The door swung open. Inside, on top of her chemistry textbook, was a padded envelope with no stamp and no name.

She looked down the hall.

The man from the assembly was at the far end, near the fire doors, speaking into a phone. He did not look at her.

Juniper opened the envelope.

Inside was a USB drive. The casing was black and scuffed, the label handwritten in block letters:

**THE-LOG-REMEMBERS**

There was a folded strip of paper beneath it.

*You already know what to do with a copy. Don't use the school network.*

Juniper stood very still.

The warning bell rang. Students moved around her, closing lockers, pulling coats, complaining about the cold. The man by the fire doors put his phone away and walked toward the main office.

Juniper put the envelope in her bag.

At home that night, her mother asked about the assembly.

"They didn't tell us anything," Juniper said.

Her mother looked at her for a moment.

"That's how you know it's bad," she said.

## 2.2 — The Cold Room

The old laptop lived in the bottom drawer of Juniper's desk.

It was a hand-me-down from her mother's office, seven years old, with a cracked hinge and a battery that lasted twenty minutes without power. Juniper had wiped it in September and installed a minimal Linux system. It had no browser history, no cloud account, no saved passwords. It was the closest thing she had to a clean room.

She put the laptop on the floor, unplugged the ethernet cable from the wall, and turned off her phone.

Then she put on gloves.

They were thin cotton gloves from a box her mother used for handling old photographs. They were not evidence gloves. They were better than nothing. Juniper wrote the time in a notebook, photographed the envelope, photographed the drive, and photographed the label. She did not photograph her face.

She plugged the drive into the old laptop.

```text
$ lsblk -o NAME,SIZE,LABEL,FSTYPE,MOUNTPOINTS
NAME   MAJ:MIN RM   SIZE RO TYPE MOUNTPOINTS
sda      8:0    0 238.5G  0 disk /
sdb      8:16   1  14.9G  0 disk
└─sdb1   8:17   1  14.9G  0 part  THE-LOG-REMEMBERS  vfat
```

The drive was almost full.

```text
$ df -h /media/juniper/THE-LOG-REMEMBERS
Filesystem      Size  Used Avail Use% Mounted on
/dev/sdb1        15G   15G     0 100% /media/juniper/THE-LOG-REMEMBERS
```

Juniper looked at the number for a while.

She unmounted the drive. Then she plugged in the 32 GB card she used for camera backups, mounted it under `EVIDENCE`, and made an image of the whole device.

```text
$ sudo dd if=/dev/sdb of=/media/juniper/EVIDENCE/winter_breeze.img bs=4M status=progress conv=fsync
15,032,385,536 bytes (15 GB, 14 GiB) copied, 412 s, 36.5 MB/s
```

It took seven minutes. While it ran, she sat on the floor with her back against the bed and listened to the house. The radiators knocked. Her mother's television murmured through the wall. The wind pushed at the window.

When it finished, she hashed the image.

```text
$ sha256sum /media/juniper/EVIDENCE/winter_breeze.img
4f0c2b7d9e1a6c3f8b5d2e7a1c9f4b6d8e2a0c5f7b9d1e3a6c8f0b2d4e6a8c0f  winter_breeze.img
```

She wrote the hash in the notebook. Then she mounted the image read-only.

```text
$ sudo mkdir -p /mnt/evidence
$ sudo mount -o ro,loop,noexec,nodev,nosuid \
    /media/juniper/EVIDENCE/winter_breeze.img /mnt/evidence
$ find /mnt/evidence -maxdepth 2 -type f -printf '%s\t%p\n' | sort -n
612     /mnt/evidence/README.txt
1024    /mnt/evidence/MANIFEST.sha256
4194304000 /mnt/evidence/winter_breeze.enc
```

Three files. No photographs. No folder of stolen names. No dramatic icon.

She opened the README.

```text
WINTER BREEZE
4.2 GB
The label is the key.
Do not open this on a networked machine.
If you are reading this, you already know why.
```

Juniper read it twice.

The label was `THE-LOG-REMEMBERS`. She had seen that sentence before. Not on the drive. Not in the README. In the manifest on her own laptop, the one that had appeared at 02:13 with the quiet copy.

She looked at the old laptop's screen. The cursor blinked.

She typed the passphrase.

```text
$ openssl enc -d -aes-256-cbc -pbkdf2 -iter 200000 \
    -in /mnt/evidence/winter_breeze.enc \
    -out /media/juniper/EVIDENCE/winter_breeze.tar
enter AES-256-CBC decryption password:
```

The password was accepted.

The decrypted file was smaller than the encrypted one. The manifest said the archive should be 4.2 GB. The tar file was 4.2 GB.

```text
$ cat /mnt/evidence/MANIFEST.sha256
c4d9e2a7f1b3c5d8e0a2f4b6c8d1e3f5a7b9c0d2e4f6a8b1c3d5e7f9a0b2c4d6  winter_breeze.tar

$ sha256sum /media/juniper/EVIDENCE/winter_breeze.tar
c4d9e2a7f1b3c5d8e0a2f4b6c8d1e3f5a7b9c0d2e4f6a8b1c3d5e7f9a0b2c4d6  winter_breeze.tar
```

She listed the archive without extracting it.

```text
$ tar -tf /media/juniper/EVIDENCE/winter_breeze.tar | sed -n '1,40p'
nadia_roe/
nadia_roe/README.txt
nadia_roe/dispositions.csv
nadia_roe/interview_2026-03-14.txt
nadia_roe/school_board_emails/
nadia_roe/school_board_emails/2026-02-19.eml
nadia_roe/school_board_emails/2026-03-02.eml
nadia_roe/school_board_emails/2026-03-11.eml
...
```

Juniper stopped reading.

Nadia Roe had graduated from Binary High the year before. She had written for the school paper, then for a city college paper. In March, she had been found in the Mill Street underpass, dead from a fall. The school had held a moment of silence. The newspaper had called it a tragedy. The police had called it an accident.

The archive had a folder with her name.

Juniper looked at the clock. It was 1:14 in the morning.

She did not open the folder.

Not yet.

## 2.3 — The Post

The post went up at 10:42 the next morning.

Juniper was in second period, sitting in the back of pre-calculus with her phone in her bag. The phone was on silent. She did not take it out until the intercom called her name.

"Juniper Breeze, please report to the main office. Juniper Breeze."

The class went quiet.

Mr. Alvarez looked at her over his glasses. "Take your things."

Juniper walked out into the hall. Her legs felt borrowed. The office was at the end of the corridor, past the trophy case and the water fountain that never worked. The secretary did not smile at her. That was the first sign.

Vice Principal Harding was waiting in the conference room. The man from the assembly was there too. He had taken off his coat. His name was on the table in front of him, printed on a small card:

**Marcus Vale**
**Northstar Assessment Group**
**Incident Response**

There was a form on the table. Juniper saw the blank fields before she saw the words.

```text
WILLOWBROOK DISTRICT 14 — SECURITY INCIDENT INTAKE
Incident ID: BW-1107
Reporting party: [redacted]
Subject: Breeze, Juniper
Device: [blank]
Device owner: [blank]
Chain of custody: [blank]
Witness: [blank]
Disposition: [blank]
```

"Have a seat," Harding said.

Juniper sat.

"Do you know why you're here?"

"No."

Harding turned her laptop around. On the screen was the district's public comment page. The newest post was from `juniper.breeze@students.willowbrook.k12`:

> Bellwether is a cage.
> I have the names.
> You have until Friday.

Below it was a photograph of the district office at night, taken from the parking lot.

The timestamp was 10:42 a.m. Juniper had been in class. Her phone had been in her bag. She had not written those words.

"That's not mine," she said.

Harding's face did not change. "The account is yours."

"The account is mine. The post isn't."

Marcus Vale spoke for the first time. His voice was quiet and unhurried, the voice of a man who had done this often enough to skip the anger.

"Did you receive a package yesterday?"

Juniper's mouth went dry.

"What package?"

"A padded envelope. A USB drive. We have reason to believe it was placed in your locker."

She could lie. The lie was right there, small and clean. She had not asked for the drive. She had not asked for any of it. But the lie would put her alone in a room with people who already knew the answer.

"Yes," she said. "I found it after the assembly."

"Did you open it?"

She thought about the old laptop, the gloves, the hash in the notebook.

"I looked at the files."

"Did you copy it?"

The room was very quiet. The radiator under the window ticked.

"I made an image," Juniper said. "For safekeeping."

Vale's expression did not change, but something behind it shifted. "Where is the original now?"

"In my bag."

"May I have it?"

Juniper took the envelope out of her bag and put it on the table. Vale put on a pair of nitrile gloves, opened the envelope, and slid the drive into a static bag. He wrote something on the form. The `Device owner` field stayed blank.

"The image," he said. "Where is it?"

"On my laptop. At home."

"I need you to bring it to me."

"Okay."

"Today."

"Okay."

Harding folded her hands. "Juniper, you understand why we have to treat this seriously."

"I understand you're treating me seriously."

Harding's mouth tightened.

The suspension was three days. It was not a punishment, Harding said. It was a cooling-off period. Juniper was not to come onto school property. She was not to contact students about the investigation. She was not to post anything online.

Her mother arrived twenty minutes later, still in her work coat, her face pale. She listened to Harding. She read the form. She looked at Marcus Vale for a long time.

"Who are you again?" she asked.

"Northstar Assessment Group. We support the district's incident response."

"Support how?"

"Technical analysis. Chain of custody. Coordination with counsel."

"My daughter is eighteen," her mother said. "She's not a chain of custody."

Vale inclined his head, as if acknowledging a point in a meeting.

In the car, her mother did not start the engine.

"Did you do it?"

"No."

"Did you copy the drive?"

Juniper looked out the window. The parking lot was gray. A group of freshmen were carrying a banner through the rain, laughing about something.

"Yes."

Her mother closed her eyes.

"Then we need to know exactly what you copied," she said. "And we need to write it down before anyone else does."

## 2.4 — Dylan's Shadow

Dylan was waiting by the bike rack.

She was wearing a camel coat and a red scarf, her hair pulled back, her hands in her pockets. She looked like a photograph from a magazine about people who had their lives together. When she saw Juniper, her expression folded into concern so quickly it was almost convincing.

"I heard," Dylan said. "Are you okay?"

"No."

"I'm sorry. That's such bullshit."

Juniper kept walking. Dylan fell into step beside her.

"They think you posted that thing? You? You won't even post a selfie without checking the metadata."

"How do you know about the post?"

Dylan's smile flickered. "Everyone knows about the post."

They reached the end of the bike rack. The parking lot opened in front of them, wet and silver. Juniper's mother was still inside, talking to the secretary.

"Tell them you were with me," Dylan said.

Juniper stopped. "What?"

"On Friday. Tell them you were with me. I have a study hall sign-in sheet. I can say we were together."

"That's a lie."

"It's an alibi." Dylan's voice was reasonable, patient, the voice she used when she was winning. "You need one."

"I'm not going to lie for you."

"You're not lying for me. You're lying for you."

Juniper looked at her. Dylan's eyes were hazel, and in the gray light they looked almost kind.

"You always keep copies," Dylan said. "It's one of the things I loved about you."

The words landed somewhere under Juniper's ribs.

"How do you know I kept a copy?"

Dylan's smile did not change. "You're not the only one who reads."

"Did you send the drive?"

"Jesus, June."

"Did you send it?"

"No." Dylan's voice sharpened. "I didn't send you anything. I didn't post anything. I was in supervised study hall, and I have the sheet to prove it, and I'm trying to help you."

"By telling me to lie."

"By telling you how this works." Dylan stepped closer. "They already think you're unstable. You know that, right? The quiet girl with the dead friend and the ex who won't leave her alone. It's a story. They'll believe it."

The wind moved between them.

"Miss me yet?" Dylan said.

Juniper's blood went cold.

"What did you say?"

"I said, miss me yet?" Dylan's smile stayed in place. "You used to like that one."

The anonymous message. The one she had blocked. The one she had logged at 11:41 on the last night of summer. Three words, and Dylan had just used them like they belonged to her.

Dylan's phone buzzed. She glanced at it, then back at Juniper.

"Think about the alibi," she said. "I'm trying to be your friend."

She walked away. Juniper stood by the bike rack until her mother honked the horn.

That night, Dylan posted a photo of the two of them from the previous spring. Juniper's face was turned away from the camera. The caption was:

> Worried about my friend. If anyone knows anything, please tell the school. 💔

Juniper stared at the heart for a long time.

Then she opened her incident log and added the timestamp.

## 2.5 — Orion's Handle

They met at the cafe two blocks from the transit station.

Orion was already there, at the table by the window, with two cups and a laptop. He stood when she came in. He did not ask if she was okay. He looked at her face and said, "What do you need?"

"Proof that you didn't do it."

He sat back down.

"Okay," he said.

He turned the laptop around.

```text
bellwether-staging — access log (redacted)
2026-12-02 01:47:12  orion_p  auth.success  src=10.14.7.22
2026-12-02 01:47:19  orion_p  session.open  scope=ingest:read
2026-12-02 01:49:03  orion_p  export.start  rows=18422
2026-12-02 01:52:44  orion_p  export.complete
2026-12-02 01:53:10  orion_p  session.close
```

The issuer column had been redacted.

"I was asleep," Orion said. "I was in my dorm. My badge log says I left the lab at six twelve the night before. I didn't log in at one forty-seven in the morning."

"Your account did."

"My account did." He turned the laptop back around. "There's a difference."

Juniper looked at him. He was not defensive. He was not performing hurt. He was stating the problem as if it were a bug in someone else's code.

"Your token could have been reused," she said.

"Yes."

"Or you could be lying."

"Yes."

The cafe speakers played something soft and acoustic. The barista steamed milk. Outside, a bus pulled away from the curb with a sound like a held breath.

"I'm not going to tell you to trust me," Orion said. "That's not evidence. But I'll give you my laptop. Image it. Check the token cache. Check the browser history. Check whatever you need."

Juniper looked at the laptop.

"I can't take your laptop."

"Then copy it."

"It's your whole life."

"It's a refurbished ThinkPad and a folder of bad Python." He pushed the laptop toward her. "I'd rather you have it than the school."

She did not take it. Not yet.

"I need to ask you something else," she said.

"Okay."

"Did you send me a message at 11:41 on August seventeenth?"

Orion frowned. "What kind of message?"

"'Miss me yet?'"

He looked genuinely confused. "No. Why would I?"

Juniper watched his face. She wanted to believe him. She wanted to believe that the person who had answered her parser question with *pick the tradeoff you can actually defend* was not the person building a cage around her.

But wanting was not evidence.

"Someone did," she said.

"Then someone is using my account and yours." Orion's voice was quiet. "That's not a coincidence. That's a pattern."

"A pattern is not a person."

"Who told you that?"

"Emily," Juniper said. "After the assembly."

## 2.6 — The Clean Copy

At home, she opened the archive.

She did it on the old laptop, with the network cable still unplugged, the phone in the kitchen, the door closed. She extracted the tar to the evidence card.

```text
$ mkdir -p /media/juniper/EVIDENCE/extracted
$ tar -xf /media/juniper/EVIDENCE/winter_breeze.tar \
    -C /media/juniper/EVIDENCE/extracted
$ find /media/juniper/EVIDENCE/extracted -maxdepth 2 -type f \
    -printf '%TY-%Tm-%Td %TH:%TM\t%s\t%p\n' | sort
2026-03-12 18:04  812   .../nadia_roe/README.txt
2026-03-12 18:06  4021  .../nadia_roe/dispositions.csv
2026-03-14 21:17  1904  .../nadia_roe/interview_2026-03-14.txt
2026-03-14 21:18  668   .../nadia_roe/school_board_emails/2026-02-19.eml
2026-03-14 21:18  711   .../nadia_roe/school_board_emails/2026-03-02.eml
2026-03-14 21:18  902   .../nadia_roe/school_board_emails/2026-03-11.eml
```

Nadia had been dead since March.

The files had been created in March. The drive had reached her in December. The gap was nine months long and did not explain itself.

Juniper opened the README first.

```text
These are the students Bellwether moved.

I have the dates. I have the emails. I have the scores.

If something happens to me, don't publish the names. Publish the method.
```

She opened `dispositions.csv`.

```csv
student_id,risk_score,action,effective_date,notes
S-10482,0.91,transferred,2025-09-06,"parent informed by phone"
S-11017,0.88,counseling_referral,2025-10-14,"no parent contact"
S-11244,0.94,records_hold,2025-11-02,"recommendation withheld"
S-11803,0.79,transferred,2026-01-08,"address changed"
```

There were 1,206 rows.

Juniper scrolled until her eyes hurt. Then she opened the interview transcript.

```text
INTERVIEW — N. ROE / 2026-03-14 / 21:17
SUBJECT: Bellwether disposition data
SOURCE: [redacted]

ROE: The score isn't supposed to be disciplinary. That's what the contract says.
SOURCE: What does it do?
ROE: It sorts. It flags. It decides who gets a letter and who gets a meeting and who gets quietly moved to the alternative program.
SOURCE: Who decides?
ROE: The model. Then a person signs it. Then the person says the model decided.
```

Juniper read the last line three times.

Then she found the second manifest.

It was not the one on the USB. It was inside the archive, in a directory called `provenance/`. The file was named `MANIFEST.sha256`. It listed hashes for the Nadia files. At the bottom were two lines:

```text
# the log remembers what the room forgets.
# this copy is incomplete. that is the point.
```

She checked the first row.

```text
$ head -2 /media/juniper/EVIDENCE/extracted/provenance/MANIFEST.sha256
7b3e1c9a5d2f8e0b4c6a1d3f5e7b9c0d2a4f6e8b1c3d5a7f9e0b2c4d6a8f1e3b  nadia_roe/dispositions.csv

$ sha256sum /media/juniper/EVIDENCE/extracted/nadia_roe/dispositions.csv
7b3e1c9a5d2f8e0b4c6a1d3f5e7b9c0d2a4f6e8b1c3d5a7f9e0b2c4d6a8f1e3b  dispositions.csv
```

The manifest matched. She had not generated it. It had been written before the archive reached her, by someone who knew what she would do with it.

She checked her own process list.

```text
$ ps -eo pid,user,comm | grep -i local
```

Nothing.

The cursor blinked.

Juniper sat back against the bed and looked at the ceiling. The radiator knocked. The wind pushed at the window. Somewhere in the house, her mother was washing dishes.

She thought about the form on the conference table, the blank fields, the way Marcus Vale had written her name and nothing else. She thought about Dylan's careful concern, the heart emoji, the phrase *you look happier.* She thought about Orion's laptop and his steady voice: *my account did. There's a difference.*

Then she looked at the screen.

```text
$ stat -c '%y %n' /media/juniper/EVIDENCE/extracted/nadia_roe
2026-12-01 02:13:07.441 +0000 /media/juniper/EVIDENCE/extracted/nadia_roe
```

The folder was named after a girl who had been dead for nine months.

It had been created at 02:13 the previous morning.

## 2.7 — The Group Chat

The folder stayed open on the old laptop while the group chat found her.

Juniper was in the kitchen, standing at the counter with a glass of water she had not drunk, when her phone began to buzz. The class group chat was called **Binary High — Senior Class**. It had 137 messages and a small red badge that kept climbing.

She was suspended. She was not supposed to contact students about the investigation. She was not supposed to do a lot of things.

She read.

```text
2026-12-03 07:42:11 | Maya  | did you see the post
2026-12-03 07:42:19 | Jules | it's on the district page
2026-12-03 07:42:26 | Maya  | from her account?
2026-12-03 07:42:31 | Jules | yes
2026-12-03 07:43:02 | Dylan | I'm not going to speculate. I'm just worried about her.
2026-12-03 07:43:40 | Orion | She was in pre-calc when it went up. Ask Alvarez.
2026-12-03 07:43:52 | Jules | how do you know where she was
2026-12-03 07:44:01 | Orion | because I texted her
2026-12-03 07:44:09 | Dylan | Orion, that's not helping.
2026-12-03 07:44:21 | Emily | Does anyone have the actual post? Screenshots aren't evidence.
```

Juniper's mother came in from the living room.

"You're not going to make this better by typing."

"I'm not typing."

"You're reading. It's the same room."

Juniper put the phone face down on the counter. It buzzed against the laminate. Her mother looked at it, then at her, then went back to the living room.

The phone buzzed again.

Emily had sent a direct message.

> Don't read the chat. I'm reading it for you.
>
> That's what friends are for.

Juniper typed back:

> Too late.

> Then read this.

A screenshot followed.

It was a photograph of a text file. The file was open in an editor she did not recognize. The text was hers:

```text
23:41:08 unknown account message: Miss me yet?
2026-08-17T23:41:08Z
```

Beneath the image, Jules had written:

> she kept a file on all of us

Dylan had replied:

> Jules, take that down.

Juniper stared at the screenshot.

She had written that file. She had written it in the dark, after the message from the unknown account, after she had blocked the account and told herself she was being careful. She had not shown it to anyone. She had not uploaded it. She had not even opened the folder on the new laptop.

She went upstairs.

The old laptop was still on the floor, closed, unplugged. The drawer was open. The folder with the incident notes was exactly where she had left it.

She opened the notes file.

```text
$ cat ~/incident/2026-08-17/notes.txt
23:41:08 unknown account message: Miss me yet?
2026-08-18T03:41:08Z
```

Juniper read the last line three times.

The screenshot said `2026-08-17T23:41:08Z`.

Her file said `2026-08-18T03:41:08Z`.

The `Z` meant UTC. At 23:41 on August 17 in Willowbrook, UTC was 03:41 on August 18. The screenshot had taken her local time, kept the date, and stamped a `Z` on the end. It looked like her file. It was not her file.

It was a drawing of it.

Someone had known what her notes looked like, or had guessed well enough. Someone had known the phrase from the anonymous message. Someone had wanted the class to believe she had been keeping a file on all of them.

Juniper sat down on the floor.

The group chat kept moving.

She exported it before she could talk herself out of it.

```text
$ mkdir -p ~/incident/2026-12-03
$ cp ~/Downloads/Binary_High_Senior_Class.txt \
    ~/incident/2026-12-03/chat_export.txt
$ sha256sum ~/incident/2026-12-03/chat_export.txt \
    | tee ~/incident/2026-12-03/chat_export.sha256
b7e4c1a9d2f6e8b0c3a5d7f9e1b4c6a8d0f2e4b6c8a1d3f5e7b9c0d2a4f6e8b1  chat_export.txt
$ stat -c '%y %n' ~/incident/2026-12-03/chat_export.txt
2026-12-03 07:58:14.221 -0500 /home/juniper/incident/2026-12-03/chat_export.txt
```

She read it with `less`, then searched it.

```text
$ grep -n -C 2 'notes.txt' \
    ~/incident/2026-12-03/chat_export.txt
39:2026-12-03 07:49:12 | Jules | [image: notes.txt]
40:2026-12-03 07:49:18 | Jules | she kept a file on all of us
41:2026-12-03 07:49:31 | Dylan | Jules, take that down.
```

Forty-one lines. Forty-one messages in six minutes. The whole trial fit in less space than a homework assignment.

She counted the speakers.

```text
$ awk -F'|' '{print $2}' ~/incident/2026-12-03/chat_export.txt \
    | sort | uniq -c | sort -nr | head -5
     14  Maya
     11  Jules
      7  Dylan
      5  Orion
      4  Emily
```

Maya had said the most and committed to the least. Jules had posted the screenshot and then gone quiet. Dylan had told Jules to take it down after everyone had seen it. Orion had tried to defend Juniper by turning himself into a witness.

Her phone buzzed.

Orion.

> I'm sorry. I made it worse.

Juniper looked at the message for a long time.

> You made it about you, she typed.

> I know.

> What should I have said?

She thought about it. The answer was not a speech. It was smaller than that.

> That you don't know.

A pause.

> I don't know.

> Good.

Another pause.

> I'm still sorry.

> I know.

She put the phone down.

It buzzed again. Dylan.

> I can make them stop.

Juniper did not answer.

> Tell them you were with me. I'll say I lost track of time. They'll believe me.

Juniper typed:

> No.

> You're making this harder than it has to be.

Juniper blocked her.

The chat kept moving. Emily sent another message:

> The screenshot has no metadata. It's been cropped and recompressed. It could be from anyone.

Juniper looked at the screenshot again. Emily was right. A screenshot was not a chain of custody. It was a picture of a claim.

But the claim had used her words.

She checked her own process list again.

```text
$ ps -eo pid,user,comm | grep -i local
```

Nothing.

She checked the chat one more time.

A new account had posted at 08:02. It had no profile picture and no name, only a string of numbers. The message was one line:

> You should have kept the quiet copy quiet.

Juniper's hand went cold.

The phrase was from the manifest. The one on her laptop. The one that had appeared at 02:13 with the quiet copy.

She looked at the floor. The old laptop was still there, closed.

From inside it, the fan was running.

Behind her, the folder was still open. Nadia Roe had been dead for nine months. The folder had been created at 02:13. The chat was still moving. Neither was going to wait for her.

---

## Casebook Page — Evidence Is Not a Screenshot

*Optional field note. The chapter works without it.*

### Preserve first

A screenshot is a picture of a claim. It is not the claim itself, and it is not a chain of custody.

When you have to look at a chat log:

1. Export the thread from the original account.
2. Copy the export into an evidence folder.
3. Hash it before you open it.
4. Record the export time and the device it came from.
5. Read a copy. Do not edit the original.

```text
$ mkdir -p ~/incident/2026-12-03
$ cp ~/Downloads/chat_export.txt ~/incident/2026-12-03/
$ sha256sum ~/incident/2026-12-03/chat_export.txt \
    | tee ~/incident/2026-12-03/chat_export.sha256
$ stat -c '%y %n' ~/incident/2026-12-03/chat_export.txt
$ less ~/incident/2026-12-03/chat_export.txt
```

### Search without rewriting

`grep` finds the line. `-n` gives you the line number. `-C 2` gives you two lines of context on each side. `less` lets you read without changing the file.

```text
$ grep -n -C 2 'notes.txt' ~/incident/2026-12-03/chat_export.txt
$ grep -n -C 1 'quiet copy' ~/incident/2026-12-03/chat_export.txt
$ awk -F'|' '{print $2}' ~/incident/2026-12-03/chat_export.txt \
    | sort | uniq -c | sort -nr | head -5
```

### Check the clock

A timestamp is only useful if you know its time zone. `2026-08-17T23:41:08Z` is UTC. `2026-08-17 23:41:08 -0400` is local time. They are not the same instant.

```text
$ date -u +"%Y-%m-%dT%H:%M:%SZ"
$ TZ=America/New_York date +"%Y-%m-%dT%H:%M:%S%z"
```

Juniper's file said `2026-08-18T03:41:08Z`. The screenshot said `2026-08-17T23:41:08Z`. One of those timestamps was copied from a local clock and dressed up as UTC. That mismatch is evidence.

### Shortcuts that keep you oriented

| Shortcut | Use |
|---|---|
| `Tab` | complete the path you are typing |
| `Ctrl+R` | search your command history instead of retyping |
| `Ctrl+L` | clear the screen without losing the scrollback |
| `Ctrl+U` | clear the line before the cursor |
| `!!` | repeat the last command |
| `!$` | reuse the last argument |

### What Juniper did right

She exported the thread before reacting. She hashed the export. She read a copy with `less`. She checked the timestamp against her own file. She did not edit the screenshot to make it clearer.

### What to refuse

- Do not download or redistribute someone else's private messages for a crowd.
- Do not identify a person from a screenshot alone.
- Do not confront the account. Preserve the record and take it to someone with authority.
- Do not treat a group chat as a courtroom. It is a room with no judge and a very short memory.

### Safe drill

Use a synthetic chat log. Do not use a real class thread.

```text
$ mkdir -p ~/lab/ch2
$ printf '%s\n' \
    '2026-12-03 07:49:12 | Jules | [image: notes.txt]' \
    '2026-12-03 07:49:18 | Jules | she kept a file on all of us' \
    '2026-12-03 07:49:31 | Dylan | Jules, take that down.' \
    > ~/lab/ch2/chat.txt
$ sha256sum ~/lab/ch2/chat.txt
$ grep -n -C 1 'notes.txt' ~/lab/ch2/chat.txt
$ awk -F'|' '{print $2}' ~/lab/ch2/chat.txt | sort | uniq -c | sort -nr
```

### Rules

- Preserve the original. Work on a copy.
- Record the hash and the time.
- A screenshot is a lead, not a conclusion.
- The person who benefits from a leak is not always the person who made it.
