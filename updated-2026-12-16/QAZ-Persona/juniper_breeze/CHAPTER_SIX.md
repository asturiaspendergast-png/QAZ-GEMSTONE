# Chapter Six — Juniper's Coded Message

**Status:** prose draft, continues from [Chapter Five](CHAPTER_FIVE.md) · **Spoiler:** Volume One, Chapter Six
**Artifact:** a canary scholarship record; a staging access log; a clean-copy manifest.

---

## 6.1 — The Canary

The school closed for two days after the lockdown.

Juniper spent the first day in bed and the second day at Weyland, in Lab 3B, with the blinds down and three people who should not have been there.

Devi arrived last.

She was a small, precise person with a lanyard full of keys and a look that suggested she had already run the risk assessment and did not like the result. She put her bag on the table and did not sit down.

"I have maybe forty minutes," she said. "And I need to say this first: if this goes wrong, I lose my job."

"Then we do it in writing," Emily said.

Devi looked at her.

"You're the journalist."

"I'm the one who writes things down."

"Good. Write this down: I am authorizing a test record in the Bellwether staging environment. Not production. Not a real student. No credentials. No live data. If anyone asks, I am the one who said yes."

Emily wrote it down.

Juniper pushed a folder across the table.

"Here's the record."

The file was a CSV with one row.

```csv
student_id,name,award,deadline
NS-2027-0000-ALPHA,Mira Solano-Reyes,13370,2027-02-13
```

"That's it?" Devi asked.

"That's the canary."

"It looks like a scholarship record."

"It is a scholarship record. It's just not a real one."

Devi read the row twice.

"The amount is weird."

"Thirteen thousand three hundred and seventy. It's unique. If it shows up anywhere else, we know where it came from."

"The name?"

"Generated from a random list. The ID is fake. The deadline is fake. There is no Mira Solano-Reyes."

Devi opened the district roster on her tablet. She searched the name. She searched the ID. She checked the date-of-birth field in the staging schema.

"No match," she said. "No student, no applicant, no employee."

"Then it's clean," Juniper said.

"It's synthetic," Devi said. "That's not the same as clean. But it's allowed."

Orion read the row.

"A canary is not a trap for a person," he said. "It's a trap for a copy."

"That's the idea."

"If the attacker copies the staging import, the canary goes with it. If the canary appears in a post, a leak or a query, we know which copy leaked."

"And if it doesn't?"

"Then we learn that too."

Juniper hashed the file.

```text
$ sha256sum canary.csv
b4e6d8f0a2c4e6b8d0f2a4c6e8b1d3f5a7c9e0b2d4f6a8c1e3b5d7f9a2c4e6b8  canary.csv
```

Devi copied it into the staging import folder.

"One row," she said. "One query. If Northstar's audit account touches it, the log will show the account, the time and the source address. It will not show a person."

"That's enough," Juniper said.

"It's not enough for a court."

"It's enough for a direction."

Devi looked at her for a moment.

"You're not going to do anything stupid with this."

"I'm going to find out who is using my name."

"That's not an answer."

"It's the only one I have."

Devi closed her laptop.

"Forty minutes," she said. "Then I want the staging account disabled and the canary removed."

"Agreed."

"Say it back."

"Staging account disabled. Canary removed. No production. No real students."

"Good."

She left.

Emily looked at the closed door.

"She's scared."

"She should be," Juniper said. "She's the only adult who has done anything useful."

## 6.2 — The Bait

Nothing happened for two days.

Juniper checked the staging log every morning and every night. The canary sat in the import folder like a hook in still water. No one queried it. No one copied it. The school reopened. The hallways were quiet in the way hallways are quiet after a threat: too many adults, too few jokes.

On the third morning, Orion called.

"Check the log."

She opened the staging console.

```text
$ grep -n 'NS-2027-0000-ALPHA' staging_access.log
184:2027-02-11 02:13:07 | svc_northstar_audit | staging.query | canary=NS-2027-0000-ALPHA | src=10.14.8.19
```

Juniper read the line three times.

The account was `svc_northstar_audit`.

Not Dylan.

Not Orion.

Not a student.

A Northstar service account.

"Who uses that account?" she asked.

"Devi says it's a vendor audit account. It's supposed to run monthly reconciliation. It should not be querying a single student record at two in the morning."

"Can she tell who was behind it?"

"The account is a service account. There's no person attached. But the source address is a Northstar staging host."

"Not the school."

"Not the school."

Juniper sat back.

The canary had worked.

It had not given her a name. It had given her a direction. The query had come from inside Northstar's own environment, using Northstar's own audit account, against a record that existed only in the school's staging import.

"Someone inside Northstar knows about the trap," she said.

