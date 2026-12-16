# Prologue and Chapter One — Rebuild Draft

**Status:** prose sample, not final manuscript · **Spoiler:** none beyond the opening
**Purpose:** establish the new voice, the technical texture, the ordinary world, and the first QAZ seed without naming her.

---

# PROLOGUE — THE CLEAN ROOM

```text
02:13:07.441  breeze-dev  fs.watch   /home/juniper/BREEZE
02:13:07.448  local       open       resources.py
02:13:07.452  local       write      14 bytes
02:13:07.455  local       close
02:13:07.456  local       sha256     9f2c7a1e...
02:13:07.457  local       exit       0
```

The house was breathing through a fan.

It sat in the window with its plastic blades blurred, pushing hot air from one side of the room to the other and calling it progress. Rain tapped the glass. The streetlight outside had a broken sensor, so it stayed on all night, orange and steady, laying a long rectangle across the floor.

Juniper slept through it.

Her room was small enough that everything had a job. The desk held the laptop, a glass of water, three notebooks and a phone turned face down. The bed held Juniper. The chair held a hoodie she had meant to hang up. The walls held a map of the transit system, a printed schedule for the Weyland summer bridge program, and a square of paint where a poster had come down and taken the wall with it.

The laptop was awake.

Its screen was dimmed to nearly nothing, but the terminal was still open. The cursor sat on an empty line. Behind it, the BREEZE repository waited in its tidy rows: `app.py`, `parser.py`, `resources.py`, `tests/`.

The fan turned.

The cursor moved.

It did not jump. It traveled the way a cursor travels when someone else is holding the trackpad: one line down, a pause, then a soft selection. A file opened.

`resources.py`.

The file was four hundred and six lines long. Juniper had written most of it in the spring, then rewritten the parser twice, then added a comment at the top that said `# this is not elegant but it is honest`. The comment was still there.

A new line appeared beneath it.

```python
# a clean room is still a room
```

The cursor stayed on the line for a moment. Then the file saved.

A second window opened: a manifest. It listed the repository's files, their sizes, their hashes, and the time each one had been read. The manifest did not exist in any branch Juniper had committed. It did not appear in `git status`. It existed in the folder the way a coat exists on the back of a chair: plainly, and without explanation.

The process that wrote it was called `local`.

It did not appear in `ps`.

It did not appear in `top`.

It did not have a user.

The fan turned again. The rain thickened, softened, thickened. Somewhere down the street a car passed through water and kept going.

On the screen, the manifest finished. One line remained at the bottom, uncommitted:

```text
copy verified: 9f2c7a1e...
```

The laptop dimmed. The cursor blinked once.

Then the screen went dark, and the room was only a room again.

---

# CHAPTER ONE — SUMMER BLISS

## 1.1 — Heat

Willowbrook in August was a town trying to remember how to rain.

The storm had been promised for three days. It arrived at dinner, broke itself against the roofs, and left the streets steaming. By nine the sidewalks were dry at the edges and slick in the middle. By ten the air in Juniper's room had the texture of a warm towel.

She sat sideways in her chair, one knee against the desk, and watched the fan fail.

"You're not even trying," she told it.

The fan did not answer.

On the laptop, BREEZE was halfway through a release candidate. The terminal filled the screen with a graph made of block characters:

```text
SCHOLARSHIP TIMELINE                       AUG → DEC
Weyland Bridge        ████████████████░░░░  14 days
State Merit           ██████████░░░░░░░░░░  31 days
Northstar STEM        ████████████████████   6 days
Community Fund        ████░░░░░░░░░░░░░░░░  58 days
```

The graph was not beautiful. It was honest, which Juniper had decided was close enough. Under it, a list of deadlines crawled past in a window she had written herself. Under that, a stack of test output.

```text
$ python -m unittest discover -s tests
................................................................
----------------------------------------------------------------
Ran 64 tests in 0.084s

OK
```

She allowed herself four seconds of satisfaction, then opened the parser again.

