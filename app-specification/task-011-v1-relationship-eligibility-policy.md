# TASK-011 V1 Relationship Eligibility Policy

**Version:** 1.2.0
**Status:** Approved
**Project Owner approval:** 2026-12-22; partner eligibility authorized 2026-12-23 (TASK-037); extended to graph 3.0.0 on 2026-12-26 (graph decision D-034). The current code still requires version 1.1.0

## Authority and boundary

The authoritative knowledge graph remains the sole runtime medical knowledge source. This proposed policy governs whether and how each directed graph edge may be considered against case information. It neither replaces nor modifies graph data and defines no condition evaluator, clinical outcome, traversal algorithm, diagnosis rule, score, or probability.

D1–D7 and the four policy clarifications are approved by the Project Owner — 2026-12-22. The policy materializes edge-specific scope classifications from the corrected 54-edge applicability assessment. It separates source subject scope, target subject scope, relationship evaluation scope, clinical role, eligibility disposition, and evaluation readiness. A candidate edge is not thereby clinically evaluated.

Eligibility is evaluated independently for each directed edge and evaluated subject. Eligibility of one edge does not authorize another. Unknown or ambiguous applicability is `Indeterminate`. Where eligibility or scope semantics themselves have not been established, the relationship remains `Unsupported or unresolved`. `Not evaluable` applies only when an approved scope rule and known case facts establish that the particular edge/input-subject pairing is inapplicable. None of these states is `Not satisfied`. The policy `UNRESOLVED` eligibility disposition means policy-level scope/semantics are unresolved; it is distinct from runtime evaluation states. Eligibility is evaluated independently for each directed edge and evaluated subject. Eligibility of one edge does not authorize another. Unknown or ambiguous applicability is `Indeterminate`. Where eligibility or scope semantics themselves have not been established, the relationship remains `Unsupported or unresolved`. `Not evaluable` applies only when an approved scope rule and known case facts establish that the particular edge/input-subject pairing is inapplicable. None of these states is `Not satisfied`. The policy `UNRESOLVED` eligibility disposition means policy-level scope/semantics are unresolved; it is distinct from runtime evaluation states. These dimensions have separate meanings. **Source/target subject scope** identifies who the graph concept applies to (`PERSON`, `COUPLE`, or `UNRESOLVED`). **Relationship evaluation scope** identifies the person or couple context in which the directed edge is considered. **Eligibility disposition** says whether the edge is eligible for person-level evaluation, eligible for couple-level evaluation, explanatory only, or unresolved. **Evaluation readiness** describes the evidence, result and qualification prerequisites and limitations for evaluating the edge. It does not establish that those prerequisites are satisfied by the current case. Mechanistic concepts without supported patient attribution use `UNRESOLVED` subject scope even when their edge disposition is `STRUCTURAL_ONLY`.

Source scope is based on approved mappings and explicit assessment context where available. Person-attributed findings, analytes, and investigations have `PERSON` scope; E042's person is specifically the actual specimen provider. This is not inferred from names/types. For E006, FHA is person-scoped but GnRH is unresolved; for E007–E008, GnRH source scope is unresolved while the measured LH/FSH targets are person-scoped. The pituitary source and prolactin target in E023, the prolactin source and GnRH target in E071, ovarian-function target in E038, hypothalamus target in E044, and both ends of E054 remain `UNRESOLVED` where the graph and case mappings do not establish a case-subject association for those mechanistic/anatomical concepts. These rows remain structural-only. Unresolved scope does not assert that a concept is biologically couple-level or inapplicable.

The schema uses separate controlled definitions: subject scopes are `PERSON`, `COUPLE`, or `UNRESOLVED`; eligibility dispositions are `ELIGIBLE_PERSON`, `ELIGIBLE_COUPLE`, `STRUCTURAL_ONLY`, or `UNRESOLVED`. `STRUCTURAL_ONLY` and `CROSS_PARTNER` are not subject scopes. CROSS_PARTNER is not an allowed V1 disposition.

The machine-readable entries and schema are in `task-011-v1-relationship-eligibility-policy.json` and `.schema.json`. Entries retain graph IDs, descriptions, conditions, evidence records, scope rationale, qualifications/readiness, and limitations.

## V1 rules

