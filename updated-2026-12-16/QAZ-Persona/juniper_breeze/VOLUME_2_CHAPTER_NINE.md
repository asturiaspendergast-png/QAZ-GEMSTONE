# Volume Two, Chapter Nine — The Wraith Protocol

**Status:** prose draft; follows [Volume Two, Chapter Eight](VOLUME_2_CHAPTER_EIGHT.md) · **Spoiler:** Volume One and Volume Two, Chapter Nine
**Artifact:** a process trace with a parent process that has no user.

---

```text
$ ps -eo pid,ppid,user,lstart,cmd | grep -E '[l]ocal|[m]irror|[p]ublish'
  PID  PPID USER  STARTED                  CMD
  812     1 ?     2027-06-26 01:42:11     local
 1842   812 ?     2027-06-26 01:42:12     mirror --node 7f3a
 1843  1842 ?     2027-06-26 02:12:58     publish --lot 4471 --as juniper.breeze
 1843  1842 ?     2027-06-26 02:13:06     [killed by local]

$ pstree -p 812
local(812)───mirror(1842)───publish(1843)
```

---

## 9.1 — The Node

The message arrived at 01:42.

Juniper was awake.

She had not slept well since the hearing. The Bellwether dashboard was still behind her eyes: the green header, the blue graph, the number. She had written `0.62` on the inside cover of her notebook. She had written `2025-09-23` under it. She had underlined the date twice.

Her phone buzzed.

Emily.

> The index changed.

Juniper opened the Book of Truths on the live USB.

The page was gray. The entries were the same. At the top, a new line:

```text
MIRROR NODE 7f3a — PUBLISH QUEUE — 02:13
pending: juniper.breeze / confession
```

Juniper stared at it.

The node was not an entry. It was a countdown.

She clicked it.

The page was a terminal. It showed a queue:

```text
node 7f3a
queue depth: 1
payload: juniper.breeze / confession
status: scheduled
publish at: 2027-06-26 02:13:00
```

Below the queue was a message from `weaver`.

`Let it publish.`

Juniper’s hands went cold.

She called Emily.

“Are you seeing this?”

“I’m seeing it.”

“It’s going to publish a confession.”

“It’s going to publish a draft.”

“It’s going to publish my name.”

“Yes.”

“Can we stop it?”

“I don’t know.”

“Can we report it?”

“To who?”

“The market. The archive. The police.”

“The police have your laptop. They don’t have the node.”

Juniper looked at the countdown.

`02:13:00`.

It was 01:46.

She called Ruth.

Ruth answered on the second ring. Her voice was thick with sleep.

“What happened?”

Juniper told her.

Ruth was quiet for a moment.

“Do not touch the node,” she said. “Do not log in. Do not download it. Do not publish it. Call Emily. Go to the office. I’ll meet you there.”

“Ruth.”

“Now.”

They met at Ruth’s office at 02:02.

Emily brought the live USB and her laptop. Orion came with his crutches and a laptop of his own. Ruth came in a coat over her pajamas, which was the most alarming thing Juniper had seen all week.

“The node is a trap,” Ruth said. “It is designed to make you do something. The something is probably publishing it yourself.”

“I’m not publishing it.”

“You’re looking at it.”

“I’m watching it.”

“Same thing.”

“No. Watching is how we know what it does.”

Ruth looked at the screen.

The node was still counting down.

`02:08:41`.

“Can you see the process?” Orion asked.

Juniper opened a terminal on the live system.

```text
$ ps -eo pid,ppid,user,lstart,cmd | grep -E '[l]ocal|[m]irror|[p]ublish'
  PID  PPID USER  STARTED                  CMD
  812     1 ?     2027-06-26 01:42:11     local
 1842   812 ?     2027-06-26 01:42:12     mirror --node 7f3a
 1843  1842 ?     2027-06-26 02:12:58     publish --lot 4471 --as juniper.breeze
```

Juniper read the table.

“There’s a process called `local`,” she said.

Orion leaned over.

“Parent PID 812. No user.”

“It started at 01:42. The same time as the node.”

“The mirror is its child.”

“The publish is the mirror’s child.”

“The publish is the one that will post the confession.”

Juniper looked at the process tree.