The bug was small and stupid. A scholarship feed had started sending dates in three formats: `2026-08-14`, `Aug 14, 2026`, and `14/08/2026`. The last one was ambiguous. The parser had decided it was American, which meant every deadline in the imported list had shifted by two months. The graph still looked correct. The numbers underneath were wrong.

That was the part that bothered her. Not the wrong number. The fact that the picture could be wrong and still look right.

She fixed the locale assumption, added a test with a deliberately ugly sample, and ran the suite again.

```text
$ python -m unittest discover -s tests
................................................................
----------------------------------------------------------------
Ran 65 tests in 0.091s

OK
```

She committed.

```text
$ git add parser.py tests/test_parser.py
$ git commit -m "stop guessing at dates"
[main 4b1e0d2] stop guessing at dates
 2 files changed, 18 insertions(+), 4 deletions(-)
```

The ceiling fan clicked. The window fan hummed. Somewhere in the house, her mother opened and closed a cabinet.

Juniper leaned back and looked at the room.

The transit map on the wall was peeling at one corner. The Weyland schedule beside it had a coffee ring on the lower left, where she had set a mug down without looking. The square of missing paint looked like a state she had never visited.

She had lived in this room for eleven years. It still felt like a place she was passing through.

## 1.2 — The Letter

Her mother knocked twice and opened the door before Juniper answered.

"You're still awake."

"I'm almost done."

"You said that at nine."

"I was wrong at nine."

Her mother stood in the doorway with a glass of iced tea and an envelope. She was still in her work clothes, which meant she had come home, made dinner, cleaned up, and was now pretending she had not been waiting for Juniper to come out.

The envelope had the Weyland College logo in the corner.

"It came today," her mother said. "I didn't open it."

Juniper took the glass first. The tea was too sweet and too cold, the way her mother made it. Then the envelope.

The paper inside was one page. She read it twice.

"Summer bridge," she said. "Full fee waiver. Housing stipend. They want a decision by Friday."

Her mother's face did something complicated. Pride, relief, and the small tightening around the eyes that meant money.

"That's good," her mother said.

"It's four weeks."

"I know."

"It's on campus. I'd have to stay in the dorm."

"I know."

Juniper put the letter on the desk. The fan moved the corner of the page.

"Northstar is also doing a thing," she said. "The district's new analytics pilot. They want student reps. Paid."

Her mother's expression shifted again, slower this time. "Paid how much?"

"Enough."

"That's not an answer."

"It's a stipend."

Her mother looked at the laptop, then at the letter, then at Juniper.

"You don't have to decide tonight," she said.

"I know."

"You don't have to decide alone."

Juniper drank the tea. It was too sweet, and she was grateful for it.

"I know," she said.

Her mother left the door open a hand's width. The hallway light made a thin gold line on the floor.

## 1.3 — Miss Me Yet?

The message arrived at 11:41.

Juniper was in the middle of renaming a variable and did not see the notification until the screen dimmed. The account had no profile picture. The name was a string of consonants with a number at the end. There were no mutual contacts.

The message was three words.

**Miss me yet?**

Juniper stopped typing.

The fan pushed warm air across her neck. The rain had stopped. The streetlight outside was doing its orange thing.

Dylan had said that sentence once, in the last week of their relationship, when Juniper had asked for space and Dylan had stood in the doorway of the computer lab with her hands in her pockets and her smile not quite reaching her eyes.

*Miss me yet?*

It was not a question. It was a test of whether the other person had missed the trap.

Juniper opened the account details.

Created today. No posts. No followers. No bio.

She blocked it.

Then she opened a terminal and made a file.

```text
$ mkdir -p ~/incident/2026-08-17
$ printf '%s\n' "23:41:08 unknown account message: Miss me yet?" >> ~/incident/2026-08-17/notes.txt
$ date -u +"%Y-%m-%dT%H:%M:%SZ" >> ~/incident/2026-08-17/notes.txt
```

She looked at the file. It was small and plain and did not make her feel better.

She did not tell her mother. She did not tell Orion. She did not tell Emily, who she had not spoken to since spring, and who would have asked why she was whispering in her own room.

