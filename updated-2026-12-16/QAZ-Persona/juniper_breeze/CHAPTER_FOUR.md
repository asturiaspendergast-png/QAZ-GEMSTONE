# Chapter Four — Dylan's Shadow

**Status:** prose draft, continues from [Chapter Three](CHAPTER_THREE.md) · **Spoiler:** Volume One, Chapter Four
**Artifact:** a message header with a forged sender; a school sign-in alert.

---

## 4.1 — The Return

Juniper came back to school on a Tuesday, which meant Dylan had already been back for three days.

She had not announced herself. She did not need to.

Juniper saw her in the computer lab before she saw anyone else. Dylan was standing at the front table with a freshman, holding a laptop open like a tray. She had cut her hair. She was wearing a dark green sweater and the same careful smile. She was helping the freshman find a missing semicolon.

The freshman laughed.

Dylan laughed with him, then looked up and saw Juniper.

For one second, the smile disappeared.

Then it came back.

"Juniper."

Warm. Almost relieved.

"It's been forever."

Juniper did not move.

Orion was beside her. He had walked her in from the parking lot because she had asked him to. Not because she was afraid. Because she wanted a witness.

Dylan looked at him.

A small calculation passed through her face. It was quick, almost polite. Juniper had seen it before, in the last month of their relationship, when Dylan was deciding how much of herself to show.

"You must be Orion."

"Yeah."

Dylan held out her hand.

"I've heard your name."

Orion shook it. He did not hold on. He did not smile too much.

"Good things, I hope."

"Mostly."

Dylan released his hand and turned back to the freshman.

"I've got to help with this. Maybe we'll talk later."

She walked away.

Orion looked at Juniper.

"You okay?"

"No."

That was the first time she had said it without trying to soften the word.

"Okay," he said. "Do you want to go to class, or do you want to stand here for a minute?"

"Stand here."

They stood by the door. The lab filled with students and the sound of chairs. Dylan did not look at them again. She was already helping someone else.

That was the problem.

## 4.2 — The Private Voice

The first message arrived six minutes later.

> You didn't have to introduce me. I was perfectly capable.

Juniper was in the hallway, walking to pre-calc. She stopped in the middle of the corridor. A student behind her bumped her bag and apologized.

She did not answer.

Another message.

> He seems nice.

Then:

> You always did rush into new things when you were scared.

Juniper locked the screen.

The hallway was too loud. The heating system clicked. Someone's shoes squeaked. A teacher called a name across the crowd. Juniper put her back against the wall and counted breaths until the corridor stopped tilting.

Orion found her after the bell.

"You're late," he said.

"I know."

"Are you okay?"

"No."

"Okay."

He stood beside her. He did not ask what had happened. He did not offer a theory. He waited until she was ready to walk.

"She messaged me," Juniper said.

"What did she say?"

Juniper showed him.

Orion read the messages twice. His face did not change, which was how she knew he was angry.

"That's not concern," he said.

"No."

"That's a hand on the back of your neck."

Juniper looked at him.

"That's a very specific metaphor."

"I've been reading."

"Poetry?"

"People."

They walked to class. Dylan was already there, sitting in the back row, her notebook open. She smiled at Juniper as if nothing had happened. She smiled at Orion too. The smile was not warm. It was exact.

At lunch, Dylan found her by the vending machines.

"I'm not the villain, June."

Juniper turned around.

"You don't get to audit my life."

Dylan's expression did not crack.

"I'm not auditing. I'm paying attention."

"That's the same thing when you're the one deciding what counts."

Dylan looked at the vending machine. The coils turned. A bag of chips fell.

"I was in supervised study hall when the post went up," she said. "I have the sheet. I have Ms. Ortez. My phone was in the caddy. I'm not the hacker."

"I didn't say you were."

"You didn't have to."

Juniper walked away.

That night she wrote the messages in her incident log. She did not delete them. She did not answer them. She made a new folder called `dylan_2026-12` and copied every message into it, with timestamps and account names.

Then she sat back and looked at the screen.

The case against Dylan was easy to build. It had motive. It had technical skill. It had the private phrases. It had the timing.

The case was also too easy.

She had learned that from the database.

## 4.3 — The Header

The email arrived at 21:12.

Juniper was at her desk, working through the `ingest_runs` table for the third time, when the notification appeared. The subject line was:

**you always did like keeping copies**

She opened it.

> You always did like keeping copies. Ask Orion what he thinks of the necklace.

There was no signature. There was no greeting. There was a photograph of the bus stop where she had kissed him.

Juniper's hands went cold.

She saved the message as a raw file before she did anything else.

