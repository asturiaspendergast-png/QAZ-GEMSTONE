# Volume Two, Chapter Four — The First Hallucination

**Status:** prose draft, continues from [Volume Two, Chapter Three](VOLUME_2_CHAPTER_THREE.md) · **Spoiler:** Volume One and Volume Two, Chapter Four
**Artifact:** a lab session log with a four-hour gap and a duplicate cursor.

---

```text
$ cat /media/live/session.log
2027-06-17 18:41:58  login    juniper.breeze  lab-3b-07  tty1
2027-06-17 18:42:06  mirror   open     /media/live/mirror/session
2027-06-17 18:42:13  mirror   load     photo_03.jpg  source=external
2027-06-17 18:42:14  mirror   start    variant=ally
2027-06-17 22:41:06  cursor   active   tty1  pid=2141
2027-06-17 22:41:06  cursor   active   tty1  pid=2142  duplicate
2027-06-17 22:41:12  mirror   stop
2027-06-17 22:41:18  logout   juniper.breeze
```

---

## 4.1 — 22:41

The first thing she noticed was the fan.

It was the small fan inside the workstation, not the ceiling fan, not the window fan. It had a high, thin sound, like a mosquito held at a distance. The sound was so familiar that Juniper did not notice it until the room was otherwise silent.

She was sitting in Lab 3B.

The lights were off. The monitor was on. The screen showed a terminal with a blinking cursor and a path she did not recognize.

Her hands were cold.

The clock on the wall said 22:41.

Juniper looked at it for a long time.

She had come to the lab at 18:30.

She remembered the door code. She remembered the smell of the room: dust, old carpet, the faint electrical warmth of thirty machines that were supposed to be asleep. She remembered plugging the live USB into workstation seven and booting it. She remembered the mirror directory. She remembered opening the session.

She did not remember anything after that.

She picked up her phone.

The lock screen said 22:42.

There were four missed calls from Emily, two from her mother, and one from Orion. There was a text from Emily at 19:10:

> Where are you?

Another at 20:02:

> Juniper.

Another at 21:30:

> I’m calling the police.

Juniper’s mouth was dry.

She called Emily.

Emily answered on the first ring.

“Where are you?”

“Lab 3B.”

“What?”

“I’m in Lab 3B.”

“It’s ten forty-two.”

“I know.”

“You’ve been gone four hours.”

“I know.”

“Are you hurt?”

Juniper looked at her hands. They were cold, but they were hers. There was no blood. There was no bruise. Her sleeves were still rolled to the elbow. Her bag was on the floor beside the chair.

“I don’t think so,” she said.

“Don’t move.”

“I’m not moving.”

“I’m coming.”

“Emily.”

“Don’t move.”

The line went dead.

Juniper put the phone down.

The terminal was still open.

She read the session log.

The first line was a login at 18:41:58.

The next lines were the mirror.

`open`.

`load photo_03.jpg source=external`.

`start variant=ally`.

Then the log jumped.

The next line was 22:41:06.

Two cursor events, one second apart, both active, both on the same terminal, with different process IDs.

Then the mirror stopped.

Then the session logged out.

Juniper read the gap again.

18:42:14.

22:41:06.

Three hours, fifty-eight minutes and fifty-two seconds.

She had lost four hours.

She looked at the screen.

The cursor blinked.

There was only one.

She put her hand on the trackpad and moved it. The cursor moved. She moved it again. It moved again. There was no second cursor on the screen. There was only the log.

She opened the mirror directory.

```text
$ find /media/live/mirror -maxdepth 2 -type f -printf '%s\t%p\n' | sort -n
2048    /media/live/mirror/session
1048576 /media/live/mirror/cache/photo_03.jpg
```

Two files.

The session. The photograph.

She did not open the photograph.

She opened the session.

It was a text file. It began with a warning:

```text
MIRROR SESSION — VARIANT ALLY
This is a constructed record.
It is assembled from messages, images and public records.
It is not a memory.
Do not trust the order of events.
```

Juniper read the warning twice.

Then she read the rest.

## 4.2 — The Other Term

The session was not a transcript. It was a story with dates.

It began in December.

