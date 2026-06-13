# 🏃 Pacer

An AI running coach you talk to **in your terminal**, powered by **Spring AI** and a **local LLM via Ollama**. It reads your own activity history, gives an honest assessment of your goals, and (eventually) builds and schedules a training plan. Everything runs locally — your data never leaves your machine.

> **Why this project exists:** it's a hands-on way to learn Spring AI and local models, built as the smallest honest version of a Claude Code–style agent — tools, an agentic loop, structured output, memory, and grounding — just pointed at run data instead of a codebase. See `pacemaker-build-plan.md` for the full roadmap.

---

## Status

Early / in active development. Working today:

- Terminal chat loop with the coach persona (`CoachCli`)
- Clean CLI output (no Spring banner / startup noise; logging via `@Slf4j` + a bare console pattern)
- A verified **data layer**: parse a Garmin `activities.csv` and compute training metrics

Not built yet (and that's the fun part): the code-driven intake interview, exposing metrics to the model as tools, plan generation, calendar scheduling, memory + RAG. The roadmap tracks all of it.

---

## The core idea

**Your code owns the numbers; the LLM owns the language.** Pace, mileage, and trends are computed in plain Java (reliable, deterministic, verifiable). The model never parses your data or invents figures — it receives clean, computed numbers and does what it's good at: explaining them and writing the plan.

---

## Tech stack

| Piece | Choice |
|-------|--------|
| Language | Java 25 (LTS) |
| Framework | Spring Boot 3.5.x |
| AI | Spring AI 1.0.x |
| Model runtime | Ollama (local), default model `qwen2.5:3b` |
| CSV parsing | Apache Commons CSV |
| Boilerplate | Lombok (`@Slf4j`) |

---

## Getting started

### Prerequisites

1. **JDK 25** (`java -version` shows 25)
2. **Maven** (`mvn -version`) — or your IDE's bundled one
3. **Ollama** running locally, with the model pulled:
   ```bash
   ollama pull qwen2.5:3b
   ```
   Ollama serves on `http://localhost:11434` (start it with `ollama serve` if it isn't running).

### Run

```bash
mvn spring-boot:run
```

To point Pacer at your own Garmin export, pass the file location:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--runs.file=/path/to/activities.csv
# or, on a built jar:
java -jar target/pacemaker-0.0.1-SNAPSHOT.jar --runs.file=/path/to/activities.csv
```

You'll get the banner and a `you   > ` prompt. Ask anything; type `exit` to quit.

---

## Project structure

```
src/main/java/com/pacemaker/
├── PacemakerApplication.java     # Spring Boot entry point
├── cli/
│   └── CoachCli.java             # the terminal chat loop + coach system prompt
└── activity/                     # the data layer (no AI — pure Java)
    ├── Activity.java             # one parsed activity (record)
    ├── ActivityType.java         # Running / Walking / Strength / ...
    ├── ActivityCsvParser.java    # robust Garmin-CSV reader  (@Component)
    ├── TrainingAnalyzer.java     # computes the snapshot      (@Service)
    └── TrainingSnapshot.java     # structured result the AI consumes

src/main/resources/
├── application.yml               # Ollama config, CLI mode, logging levels
└── logback-spring.xml            # bare %msg%n console pattern
```

> Note: the Maven artifact and package are still `pacemaker` / `com.pacemaker` from before the rename to "Pacer" — cosmetic only; rename later if it bugs you.

---

## The data layer

Reads a Garmin Connect `activities.csv` and produces a `TrainingSnapshot`:

```java
List<Activity> activities = parser.parse(Path.of(runsFile));
TrainingSnapshot snapshot = analyzer.analyze(activities);
System.out.println(snapshot.summary());
```

The snapshot includes weekly volume, trend, median easy pace, longest run, sessions/week, and cross-training counts. `snapshot.summary()` returns a compact text block — which is exactly what a future Spring AI `@Tool` will hand to the model.

---

## Roadmap & companion docs

- **`pacemaker-build-plan.md`** — the phased build plan (0–8), each phase tagged with the agent primitive it teaches.
- **`pacemaker-coach-prompt.md`** — the coach system prompt + the training-report format.

The short version of the arc:

> read → reason → structured output → tool use → the agentic loop → act on the world (calendar via MCP) → memory + grounding → (optional) a visual dashboard.

---

## Notes

- Built as a learning project; expect rough edges and simple heuristics (e.g. the volume-trend calc treats a partial latest week naively).
- Pacer is a *thinking partner that explains your own data* — not a doctor. It avoids injury diagnoses and nudges toward rest / seeing a professional when things look risky.