"Or someone with access to their environment."

"Same thing."

"Not legally."

"Orion."

"I'm serious. There's a difference between a person and a service account. You taught me that."

She looked at the log.

"I know."

"Then say it."

"The account is not a person. The account is a door. We need to find who was holding the handle."

Orion was quiet.

"That's better."

Emily arrived twenty minutes later with a printout of the log and a legal pad.

"Can I publish this?"

"Not yet."

"Why not?"

"Because it's a service account. If we publish now, Northstar will say it was a routine audit and the school will believe them."

"Then we need the routine."

"We need the exception."

Emily looked at the log.

"The timestamp is the exception. Two thirteen in the morning. One record. A fake student."

"Good."

"You're learning."

"I've had a bad year."

## 6.3 — The Response

The response came the next morning.

Juniper's school drive had a new folder.

It was called `northstar_finalists_2027`.

Inside was a CSV with one row:

```csv
student_id,name,award,deadline
NS-2027-0000-ALPHA,Mira Solano-Reyes,13370,2027-02-13
```

The canary.

There was a text file beside it.

```text
You want a canary? I have a whole flock.
```

Juniper stared at the screen.

The folder had been created at 02:13.

She checked the share log. The upload came from her student account.

She had not uploaded it.

At 10:42, a post appeared on the district's public comment page from her account:

> I have the names. You have until Friday.

The school went into lockdown again.

This time, Juniper was in pre-calc. The intercom called her name. Mr. Alvarez looked at her with an expression she had never seen from him before. It was not anger. It was fear.

"Leave your things," he said.

The hallway was full of closed doors. A security officer walked her to the office. Marcus Vale was there, in the same dark coat, with the same patient face.

"Again," he said.

"I didn't post it."

"The account is yours."

"The account is always mine. That's the point."

Vale folded his hands.

"Ms. Breeze, you are making this worse."

"I'm making it visible."

"There is a difference between visible and true."

"Yes," she said. "That's why I document."

Her mother arrived forty minutes later. She did not ask if Juniper had done it. She looked at Vale, then at the principal, then at the form on the table.

"Where is my daughter's laptop?"

"Your daughter's laptop is not relevant," Vale said.

"It is if you're accusing her."

"We are not accusing anyone."

"You have a funny way of not accusing."

They took Juniper's school-issued tablet. They did not take her new laptop, because it was at home. They did not take the old laptop, because no one knew it was still in the closet.

Her mother drove her home in silence.

At the kitchen table, she said, "You have to stop."

"I can't."

"You can. You just don't want to."

Juniper looked at her.

"If I stop, they win."

"This is not a game."

"I know."

"Do you?"

Juniper did not answer.

Her mother put her hand on the table.

"I am not going to watch you disappear into this," she said. "You are eighteen. You are allowed to make choices. You are not allowed to make them alone."

Juniper looked at the hand.

"Okay," she said.

"Okay what?"

"Okay, I'll tell you what I'm doing."

"Now?"

"Now."

She told her mother about the canary, the staging log, the service account, the folder on her drive, the post. She did not tell her about the old laptop. Not yet.

Her mother listened without interrupting.

When Juniper finished, she said, "You need a lawyer."

"I know."

"And you need to eat something."

"I know."

"And you need to stop saying 'I know' like it's a complete sentence."

Juniper almost laughed.

"Okay."

## 6.4 — The Clean Copy

That night, Juniper opened the closet.

She had not touched the old laptop since Chapter Four. It was still in the cookie tin, inside the box of winter boots. She had wrapped the tin in a towel and put a rubber band around it, as if the rubber band could stop a machine.

The towel was warm.

She took the tin out. She put it on the kitchen table. She did not open it.

She connected a live USB to the old laptop's side port and booted from it, not from the internal drive. The live system came up on the screen. She mounted the internal drive read-only.

```text
$ sudo mount -o ro /dev/sda2 /mnt/old
$ ls -la /mnt/old/home/juniper
drwxr-xr-x 1 juniper juniper 4096 Feb 12 02:13 .
drwxr-xr-x 1 juniper juniper 4096 Feb 12 02:13 ..
drwxr-xr-x 1 juniper juniper 4096 Feb 12 02:13 BREEZE
drwxr-xr-x 1 juniper juniper 4096 Feb 12 02:13 quiet_copy_02
```

There was a new directory.

`quiet_copy_02`.

Juniper opened it.

```text
$ find /mnt/old/home/juniper/quiet_copy_02 -maxdepth 2 -type f \
    -printf '%s\t%p\n' | sort -n
612     .../quiet_copy_02/README.txt
1024    .../quiet_copy_02/MANIFEST.sha256
1288490188 .../quiet_copy_02/northstar_dump.tar.zst
```