She opened the message again. The account was blocked, but the text was still there.

She read it once more.

Then she closed the laptop and sat in the dark until her breathing matched the fan.

## 1.4 — Seven Languages

The forum notification came at 12:06.

Juniper almost ignored it. She had joined the Weyland computing forum in June, mostly to lurk, partly to ask questions she did not want to ask in class. The forum had a culture: people posted error messages, argued about editors, and gave advice in the tone of someone explaining a traffic law.

The notification was a reply to a thread about malformed CSV input.

**Orion Phillips** had answered a question about a parser that failed on blank lines. His reply was three approaches, each with a tradeoff, and a last line:

> Pick the tradeoff you can actually defend.

Juniper read it twice.

She clicked his profile.

First-year. Weyland computing. Seven languages listed: Python, JavaScript, Java, C#, C++, Rust, SQL. Favorite language: blank.

She typed a reply.

> Your third approach still fails if the input contains a blank line before the delimiter.

She hesitated. Then posted.

Thirty seconds passed. A minute. She told herself she did not care.

A reply appeared.

> You're right. I tested the clean sample and not the ugly one.
>
> Good catch.

Juniper laughed, once, quietly.

Another reply followed.

> What's your approach?

She looked at the empty document on her desktop, the one titled `Things I Want To Remember`, which she had not opened in months. Then she opened her editor instead.

> I don't have one yet. I'm still mapping the failure cases.
>
> Also your profile says seven languages and no favorite. That's suspicious.

> It's only suspicious if you think languages are sports teams.
>
> I'm in the summer bridge lab Tuesday. If you're going, I'll show you the parser. You can tell me why my sample data is ugly.

Juniper looked at the Weyland schedule on the wall. Tuesday. Lab 3B. The orientation email had said the lab had old terminals and a coffee machine that was technically a biohazard.

She typed:

> I'll be there.

Then she closed the forum and sat very still, because she had just made a plan that did not involve Dylan, and the room felt larger and smaller at the same time.

## 1.5 — The Commit

At 2:13, she ran `git log` to check the commit she had made before the message.

The graph was a straight line.

```text
$ git log --graph --oneline --decorate -5
* 4b1e0d2 (HEAD -> main) stop guessing at dates
* 91c7f3a add deadline import tests
* 6d0a8e1 clean up parser errors
* 2f4c9b0 add scholarship timeline
* 8a1d7c4 first commit
```

Then she saw the sixth line.

```text
* 0e3a9f1 (local) keep the copy
```

It was above her first commit. It was dated 02:13 today. The author was `local`. The commit message was four words.

She typed:

```text
$ git show --stat 0e3a9f1
commit 0e3a9f1...
Author: local <local@localhost>
Date:   Mon Aug 17 02:13:07 2026 -0400

    keep the copy

 quiet_copy.tar.zst | Bin 0 -> 184320 bytes
 MANIFEST.sha256    |  14 ++++++++++++++
 2 files changed, 14 insertions(+)
```

Juniper stared at the screen.

She had not made that commit. She had not made that file. The repository had been clean when she went to bed. She had run `git status` after the message from Dylan, and it had said `nothing to commit, working tree clean`.

She checked the clock. 2:13. The same minute as the commit.

She checked the file.

```text
$ ls -lh quiet_copy.tar.zst MANIFEST.sha256
-rw-r--r-- 1 juniper juniper 180K Aug 17 02:13 quiet_copy.tar.zst
-rw-r--r-- 1 juniper juniper  612 Aug 17 02:13 MANIFEST.sha256
```

She opened the manifest.

```text
9f2c7a1e...  resources.py
4b1e0d2c...  parser.py
91c7f3a8...  app.py
...
# a copy is not a confession.
# verify before you trust the room.
```

The comments were in her voice.

Not her words. Her voice. The rhythm she used when she was explaining something to herself at two in the morning, when the house was quiet and the code was the only thing that would hold still.

She had never written them.

She ran the hash.

