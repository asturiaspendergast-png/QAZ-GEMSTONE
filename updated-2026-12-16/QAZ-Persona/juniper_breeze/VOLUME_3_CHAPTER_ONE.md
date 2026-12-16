# Volume Three, Chapter One — The Deleted

**Status:** prose draft; follows [Volume Two, Chapter Thirteen](VOLUME_2_CHAPTER_THIRTEEN.md) · **Spoiler:** all three volumes
**Artifact:** a redacted 2025 disposition roster.

---

```text
-- snapshot: 2027-07-12T06:40:00-04:00
$ sqlite3 -header -column clean_copy.db \
  "select student_id, school, disposition, name from dispositions where cohort = 2025 order by student_id limit 8;"
student_id   school      disposition    name
2025-0401    Northgate   transferred    [redacted]
2025-0404    Northgate   counseled      [redacted]
2025-0409    Northgate   transferred    [redacted]
2025-0417    Northgate   transferred    [redacted]
2025-0422    Northgate   counseled      [redacted]
2025-0430    Northgate   transferred    [redacted]
2025-0436    Northgate   counseled      [redacted]
2025-0441    Northgate   transferred    [redacted]
```

---

## 1.1 — The First Task

On July 12, 2027, Juniper Breeze became WRAITH at 06:40.

She did not feel like a wraith. She felt like a girl who had slept on a couch and was now sitting in the back room of a lawyer's office with a mug that said `WORLD'S OKAYEST ATTORNEY`.

The back room had been a storage closet. Ruth had cleared it out, installed a folding table and three monitors, and put a whiteboard on the wall. The whiteboard had the rules on it:

```text
1. The record before the story.
2. Consent before a name.
3. Chain of custody before publication.
4. No one gets erased twice.
5. Do not become the thing you are hunting.
```

Juniper had read them every morning for four days.

She still did not know if she believed them.

She knew she needed them.

Emily was at the other end of the table with her recorder and her notebook. Orion was in the chair by the door with his crutches against the wall and his laptop open to the provenance binder. Dylan was in the corner with a coffee and a gas-station danish. Ruth was in the doorway with her arms crossed.

“You don't have to be here,” Juniper said.

“I know,” Ruth said.

“You could sleep.”

“I could.”

“You're not going to.”

“No.”

Juniper looked at the screen.

The clean copy was open in a read-only SQLite shell. The database was a copy of a copy, mounted from the evidence drive with `mode=ro`. The table `dispositions` had 18,422 rows. The public count had 18,422 rows too. That was the trick. The count was complete if you started in 2026.

The 2025 rows were still there.

They had been removed from the public count, not from the database.

“Thirty-one,” Orion said.

Juniper looked at the query.

```sql
select count(*)
from dispositions
where cohort = '2025';
```

`31`.

“Thirty-one students,” Emily said.

“Thirty-one rows,” Orion said. “Some students may have more than one.”

“How many unique IDs?”

“Twenty-nine.”

“And the names?”

“Seven redacted.”

Juniper looked at the roster.

Seven rows with `[redacted]` in the name column.

Seven people.

“Why only seven?” Dylan asked.

“Because the redaction was applied after the export,” Orion said. “The disposition table was scrubbed, but the library-card table wasn't.”

Juniper looked at him.

“The library-card table.”

“Yes.”

“The district's library system uses student IDs.”

“Yes.”

“And the clean copy has the library cards.”

“Yes.”

“So the names are still there.”

“Some of them.”

Juniper looked at the screen.

“Show me.”

Orion typed.

```sql
select d.student_id, d.disposition, l.name, l.status
from dispositions d
join library_cards l on l.student_id = d.student_id
where d.cohort = '2025'
  and d.name = '[redacted]'
