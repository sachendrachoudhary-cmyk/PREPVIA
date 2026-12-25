# AI Quality Guidelines & Governance

## 1. Core Principles

1. **NCERT Grounding First**: AI Tutor and Content Generation MUST strictly adhere to approved NCERT curriculum chunks. No ungrounded speculative science is allowed.
2. **Deterministic Fallbacks**: Every AI-driven feature must have a 100% functional, pre-cached local fallback. Network partitions or API limits must never render a blank screen.
3. **Structured JSON Output**: All remote LLM queries must strictly adhere to strongly typed Kotlin JSON schemas. Unstructured or malformed outputs are rejected at the parsing boundary.
4. **Socratic Mode Enforcement**: In Socratic mode, the AI must never immediately reveal direct answers to student queries; it must ask targeted guiding questions.

## 2. Quality Scoring Rubric

* **Source Accuracy (25%)**: Alignment with NCERT Class 11/12 statements.
* **Scientific Accuracy (20%)**: Exact terminology and absence of biological contradictions.
* **Exam Relevance (15%)**: Relevance to high-yield NEET trends and PYQs.
* **Clarity (15%)**: Active voice, concise sentences, scannable bullet points.
* **Question Quality (10%)**: Exactly 1 unambiguously correct answer out of 4 options.
* **Visual Accuracy (5%)**: Labels and organelle representations align with diagrams.
* **Age Appropriateness (5%)**: Geared toward Class 11, 12, and Repeater NEET aspirants.
* **Completeness (5%)**: Includes definition, mechanism, examples, traps, and summary.

## 3. Content Lifecycle States

```
[ DRAFT ]
   │
   ▼
[ AI GENERATED ]
   │
   ▼
[ AI VALIDATED ] (Automated rubric check: Score >= 75%)
   │
   ▼
[ HUMAN REVIEW ] (Expert educator verification)
   │
   ▼
[ APPROVED ]
   │
   ▼
[ PUBLISHED ] (Pushed to active student Room database)
   │
   ▼
[ ARCHIVED ]
```
