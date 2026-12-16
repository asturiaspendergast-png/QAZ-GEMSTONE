# Volume Two, Chapter Two — The Quiet Copy

**Status:** prose draft, continues from [Volume Two, Chapter One](VOLUME_2_CHAPTER_ONE.md) · **Spoiler:** Volume One and Volume Two, Chapter Two
**Artifact:** two SHA-256 manifests; one drive upload record; one archive listing.

---

```text
$ cat leak/MANIFEST.sha256
6a1d4e8f...  winter_breeze.enc

$ cat clean/MANIFEST.sha256
9f2c7a1e...  northstar_dump.tar.zst

$ grep winter_breeze.enc drive-upload.log
2027-06-14T06:02:11Z  juniper.breeze  upload  winter_breeze.enc  4.2 GB  6a1d4e8f...

$ sha256sum -c clean/MANIFEST.sha256
northstar_dump.tar.zst: OK
```

---

## 2.1 — The Room

On the morning of June 15, 2027, Ruth Calder’s office was on the second floor of a building that had once been a bank. The conference room still had the old vault door at the far end, painted white and bolted open. The table was too large for the room. The chairs were too heavy to move quietly. A window looked down on the parking lot and the yellow sign of a pharmacy across the street.

Juniper sat with her hands flat on the table.

Emily sat beside her with a notebook open to a clean page. Orion sat at the end of the table with his brace under his trousers and his crutches against the wall. He had come straight from physical therapy. He looked tired and stubborn.

Ruth came in at 09:12 carrying a green folder and a cup of coffee she did not drink.

“Before we start,” she said, “the rules.”

She put the folder on the table. Inside was a USB drive in an anti-static bag. The bag had a label with Ruth’s handwriting:

```text
JB-06-08 / CLEAN COPY
9f2c7a1e...
```

“This is the copy that was in my safe,” Ruth said. “The police have a copy of the copy. They have had it since Monday. This is the one I retained. I logged it out at nine twelve. Emily, write that down: 2027-06-15, 09:12, clean copy, Ruth Calder.”

Emily wrote it down.

“You can look at it,” Ruth said. “You cannot copy it. You cannot publish it. You cannot take it out of this room. You cannot connect this laptop to a network. If you find something, you tell me before you tell anyone else. If you touch the original, you lose access. Do you understand?”

“Yes,” Juniper said.

“Emily?”

“Yes.”

“Orion?”

“Yes.”

Ruth put on a pair of reading glasses and opened the bag.

The drive was small and black. It looked like every other drive. Ruth plugged it into a hardware write blocker, then into the laptop Emily had brought. The laptop was booted from a live USB, its internal drive unmounted, its Wi-Fi switch off. The screen showed a plain desktop and a terminal. Nothing else.

“The working copy is on the live system,” Ruth said. “The original stays on the drive. The write blocker stays on. If the write blocker fails, we stop.”

Juniper looked at the screen.

The drive mounted read-only under `/media/evidence/CLEAN`.

She opened a terminal.

```text
$ ls -la /media/evidence/CLEAN
total 1258304
drwxr-xr-x 2 juniper juniper       4096 Jun  8 02:13 .
drwxr-xr-x 3 juniper juniper       4096 Jun 15 09:14 ..
-r--r--r-- 1 juniper juniper        612 Jun  8 02:13 README.txt
-r--r--r-- 1 juniper juniper       1024 Jun  8 02:13 MANIFEST.sha256
-r--r--r-- 1 juniper juniper 1288490188 Jun  8 02:13 northstar_dump.tar.zst
```

There it was.

The clean copy. The quiet thing.

Juniper had seen it first on the old laptop, in a folder with root ownership and read-only permissions. She had seen it in the release bundle, reduced to a hash and a statement. She had not seen the whole archive since the night the police took the machines.

“Open the README,” Ruth said.

Juniper opened it.

```text
# keep the quiet copy.
# the loud one is for them.
```

She read it twice.

The handwriting was not handwriting. It was a text file. But the rhythm was familiar. The same short sentences. The same refusal to explain.

“That’s the voice,” she said.

Ruth looked at her. “What voice?”

“The one from the final message. The one from the repository comment. The one that wrote the manifest on my laptop.” Juniper stopped. “I don’t know whose voice it is.”

“A voice is not a person,” Emily said.

“I know.”

“A pattern is not a person.”

“I know, Emily.”

Orion leaned forward. “Can we check the hash?”

