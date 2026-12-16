# QAZ Academy

A four-track curriculum with 360 lesson packs, a prerequisite graph that is
machine-checked, passage-level retrieval over the lesson bodies with line-accurate
citations, an offline explorer, and the mathematics engine that generates the
practice material.

This repository was split out of a larger workspace so the academy can be built
and measured on its own.

## Tracks

| Track | Lessons | Notes |
|---|---|---|
| Languages | 90 | phoneme → rhetoric, L0–L5 |
| Programming | 90 | L0–L5, engine-tagged |
| Mathematics | 90 | generated practice from `math_engine/` |
| Science | 90 | L0–L5 |

Every lesson is a 13-part pack: identity, what, why, how, worked example,
terminology, guided laboratory, assignment, acceptance test, troubleshooting,
mentor log, bibliography, archive-and-next.

## Run it

```bash
python3 -m qaz_academy stats
python3 -m qaz_academy validate
python3 -m qaz_academy search "place value" --track mathematics --level L1
python3 -m qaz_academy show MATH-L1-01-01
python3 -m qaz_academy show MATH-L1-01-01 --full     # the whole 13-part pack
python3 -m qaz_academy build                          # offline explorer + docs
python3 -m qaz_academy export out.json
```

## Test it

```bash
python3 -m unittest discover -s qaz_academy/tests -t .
# Ran 77 tests ... OK
```

`validate` is the contract: it walks the prerequisite graph, checks every lesson
against the 13-part standard, and reports errors separately from warnings.

## Retrieval, and what was measured

`qaz_academy/retrieval.py` is BM25F over lesson *sections*, so every hit cites a
file and a line range rather than a whole document. The numbers behind it are
reproducible, not asserted:

```bash
python3 scripts/qaz_retrieval_eval.py --diagnostics
python3 scripts/qaz_retrieval_ab.py
```

Two recorded negative results are part of the design, not footnotes:

- **Score-threshold abstention was removed.** Lexical scores do not rank
  confidence; gating on them produced confidently wrong "I don't know" answers.
- **Paraphrase recall is a corpus vocabulary gap, not a ranking defect.** The
  ranking is correct for the words the corpus contains; asking with different
  words is a synonym/embedding problem, and that decision is still open.

## Layout

```
qaz_academy/        the package — model, retrieval, cli, sitegen, docsgen
qaz_academy/lessons 360 authored packs across four tracks
qaz_academy/data    academy.json (the built catalog)
qaz_academy/site    the generated offline explorer
math_engine/        JS generators, placement, reference, qaz_math_bridge.json
scripts/            build and evaluation commands, all re-runnable
```

`math_engine/` is included so the mathematics bridge is testable here; without
it, `test_math_bridge` has nothing to load.

## Licence

None chosen yet.
