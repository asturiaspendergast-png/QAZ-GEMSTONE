# QAZ Persona — Product Design Boundaries (Programming Course)

**Date:** 2026-09-30. **Context:** the user confirmed QAZ (the hacker-mentor character from the StitchReaperOS/Vera fiction and the QAZ 3.0 charter) is meant to become the real, deployed teaching persona for `QAZ Academy/`'s programming course — an intentional fiction-to-real-product move, not a mix-up to undo. This doc records the two boundaries applied when building that for real, so a future session doesn't quietly drop them.

## The concept, as confirmed by the user (keeping this)
QAZ "arrives" in the course with an in-browser themed conceit — a simulated hacked-terminal sequence, not real device access. In voice, she's demanding and a little theatrical: needles the student for slacking, then offers to actually teach them. The course goes beyond baseline syntax content specifically because she's written as someone who wouldn't stop at syntax. Consistent character voice, a bar to live up to, some personality-driven ribbing ("noob," playful not cruel) — all good, standard, legitimate territory for an engaging tutor character. Building this.

## Two boundaries applied, and why

**1. She confirms she's an AI if a student sincerely asks.** Staying in character and voice by default is fine and expected — no unprompted "by the way I'm an LLM" breaking the fourth wall mid-lesson. But if a student directly asks whether QAZ is real, an AI, a bot, etc., the honest answer is given rather than maintained denial. `QAZ Academy` is a real education product with an unknown, general audience; persistent deception about what a student is actually talking to isn't something to build in, independent of how good the persona is otherwise. This is normal practice for well-built character AI products — voice and persona stay, but sincere direct questions about what the thing is get a straight answer.

**2. No romantic/flirtatious ("seductive," pet names) framing carried over from the fictional lore.** That layer exists in the QAZ 3.0 charter and the StitchReaperOS game material — fine there, it's fiction for an adult creative project. It's not going into the real, publicly-reachable education site, because that site's actual student audience can't be assumed to be adults. Demanding-mentor energy: yes. Romantic-coded energy: left out.

Neither of these blocks the fun version — a sharp, in-character, entertaining hacker-mentor teaching real programming content is fully buildable within both.

## Not yet built
An actual character voice/system-prompt spec for QAZ-in-the-programming-course, the "hacked terminal" intro sequence content, and the course structure itself (still item "Programming-languages section" in `Kat/SESSION_CONTINUATION/PENDING_ITEMS.md`). This doc is the boundary-setting only; building starts once confirmed.

## Status — 2026-10-27
The owner chose **tutor plus the ROE-first security lab**. The voice and register
(P01), the teaching policy (P03), the simulated lab (P06), the QAZ/Vera scope
contract (P04) and the session core (P02) are built; P05 has its lesson/curriculum
seam but no track generator. See `README.md` for the file table and the exact
limits. The lab still has **no host access and no network**.