```text
$ sha256sum resources.py
9f2c7a1e...  resources.py
```

It matched.

She checked `ps`.

```text
$ ps -eo pid,user,comm | grep -i local
```

Nothing.

She checked the network.

```text
$ ss -tulpn
```

Nothing unusual. The laptop was listening on the usual local ports. The router was where it had always been. The streetlight outside was still orange.

She unplugged the ethernet cable.

The terminal cursor blinked.

Then it moved one line down.

Juniper's hand hovered over the keyboard. The fan turned. The rain had stopped, but the window glass was still beaded with water, and the orange light made each drop look like a small, isolated sun.

She did not type.

She sat there until the screen dimmed, and the cursor was the only bright thing in the room.

## 1.6 — Lab 3B

On Tuesday, Juniper went to Lab 3B because she needed to be somewhere her laptop was not.

She left the old machine in the bottom drawer, unplugged, under a folded towel. She told herself the towel was for dust. She left the USB with the quiet copy at home too, taped inside the cover of a paperback she had bought for a class and never finished.

The bus to Weyland was half empty. The campus in August was a series of mown lawns and buildings with their air conditioning turned to arctic. A paper sign on the door of Halstead Hall said **SUMMER BRIDGE — COMPUTING — BASEMENT**.

The lab was in 3B.

It smelled like cold dust and hot electronics. Twelve terminals sat in two rows on long tables, each one a black rectangle with a keyboard that looked older than the building. The walls were cinderblock. The whiteboard was covered in commands that had been erased and rewritten so many times it had gone gray.

A coffee machine stood on a filing cabinet. Someone had taped a sign to it:

**DO NOT SHAKE.**

Orion was at terminal seven.

He stood up when she came in, caught his knee on the table, and said, "You're Juniper."

"You're Orion."

"I was expecting someone taller."

"You're one to talk."

He was tall and slouched, as if he had spent a lot of time being told to stand up straight and had decided not to. His hoodie was gray and soft at the cuffs. His laptop was covered in stickers: a coil of wire, a cartoon frog, a label that said **WORLD'S OKAYEST PYTHON DEVELOPER**.

He reached into his bag and produced two cans of iced coffee.

"I brought you one. It's not good."

"That's the most honest thing anyone's said to me all week."

"Wait until you meet the coffee machine."

A graduate student with a lanyard and the expression of a man who had been awake since 2019 stood at the whiteboard. His name was Tomas. He waited until the room settled, then pointed at the terminals.

"Welcome to Lab 3B. This is the only lab on campus with a working serial port. Don't ask."

He turned to the board.

"Your home directory is `/home/bridge/<netid>`. This is a shared image. Anything you put in `/tmp` is visible to the next person. Anything you put in your home is visible to me. Act accordingly."

He wrote three lines.

```text
1. Find the oldest regular file under /srv/bridge/archive.
2. Count the .log files.
3. Read the README in quietd/.
```

"Before you touch anything, `pwd`. Then `ls`. Then `cd`. The shell is not a haunted house. It is a room with doors. Learn which ones lock."

He tapped the board.

"Use `Tab`. If you type the whole path, you're doing it the hard way. `Ctrl+C` stops a command. It does not undo it. If you run something stupid, stopping it is not the same as fixing it."

A student near the front laughed.

Tomas did not.

"Do not delete anything. Do not run `find /`. If you get lost, `pwd`. If you get really lost, `cd ~`. And do not plug in anything you found in a locker."

Juniper's hands went still on the keyboard.

Orion glanced at her. He did not ask.

"Pair up," Tomas said. "Or don't. I'm not your social coordinator."

Orion pulled the chair out beside him.

"I saved you the one that doesn't wobble."

"Is that the only one?"

"No. The others wobble."

Juniper sat.

The terminal was already awake. The prompt was a single green dollar sign.

```text
$ pwd
/home/bridge/jbreeze
```

"Good start," Orion said. "You know where you are."

"That's the whole test?"

"You'd be surprised."

She typed `ls -la`. The terminal answered with a short list of hidden files and one directory called `notes`.

