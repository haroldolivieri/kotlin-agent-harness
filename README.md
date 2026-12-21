# Kotlin Agent Harness

A Kotlin/JVM template for AI-assisted development, currently focused on Codex. You approve the requirements and expected behaviour. Codex writes the tests, implements the change, runs deterministic checks and commits locally. You decide when to open a pull request.

## How the harness works

![You approve examples and properties. The LLM writes tests and implements the change. Checks include property-based testing and fuzz testing before a local commit. A blocked commit returns to diagnosis, correction and verification.](docs/kotlin-agent-harness.svg)

## Start here

Create a repository from this template or clone it. Use **JDK 21** and run these commands from the repository root on macOS or Linux, including WSL. The Git hooks support x64 and ARM64 and use Bash, curl and tar.

```sh
./gradlew check run
.githooks/betterleaks install
git config --local core.hooksPath .githooks
```

The first run downloads Gradle and dependencies, checks the starter and prints `Hello, Kotlin!`. The installer verifies [Betterleaks 2.0.3](https://github.com/betterleaks/betterleaks/releases/tag/v2.0.3) and stores it in the shared Git directory. If you already use custom hooks, review your hooks path before changing it.

Open the repository in Codex. Review [AGENTS.md](AGENTS.md) and enable the [Stop hook](.codex/hooks.json) through `/hooks` with Python 3 installed.

## Git worktrees

The harness supports Git worktrees by default. Codex starts each feature or fix in a dedicated worktree based on `main` and reuses it for follow-up changes. Run the setup above once per clone. All linked worktrees share the Git hooks configuration and Betterleaks installation.

## Publishing

With your approval, Codex pushes the working branch, opens or updates its pull request and reports CI results. It never pushes directly to `main`, enables auto-merge or adds a PR to a merge queue.

**Only a human may merge a pull request**, and only after CI passes. Releases require your approval and use commits already merged into `main`.

## Try a feature

> Accept order quantities from 1 to 10 inclusive. Reject other values and explain the valid range. Show me the Given/When/Then scenarios before coding.

Plan in chat or start with `PLAN.md` at the worktree root. Codex keeps the agreed criteria and decisions there. Git ignores this file by default, so each worktree has its own plan.

The [Kotlin TDD skill](.agents/skills/kotlin-tdd/SKILL.md) links each criterion to a short Given/When/Then table for approval. Each planned integration or dependency gets integration coverage through the application. For example, if an order goes to a supplier, exercise the real client against a local stub and verify both acceptance and rejection.

Before committing, Codex checks the implementation against the plan and records the tests for each criterion and integration in `PLAN.md`. Gradle checks the build, tests and coverage. Codex reviews whether the evidence supports the agreed behaviour.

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

Gradle treats compiler warnings as errors and runs ktlint and detekt. The untouched [starter](src/main/kotlin/Main.kt) has no tests, so the first check reports that tests and coverage have not run. Once you change the starter or add Kotlin or Java sources, both JUnit suites must run without failures or skips. JaCoCo requires **80% combined line coverage**. See `build/reports/jacoco/test/html/index.html` for missed lines.

Run `./gradlew check` online when adding the first tests or changing dependencies so the offline checks have everything they need.

- **Codex** checks changed build inputs offline at the end of a turn and allows one correction pass. Empty suites never qualify for an autonomous commit.
- **Git** runs [pre-commit](.githooks/pre-commit) on the staged snapshot. It verifies the scanner checksum, scans added text for credentials, then runs Gradle offline. Betterleaks uses embedded rules with a clean environment and no online validation. macOS also blocks scanner network access at the OS level. Keep secrets outside the repository even when scans pass.
- **GitHub Actions** runs [CI](.github/workflows/ci.yml) on pushes and pull requests. It scans Git history, validates the Gradle wrapper and runs `./gradlew check`.

## License

[MIT](LICENSE)
