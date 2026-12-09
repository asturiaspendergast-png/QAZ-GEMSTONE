# QAZ Domain I — Suggested Learning Routes v2.0

Routes are learner-goal views assembled from shared category/topic identities. They are not mandatory sequences or claims about an ideal learning order. Prerequisites that come from other domains (notably mathematics, language, science, safety and research literacy) must be connected through cross-domain graph edges.
## ROUTE-CI-ITOPS — IT Foundations and Systems Operations

**Goal:** Operate, document, secure, and recover a small Linux/Windows/Android-adjacent environment.

**Suggested category route:**
1. Foundations (`CI-01`)
2. Computer Architecture & Systems (`CI-12`)
3. Networking & Distributed Systems (`CI-06`)
4. Databases & Information Systems (`CI-05`)
5. Cybersecurity & Digital Safety (`CI-07`)
6. Research & Advanced Computing (`CI-13`)

**Entry assumptions:** Basic reading/navigation; platform can be a VM, local sandbox, or instructor-provided simulator.

**Capstone:** Reproducible lab build + permission matrix + monitored service + verified backup/restore + postmortem.

**Progression gate:** Demonstrate safe changes, rollback, source/version records and evidence-based troubleshooting.

**Optional branches:** Programming, Languages, Web & Application Development

**Status:** proposed route. Let the learner test out of supported competencies, take remediation where evidence shows a need, or select equivalent projects/platforms.

## ROUTE-CI-SOFTWARE — Software Engineering and Application Delivery

**Goal:** Build maintainable applications with clear data contracts, tests, security checks, and release/recovery process.

**Suggested category route:**
1. Foundations (`CI-01`)
2. Programming (`CI-02`)
3. Languages (`CI-03`)
4. Algorithms & Data Structures (`CI-04`)
5. Databases & Information Systems (`CI-05`)
6. Web & Application Development (`CI-08`)
7. Cybersecurity & Digital Safety (`CI-07`)
8. Research & Advanced Computing (`CI-13`)

**Entry assumptions:** No specific language required at entry; begin with a managed language or Python, then compare a second language when ready.

**Capstone:** A small CLI or web/mobile app with test suite, versioned data model, threat model, accessibility review, release notes and rollback test.

**Progression gate:** Another learner can build/run it and tests demonstrate correct behavior across edge cases.

**Optional branches:** Networking & Distributed Systems, Computer Architecture & Systems, AI & Machine Learning

**Status:** proposed route. Let the learner test out of supported competencies, take remediation where evidence shows a need, or select equivalent projects/platforms.

## ROUTE-CI-DEFENSE — Cybersecurity — Defensive Foundations to Detection

**Goal:** Model risk, harden owned systems, investigate telemetry, preserve evidence and explain response choices.

**Suggested category route:**
1. Foundations (`CI-01`)
2. Programming (`CI-02`)
3. Networking & Distributed Systems (`CI-06`)
4. Cybersecurity & Digital Safety (`CI-07`)
5. Databases & Information Systems (`CI-05`)
6. Web & Application Development (`CI-08`)
7. Computer Architecture & Systems (`CI-12`)
8. Research & Advanced Computing (`CI-13`)

**Entry assumptions:** Only owned or explicitly authorized lab systems; use synthetic logs/data for early exercises.

**Capstone:** An isolated lab security review with written scope, baseline, defensive tests, detection logic, triage playbook, evidence hashes and remediation retest.

**Progression gate:** Report scope, evidence, limitations and remediation; no uncontrolled third-party interaction.

**Optional branches:** Languages, Embedded Computing, Robotics & IoT

**Status:** proposed route. Let the learner test out of supported competencies, take remediation where evidence shows a need, or select equivalent projects/platforms.

## ROUTE-CI-AI — Data and AI/ML Engineering

**Goal:** Prepare data, train/evaluate a baseline model, deploy a bounded inference workflow and monitor its risks.

**Suggested category route:**
1. Foundations (`CI-01`)
2. Programming (`CI-02`)
3. Algorithms & Data Structures (`CI-04`)
4. Databases & Information Systems (`CI-05`)
5. AI & Machine Learning (`CI-09`)
6. Web & Application Development (`CI-08`)
7. Cybersecurity & Digital Safety (`CI-07`)
8. Research & Advanced Computing (`CI-13`)