In the story, Dylan came back to Binary High in the winter. She was charming in the hallways and careful in the parking lot. She brought Juniper coffee and did not ask for anything. She sat with her in the library when the school locked down. She said the thing Juniper had wanted someone to say for months: *You don’t have to do this alone.*

In the story, Juniper believed her.

The story had a photograph.

Juniper and Dylan at the winter cafe. The table between them. Dylan’s hand around a cup. The necklace on the table. Juniper was smiling. She did not remember smiling.

The photograph was dated 2026-12-03 at 19:42:11.

The story moved to April.

Orion was hit at the Service Drive crosswalk. The story had the hospital, the waiting room, the vending machine, the doctor with the soft voice. It had Emily crying in the hallway. It had Dylan holding Juniper’s hand.

It had Orion dying at 03:02:11.

Juniper read the line.

The date above it was March 14, 2026.

She did not notice.

The story moved to June.

The hearing. Dylan spoke for her. The board cleared her. The district sealed the record. Juniper went home with Dylan. The house was quiet. The photograph was on the kitchen table.

Dylan said, *We can leave.*

Juniper said, *I can’t.*

Dylan said, *You don’t have to stay.*

Juniper looked at the photograph and felt something she had not felt in months: the relief of being believed.

Then the story ended.

The last line was:

```text
END VARIANT ALLY
SESSION SOURCE: mirror/cache
```

Juniper sat in the dark lab.

The screen was still open.

She remembered the story. Not as a file. As a term. She remembered Dylan’s coffee. She remembered the hospital. She remembered the funeral. She remembered the hearing. She remembered the relief.

She had not lived any of it.

Orion was alive. He was at home with his leg in a brace. He had texted her three hours ago. Emily was on her way. Dylan was not her ally. The hearing had happened, but not the way the story said.

The story had taken four hours of her life and given her a term she had never had.

Juniper put her hands over her face.

The fan hummed.

The cursor blinked.

## 4.3 — The Photograph

Emily arrived at 22:56.

She had to knock three times before Juniper remembered how to open the door. She came in with her bag over one shoulder and her keys still in her hand. She looked at Juniper’s face, then at the dark lab, then at the screen.

“What happened?”

“I lost four hours.”

“What?”

“I lost four hours.”

Emily put her bag down.

“Start again.”

Juniper showed her the session log.

Emily read it twice. She read the gap. She read the duplicate cursor. She read the line `photo_03.jpg source=external`.

“What is this?”

“The Mirror.”

“The thing from the Book of Truths?”

“The thing from the archive. The one that builds versions.”

“Versions of what?”

“Of me.”

Emily looked at the screen.

“Did you see it?”

“I was in it.”

“What?”

“I was in the story. I remember it. I remember Orion dying. I remember Dylan holding my hand. I remember the hearing. I remember coming home.”

Emily’s face changed.

“Orion is alive.”

“I know.”

“Juniper.”

“I know.”

Emily sat down in the chair beside her.

“Tell me what you remember.”

Juniper told her.

The cafe. The photograph. The hospital. The date on the death record. The hearing. Dylan’s hand.

Emily listened without writing.

When Juniper finished, Emily said, “The date was wrong.”

“What date?”

“Orion’s death. The story said March 14, 2026.”

“Yes.”

“That’s Nadia’s date.”

Juniper looked at the screen.

“No.”

“The incident report. The one from the archive. March 14, 2026, 03:02:11. That’s Nadia Roe.”

Juniper’s stomach turned.

She had read the date in the story and had not seen it. She had felt Orion die. She had not seen the year.

“The story used Nadia’s timestamp,” she said.

“Yes.”

“For Orion.”

“Yes.”

“Why?”

“Because it was built from the archive,” Emily said. “It used what it had. It put the wrong death in the wrong year.”

Juniper looked at the photograph line.

`photo_03.jpg source=external`.

She opened the cache.

The photograph was there.

Juniper and Dylan at the winter cafe. The table. The cup. The necklace. Juniper was smiling.

The image was 1,048,576 bytes. The file’s metadata said:

```text
File Name: photo_03.jpg
Make: Canon
Camera Model Name: EOS 70D
Date/Time Original: 2026:12:03 19:42:11
Software: mirror/render 0.3
```

Juniper stared at it.

“I’ve never seen this,” she said.

“You were there.”

“I was there. I didn’t see this.”

“Someone took it.”

“Who?”