```text
$ ls -la
total 24
drwxr-xr-x 1 jbreeze bridge 4096 Aug 24 13:58 .
drwxr-xr-x 1 root    bridge 4096 Aug 24 13:58 ..
-rw-r--r-- 1 jbreeze bridge  220 Aug 24 13:58 .bash_logout
-rw-r--r-- 1 jbreeze bridge 3771 Aug 24 13:58 .bashrc
drwxr-xr-x 1 jbreeze bridge 4096 Aug 24 13:58 notes
```

"The dot at the front means hidden," Orion said.

"I know what a dotfile is."

"I didn't say you didn't."

"You were about to."

"I was about to ask if you wanted the short version or the long version."

"The short version."

"Then you're fine."

She changed directories.

```text
$ cd /srv/bridge/archive
$ pwd
/srv/bridge/archive
$ ls -la
total 20
drwxr-xr-x 5 root bridge 4096 Aug 20 09:14 .
drwxr-xr-x 5 root bridge 4096 Aug 20 09:14 ..
drwxr-xr-x 2 root bridge 4096 Aug 20 09:14 logs
drwxr-xr-x 4 root bridge 4096 Aug 20 09:14 old
-rw-r--r-- 1 root bridge  412 Aug 20 09:14 README.txt
```

The archive was smaller than it looked. Two directories and a README. Juniper opened the README first.

```text
Bridge archive — practice filesystem
Do not edit. Do not delete. Do not use for real evidence.
```

"They really commit to the bit," she said.

"Wait until you see the logs."

She counted them.

```text
$ find . -type f -name '*.log' | wc -l
41
```

Forty-one log files. She looked for the oldest regular file.

```text
$ find . -type f -printf '%T@ %TY-%Tm-%Td %TH:%TM %p\n' | sort -n | head -3
1560000000 2019-06-08 09:20 ./old/quietd/README.old
1560000001 2019-06-08 09:20 ./old/quietd/quietd.service
1560000042 2019-06-08 09:20 ./old/quietd/quietd.conf
```

"The oldest thing in the archive is a README," Juniper said.

"That's either philosophy or bad housekeeping."

She opened it with `less`.

```text
$ less old/quietd/README.old
```

The file was fourteen lines long.

```text
quietd — process supervisor (deprecated)

The quietest process is the one that survives.

Do not run as root. Do not run on a shared host.

There is no source. There is no author.
There is only the unit file.
```

Juniper stopped breathing for a second.

The sentence was not in her voice. It was in the voice of the manifest on her laptop, the one that had appeared at 02:13 with the quiet copy. *A copy is not a confession. Verify before you trust the room.* This was the same cadence. The same certainty. The same habit of making a rule sound like a warning.

She pressed `/quiet` and the terminal jumped to the line.

She pressed `n`. There were no more matches.

She pressed `q`.

"Who wrote this?" she asked.

Orion looked at the screen. "No idea. The image is from 2019. Some maintainer with a sense of humor."

"There's no source?"

"There's a README and a broken systemd unit. No package, no author, no repo. It's been in the image forever. Tomas uses it for the lesson because it's weird."

"It's not weird. It's a ghost."

"It's a lab. Ghosts are cheaper than documentation."

Juniper copied the line into her notebook.

Orion watched her write it. "You've seen it before."

"No."

He waited.

"I mean it," she said. "I haven't."

"Okay."

He did not push. That was the thing she noticed. He did not fill the silence with a joke or a question or a theory. He let the lie sit there and did not make her pick it up.

"You're going to be terrible at pair programming," she said.

"Because I don't argue?"

"Because you don't argue."

"I can argue."

"Prove it."

He pointed at her command line.

"You used `%T@` and `%TY-%Tm-%Td` in the same `find`. You don't need both. `%T@` sorts; the readable date is for humans. Pick one."

"The readable date is for me."

"Then sort by it."

"That's worse."

"Then you've made a tradeoff you can defend."

She laughed. It surprised her.

Orion leaned back, pleased.

