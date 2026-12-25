# AI Teaching Engine — System Architecture Documentation

## 1. System Topology & Layers

The AI Teaching Engine is an offline-first, AI-augmented Android application built with Kotlin and Jetpack Compose. It follows clean MVVM + Repository architecture with a strict local Room database cache and isolated AI service adapters.

```
┌─────────────────────────────────────────────────────────────┐
│                    JETPACK COMPOSE UI                       │
│  [ Dashboard | Concept View | Practice | Mistake Book | CMS]│
└──────────────────────────────┬──────────────────────────────┘
                               │ (StateFlow / Event Actions)
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                 TeachingEngineViewModel                     │
│    (State management, tab switching, async coroutines)      │
└──────────────────────────────┬──────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                TeachingEngineRepository                     │
│               (Cache-First Offline Router)                  │
└──────────────┬───────────────────────────────┬──────────────┘
               │ (Local SQLite Cache)          │ (Remote Gen / Tutor)
               ▼                               ▼
┌──────────────────────────────┐ ┌────────────────────────────┐
│        Room Database         │ │       GeminiClient         │
│  (10 Tables / SQLite Engine) │ │ (OkHttp / JSON Schema / AI)│
└──────────────────────────────┘ └────────────────────────────┘
```

## 2. Core Package Structure

```
com.example/
├── MainActivity.kt               # Entrypoint, window insets, top bar, root container
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt        # Room database definition, type converters, seed bootstrap
│   │   └── Daos.kt               # 10 DAOs covering exams, concepts, questions, mistakes, telemetry
│   ├── model/
│   │   └── Models.kt             # Data entities, JSON schema DTOs, UI view states
│   ├── remote/
│   │   └── GeminiClient.kt       # Resilient OkHttp client, prompt templates, structured parsing
│   ├── repository/
│   │   └── TeachingEngineRepository.kt # Offline-first caching, mastery scoring, revision math
│   └── seed/
│       └── PilotData.kt          # 10 NCERT Biology concepts, 40+ MCQs, diagrams, rationales
└── ui/
    ├── components/
    │   ├── CommonComponents.kt   # Reusable UI cards, headers, badges, mastery chips
    │   ├── DiagnosticAssessmentView.kt # 3-Question rapid calibration diagnostic
    │   ├── ExamSelectorDialog.kt # Exam & subject modal selector
    │   ├── MistakeBookView.kt    # Deliberate practice, error comparison & recovery
    │   ├── NeetStudentDashboardView.kt # 4 KPI cards, readiness score, 10-concept matrix
    │   └── VisualSpecDiagramViewer.kt # Native Canvas & SVG visual organelle rendering
    ├── screens/
    │   ├── AiUsageDashboardScreen.kt # Token telemetry, costs, cache rates, quality metrics
    │   ├── ContentStudioScreen.kt    # Admin verification, human-in-the-loop CMS
    │   └── LearnerPortalScreen.kt    # Main student workflow container with bottom navigation
    ├── theme/
    │   ├── Color.kt              # Accessible high-contrast color palette
    │   ├── Theme.kt              # Dynamic Material 3 theme configuration
    │   └── Type.kt               # Clean typographic scale
    └── viewmodel/
        └── TeachingEngineViewModel.kt # Central unidirectional state container
```

## 3. Database Schema & Entities

The local database (`AppDatabase`) comprises 10 relational SQLite tables:
1. `exams`: Exam specifications (`neet`, `jee_main`, `jee_advanced`).
2. `subjects`: Subject partitions (`biology`, `physics`, `chemistry`).
3. `courses`: Curriculum chapters (e.g. *Cell: The Unit of Life*).
4. `concepts`: 10 core NCERT concepts with syllabus metadata and weightage.
5. `concept_content`: Structured 11-section educational content packages.
6. `questions`: Curated MCQ bank with difficulty tier and NCERT source references.
7. `question_options`: 4 options per question with single correct answer flag.
8. `learner_mastery`: Real-time student mastery score, streak, and spaced repetition timestamp.
9. `mistake_book`: Logged incorrect attempts with chosen vs. correct answers and resolution state.
10. `ai_audit_logs`: Token telemetry, latency, provider, and cache tracking.

## 4. Mastery & Spaced Revision Algorithms

* **Mastery Score Calculation:**
  $$\text{Mastery Score} = \left(\frac{\text{Correct Attempts in Last 10}}{10}\right) \times 100$$
* **Mastery Levels:**
  - `Mastered`: $\ge 80\%$
  - `Proficient`: $65\text{--}79\%$
  - `Developing`: $50\text{--}64\%$
  - `Weak / Remedial`: $< 50\%$
* **Spaced Repetition Schedule:**
  - `Mastery } \ge 80\%`: $+7\text{ days}$
  - `Mastery } 50\text{--}79\%`: $+3\text{ days}$
  - `Mastery } < 50\%`: $+1\text{ day}$ (Immediate high-priority queue)

## 5. Security & Secrets Policy (Phase 6A.5 Production AI Architecture)

* **Server-Side Key Mandate:** The production `GEMINI_API_KEY` is maintained strictly server-side on the AI Gateway.
* **Client Gateway Abstraction:** The Android client communicates via `AiTeacherGateway` / `ProductionAiTeacherGateway` and does NOT own, store, or transmit the production Gemini API key.
* **No Client BuildConfig Dependency:** The production Android client code does not depend on `BuildConfig.GEMINI_API_KEY`.
* **Zero Logging of Secrets:** Absolute zero logging of API keys, bearer tokens, or sensitive student prompts in Logcat, UI, exception handlers, or error toasts.
* **Deterministic Offline Fallback:** If the gateway is unreachable or offline, the app transparently activates local deterministic offline heuristics without fabricating educational content.