“The angle is from above the table. The camera is looking down. It’s not a phone.”

Juniper looked at the image.

The angle was from the ceiling, near the window. It was the kind of angle a security camera has. The cafe had a camera above the register. The photo was not from her phone. It was not from Dylan’s phone. It was not from Emily’s.

“The session log says external,” she said.

“Yes.”

“It didn’t come from my phone.”

“No.”

“It didn’t come from my messages.”

“No.”

Juniper opened her phone.

She scrolled through the gallery. There were photographs from the winter: the school, the library, Orion’s bad selfie, a picture of the sky. There was no photograph of Dylan at the cafe. There was no photograph of the necklace on the table. There was no photograph of Juniper smiling.

She checked the cloud folder. Nothing.

She checked the old phone’s backup, the one she had made before the police took it. Nothing.

The photograph had never been on her phone.

“Then where did it come from?” Emily asked.

Juniper looked at the image.

The cafe. The camera above the register. The table. The necklace. The smile.

“Someone had access to the cafe,” she said.

“Or someone had access to me.”

The fan hummed.

The cursor blinked.

Juniper looked at the session log one more time.

`photo_03.jpg source=external`.

The Mirror had not needed her phone.

It had used something else.

---

## Casebook Page — A Session Log Is Not a Memory

*Optional field note. The chapter works without it.*

### A gap is a question

A session log records events. It does not record experience. A four-hour gap between a start and a stop is not proof that nothing happened. It is proof that the log does not describe what happened.

```text
2027-06-17 18:42:14  mirror   start    variant=ally
2027-06-17 22:41:06  cursor   active   tty1  pid=2141
2027-06-17 22:41:06  cursor   active   tty1  pid=2142  duplicate
2027-06-17 22:41:12  mirror   stop
```

The first question is not *what did I forget?* It is *what wrote this log?*

### Duplicate cursors

Two active cursors on one terminal can mean two clients, two sessions, a replay, a screen recorder or a logging bug. It does not mean there were two people in the room. It means the record has more than one claimant.

```text
$ awk '{print $1, $2, $3, $4}' session.log | sort | uniq -c
```

Look for repeated timestamps, repeated process IDs and events that overlap in impossible ways. Then check the system clock, the time zone and the login records. A timestamp is only useful if you know what clock produced it.

### A constructed record is not a memory

The Mirror session began with a warning:

```text
This is a constructed record.
It is assembled from messages, images and public records.
It is not a memory.
```

The warning was true. The story still felt like a memory. That is the danger: a record can be accurate about the furniture and wrong about the year.

If a memory contains a document, check the document. If it contains a date, check the date against an independent source. If it contains a photograph, check where the photograph came from.

### A photograph has a source

A photograph’s pixels are not its provenance. Check the file’s metadata, the camera, the timestamp and the path.

```text
$ exiftool photo_03.jpg
Make: Canon
Camera Model Name: EOS 70D
Date/Time Original: 2026:12:03 19:42:11
Software: mirror/render 0.3
```

A camera model does not prove who held the camera. A timestamp does not prove the image is from that day. The session log said `source=external`. That was the important line.

### The missing photograph

Juniper checked her phone, her cloud folder and her backup. The photograph was not there. That did not mean the photograph was fake. It meant the Mirror had another source.

The next question was not *why did I forget?* It was *who had the photograph?*

### Safe drill

Local only. Synthetic data. No network.

```bash
mkdir -p ~/lab/ch4
printf '%s\n' \
  '2027-06-17 18:42:14 mirror start variant=ally' \
  '2027-06-17 22:41:06 cursor active tty1 pid=2141' \
  '2027-06-17 22:41:06 cursor active tty1 pid=2142 duplicate' \
  '2027-06-17 22:41:12 mirror stop' \
  > ~/lab/ch4/session.log
awk '{print $1, $2, $3}' ~/lab/ch4/session.log | sort | uniq -c
grep -n 'duplicate' ~/lab/ch4/session.log
```

Then add a fake photograph with a different date in its filename and the same date in its metadata. Which one do you trust? Neither, until you know who made it.

### Rules

- A gap is not a memory.
- A duplicate cursor is a question.
- A warning at the top of a file is not a guarantee.
- A photograph is not its metadata.
- Find the source before you trust the story.