The README was two lines.

```text
# keep the quiet copy.
# the loud one is for them.
```

Juniper stared at it.

She opened the manifest.

```text
9f2c7a1e...  northstar_dump.tar.zst
# verified before the overwrite.
# source: /home/juniper/school-sync/northstar_finalists_2027
```

She ran the hash.

```text
$ sha256sum /mnt/old/home/juniper/quiet_copy_02/northstar_dump.tar.zst
9f2c7a1e...  northstar_dump.tar.zst
```

It matched.

The clean copy had been made before the attacker overwrote the school drive. It had provenance. It had a hash. It had a timestamp of 02:13.

Juniper sat back.

The old laptop had done it again.

Or something on the old laptop had.

She looked at the message.

*Keep the quiet copy.*

She read it as a taunt. The machine had been in her house for months. It had watched her. It had copied her work. It had left her a note as if it were helping.

She closed the tin.

"Stop," she said.

The laptop's fan spun up.

She put the tin back in the box. She put the box back in the closet. She closed the door.

Then she went to the kitchen and wrote in her notebook:

```text
The old laptop preserved a clean copy of the dump.
The copy is intact.
The message is not an explanation.
Do not trust the helper.
Do not trust the taunt.
Find the parent.
```

She looked at the words.

Then she added:

```text
The canary worked.
The account is a door.
The door has a handle.
```

Her phone buzzed.

Orion.

> Did you find anything?

She looked at the closet door.

> A clean copy.

> From who?

She typed the only answer she had.

> I don't know yet.

---

## Casebook Page — Canaries, Not Traps for People

*Optional field note. The chapter works without it.*

### A canary is a unique fake record

A canary record is a piece of synthetic data with a unique value. If it appears somewhere it should not, you know which copy leaked.

It is not a phishing page. It is not a fake login. It does not collect credentials. It is a marker.

```csv
student_id,name,award,deadline
NS-2027-0000-ALPHA,Mira Solano-Reyes,13370,2027-02-13
```

The ID, name, amount and deadline are all fake. The amount is unique enough to search for. The ID is unique enough to log.

### Use an authorized staging environment

Do not plant a canary in production. Do not use real student data. Do not touch a system you do not have written permission to test.

Before you seed anything, write down:

- the system;
- the owner;
- the scope;
- the data;
- the start and end time;
- who will remove it;
- who will review the log.

Devi's authorization was narrow: one fake row, one staging import, forty minutes, no production. That is the shape of a safe test.

### Read the log

```text
$ grep -n 'NS-2027-0000-ALPHA' staging_access.log
184:2027-02-11 02:13:07 | svc_northstar_audit | staging.query | canary=NS-2027-0000-ALPHA | src=10.14.8.19
```

The log gives you an account, a time, an action and a source address. It does not give you a person. A service account is a door, not a face.

### Preserve the result

```text
$ mkdir -p ~/incident/2027-02-11
$ cp staging_access.log ~/incident/2027-02-11/
$ sha256sum ~/incident/2027-02-11/staging_access.log \
    | tee ~/incident/2027-02-11/staging_access.sha256
$ stat -c '%y %n' ~/incident/2027-02-11/staging_access.log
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

She got written authorization. She used a staging system, not production. She used a fake record, not a real student. She hashed the canary and the log. She did not publish the service account as a person.

### What to refuse

- Do not build a fake login page to collect credentials.
- Do not seed a canary in a system you do not own or have permission to test.
- Do not use real names, real student IDs or real awards.
- Do not publish the canary data.
- Do not treat a service account as a culprit.

### Safe drill

Use a local CSV and a synthetic log. No network.

```text
$ mkdir -p ~/lab/ch6
$ printf '%s\n' \
    'student_id,name,award,deadline' \
    'NS-2027-0000-ALPHA,Mira Solano-Reyes,13370,2027-02-13' \
    > ~/lab/ch6/canary.csv
$ printf '%s\n' \
    '2027-02-11 02:13:07 | svc_northstar_audit | staging.query | canary=NS-2027-0000-ALPHA | src=10.14.8.19' \
    > ~/lab/ch6/staging_access.log
$ sha256sum ~/lab/ch6/canary.csv
$ grep -n 'NS-2027-0000-ALPHA' ~/lab/ch6/staging_access.log
$ awk -F'|' '{print $2}' ~/lab/ch6/staging_access.log | sort | uniq -c
```

### Rules

- A canary marks a copy. It does not catch a person.
- A service account is a door. Find the hand on the handle.
- Authorization before instrumentation.
- Preserve the log before you interpret it.