Ruth nodded.

Juniper ran the manifest check.

```text
$ cd /media/evidence/CLEAN
$ sha256sum -c MANIFEST.sha256
northstar_dump.tar.zst: OK
```

The archive was intact.

“Now the leak,” Ruth said.

Emily opened her own folder. She had downloaded the Book of Truths entry on Monday, before the police took Juniper’s phone. She had not opened the video. She had not opened the dump. She had saved the page, the manifest, and the threat, and she had written the time of the download in her notebook.

“The leak manifest is here,” Emily said. “I checked it twice.”

She turned the laptop toward Juniper.

```text
$ cat leak/MANIFEST.sha256
6a1d4e8f...  winter_breeze.enc

$ sha256sum leak/winter_breeze.enc
6a1d4e8f...  leak/winter_breeze.enc
```

Juniper looked at the two hashes.

`9f2c7a1e...`

`6a1d4e8f...`

Different.

“The drive upload log,” she said.

Ruth slid a printed page across the table. It was a copy of the district’s preservation letter, with an attachment from the school drive’s audit log.

```text
2027-06-14T06:02:11Z  juniper.breeze  upload  winter_breeze.enc  4.2 GB  6a1d4e8f...
```

Juniper put her finger under the hash.

“The drive matches the leak,” she said. “The clean copy doesn’t.”

“Yes,” Ruth said.

“So the file on my drive is the published dump. It’s not the clean copy.”

“Yes.”

“And the clean copy is something else.”

“It is a different archive,” Orion said. “That’s all the hash tells us.”

Juniper looked at him.

“It tells us they’re not the same bytes,” he said. “It doesn’t tell us which one came first. It doesn’t tell us who made either one. It doesn’t tell us why they’re different.”

“It tells us the leak is not the clean copy,” Emily said.

“It tells us the published file has a different hash,” Orion said. “That’s a fact. The story around the fact is still a claim.”

Ruth took off her glasses.

“This is the part where you tell me the clean copy proves your client is innocent,” she said.

Juniper looked at the table.

“It doesn’t,” she said.

“Good.”

“It proves the leak and the clean copy are different. It doesn’t prove who uploaded the leak.”

“Better.”

“But it might prove what the leak left out.”

Ruth looked at the archive.

“Then find out what’s in it,” she said.

## 2.2 — The Archive

The clean copy was one compressed tar file. The manifest covered the tar, not the files inside it. To see the contents, they had to stream the archive without extracting it.

“Read-only,” Ruth said. “No extraction to the live system.”

“I know,” Juniper said.

She ran the listing.

```text
$ zstd -dc northstar_dump.tar.zst | tar -tf - | head -40
nadia_roe/
nadia_roe/README.txt
nadia_roe/dispositions.csv
nadia_roe/interview_2026-03-14.txt
nadia_roe/school_board_emails/
nadia_roe/school_board_emails/2026-02-19.eml
nadia_roe/school_board_emails/2026-03-02.eml
nadia_roe/school_board_emails/2026-03-11.eml
nadia_roe/db/
nadia_roe/db/bellwether.db
nadia_roe/db/bellwether.db-shm
nadia_roe/db/bellwether.db-wal
nadia_roe/quiet_footprints/
nadia_roe/quiet_footprints/README.txt
...
pipeline/
pipeline/build-info.json
pipeline/README.md
```

The room was quiet.

Emily wrote something down. Orion leaned closer. Ruth did not move.

Juniper read the first line again.

`nadia_roe/`

“The clean copy has her,” she said.

“It has a directory with her name,” Orion said.

“It has her file.”

“It has a directory with her name.”

Juniper looked at him.

“I know,” she said. “I’m trying to be precise.”

“Then be precise.”

She took a breath.

“The clean copy contains a directory called `nadia_roe`. The directory contains a README, a dispositions table, an interview, emails, a database and a mirror of the Book of Truths. The leak’s public manifest lists a file called `winter_breeze.enc`. The hash of that file matches the hash on my drive. The clean copy’s hash does not match either.”

“Good,” Orion said.

“Now the leak.”

Emily opened the decrypted copy she had made from the public entry. The public page had included a readme with the archive key. She had used it on a machine with no network, then saved the result as a local file. The leak was a tar archive, like the clean copy, but larger.

“Read-only,” Ruth said again.

“It is,” Emily said.

She listed the contents.