order by d.student_id;
```

The output was seven rows.

Six of them had `[redacted]` in the library card too.

One did not.

```text
2025-0417|transferred|Tessa Marlow|inactive
```

Juniper looked at the name.

“Tessa Marlow,” she said.

“Yes.”

“She was transferred.”

“Yes.”

“In 2025.”

“Yes.”

“Before Nadia.”

“Yes.”

The room was quiet.

“The public count starts in 2026,” Emily said.

“Yes.”

“So she was erased before the story started.”

“Yes.”

Juniper looked at the name.

“We found one.”

“We found a name,” Orion said. “We haven't found her.”

“No.”

“We have a library card and a disposition. That's not a person.”

“No.”

“It's a lead.”

Juniper looked at the screen.

“It's a start.”

## 1.2 — The Join

They spent the next hour proving the name.

Orion did not trust a single row. He checked the library-card table's schema, the export timestamp, the source hash and the foreign-key relationship. He checked whether `2025-0417` appeared in any other table. He checked whether the name had been changed after the export. He checked whether the row was a duplicate.

It was not a duplicate.

It was a student.

The library card was issued on 2024-08-19. It was used at the Northgate branch on 2024-09-03, 2024-09-17, 2024-10-01 and 2025-01-14. It was marked inactive on 2025-06-02.

The disposition was dated 2025-05-28.

The transfer was dated 2025-06-01.

The library card was deactivated the day after the transfer.

“She left,” Emily said.

“She was moved,” Juniper said.

“Same thing?”

“No.”

Orion pulled up the yearbook.

The 2025 Northgate yearbook was a PDF with OCR text and a photograph index. The index was alphabetical. `Marlow, Tessa` was on page 84. The photo was a girl with dark hair, a crooked smile and a small scar above her left eyebrow.

The library card had no photo.

The yearbook did.

“It's her,” Emily said.

“It's a photograph,” Orion said.

“It's a photograph with a name and a school and a year.”

“It's a claim.”

“It's a corroborating claim.”

“It's still a claim.”

Juniper looked at the photo.

The girl in the photo was sixteen in 2025. The record said her birth year was 2009. She was eighteen now.

Juniper did the math twice.

“She's eighteen,” she said.

“If the birth date is right.”

“It's in the library card.”

“It's in the record.”

“Orion.”

“I'm being careful.”

“I know.”

“You're being human.”

“I'm trying.”

Orion looked at the screen.

“The transfer letter is in the district's correspondence table,” he said.

“Show me.”

He opened it.

It was a template.

> Dear Ms. Marlow,
>
> Following a review of Tessa's academic and behavioral record, the district has determined that a transfer to the Northgate Alternative Learning Center will best support her continued progress. This placement is not disciplinary. It is a fresh start.

The letter was signed by a counselor Juniper did not recognize.

The cc line had a name: `S. Arden`.

Juniper looked at it.

“Arden signed off.”

“Her office did.”

“Same thing.”

“Not in court.”

“In court, it's a document.”

“Yes.”

“A document with her name.”

“Yes.”

Juniper looked at the photo.

“Where is Tessa now?”

“The library card is inactive,” Orion said. “The transfer record ends at the alternative center. The alternative center's enrollment table is not in the clean copy.”

“Of course it isn't.”

“The community center has a volunteer roster.”

Juniper looked at him.

“What?”

“The Northgate Community Center. It's a public nonprofit. The volunteer roster is public.”

“And?”

Orion turned the laptop around.

The roster had a photo.

A girl with dark hair, a crooked smile and a small scar above her left eyebrow.

The name was `Tessa Reed`.

“She changed her name,” Emily said.

“She changed her record,” Juniper said.

“She changed her life.”

Juniper looked at the photo.

“She's alive.”

“Yes.”

“She's here.”

“Yes.”

“In Northgate.”

“Yes.”

Juniper stood up.

“We have to go.”

“No,” Ruth said.

Juniper looked at her.

“What?”

“We have to ask.”

“Ask who?”

“Her.”

“Ruth.”

“You wrote the rule.”

Juniper looked at the whiteboard.

`2. Consent before a name.`

“I know.”

“Then don't go to her with a file.”

“I'm not going to publish it.”

“You're going to show up at her job with a photograph and a transfer letter.”

“I'm going to ask her if she wants to talk.”

“Are you?”

Juniper looked at the photo.

“Yes.”

“Then go with Emily. Not alone. And don't take the file.”

“I need the file.”

“You need the question. The file can wait in the car.”

Juniper looked at Ruth.

“You're very good at this.”

“I've had practice.”

## 1.3 — The Community Center

The Northgate Community Center was a brick building with a blue awning and a sign that said `ALL ARE WELCOME` in three languages. It had a food pantry, a computer lab and a room with a piano.

Juniper and Emily arrived at 09:10.

They did not take the file.

They took a notebook, a phone and a question.

The volunteer roster was at the front desk. Tessa Reed was scheduled for the morning shift. The desk volunteer said she was in the kitchen.

Juniper stood in the hallway.

She could see the kitchen door.

She could see the girl with the dark hair and the crooked smile.

Tessa was laughing at something. She was holding a tray of muffins. She was alive.

Juniper did not move.

“You okay?” Emily asked.

“Yes.”

“You're crying.”

“No.”

“You are.”

Juniper wiped her face.

“I'm not crying.”

“Okay.”

“I'm leaking.”

Emily almost laughed.

“Do you want to go in?”

“No.”

“Do you want to leave?”

“No.”

“Then what do you want?”

Juniper looked at the girl.

“I want to ask her before I make her a story.”

Emily was quiet.

“That's the whole thing,” she said.

“What?”

“The whole thing. The file. The archive. The name. The reason we're here.”

“What is?”

“You're not here to find a source. You're here to ask a person.”

Juniper looked at Tessa.

“She doesn't know me.”

“No.”

“She doesn't know what I found.”

“No.”

“She might not want to talk.”

“No.”

“She might hate me.”

“Maybe.”

“She might be afraid.”

“Yes.”

“And I'm still going to ask.”

Emily looked at her.

“Yes.”

Juniper took a breath.

Then she walked toward the kitchen.

She did not get there.

Her phone buzzed.

Orion.

> The local session just printed something.

> Ask her before you name her.

Juniper stopped.

She looked at the phone.

Then she looked at the kitchen door.

Tessa was still there.

Juniper put the phone in her pocket.

She opened the door.

“Hi,” she said.

Tessa looked up.

“Hi?”

“I'm Juniper.”

Tessa's face changed.

Not much. A small tightening around the eyes. The tray in her hands went still.

“I know who you are,” she said.

Juniper did not move.

“I'm not here to publish anything.”

“Then why are you here?”

“I'm here to ask.”

Tessa looked at her.

“Ask what?”

“Whether you want to talk.”

Tessa looked at the muffins.

Then at the door.

Then at Juniper.

“Not here,” she said.

“Okay.”

“Not today.”

“Okay.”

“And not with a recorder.”

Juniper looked at Emily in the hallway.

“No recorder.”

Tessa put the tray down.

“How did you find me?”

Juniper thought about the library card, the yearbook, the transfer letter, the join, the redaction, the name.

“A record,” she said.

“Which record?”

“The one they didn't delete.”

Tessa looked at her.

“They deleted all of them.”

“No.”

“They deleted me.”

“No.”

Juniper took out her notebook.

“They redacted you. There's a difference.”

Tessa looked at the notebook.

“You're going to write that down?”

“I'm going to ask if I can.”

Tessa was quiet.

Then she laughed. It was not a happy laugh. It was the laugh of someone who had been holding her breath for two years.

“You're serious,” she said.

“Yes.”

“You're really serious.”

“Yes.”

Tessa looked at the kitchen.

“I get off at four,” she said. “There's a diner on Crescent. Not the one with the good coffee. The other one.”

“I know it.”

“Four-thirty.”

“I'll be there.”

“Come alone.”

Juniper looked at Emily.

“No,” she said.

Tessa's face closed.

“Then don't come.”

“I'm not coming alone. I'm coming with Emily. She's a journalist. She's also my friend. She won't record anything unless you say so.”

Tessa looked at Emily.

Emily raised her hands.

“I'm just here for the muffins.”

Tessa looked at the tray.

“They're not good.”

“I'll be the judge.”

Tessa almost smiled.

“Four-thirty,” she said. “Don't be late.”

Juniper nodded.

She walked out of the kitchen.

Emily followed.

At the front door, Juniper looked back.

Tessa was watching her.

Juniper raised a hand.

Tessa did not.

That was okay.

It was a start.

---

## Casebook Page — Redaction Is Not Deletion

*Optional field note. The chapter works without it.*

### A redacted row is still a row

Redaction removes a value from a field. It does not remove the record.

```sql
select student_id, disposition, name
from dispositions
where cohort = '2025';
```

The name may say `[redacted]`. The student ID, school, disposition and date are still there.

A redacted row is a question, not an absence.

### Joins reconstruct what one table hides

A database is a set of relationships. If one table redacts a name, another table may still contain it.

```sql
select d.student_id, d.disposition, l.name, l.status
from dispositions d
join library_cards l on l.student_id = d.student_id
where d.cohort = '2025'
  and d.name = '[redacted]';