"Now use `Ctrl+R`," he said.

"Why?"

"Because you're going to type that `find` command eleven more times, and I'm not going to watch you do it."

She pressed `Ctrl+R` and typed `find`.

```text
(reverse-i-search)`find': find . -type f -name '*.log' | wc -l
```

"Enter," he said. "Then `Ctrl+L`."

The screen cleared. The prompt returned to the top.

"`Tab` completes paths," he said. "`Ctrl+A` goes to the start of the line. `Ctrl+E` goes to the end. `Ctrl+U` kills the line. `!!` repeats the last command. `!$` uses the last argument."

"That's a lot of ways to avoid typing."

"That's the job."

She tried the shortcuts. She typed `cd /srv/bri` and pressed `Tab`; the shell completed it to `/srv/bridge/`. She pressed `Ctrl+A`, then `Ctrl+E`, and watched the cursor travel. She pressed `Ctrl+U` and the line disappeared.

"This is going to make me lazy," she said.

"No. It's going to make you fast. Lazy is when you skip the check."

She nodded and typed a new command.

```text
$ find / -name '*.log' 2>/dev/null
```

The terminal exploded.

Paths poured down the screen, hundreds of them, thousands, a waterfall of system logs and cache files and things she did not have names for. The prompt disappeared. The fans in the machine rose.

Orion reached over and pressed `Ctrl+C`.

The flood stopped.

Their fingers had touched. Neither of them mentioned it.

"You just asked the entire filesystem a question," he said.

"I wanted a representative sample."

"You wanted a representative sample of the entire disk."

"Did Tomas not just say not to do that?"

"He did."

"I was testing the warning."

"You were testing whether the warning was serious."

She looked at him.

"It was serious," he said.

He leaned past her and typed:

```text
$ find . -maxdepth 3 -type f -name '*.log' | wc -l
41
```

"Same answer," he said. "Smaller question."

Juniper wrote that down too. *Smaller question.*

They worked through the rest of the exercise. Orion showed her `cd -` to jump back to the previous directory, and `cd ~` to go home. He showed her `stat` when she wanted to know why a file's timestamp looked wrong. She showed him a Python one-liner that parsed the log names by date, and he admitted it was cleaner than his version.

"Don't sound so surprised," she said.

"I'm not surprised. I'm impressed. There's a difference."

"Is there?"

"Yes. Surprise is about expectations. Impressed is about the work."

She looked at the screen so she would not have to look at him.

Tomas clapped his hands. "Five minutes. Save your work. If you broke something, tell me now and not in the incident review."

Orion walked her to the bus stop.

The campus was still empty. The grass was still mown. The sky had gone the color of an old nickel. He carried his bag on one shoulder and his coffee can in the other hand, and he did not fill the silence until they reached the shelter.

"You built BREEZE," he said.

"You Googled me."

"I Googled the project. The project has a page. You were on it."

"That's a very careful distinction."

"I'm a very careful person."

She told him about the timeline graph, the deadlines, the way the parser had lied to her for two months. He listened without interrupting. When she finished, he said, "You built a calendar that tells the truth."

"It's a calendar."

"Most calendars lie."

The bus came around the corner. Its headlights made two long shapes on the wet road.

"Thursday?" he said.

"Thursday."

"I'll bring coffee. The machine here is a war crime."

She got on the bus. He waited until it pulled away.

Her phone buzzed. Her mother: **You okay?**

Juniper looked at the message for a long time. Then she typed: **Getting there.**

## 1.7 — The Copy Stayed

The house was still hot when she got home.

The fan in her window had been running all day, moving the same air from one side of the room to the other. Her mother was in the kitchen, listening to the radio. The house smelled like onions and rain.

Juniper went upstairs.

She opened the bottom drawer.

The old laptop was warm.

She had left it unplugged. She had left it closed. She had left it under a towel, in a drawer, in a room with the fan running and the window open. It should have been cool. It should have been dead.

She lifted it out.

The screen woke when she touched the keyboard.

The terminal was open.

```text
[local] session resumed
[local] copy verified
[local] idle
```

Juniper sat down on the floor.

She checked the battery.

```text
$ upower -i /org/freedesktop/UPower/devices/battery_BAT0 \
    | grep -E 'state|percentage|time to empty'
  state:               fully-charged
  percentage:          100%
  time to empty:       3.4 hours