```text
$ zstd -dc leak/winter_breeze.tar.zst | tar -tf - | head -40
students/
students/README.txt
students/dispositions.csv
students/school_board_emails/
students/school_board_emails/2026-02-19.eml
students/school_board_emails/2026-03-02.eml
students/school_board_emails/2026-03-11.eml
pipeline/
pipeline/build-info.json
pipeline/README.md
README.txt
```

No `nadia_roe`.

Juniper looked at the list.

Then she looked at the clean copy’s list.

“The leak deleted her,” she said.

“The leak has a different directory,” Orion said. “It has `students/`, not `nadia_roe/`.”

“The same files are under `students/`.”

“Some of the same files.”

“The dispositions, the emails, the pipeline. They’re the same.”

“Are they?”

Juniper looked at him.

“We can compare the manifests,” she said.

“The manifests are for the archives, not the files inside them.”

“Then we compare the file hashes.”

“We can,” Orion said. “But we have to be careful. The archive has different paths. The same file can have a different path and the same bytes. The same path can have different bytes. A directory name is not a hash.”

Ruth tapped the table.

“This is the part where you tell me what you can prove,” she said.

Juniper looked at the two lists.

“The clean copy contains a `nadia_roe` directory. The leak contains a `students` directory and no `nadia_roe` directory. The clean copy’s archive hash is `9f2c7a1e...`. The leak’s archive hash is `6a1d4e8f...`. The drive upload log matches the leak. That’s what we can prove.”

“And what can’t you prove?”

“That the leak was made from the clean copy. That the same person made both. That Nadia’s directory was deleted by the person who published the leak.”

“Good.”

“But the leak is missing her.”

“The leak is missing a directory with her name,” Ruth said. “That is not the same as missing her. She is still in the other files. Her name is in the dispositions. Her interview is in the public version, under `students/`.”

Juniper looked at the leak’s list again.

“The interview is there,” she said. “The directory isn’t.”

“Yes.”

“They kept the evidence and removed the person.”

Ruth did not answer.

Emily looked up from her notebook.

“That’s a story,” she said.

“It’s a deletion,” Juniper said.

“A deletion is a story.”

“No. A deletion is a fact. The story is why.”

Emily wrote it down.

Orion reached for his crutches, then stopped.

“There’s something else,” he said.

“What?”

“The clean copy’s README says `keep the quiet copy` and `the loud one is for them`. The leak has a README too. Did you read it?”

Emily shook her head. “I read the first page. It’s a manifesto. It says the district is hiding the names of students it moved. It says the dump is the proof. It doesn’t mention Nadia.”

“It doesn’t mention the murder,” Juniper said.

“It mentions the pilot.”

“It mentions the students.”

“It does not mention Nadia.”

Juniper looked at the clean copy’s `nadia_roe` directory.

“The leak is about the school,” she said. “The clean copy is about Nadia.”

“The clean copy is about the evidence,” Orion said.

“The evidence is Nadia.”

“The evidence is a directory.”

“Orion.”

“I’m being precise.”

“I know.”

Ruth stood up.

“I need to make a call,” she said. “You have fifteen minutes. Do not copy anything. Do not open the video. Do not open the database. If you find a file you think the police need, write down its path and tell me. I will decide what happens next.”

She left the room.

The door clicked shut.

Emily looked at Juniper.

“She’s trying to keep you out of prison,” Emily said.

“I know.”

“Then let her.”

“I am.”

“You’re not.”

Juniper looked at the screen.

“I’m looking at a copy,” she said. “That’s all.”

“You’re looking at the one thing the leak doesn’t have.”

“Yes.”

“That’s not nothing.”

“No.”

Orion leaned back.

“The hash is not nothing either,” he said.

Juniper looked at him.

“The clean copy is intact,” he said. “The leak is intact. They are different archives. The drive matches the leak. The clean copy has a directory the leak doesn’t. That’s a chain of facts. It’s not a chain of custody.”

“I know.”

“Then don’t skip the links.”

“I won’t.”

“You will,” he said. “You always do when you’re angry.”

Juniper looked at the screen.

He was right. She was angry. She had been angry since Monday, since the file appeared at 02:13, since the police put her laptop in a bag, since Ruiz said *I can’t arrest a feeling*. The anger was useful. It made her look. It also made her want to skip the part where looking was not the same as proving.

“Okay,” she said. “No skipping.”

Orion nodded.

“Then let’s find out what else is different.”

## 2.3 — The Missing Directory

They compared the two file lists without extracting either archive.