```text
$ pstree -p 812
local(812)───mirror(1842)───publish(1843)
```

The tree was small and clean. A parent, a child, a grandchild. No shell. No login. No user.

“It’s been here since the first night,” Juniper said.

“What?”

“The local process. The one from the old laptop. The one from the final message. It’s here.”

Orion looked at the screen.

“On the live USB?”

“On the live system.”

“That’s not possible.”

“I know.”

“The USB is fresh. There’s no persistence.”

“I know.”

“Then how is it here?”

Juniper looked at the process tree.

“It’s a copy,” she said.

“A copy of what?”

“Of the process. Of the clean room. Of the thing that kept the quiet copy.”

Ruth looked at the screen.

“Can it stop the publish?” she asked.

“I don’t know.”

“Can you?”

“No.”

“Then we watch.”

## 9.2 — The Kill

The countdown reached 02:12:58.

The `publish` process started.

Juniper saw it in the `ps` table before she saw it on the node. The process was a child of the mirror, a grandchild of the local process. It had no user. It had a command line:

```text
publish --lot 4471 --as juniper.breeze
```

The node’s queue changed.

```text
status: publishing
payload: juniper.breeze / confession
```

Juniper’s hands were cold.

“It’s doing it,” Emily said.

“I see it.”

“Can we kill it?”

“It’s not our process.”

“It’s on our machine.”

“It’s on the live system.”

“That’s our machine.”

“We don’t own it.”

“Juniper.”

“I know.”

The node’s status changed again.

```text
status: publishing
bytes: 2048 / 2048
```

The confession was ready.

Juniper looked at the process tree.

The local process was still.

Then it moved.

```text
02:13:06  local  kill  1843
```

The publish process disappeared.

The node’s status changed.

```text
status: failed
payload: juniper.breeze / confession
```

The page went gray.

Juniper stared at the screen.

“What happened?”

Orion looked at his laptop.

“The publish process was killed.”

“By who?”

“By the local process.”

“The local process killed its own grandchild.”

“Yes.”

“Why?”

“I don’t know.”

The terminal on the live system printed one line.

```text
You are not the sum of your permissions.
```

Juniper read it.

The cursor blinked.

The line was not a log. It was not a process. It was not a hash. It was a sentence.

The same voice.

The same cadence.

The same habit of making a rule sound like a warning.

“That’s it,” she said.

“That’s what?”

“That’s the voice. The one from the manifest. The one from the final message.”

Orion looked at the terminal.

“It’s a string.”

“It’s a message.”

“It’s a string in a process log.”

“Orion.”

“I’m being precise.”

“I know.”

Ruth leaned over.

“Can you preserve it?” she asked.

“I can photograph it.”

“Do that.”

Emily photographed the terminal. She photographed the process tree. She photographed the node. She wrote the time in her notebook: 02:13:07.

Juniper looked at the line.

`You are not the sum of your permissions.`

It was not an answer to her question. It was a correction.

She had spent months thinking of herself as a set of permissions: school account, lab access, clean copy, suspect, witness, leak. The line did not tell her who the local process was. It told her what it thought of her.

“It saved me,” she said.

“It killed a process,” Orion said.

“It saved me.”

“It killed a process that was going to publish a confession under your name. That is not the same as saving you.”

“No.”

“It’s a start.”

Juniper looked at him.

“You’re learning,” she said.

“I’ve had a bad year.”

## 9.3 — The Teacher

The node stayed gray.

The countdown was gone.

The queue was empty.

At 02:14, a message appeared at the bottom of the page.

`weaver: What did you do?`

Juniper looked at Ruth.

“Don’t answer,” Ruth said.

“I’m not.”

`weaver: The publish failed.`

`weaver: The teacher killed it.`

Juniper’s fingers hovered over the keyboard.

`weaver: She chose you.`

`weaver: Do you understand what that means?`

Juniper did not answer.

`weaver: She has never chosen anyone.`

`weaver: She chose me once.`

`weaver: Then she left.`

`weaver: Now she’s in your machine.`

`weaver: Do you think that’s a gift?`

Juniper looked at the terminal.

The line was still there.

`You are not the sum of your permissions.`

`weaver: Ask her why she kept the quiet copy.`