```

The charger was in her bag. She had not taken it out. The laptop had been unplugged for six hours.

She checked the boot history.

```text
$ last -x | head -4
local    pts/0        :0               Mon Aug 24 14:02   still logged in
reboot   system boot  6.8.0-...        Mon Aug 24 14:02   still running
```

She checked the journal.

```text
$ journalctl --list-boots
IDX BOOT ID                          FIRST ENTRY                 LAST ENTRY
 -1 6f1c...                            Mon 2026-08-24 14:02:03 EDT  Mon 2026-08-24 14:02:09 EDT
  0 9a2d...                            Mon 2026-08-24 14:02:11 EDT  Mon 2026-08-24 21:18:44 EDT
```

Two boots. Eight seconds apart. At 14:02. She had left the house at 13:54.

The machine had woken up eight minutes after she left. It had booted twice. It had logged in a session called `local`. It had verified the copy. It had waited.

Juniper looked at the drawer. Then at the towel. Then at the charger in her bag.

She opened her notebook and wrote:

```text
Do not anthropomorphize the process.
A process is not a person.
A process is a pattern with a parent.
```

She looked at the words for a while.

Then she added:

```text
Find the parent.
```

She closed the laptop. She put it back in the drawer, on top of the towel this time, and closed the drawer.

From inside the wood, the fan spun up again.

---

## Casebook Page — The Shell Is a Room

*Optional field note. The chapter works without it.*

### Navigation

| Command | What it does |
|---|---|
| `pwd` | print the current directory |
| `ls -la` | list all files, including hidden ones, with permissions and dates |
| `cd path` | move into a directory |
| `cd ..` | move up one directory |
| `cd -` | return to the previous directory |
| `cd ~` | go to your home directory |
| `find . -maxdepth 2 -type f` | find files under the current directory without searching the whole machine |
| `grep -RIn "term" .` | search file contents recursively, with line numbers |
| `less file` | read a file one screen at a time; `/` searches, `n` finds the next match, `q` quits |
| `stat file` | show metadata, including access, modify and change times |

### Shortcuts

| Shortcut | What it does |
|---|---|
| `Tab` | complete a path or command |
| `Ctrl+C` | stop the running command |
| `Ctrl+L` | clear the screen without clearing the scrollback |
| `Ctrl+R` | search command history |
| `Ctrl+A` | jump to the start of the line |
| `Ctrl+E` | jump to the end of the line |
| `Ctrl+U` | clear the line before the cursor |
| `!!` | repeat the last command |
| `!$` | use the last argument of the previous command |

### What Juniper did wrong

`find /` asked the entire filesystem a question. On a shared machine, that is slow, noisy and rude. On a machine with mounted network drives, it can be worse. The smaller question was `find . -maxdepth 3 -type f -name '*.log'`. Same answer. Less blast radius.

She had checked `pwd`; location was not the problem. Scope was. The shell does what you tell it, not what you meant. A smaller question is still an instruction.

### Safe drill

Use a disposable local lab directory. Do not run this against a real user's home or a network mount.

```text
$ mkdir -p ~/lab/ch1/logs ~/lab/ch1/old
$ touch ~/lab/ch1/logs/a.log ~/lab/ch1/logs/b.log
$ printf '%s\n' 'The quietest process is the one that survives.' \
    > ~/lab/ch1/old/README.old
$ cd ~/lab/ch1
$ pwd
$ find . -maxdepth 3 -type f -name '*.log' | wc -l
$ grep -RIn 'quiet' .
$ less old/README.old
```

### Rules

- Read-only when you are inspecting evidence.
- No network. No host access. No scanning.
- Know where you are before you type.
- A command you do not understand is not a shortcut. It is a debt.