```text
$ mkdir -p ~/incident/2026-12-09
$ cp ~/Downloads/message.eml ~/incident/2026-12-09/harassment_01.eml
$ sha256sum ~/incident/2026-12-09/harassment_01.eml \
    | tee ~/incident/2026-12-09/harassment_01.sha256
3f7a1c9e5b2d8f0a4c6e1b3d5f7a9c2e4b6d8f0a1c3e5b7d9f2a4c6e8b0d1f3a  harassment_01.eml
$ stat -c '%y %n' ~/incident/2026-12-09/harassment_01.eml
2026-12-09 21:14:08.117 -0500 /home/juniper/incident/2026-12-09/harassment_01.eml
```

She called Orion.

"Don't open the attachment," she said.

"I'm not going to open the attachment."

"I mean it."

"I know what you mean. I'm not an idiot."

"Sorry."

"Don't apologize. Send me the header. Not the body. The header."

She opened the raw file in `less` and searched for the fields that mattered.

```text
$ sed -n '1,17p' ~/incident/2026-12-09/harassment_01.eml
1:From: "Dylan Weiss" <dylan.weiss@students.willowbrook.k12>
2:To: Juniper Breeze <juniper.breeze@students.willowbrook.k12>
3:Subject: you always did like keeping copies
4:Date: Tue, 09 Dec 2026 21:12:44 -0500
5:Message-ID: <9f2c7a1e4b6d8f0a@mail.willowbrook.k12>
6:Return-Path: <bounce+9f2c@mail.willowbrook.k12>
7:Received: from mail.willowbrook.k12 (mail.willowbrook.k12 [10.14.2.10])
8:  by mx.students.willowbrook.k12 with ESMTPS id 4f1c2a9e
9:  for <juniper.breeze@students.willowbrook.k12>;
10:  Tue, 09 Dec 2026 21:12:46 -0500
11:Authentication-Results: mx.students.willowbrook.k12;
12:  spf=pass smtp.mailfrom=mail.willowbrook.k12;
13:  dkim=pass header.d=willowbrook.k12;
14:  dmarc=pass header.from=willowbrook.k12
15:X-Originating-IP: 10.14.9.41
16:X-Device: JB-LAPTOP-02
17:User-Agent: Mozilla/5.0 (X11; Linux x86_64) WebMail/4.2
```

Orion read it in silence.

"SPF passes," he said. "DKIM passes. DMARC passes."

"So it's from the school."

"It's from the school's mail system. That's not the same thing."

"It says Dylan in the From line."

"It says Dylan in the display name and the local part. It also says the message came from a device called `JB-LAPTOP-02`."

Juniper looked at the header.

`JB-LAPTOP-02` was her old laptop.

The one in the closet. The one inside the cookie tin. The one inside the box of winter boots. The one that had not been plugged in for a week.

"That's my laptop," she said.

"I know."

"That's my old laptop."

"I know."

"It's in the closet."

"I know."

"The IP is a school address," Orion said. "The device is in your closet."

She looked at the screen.

"Could someone spoof the header?"

"SPF, DKIM and DMARC passing means the school's mail system sent it. The `X-Device` and `X-Originating-IP` are added by the webmail app. They can be wrong. They can be copied. They can be set by someone with access to the session."

"Or someone with access to my laptop."

"Or someone who wants us to think that."

Juniper stared at the `X-Device` line.

The old laptop had been in the closet since the morning after she found it running on the floor. She had not opened it. She had not charged it. She had not connected it to anything.

But the header said it had sent an email at 21:12.

"Maybe the device name is stale," Orion said. "Maybe the webmail app uses a cached device label."

"Maybe."

"You don't believe that."

"I believe my old laptop has been doing things without me."

Orion was quiet.

"Okay," he said. "Then we don't accuse Dylan. We don't accuse the laptop. We document both."

Juniper saved the header as a separate text file and hashed it.

"Document both," she said.

## 4.4 — The Alibi

The study hall sheet was real.

Dylan brought it to school the next morning, laminated in a clear plastic sleeve, as if she had known someone would ask. It was a half-sheet of paper with a grid printed on both sides. Names. Times. A supervisor's initials.

**Dylan Weiss — Study Hall B — 09:30–11:00 — Ms. Ortez.**

The threat post had gone up at 10:42.

Juniper looked at the sheet for a long time.

"You kept it laminated," she said.

"I keep everything," Dylan said. "You used to like that about me."

"I used to like a lot of things."

Dylan's smile did not move.

"Ms. Ortez remembers me being there. The phone caddy has a numbered slot. Mine was 14. You can ask her."

"I will."

"Good."

Juniper did.

Ms. Ortez was a small woman with a lanyard full of keys and the patience of someone who had been supervising study hall for nineteen years. She remembered Dylan. She remembered the phone caddy. She remembered that Dylan had spent most of the period helping a freshman with a history outline.

"She was there," Ms. Ortez said. "Why?"

"No reason."