Emily read the paths. Orion checked the hashes. Juniper wrote the results on a sheet of paper Ruth had left on the table. The paper had the firm’s name at the top and a line for the date.

The leak had:

```text
students/
students/README.txt
students/dispositions.csv
students/interview_2026-03-14.txt
students/school_board_emails/...
pipeline/
pipeline/build-info.json
pipeline/README.md
README.txt
```

The clean copy had:

```text
nadia_roe/
nadia_roe/README.txt
nadia_roe/dispositions.csv
nadia_roe/interview_2026-03-14.txt
nadia_roe/school_board_emails/...
nadia_roe/db/bellwether.db
nadia_roe/db/bellwether.db-shm
nadia_roe/db/bellwether.db-wal
nadia_roe/quiet_footprints/...
pipeline/
pipeline/build-info.json
pipeline/README.md
README.txt
```

The pipeline files were the same. The emails were the same. The `interview_2026-03-14.txt` was the same. The dispositions table was not.

“The leak’s dispositions file is smaller,” Emily said.

“How much smaller?”

“The clean copy’s is four thousand twenty-one bytes. The leak’s is one thousand nine hundred and four.”

“The interview is one thousand nine hundred and four,” Juniper said.

“I know.”

“So the leak replaced the dispositions file with the interview?”

“No. The leak has the interview under `students/`. The dispositions file is a different file. It’s smaller because it has fewer rows.”

Juniper looked at the clean copy’s `nadia_roe/dispositions.csv`.

“Can we see the row count without extracting it?”

“We can stream it.”

“Do it.”

Emily streamed the file to standard output and counted the lines.

```text
$ zstd -dc clean/northstar_dump.tar.zst \
    | tar -xOf - nadia_roe/dispositions.csv \
    | wc -l
1207
```

The leak:

```text
$ zstd -dc leak/winter_breeze.tar.zst \
    | tar -xOf - students/dispositions.csv \
    | wc -l
1206
```

One row.

Juniper put down her pencil.

“The clean copy has twelve hundred and six dispositions plus a header,” she said. “The leak has twelve hundred and five plus a header.”

“One row,” Orion said.

“Nadia’s.”

“You don’t know that yet.”

“I know the clean copy has a directory with her name and one more row.”

“That’s not the same as knowing which row.”

“Then let’s find out.”

She streamed the last lines of each file.

The clean copy ended with:

```text
2025-11-03,Nadia Roe,alternative placement,wvoss,arden
```

The leak ended with:

```text
2025-11-03,Student 1206,alternative placement,wvoss,arden
```

Juniper stared at the two lines.

“They didn’t delete the row,” she said. “They replaced her name with a number.”

“They anonymized it,” Emily said.

“They erased it.”

“They replaced it.”

“They replaced her with a number and called it redaction.”

Ruth came back into the room.

She looked at the screen. She looked at the paper. She looked at Juniper’s face.

“What did you find?”

Juniper turned the laptop toward her.

“The clean copy has a directory called `nadia_roe`,” she said. “The leak has a `students` directory. The clean copy has twelve hundred and six disposition rows. The leak has twelve hundred and five plus a header. Nadia’s row is in the clean copy. In the leak, her name is `Student 1206`.”

Ruth read the lines.

“That’s not a deletion,” she said. “That’s a redaction.”

“It’s a redaction that removes her from the record.”

“It removes her name.”

“It removes her.”

“Juniper.”

“She’s the only person in the file with a directory. She’s the only person whose name was replaced. She’s the only person who died.”

Ruth put the paper down.

“The leak is about the school,” she said. “The clean copy is about Nadia.”

“Yes.”

“That’s a story.”

“It’s a fact with a shape.”

Ruth looked at her for a moment.

Then she sat down.

“The police have the clean copy,” she said. “They have the same manifest. They have the same drive log. They will find the same directory. The question is not whether the leak is missing Nadia. The question is who made the clean copy, and why they kept her.”

Juniper looked at the screen.

`nadia_roe/`

The directory was a door.

“The README says `keep the quiet copy`,” she said. “The loud one is for them. The loud one is the leak. The quiet one is this.”

“And who wrote it?”

“I don’t know.”

“Do you know why?”

Juniper looked at the `nadia_roe` directory.

“Because the loud copy was never going to be about her,” she said.

The room was quiet.

Emily stopped writing.

Orion looked at the table.

Ruth looked at the screen.

“Fifteen minutes are up,” she said.

She reached for the drive.

