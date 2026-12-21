###### **The graph describes medical relationships; the Java application interprets those relationships in the context of a particular patient.**



$$

AGENTS.md



&#x09;1. Approval policy: Explicit approval for new nodes, edges and clinical changes. The AI can inspect, analyze and propose freely, but cannot silently change the graph.

&#x09;2. Source restrictions: Supplied source packet is exclusive. This means even if Codex finds a relevant newer guideline online, it cannot use it. You would have to explicitly approve adding that source first. 

&#x09;3. Graph size: Included approximately 34 nodes and 25–50 edges as targets, not mandatory quotas.



$$

source-policy.md



Important protections:

&#x09;1. Closed source registry: eleven approved sources, no silent additions.

&#x09;2. Passage-level evidence: an AI cannot cite a guideline generally and claim that it supports an edge.

&#x09;3. Evidence classification: physiological mechanisms, clinical associations and diagnostic evidence remain distinct.

&#x09;4. Explicit uncertainty: an unsupported relationship is excluded rather than guessed.



One technical point for later: passage\_verified and the evidence statuses are currently part of our research workflow. We should decide in graph-schema.md whether verification metadata belongs in the final production JSON or in a separate evidence-review record.



§§

clinical-constraints.md



1\. Dijagnoze nisu uvek crno-bele. Sistem mora da razlikuje potvrdjenu dijagnozu od one koja je samo moguca, kao i od slucajeva kada nema dovoljno podataka za zakljucak.





§§

FINAL



The core documents agree on these points:

\- The graph is intended to support a future reasoning engine, not to be a complete medical knowledge base.

\- The eleven approved sources form a closed registry.

\- Every clinical edge will require its own passage-level evidence verification.

\- The seven vignettes test coverage; they are not sources.

\- Unknown information must remain unknown.

\- PCOS, FHA, POI, hyperprolactinemia, endometriosis and unexplained infertility must respect their diagnostic constraints.

\- The initial graph has a target of approximately 34 nodes and 25–50 edges, without forcing unnecessary additions.

\- The agent must follow the approval workflow and node-first construction sequence.

\- The graph will be JSON, with the specifications kept in Markdown.



§§

AI problemi:



&#x09;1. cesto referenciranje novijih/drugih istrazivanja, artikle van source-a koji mu je dat na pocetku

&#x09;2. Pravio je nodove i/ili edgeove samo kako bi ispunio kvotu, ne zato sto su zapravo takvi nodes ili veze koje su nam potrebne

&#x09;3. Clinical constraints tell the AI how to preserve those distinctions. Without these rules, an AI might create a simplistic relationship: polycystic\_ovarian\_morphology → PCOS. That relationship would be misleading because the presence of polycystic-looking ovaries alone does not establish PCOS.





