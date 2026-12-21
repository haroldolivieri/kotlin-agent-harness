# Kotlin Agent Harness

A Kotlin/JVM template for AI-assisted development, currently focused on Codex. By default, Codex implements your request, runs deterministic checks and leaves the changes unstaged. You decide when to commit and when to publish.

## Optional skills

Request either skill by name. A normal coding request uses neither.

| Request | What happens |
| --- | --- |
| `$plan` | Work through requirements and save a local Markdown brief. |
| `$kotlin-tdd` | Review scenarios before Codex writes tests and implements the change. |
| `$plan` and `$kotlin-tdd` | Plan first, then review the plan and scenarios together for one approval. |

The diagram shows the combined workflow. The same Gradle and Git checks apply to direct coding requests.

![When both skills are requested, the user approves the plan and scenarios together. Codex writes tests, implements the specs and refactors. After verification, the user decides whether to commit. Betterleaks checks staged changes before commit. Gradle checks the committed code before push.](docs/kotlin-agent-harness.svg)

## Start here

Clone the repository and run the following commands from its root. Use **JDK 21**, Git, Bash, curl and tar on macOS or Linux (including WSL), on x64 or ARM64. The Codex Stop hook also needs Python 3.

```sh
./gradlew check run
.githooks/betterleaks install
git config --local core.hooksPath .githooks
```

The first run needs network access and prints `Hello, Kotlin!`. If you already use custom Git hooks, check your hooks path before changing it. The [Betterleaks installer](.githooks/betterleaks) verifies the pinned 2.0.3 binary and stores it in the shared Git directory. Run this setup once per clone.

Open the repository in Codex, review [AGENTS.md](AGENTS.md) and enable the [Stop hook](.codex/hooks.json) through `/hooks`.

## Example using both skills

> `$plan` `$kotlin-tdd` Use `order-validation-plan.md` at the repository root as the Markdown brief. Accept order quantities from 1 to 10 inclusive. Reject invalid orders locally. Send valid orders to the supplier and confirm each only after acceptance. Show me the scenarios before coding.

Codex uses a feature or fix branch in the current checkout by default. It creates a separate Git worktree only when you explicitly request one.

The bundled Plan skill and the [Kotlin TDD skill](.agents/skills/kotlin-tdd/SKILL.md) share a Git-ignored `<feature>-plan.md` at the repository root. Ignored plans stay in the checkout when you switch branches. To resume TDD in a new chat, name the plan with `$kotlin-tdd order-validation-plan.md`.

For the order example, the combined review might look like this.

| AC | Given | When | Then |
| --- | --- | --- | --- |
| AC1 · Unit | Quantities 0 through 11 | Validate in ascending and descending order | Accept exactly 1–10 in both orders |
| AC2 · Integration | Supplier accepts 5 and declines 6 | Submit 5 then 6, and 6 then 5 | Send both quantities once per run and confirm only 5 |
| AC1 · Integration | Invalid quantity | Submit 0 | Reject locally without contacting the supplier |

After approval, `$kotlin-tdd` writes the tests, confirms the expected failures and links tests to the agreed criteria. Integration tests exercise the real application path with a controlled substitute for the external service.

Native Codex continues with the [implementation loop](AGENTS.md#implementation-loop). It implements the specs until tests pass, refactors and reruns verification. Changes to agreed behaviour, contracts or design come back for approval. After verification, Codex compares the implementation with the plan and records the evidence. Approving the plan and scenarios does not authorise a commit. The skills and agent instructions guide this handoff. Gradle checks the code and tests.

## Property-based testing and fuzz testing

The Codex Stop hook and Git pre-push hook run Gradle’s `check` task. It includes property and fuzz tests written in the unit or integration suite. Gradle does not require either technique or generate tests automatically.

Both JUnit suites include [Kotest Property](https://kotest.io/docs/proptest/property-based-testing.html) and `kotlinx-coroutines-test`. Use `checkAll` inside `runTest` to check a rule across generated inputs. For lightweight fuzz testing, generate bounded malformed inputs and verify the error response. Unexpected exceptions fail the test.

Gradle defaults to **100 iterations** and **seed 42** for local checks and CI. Kotest shrinks failing inputs and reports the seed. The harness disables saved failure seeds so a previous run cannot change the next one. Replay the failure, then keep the smallest confirmed example as a regression test alongside the property.

## What gets checked

```sh
./gradlew run              # Run the application
./gradlew test             # Unit tests in src/test/kotlin
./gradlew checkUnitTests   # Unit tests and per-class verification
./gradlew integrationTest  # Integration tests in src/integrationTest/kotlin
./gradlew --offline check  # Full verification with cached dependencies
```

Gradle treats Kotlin compiler warnings as errors and runs [ktlint](.editorconfig) and [detekt](detekt.yml). The unchanged [starter](src/main/kotlin/Main.kt) can pass with no tests or coverage. After you change it or add Kotlin or Java files under `src/`, both JUnit suites must run without failures or skips. JaCoCo reports combined line coverage without a minimum threshold. See `build/reports/jacoco/test/html/index.html` for missed lines.

Give each business logic class a unit test in the same package. For example, `PriceTest.kt` contains `PriceTest` and exercises `Price` directly. One integration test such as `CheckoutTest` can cover pricing, discounts and payment together.

The [per-class check](gradle/unit-tests.gradle.kts) runs during `check`. It checks the compiled test’s source filename, a matching JUnit result, a direct call to the subject and unit-only JaCoCo evidence that its logic ran. Integration coverage cannot satisfy it. Review the assertions separately to confirm the expected behaviour.

Gradle checks public and internal top-level Kotlin classes and objects with executable methods, computed properties or branching constructors. Plain data holders, nested classes and top-level functions fall outside this check.

Run `./gradlew check` online when you add your first tests or change dependencies to populate the offline cache.

| Check | What it verifies |
| --- | --- |
| [Codex Stop hook](.codex/check.py) | Runs Gradle offline when build inputs change. A failed check prompts one retry, then a warning. After a successful check, plan-only edits skip the build. |
| [Git pre-commit](.githooks/pre-commit) | Verifies the Betterleaks checksum and scans staged additions for credentials. |
| [Git pre-push](.githooks/pre-push) | Runs Gradle offline on a clean snapshot of each distinct branch or tag tip being pushed. A failure blocks the push. Deletions skip the check. |
| [GitHub Actions](.github/workflows/ci.yml) | Scans Git history, validates the wrapper and runs Gradle on pushes and pull requests. CI cannot read the local plan. |

Betterleaks uses embedded rules with a clean environment and no online validation. macOS also blocks scanner network access at the OS level. Keep credentials out of files, prompts and logs.

## Commits and publishing

Ask Codex to commit when you’re ready. It stages only the relevant changes, reviews the diff and runs `git commit`. Betterleaks runs before the commit. Gradle runs before the push.

With separate approval to publish, Codex pushes the working branch, opens or updates a PR against `main` and reports CI results. The PR summarises the verification without publishing your local plan.

**Only a human may merge**, after CI passes. Codex never pushes directly to `main`, enables auto-merge or queues a PR. This is an agent rule. Configure branch protection separately for server-side enforcement. Tags and releases require explicit approval and a commit already merged into `main`.

## License

[MIT](LICENSE)
