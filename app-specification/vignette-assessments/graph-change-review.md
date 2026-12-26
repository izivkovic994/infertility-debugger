# Graph change review: 2.0.0 to 2.2.0

> **Historical.** The current graph is 3.0.0; see [graph decision D-034](../../fertility-knowledge-graph/specs/decisions.md). "Current" below means graph 2.2.0.

This separates three layers: the previously committed graph, the earlier D-032 change, and the TASK-036 change authorized on 2026-12-23. The exact text of every condition is in `fertility-knowledge-graph/data/edges.json`.

| Layer | Graph version | Nodes | Edges | Evidence records | State |
|---|---|---|---|---|---|
| 1. Previous | 2.0.0 | 50 | 54 | 69 | Committed before TASK-036 |
| 2. D-032 as first built | 2.1.0 | 50 | 54 | 71 | Never committed; retained in part |
| 3. Current | 2.2.0 | 52 | 57 | 76 | Committed with TASK-036 and TASK-037 |

No node, relationship, logical group or evidence record of version 2.0.0 was removed. The graph schema and the source pack are unchanged.

## Layer 2: D-032, item by item

**Authority** names the already approved text that supports the item.

### Changes with clinical meaning

| Item | Exact change from 2.0.0 | Purpose | Authority | Decision |
|---|---|---|---|---|
| E011, LH → FHA | Counts only when LH is recorded as low, in recorded amenorrhea | Vignette 2 | Approved E011 text, "low or low-normal LH"; SRC-010 p. 1422 | Retained |
| E012, FSH → FHA | Counted low, low-normal or normal FSH, with low estradiol and amenorrhea; SRC-003 p. 1030 added | Vignette 2 | Approved E012 text names only "normal FSH" | **Low and low-normal FSH and the added evidence withdrawn.** Normal FSH retained |
| E013, estradiol → FHA | Counts only when estradiol is low, FSH is not raised, and amenorrhea is recorded; SRC-003 p. 1030 added | Vignette 2 | Approved E013 text; the FSH part only restricts | Retained |
| E014, clinical hyperandrogenism → PCOS | Counted recorded hirsutism | Vignette 1 | None: the approved mapping catalog excluded this link | **Withdrawn** |
| E015, biochemical hyperandrogenism → PCOS | Counts only when testosterone is recorded as raised | Vignette 1 | Approved E015 and E022 text; SRC-007 | Retained |
| E016, ovulatory dysfunction → PCOS | Counts only with recorded oligomenorrhea or amenorrhea | Vignette 1 | Approved E016 and E001 text; SRC-007 | Retained |
| E017, PCOM → PCOS | Counts only when PCOM is recorded as present | Vignette 1 | Approved E017 text; SRC-007 | Retained |
| E022, testosterone → biochemical hyperandrogenism | Counts only when recorded as raised; may then feed E015 | Vignette 1 | Approved E022 text, "appropriately elevated result" | Retained |
| E026, elevated prolactin → hyperprolactinemia | Counts only when prolactin is recorded as raised | Vignette 3 | Approved E026 text; SRC-011 | Retained |
| Mapping: hirsutism → clinical hyperandrogenism | Unmapped before | Vignette 1 | None, as for E014 | **Withdrawn** |
| Mapping: prolactin result → elevated prolactin | Exists only for a result recorded as raised. A normal or unclassified result maps to prolactin alone. | Vignette 3 | Approved by the Project Owner on that condition. SRC-011 PDF p. 2 (printed 274), recommendation 1.1: a level above the upper limit of normal | Retained |

The withdrawals change no preserved result. Vignette 1 still supports PCOS through E015, E016 and E017, and vignette 2 still supports FHA through E011 and E013.

### Technical and metadata changes

| Change | Purpose | Decision |
|---|---|---|
| A recorded classification (low, normal, raised) for LH, FSH, estradiol, prolactin and testosterone | Lets a doctor's or laboratory's wording be used without reading numbers | Retained |
| All conditions of a relationship are checked together, in any order, using one partner's records | Correct evaluation of several conditions | Retained |
| Candidate handling no longer names PCOS, LG001 or unexplained infertility | Generic engine | Retained |
| Version numbers and startup checks | Consistency | Retained, now at the versions below |

## Layer 3: TASK-036 changes (D-033)

| Item | Change | Evidence, read in the local PDF | Limits kept |
|---|---|---|---|
| E055, AMH → diminished ovarian reserve | New relationship; counts only when AMH is recorded as low | SRC-003 PDF p. 5 (printed 1031) and p. 6 (printed 1032), Ovarian Reserve | No cut-off; no POI; no prediction of natural conception; FSH not interpreted |
| `CHLAMYDIA_INFECTION_HISTORY`, E056 → tubal factor infertility | New node and relationship; counts when the history is recorded as present | SRC-006 p. 34 (high-risk histories) and p. 8, recommendation 9 | Risk history only, not demonstrated obstruction |
| `ECTOPIC_PREGNANCY_HISTORY`, E057 → tubal factor infertility | New node and relationship; counts when the history is recorded as present | SRC-002 p. 28, recommendations 1.18.13 and 1.18.15; SRC-006 p. 46 | As above; location and treatment not inferred |
| E040, pelvic ultrasound → uterine structural finding | Evidence summary now gives the source's conditional wording | SRC-003 PDF p. 6 (printed 1032), Uterine abnormalities | No cause, no new node |

### Mappings

| Input | Now maps to |
|---|---|
| AMH result | AMH, as before; it now also accepts a recorded classification |
| Chlamydia treatment | History of chlamydia infection |
| Ectopic pregnancy | History of ectopic pregnancy |
| Uterine structural report | Existing uterine structural finding |

The 14 approved investigation-to-question links are unchanged. Vignette 5 uses the existing link between tubal patency assessment and tubal factor infertility (E041).

### Artifact versions

| Artifact | Version |
|---|---|
| Graph / graph schema | 2.2.0 / 2.0.0 |
| Investigation-to-question links | 1.1.0 (14 links, one partner evaluation rule) |
| Mapping catalog | 2.2.0 (25 mapped and 7 unmapped inputs, 19 condition fields) |
| Value vocabulary | 1.2.0 |
| Traversal propagation policy | 1.1.0 |
| Eligibility policy | 1.1.0; covers graph 2.2.0; E055 to E057 apply to the Female partner (TASK-037) |

## Project Owner decisions of 2026-12-23

| Matter | Decision | Result |
|---|---|---|
| Withdrawn D-032 items | Stay withdrawn | Hirsutism and low FSH support nothing |
| Laboratory classification | Low, normal, raised | "Low-normal" and "other" were removed from the vocabulary and from E011 and E013. No vignette is affected. |
| Prolactin mapping | Only for a raised result | See layer 2 |
| Semen analysis for an untested partner | Approved narrowly | A rule on the existing E042 link, described in Next-Step Prioritization Section 3.0. The graph and its evidence are unchanged. |
| Uterine cavity assessment | Not suggested | The fibroid stays an imaging finding |

Versions 2.2.0 (graph and mapping catalog) and 1.2.0 (vocabulary) were not committed before these corrections, so the corrections did not raise them. The committed link artifact went from 1.0.0 to 1.1.0.
