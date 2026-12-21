# Kotlin Agent Harness

A Kotlin/JVM template for AI-assisted development, currently focused on Codex. You approve the requirements and expected behaviour. Codex writes the tests, implements the change, runs deterministic checks and commits locally. You decide when to open a pull request.

## How the harness works

![You approve examples and properties. The LLM writes tests and implements the change. Checks include property-based testing and fuzz testing before a local commit. A blocked commit returns to diagnosis, correction and verification.](docs/kotlin-agent-harness.svg)

## Start here

Clone the repository and run the following commands from its root. Use **JDK 21**, Git, Bash, curl and tar on macOS or Linux (including WSL), on x64 or ARM64. The Codex Stop hook also needs Python 3.

```sh
./gradlew check run
.githooks/betterleaks install
git config --local core.hooksPath .githooks
git hook run pre-commit
```

The first run needs network access and prints `Hello, Kotlin!`. If you already use custom Git hooks, check your hooks path before changing it. The [Betterleaks installer](.githooks/betterleaks) verifies the pinned 2.0.3 binary and stores it in the shared Git directory. Run this setup once per clone.

Open the repository in Codex, review [AGENTS.md](AGENTS.md) and enable the [Stop hook](.codex/hooks.json) through `/hooks`.

## Plan a feature

> Accept order quantities from 1 to 10 inclusive. Reject invalid orders locally. Send valid orders to the supplier and confirm each only after acceptance. Show me the scenarios before coding.

The harness supports Git worktrees by default. Codex creates a worktree from the latest `main` for each feature or fix and reuses it for follow-ups. Linked worktrees share the hook configuration and scanner.

Each worktree has its own Git-ignored `PLAN.md` at the root. Write it yourself or agree on a plan in chat and Codex will save it there. Open the feature worktree in Codex and run `$kotlin-tdd` to review its scenarios. You can do this in separate worktrees without sharing plans or approvals.

The [Kotlin TDD skill](.agents/skills/kotlin-tdd/SKILL.md) asks for one compact review. For the example above, you might see these rows.

| AC | Given | When | Then |
| --- | --- | --- | --- |
| AC1 · Unit | Quantities 0 through 11 | Validate in ascending and descending order | Accept exactly 1–10 in both orders |
| AC2 · Integration | Supplier accepts 5 and declines 6 | Submit 5 then 6, and 6 then 5 | Send both quantities once per run and confirm only 5 |
| AC1 · Integration | Invalid quantity | Submit 0 | Reject locally without contacting the supplier |

After approval, Codex writes the tests, checks the expected failures, implements the plan and refactors. Integration tests exercise the real application path with a controlled substitute for the external service. Changes to agreed behaviour, contracts or design come back for approval.

Before committing, Codex records test references and design decisions in `PLAN.md`. You get a short summary with any gaps. Gradle verifies the build and the tests. Codex reviews whether those tests cover the plan.

## Property-based testing and fuzz testing

Both JUnit suites include [Kotest Property](https://kotest.io/docs/proptest/property-based-testing.html) and `kotlinx-coroutines-test`. Use `checkAll` inside `runTest` to check a rule across generated inputs. For lightweight fuzz testing, generate bounded malformed inputs and verify the error response. Unexpected exceptions fail the test.

Gradle defaults to **100 iterations** and **seed 42** for local checks and CI. Kotest shrinks failing inputs and reports the seed. The harness disables saved failure seeds so a previous run cannot change the next one. Replay the failure, then keep the smallest confirmed example as a regression test alongside the property.

## What gets checked

```sh
./gradlew run              # Run the application
./gradlew test             # Unit tests in src/test/kotlin
./gradlew integrationTest  # Integration tests in src/integrationTest/kotlin
./gradlew --offline check  # Full verification with cached dependencies
```

Gradle treats Kotlin compiler warnings as errors and runs [ktlint](.editorconfig) and [detekt](detekt.yml). The unchanged [starter](src/main/kotlin/Main.kt) can pass with no tests or coverage. That check alone does not qualify for an autonomous commit. After you change it or add Kotlin or Java files under `src/`, both JUnit suites must run without failures or skips. JaCoCo requires **80% combined line coverage**. See `build/reports/jacoco/test/html/index.html` for missed lines.

Run `./gradlew check` online when you add your first tests or change dependencies to populate the offline cache.

| Check | What it verifies |
| --- | --- |
| [Codex Stop hook](.codex/check.py) | Runs Gradle offline when build inputs change. A failed check prompts one retry, then a warning. After a successful check, plan-only edits skip the build. |
| [Git pre-commit](.githooks/pre-commit) | Verifies the scanner checksum, scans staged additions for credentials and runs Gradle offline on a clean copy of the index. |
| [GitHub Actions](.github/workflows/ci.yml) | Scans Git history, validates the wrapper and runs Gradle on pushes and pull requests. CI cannot read the local plan. |

Betterleaks uses embedded rules with a clean environment and no online validation. macOS also blocks scanner network access at the OS level. Keep credentials out of files, prompts and logs.

## Publishing

With your approval, Codex pushes the working branch, opens or updates a PR against `main` and reports CI results. The PR summarises the verification without publishing your local plan.

**Only a human may merge**, after CI passes. Codex never pushes directly to `main`, enables auto-merge or queues a PR. This is an agent rule. Configure branch protection separately for server-side enforcement. Tags and releases require explicit approval and a commit already merged into `main`.

## License

[MIT](LICENSE)