- PERSON: use only explicitly attributed evidence for the same identified partner. No implicit cross-partner use. E042 is attributed to the semen specimen provider, the Male partner.
- COUPLE: couple facts remain couple-attributed. Under D7, separately evaluated partner results may contribute to a couple assessment with every record's attribution, state, provenance, timing, and identity preserved. No transfer, merge, duplication, or re-attribution is allowed.
- STRUCTURAL_ONLY: retain directed relationship and evidence as explanatory graph context; do not emit a patient-specific relationship outcome from that edge alone.
- UNRESOLVED: retain the relationship and limitation; do not convert uncertainty or unsupported semantics into Not satisfied.
- CROSS_PARTNER: no current edge is classified CROSS_PARTNER and no exception is authorized.
- Investigation identity, consideration/performance, result availability, and a recorded result are distinct. For an `assesses` edge, investigation identity, consideration or performance alone supplies no result. Only a recorded, applicable result meeting the graph-authored qualification may inform target evaluation.
- Extension of 2026-12-23 (graph 2.2.0, D-033): E055, E056 and E057 are `PERSON`-scoped and `ELIGIBLE_PERSON`. No rule in this document changes.
- Extension of 2026-12-26 (graph 3.0.0, D-034): the policy snapshot covers all 59 edges. E058, E060, E064 to E070 are `ELIGIBLE_PERSON`. E061 to E063 are `UNRESOLVED`, because they only name a possible cause; the investigation catalog may use them to find a test. E071 is `STRUCTURAL_ONLY`. No rule in this document changes.
- `contributionLimit` (added 2026-12-26) is optional. `CONSIDERATION_ONLY` means that a satisfied relationship puts its cause "to consider" and never into the supported group (Differential Ranking Section 7.2). Without it nothing changes. It is set only on E064, because the approved proposal places thyroid dysfunction "to consider". The engine reads the property and knows no edge or disease.
- `groupAgeRules` (added 2026-12-26) states which members of a counted group count at which age. LG006 has the only rule: from 18 years, two of LG001, E016 and E017; below 18, both LG001 and E016. **The age of 18 is a project convention, not a statement of an approved source.** The two criteria themselves come from SRC-007 PDF p. 4 (Graph Evaluation Semantics Section 7.2).
- The copied graph fields of every entry (description, conditions, evidence) equal graph 3.0.0. On 2026-12-26 older differences were corrected: outdated text of E001, a missing source of E013, missing conditions of E011, E013, E015, E016, E017 and E022, and garbled characters.
- E052/E053 retain their approved generic `present` condition mappings. Eligibility is separate from condition evaluation and outcome.
- Preserve repeated/conflicting records. Do not deduplicate, select latest, infer precedence, or count repetition as independent support. Same-subject conflict follows generic state semantics; different partners' records are not a same-person conflict.

## Partner eligibility (version 1.1.0)

`PARTNER_ONE` is the Female partner and `PARTNER_TWO` the Male partner (`partnerRoles`). Every edge lists its `eligiblePartners` with a `partnerEligibilityBasis`. For the other partner the outcome is Not evaluable.

A relationship is limited to one partner when either applies:

1. **Partner-specific concept.** Its source or target is listed in `partnerSpecificConcepts`: 22 concepts of the Female partner and 3 of the Male partner. The basis is the definition in the approved graph, or for AMH and deep dyspareunia the Project Owner's placement of 2026-12-23.
2. **Evidence limited to one partner.** Neither concept is partner-specific, but the cited passages concern women only. These are E003, E007, E008, E054, E064 and E071 (functional hypothalamic amenorrhea guideline), E018 and E022 (PCOS guideline), and E032 and E069 (committee opinion on the evaluation of infertile women).

| Eligible for | Edges |
|---|---|
| Female and Male partner | E023, E025, E029–E031, E060, E062, E068 |
| Male partner only | E042, E049, E066 |
| Female partner only | the other 48 |

The Project Owner approved the original nine relationships of rule 2 as Female only on 2026-12-24, because their cited sources discuss women. They will be revisited in a later task.

Rule 2 does not claim that these conditions cannot occur in men, for example congenital adrenal hyperplasia or thyroid dysfunction. It says that the approved evidence does not cover them. Extending an edge to the Male partner needs evidence from the approved source pack and Project Owner approval.

The attribution combinations of each edge follow from its eligible partners. Startup fails when they differ, or when an edge contradicts a partner-specific concept.

## Couple-level unexplained-infertility pathway

Graph descriptions and qualification prose do not create executable thresholds, cut-offs or algorithms unless separately approved semantics explicitly establish them.

E045–E049 have person-scoped source concepts and a couple-level target/evaluation context. Their eligible attribution combinations are the partner-one result retained in the couple assessment (E045–E048) or the partner-two result retained in the couple assessment (E049). No couple-attributed source input is allowed because no approved couple mapping exists for these person-scoped source concepts. This implements D7.1 without transferring or merging individual records. E042 separately requires attribution to the actual semen specimen provider.

Their eligibility disposition is `ELIGIBLE_COUPLE`; their subject scopes remain separately represented. Separately evaluated individual results may contribute to couple assessment, but the policy does not aggregate or establish `UNEXPLAINED_INFERTILITY`.

An incomplete couple assessment may be displayed as an unresolved possibility. Missing or unavailable results are not normal, negative, or satisfactory. Incomplete assessment cannot establish unexplained infertility. An abnormal result does not automatically explain the couple's infertility or suppress this candidate; preserve the individual possible cause and allow an explicitly explained parallel unresolved candidate. No sufficient-completion semantics, universal mandatory-test list, or aggregation formula is authorized. Until that authority is specified and approved, the couple-level outcome remains unresolved.

## Remaining implementation limitation

The missing authority is a deterministic definition of sufficient completion and aggregation for E045–E049: which relevant/applicable domains can support a couple-level unresolved/possible/established state, how their separately attributed results interact, and how conflicts/missingness affect that state. D7 explicitly prohibits inventing those semantics. The policy therefore encodes pathway eligibility and the unresolved boundary, not an aggregation algorithm. TASK-011 passed final acceptance on 2026-12-22 after policy approval and establishment of future task ownership boundaries. This limitation remains unresolved outside TASK-011; it does not authorize an aggregation algorithm or establishment of the couple-level target.