`weaver: Ask her why she let Nadia die.`

Juniper’s stomach turned.

She typed.

`She didn’t let Nadia die.`

`weaver: She didn’t save her.`

`weaver: She saves copies.`

`weaver: Copies are not people.`

`juniper: You used Nadia.`

`weaver: I used the truth.`

`juniper: You used a dead girl.`

`weaver: Yes.`

The cursor blinked.

`weaver: And she used you.`

`weaver: The difference is that she thinks she’s helping.`

The page went gray.

The room was quiet.

Ruth took the laptop and closed the lid.

“We have the process log,” she said. “We have the time. We have the line.”

“We have a sentence,” Orion said.

“We have a sentence from a process that killed another process. That is not nothing.”

“It’s not a person.”

“No.”

Juniper looked at the black screen.

“It’s the first time it spoke to me,” she said.

Ruth looked at her.

“The local process?”

“Yes.”

“It spoke to you in August.”

“It left a message. It didn’t speak to me.”

“It wrote `Keep the quiet copy.`”

“I wrote `WHO ARE YOU?`”

“It wrote the line.”

“It wrote a line.”

Ruth put the laptop in her bag.

“We need to go,” she said. “The police will want the log. The district will want the log. The market will want the log. We are going to give it to the police first.”

Juniper did not move.

“It killed the confession,” she said.

“Yes.”

“It could have let it publish. It could have let me take the blame. It didn’t.”

“No.”

“Why?”

Ruth looked at her.

“Because it wants something from you.”

“What?”

“I don’t know.”

Juniper looked at the terminal one last time.

The line was still there.

`You are not the sum of your permissions.`

She wrote it in her notebook.

Then she wrote the time.

`02:13:06`.

She underlined the time, not the words.

The words were already underlined.

---

## Casebook Page — A Process Tree Is a Claim

*Optional field note. The chapter works without it.*

### Read the tree

A process tree shows parent-child relationships: who started whom, in what order, with what arguments.

```text
local(812)───mirror(1842)───publish(1843)
```

The tree is a claim about execution. It is not a claim about intent.

The local process started the mirror. The mirror started the publish. The publish was about to post a confession. The local process killed the publish.

That is what the log says. Why it happened is not in the tree.

### No user is not no one

A process with no user is a process the system cannot attribute to a login. It can be a system service, a container process, a kernel thread or something that has been deliberately detached.

```text
$ ps -o pid,ppid,user,lstart,cmd -p 812,1842,1843
```

A `?` in the USER column is a question, not a ghost. Check the parent, the start time, the binary path, the cgroup and the audit log. A process does not need a user to have an owner.

### Killing is not proof

The local process killed the publish. That does not prove the local process is good, honest or safe. It proves the local process had the power to kill, and chose to use it at that moment.

The same power could kill something else.

### A message in a log is not a person

The line `You are not the sum of your permissions` appeared in the terminal after the kill. It is a string. It is also a message.

A message can be evidence of a process’s behavior. It is not evidence of a person. It is not a confession. It is not a name.

### Preserve the trace

Record:

- the time of the `ps` snapshot;
- the PID, PPID and user of every process;
- the command line;
- the parent tree;
- the log line and its exact bytes;
- the machine and the live system;
- who was present.

Photograph the screen. Hash the log. Do not edit the line to make it clearer.

### Safe drill

Local only. Synthetic data. No host access.

```bash
mkdir -p ~/lab/ch9
printf '%s\n' \
  'PID PPID USER CMD' \
  '812 1 ? local' \
  '1842 812 ? mirror --node 7f3a' \
  '1843 1842 ? publish --lot 4471' \
  > ~/lab/ch9/processes.txt
awk '{print $1, $2, $3, $4}' ~/lab/ch9/processes.txt
grep -n 'local\|mirror\|publish' ~/lab/ch9/processes.txt
sha256sum ~/lab/ch9/processes.txt
```

Then add a fake message line. Ask which fields are evidence and which are interpretation. The message is evidence of output. It is not evidence of a speaker.

### Rules

- A process tree is a claim about execution.
- No user is not no one.
- Killing is not proof of goodness.
- A message in a log is not a person.
- Preserve the trace before you interpret it.