```

The join is not a hack. It is the schema working as designed.

It is also an ethical problem. The fact that you can reconstruct a name does not mean you should publish it.

### Row counts are evidence

The public count said 18,422. The clean copy had 18,422 rows. The count was complete only if you started in 2026.

The 2025 rows were still in the table. They had been removed from the count, not from the database.

Ask:

- What is the denominator?
- When does the count start?
- Which cohort is missing?
- Which table still has the names?

### Consent before a name

Finding a name is not the same as earning the right to use it.

Before you publish a name, ask:

- Does the person know you have it?
- Do they want it used?
- Are they safe?
- Who else is exposed by publishing it?
- Is there a way to tell the story without the name?

### A photograph is a claim

A yearbook photo, a library card and a volunteer roster can corroborate one another. They do not prove identity by themselves.

A photograph is a claim about a face. A record is a claim about a person. A person is allowed to say no.

### Safe drill

Local only. Synthetic data. No host access.

```bash
mkdir -p ~/lab/ch3v1
sqlite3 ~/lab/ch3v1/clean.db <<'SQL'
create table dispositions (student_id text, cohort text, disposition text, name text);
create table library_cards (student_id text, name text, status text);
insert into dispositions values ('2025-0417','2025','transferred','[redacted]');
insert into library_cards values ('2025-0417','Tessa Marlow','inactive');
select d.student_id, d.disposition, l.name
from dispositions d
join library_cards l on l.student_id = d.student_id;
SQL
```

Then remove the name from the library card. Run the join again. Ask what is left.

### Rules

- A redacted row is still a row.
- A join is not a hack.
- Row counts are evidence.
- Consent before a name.
- A photograph is a claim.
- A person is allowed to say no.