“Wait,” Juniper said.

“No.”

“There’s one more thing.”

“No.”

“The video.”

Ruth stopped.

“The last hour is not in the clean copy,” Juniper said. “The clean copy has the directory, the interviews, the database, the mirror. It has the forty-seven-second clip. It doesn’t have the hour. The leak does.”

Ruth looked at the listing.

“You’re right,” she said.

“The clean copy kept the evidence and left out the hour.”

“Yes.”

“The loud one is for them.”

Ruth put the drive back in the anti-static bag.

“The loud one is for them,” she said.

She sealed the bag.

Juniper looked at the screen one last time before Emily shut the laptop down.

`nadia_roe/`

The directory was still there. It would still be there when the police opened the copy. It would still be there when the district explained it. It would still be there when someone finally asked why the published version had a number where a girl used to be.

The screen went dark.

---

## Casebook Page — A Hash Is a Claim About Bytes

*Optional field note. The chapter works without it.*

### One file, one hash

A SHA-256 hash is a fixed-length fingerprint of a sequence of bytes. Change one byte, and the hash changes. That is useful for checking whether two files are identical. It is not useful for telling you which file is true.

```text
$ sha256sum clean/northstar_dump.tar.zst
9f2c7a1e...  clean/northstar_dump.tar.zst

$ sha256sum leak/winter_breeze.enc
6a1d4e8f...  leak/winter_breeze.enc
```

Two different hashes mean two different byte sequences. They do not tell you which one came first, who made it, or why it exists.

### A manifest is a set

A manifest lists hashes for a set of files. If every line verifies, the set of bytes is what the manifest says it is. That is a statement about integrity, not about provenance.

```text
$ sha256sum -c clean/MANIFEST.sha256
northstar_dump.tar.zst: OK
```

The check says the archive is intact. It does not say the archive is the original, the complete, or the honest copy. For that, you need the acquisition record, the storage history and the people who handled it.

### A filename is not a copy

The leak called its directory `students/`. The clean copy called its directory `nadia_roe/`. The names are not evidence. The file inside the directory is evidence.

```text
$ zstd -dc clean/northstar_dump.tar.zst \
    | tar -xOf - nadia_roe/dispositions.csv \
    | tail -1
2025-11-03,Nadia Roe,alternative placement,wvoss,arden

$ zstd -dc leak/winter_breeze.tar.zst \
    | tar -xOf - students/dispositions.csv \
    | tail -1
2025-11-03,Student 1206,alternative placement,wvoss,arden
```

The same event. Two records. One name. One number.

### A redaction is not a deletion

The leak did not remove the row. It replaced a name with an identifier. That is a redaction, and redaction is sometimes necessary. But a redaction that removes the only person who died from the only file that explains why she died is not neutral. It changes what the archive can prove.

The clean copy preserves the row. It also preserves the directory and the interview. That is why the missing directory matters more than the missing name.

### Preserve the comparison

The comparison is only useful if you can reproduce it. Record:

- the hash of each archive;
- the manifest used to verify each archive;
- the path of each file compared;
- the command used to stream it;
- the time and the machine;
- the person who ran it.

Juniper wrote the results on paper because the laptop was not hers and the archive was not hers to keep. That was not a limitation. It was the chain of custody.

### Safe drill

Local only. Synthetic data. No network.

```bash
mkdir -p ~/lab/ch2/clean/nadia_roe ~/lab/ch2/leak/students
printf '%s\n' '2025-11-03,Nadia Roe,alternative placement,wvoss,arden' \
    > ~/lab/ch2/clean/nadia_roe/dispositions.csv
printf '%s\n' '2025-11-03,Student 1206,alternative placement,wvoss,arden' \
    > ~/lab/ch2/leak/students/dispositions.csv
tar -C ~/lab/ch2/clean -cf ~/lab/ch2/clean.tar nadia_roe
tar -C ~/lab/ch2/leak -cf ~/lab/ch2/leak.tar students
sha256sum ~/lab/ch2/clean.tar ~/lab/ch2/leak.tar
tar -tf ~/lab/ch2/clean.tar
tar -tf ~/lab/ch2/leak.tar
```

Then change one character in one row and compare the hashes again. The archive hash should change. That is the point.

### Rules

- A hash identifies bytes, not intentions.
- A manifest verifies a set, not a history.
- A filename is a label, not a copy.
- A redaction can still tell the truth about what was removed.
- Write down the comparison before you write the story.