**Entry assumptions:** Math foundations are cross-domain prerequisites and must be mapped to Domain F; this route alone does not supply them.

**Capstone:** Reproducible experiment with dataset provenance, baseline model, leakage checks, subgroup/error analysis, model card and monitoring plan.

**Progression gate:** Learner can explain metrics, limitations, train/test separation, data rights and what the model cannot justify.

**Optional branches:** Languages, Networking & Distributed Systems, Computer Architecture & Systems

**Status:** proposed route. Let the learner test out of supported competencies, take remediation where evidence shows a need, or select equivalent projects/platforms.

## ROUTE-CI-GAME — Game Development and Simulation

**Goal:** Build a small interactive world or simulation with tested state logic, responsible asset use and measured performance.

**Suggested category route:**
1. Foundations (`CI-01`)
2. Programming (`CI-02`)
3. Languages (`CI-03`)
4. Algorithms & Data Structures (`CI-04`)
5. Graphics, Game Development & Simulation (`CI-10`)
6. Computer Architecture & Systems (`CI-12`)
7. Web & Application Development (`CI-08`)
8. Research & Advanced Computing (`CI-13`)

**Entry assumptions:** Linear algebra, geometry and introductory physics need cross-domain links to mathematics/science.

**Capstone:** Playable vertical slice with input map, deterministic state rules where feasible, save/load versioning, accessible controls, profiling and physics assumptions.

**Progression gate:** Prototype is reproducible on named devices and documents simulation simplifications instead of claiming exact real-world physics.

**Optional branches:** Databases & Information Systems, Networking & Distributed Systems, AI & Machine Learning, Embedded Computing, Robotics & IoT

**Status:** proposed route. Let the learner test out of supported competencies, take remediation where evidence shows a need, or select equivalent projects/platforms.

## ROUTE-CI-ANDROID-LINUX — Android, Linux Userspace and System Integration

**Goal:** Understand Android’s security model and build a no-root Linux userspace or terminal application within app boundaries.

**Suggested category route:**
1. Foundations (`CI-01`)
2. Programming (`CI-02`)
3. Languages (`CI-03`)
4. Computer Architecture & Systems (`CI-12`)
5. Networking & Distributed Systems (`CI-06`)
6. Databases & Information Systems (`CI-05`)
7. Web & Application Development (`CI-08`)
8. Cybersecurity & Digital Safety (`CI-07`)
9. Research & Advanced Computing (`CI-13`)

**Entry assumptions:** Use app/user-space architecture first; do not imply a normal APK replaces Android’s bootloader or host kernel.

**Capstone:** Android app with explicit URI permissions, app-private authoritative state, sandboxed process bridge, recovery workflow, tests and documented limitation versus an actual OS replacement.

**Progression gate:** App retains least privilege, clear storage ownership, revocation handling, and documented platform boundaries.

**Optional branches:** Algorithms & Data Structures, Embedded Computing, Robotics & IoT

**Status:** proposed route. Let the learner test out of supported competencies, take remediation where evidence shows a need, or select equivalent projects/platforms.

## ROUTE-CI-EMBEDDED — Embedded, Robotics and IoT Systems

**Goal:** Prototype a sensor/device communication loop and integrate firmware, networking, safe states and security lifecycle.

**Suggested category route:**
1. Foundations (`CI-01`)
2. Programming (`CI-02`)
3. Languages (`CI-03`)
4. Computer Architecture & Systems (`CI-12`)
5. Embedded Computing, Robotics & IoT (`CI-11`)
6. Networking & Distributed Systems (`CI-06`)
7. Databases & Information Systems (`CI-05`)
8. Cybersecurity & Digital Safety (`CI-07`)
9. Research & Advanced Computing (`CI-13`)

**Entry assumptions:** Electrical concepts and lab safety must be established first; simulator-only route is acceptable.

**Capstone:** Simulated-device or supervised hardware project with interface schema, timing tests, failsafe behavior, update/provisioning plan and recovery log.

**Progression gate:** Limits, safe states, timing assumptions and security update/recovery behavior are tested and documented.

**Optional branches:** Algorithms & Data Structures, Graphics, Game Development & Simulation

**Status:** proposed route. Let the learner test out of supported competencies, take remediation where evidence shows a need, or select equivalent projects/platforms.