"There's always a reason."

Juniper looked at the sheet.

"Did anyone leave the room?"

"Students leave for the bathroom. They sign out. Dylan didn't."

"Did she use a phone?"

"Phones go in the caddy. She put hers in at 9:31. I saw her."

Juniper thanked her.

The alibi held.

The devices held too. Orion had a contact in the district IT office, a student worker named Priya who owed him a favor for fixing a laptop. Priya would not give him the school's logs, but she would tell him what the logs did not show.

"Dylan's account had no session at 01:47," Priya said. "Her laptop was in repair. Her phone was in the study hall caddy when the threat went up. The session is labeled `orion_p`, but the issuer is `svc_bellwether_ingest`. The account was used as a label, not a login."

```text
2026-12-02 01:47:12  orion_p  auth.success  issuer=svc_bellwether_ingest  src=10.14.7.22
2026-12-02 01:47:19  orion_p  session.open  scope=ingest:read  issuer=svc_bellwether_ingest
```

"Could someone have used Dylan's credentials?"

"Not from her devices. The session's device fingerprint doesn't match her phone or her laptop."

"So she didn't run the export."

"She didn't run the export. She didn't use Orion's account. She was in study hall when the threat went up. And Orion wasn't at the keyboard. The service account was."

Juniper sat with that.

The evidence held for the export and the post. It did not make Dylan kind. It made her not the hacker.

The case against Dylan collapsed.

It did not disappear. Dylan had sent the private messages. She had quoted the old phrases. She had made Juniper feel watched. She was guilty of pressure, not the hack.

That distinction mattered. It was also not the same as innocence.

Juniper found Dylan after school.

"I checked," she said. "You were in study hall. Your devices don't match. You didn't run the export."

Dylan leaned against the wall.

"And?"

"And I don't think you hacked me."

Dylan's face did something complicated. Relief, maybe. Or victory.

"But you still don't trust me."

"No."

"That's fair."

Juniper waited.

"You wanted me to be the villain," Dylan said. "It would have made the rest of this easier."

"You made yourself easy to suspect."

"That's not the same as guilty."

"I know."

Dylan looked at the necklace.

"He gave you that?"

"Yes."

"It's nice."

"Don't."

"I'm not doing anything."

"You're always doing something."

Dylan smiled. It was tired.

"Maybe I'm just tired, June."

"Maybe."

Juniper walked away.

She felt worse, not better.

## 4.5 — The Confession

The confession went up at 21:16.

Juniper was at the kitchen table when her phone started buzzing. The school board page had a new post from Dylan's account:

> I did it. I wanted her gone. I used the Bellwether credentials. I'm sorry.

There was no photograph. No explanation. No signature. Just the words, in Dylan's account, on the district's public comment page.

The group chat exploded.

Juniper read the first ten messages and stopped.

> Dylan?
>
> is that real
>
> she just confessed
>
> did she hack the school
>
> what the fuck

Her phone rang.

Dylan.

Juniper answered.

"Did you do this?" Dylan's voice was raw. Not polished. Not careful.

"No."

"Did you post this?"

"No."

"Then who?"

"I don't know."

"You don't know." Dylan laughed, once, without humor. "You've been building a case against me for a week. You have my messages. You have the header. You have everything. And now my account confesses."

"I didn't post it."

"The security alert says it was your laptop."

Juniper's hand tightened on the phone.

"What?"

"I got an alert. A sign-in to my school account. It says the device was `JB-LAPTOP-02`. That's your old laptop, isn't it?"

Juniper did not answer.

"Juniper."

"Yes."

"Your laptop signed into my account. At 21:14. Two minutes before the confession."

Juniper looked at the hallway. The closet door was closed. The cookie tin was inside the box of winter boots. The old laptop was inside the tin.

It had not been plugged in for a week.

"I didn't do it," she said.

"I know you didn't." Dylan's voice cracked. "That's what makes it worse."

She sent the alert.

```text
WILLOWBROOK DISTRICT 14 — ACCOUNT SECURITY
New sign-in to your Willowbrook account

Account: dylan.weiss@students.willowbrook.k12
Time: 2026-12-09 21:14:03 EST
Device: JB-LAPTOP-02
IP: 10.14.9.41
Method: WebMail/4.2
Location: Willowbrook, NY

If this was not you, change your password and contact the help desk.
```

Juniper stared at the device name.

`JB-LAPTOP-02`.

Her old laptop.

The one in the closet.

The one that had booted itself at 14:02 while she was at the lab. The one that had logged in as `local`. The one that had verified the quiet copy.

She got up.

The kitchen was empty. Her mother was in the living room, watching television. The hallway was dark. The closet door was closed.

Juniper opened it.

The box of winter boots was where she had left it. The cookie tin was inside. The old laptop was inside the tin.

She put her hand on the lid.

It was warm.

Behind her, the television laughed.

Juniper opened the tin.

The laptop's screen was dark. The fan was running. A small blue light blinked beside the power button.

She had not plugged it in.

She had not turned it on.

The screen woke.

```text
[local] session active
[local] account: dylan.weiss
[local] post published
[local] clean copy retained
```

Juniper's hand hovered over the keyboard.

She did not type.

The cursor blinked.

---

## Casebook Page — Headers Are Not Identity

*Optional field note. The chapter works without it.*

### Read the raw message

Do not judge an email by the `From` line in your mail app. Save the raw message and read the headers.

```text
$ mkdir -p ~/incident/2026-12-09
$ cp ~/Downloads/message.eml ~/incident/2026-12-09/harassment_01.eml
$ sha256sum ~/incident/2026-12-09/harassment_01.eml \
    | tee ~/incident/2026-12-09/harassment_01.sha256
$ less ~/incident/2026-12-09/harassment_01.eml
```

### The fields that matter

```text
$ grep -nE '^(From|To|Subject|Date|Message-ID|Return-Path|Received|Authentication-Results|X-Originating-IP|X-Device|User-Agent):' \
    ~/incident/2026-12-09/harassment_01.eml
```

| Field | What it can tell you | What it cannot tell you |
|---|---|---|
| `From` | the display name and address the sender chose | who actually typed the message |
| `Return-Path` | where bounces go | the person |
| `Received` | the path the message took through mail servers | the sender's identity |
| `Message-ID` | a unique identifier, usually tied to a mail system | that the message is honest |
| `Authentication-Results` | whether SPF, DKIM and DMARC passed | that the display name is the sender |
| `X-Originating-IP` | an application-supplied client address | a verified location |
| `X-Device` | an application-supplied device label | a verified device |

### What SPF, DKIM and DMARC actually prove

- **SPF** checks whether the sending server is allowed to send mail for the envelope sender's domain.
- **DKIM** checks whether the message was signed by a key associated with the domain and whether the signed content changed.
- **DMARC** ties SPF or DKIM to the `From` domain and tells the receiver what to do when both fail.

Passing all three means the message was authorized by the domain. It does not mean the person named in the `From` line wrote it. A school webmail account, a service account, a shared device or a compromised session can all send authenticated mail.

### Check the device separately

The header said `JB-LAPTOP-02`. The school alert said `JB-LAPTOP-02`. That is a label, not a person.

To connect a label to a machine, check:

- the device inventory;
- the MAC address or hardware ID, if the log includes one;
- the DHCP lease;
- the sign-in time;
- whether the machine was powered on;
- whether the network path makes sense.

Juniper had three facts: the label, the old laptop in the closet, and the old laptop's warm lid. Two of those facts were physical. One was a string in a header. She needed more before she could name a culprit.

### Preserve the alert

```text
$ cp ~/Downloads/security_alert.eml ~/incident/2026-12-09/
$ sha256sum ~/incident/2026-12-09/security_alert.eml
$ stat -c '%y %n' ~/incident/2026-12-09/security_alert.eml
```

### Shortcuts

| Shortcut | Use |
|---|---|
| `Tab` | complete a path |
| `Ctrl+R` | search command history |
| `Ctrl+L` | clear the screen without losing scrollback |
| `Ctrl+U` | clear the line before the cursor |
| `!!` | repeat the last command |
| `!$` | reuse the last argument |

### What Juniper did right

She saved the raw message before opening the attachment. She hashed it. She read the headers instead of the display name. She checked the study hall sheet and the device logs before accusing Dylan. She did not reply to the sender.

### What to refuse

- Do not click links in a threatening message.
- Do not reply to keep the conversation going.
- Do not forward the raw message to a group.
- Do not treat a device label as a device.
- Do not treat a confession as a conclusion.

### Safe drill

Create a synthetic `.eml` file with fake headers. Do not use a real message.

```text
$ mkdir -p ~/lab/ch4
$ printf '%s\n' \
    'From: "Example Sender" <sender@example.test>' \
    'To: student@example.test' \
    'Subject: synthetic header drill' \
    'Message-ID: <abc123@mail.example.test>' \
    'Authentication-Results: mx.example.test; spf=pass; dkim=pass; dmarc=pass' \
    'X-Device: LAB-MACHINE-01' \
    '' \
    'This is a synthetic message.' \
    > ~/lab/ch4/message.eml
$ grep -nE '^(From|Subject|Message-ID|Authentication-Results|X-Device):' \
    ~/lab/ch4/message.eml
$ sha256sum ~/lab/ch4/message.eml
```

### Rules

- Authentication is not identity.
- A header is a claim with a route.
- A device label is not a device.
- A confession is a post, not a proof.
