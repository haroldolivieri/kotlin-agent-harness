# Kotlin engineering principles

| Principle | Rule |
| --- | --- |
| Dependencies | Prefer the Kotlin standard library, then Kotlin-first libraries. |
| Design | Prefer composition, immutable values and pure functions. |
| Dependency injection | Inject external dependencies explicitly. |
| State modelling | Use sealed hierarchies for mutually exclusive states and expected failures. |
| Type safety | Never use `!!`. Match sealed types exhaustively without `else`. |
| Global state | Never introduce mutable global state. |
| Coroutines | Use structured concurrency. Inject dispatchers and externally owned scopes. Never use `GlobalScope`. |
| Secrets | Load credentials from the environment or a secret manager. Keep them out of plans, code, commits, logs, prompts and fixtures. |
| Testing | Derive examples and properties from agreed behaviour. Keep generated tests bounded and reproducible. |
| Unit tests | Give each business logic class its own same-package `ClassNameTest.kt` and test its behaviour directly. Group integration tests by behaviour across classes. |
| Integrity | Never bypass hooks, weaken tests or relax quality gates. |

## Working branch

- Stay in the current checkout. Create a separate Git worktree only if the user explicitly requests one.
- Reuse the branch for the current task. For a new feature or fix, create a `feature/` or `fix/` branch from the latest `main` in this checkout. Never implement directly on `main`.
- If switching branches would mix or overwrite unrelated edits, pause and ask how to proceed.

## Skill selection

- For a direct coding request, implement and verify the change. Skip the planning brief, scenario review and approval prompt.
- Use each skill only when the user explicitly requests it for the task. Neither skill starts the other. A feature request, bug report or existing plan file does not activate either skill.
- `$plan` creates or updates a Git-ignored `<feature>-plan.md` at the repository root. Stop after planning unless the user requests further work.
- `$kotlin-tdd` reviews scenarios and writes tests first. When both skills are requested, use the same plan and ask once for approval of the plan and scenarios before coding. Keep approvals specific to the task.

## Implementation loop

- Implement the requested behaviour, run the relevant tests and refactor while green. Run `./gradlew --offline check` on the final changes. Diagnose failures, fix and recheck until green or blocked.
- If working from an agreed plan, verify the diff against its criteria, design and exclusions. Flag deviations before changing the agreement. For TDD, follow the skill’s approval and evidence rules.
- Report verified results and any blockers. Never commit with unresolved gaps.

## Git

- After verification, report the results and leave changes unstaged and uncommitted by default. Commit only when the user explicitly requests or approves a commit and quality gates pass. Approval of a plan or tests does not authorise a commit.
- Stage only relevant changes, review the staged diff and use Conventional Commits. Keep plans local.
- Let Betterleaks scan staged changes at pre-commit. If blocked, stop and report the issue without exposing secrets. Report the commit hash and summary on success. If a fix changes the diff, get approval before committing again.
- Require explicit approval before amending, rebasing or otherwise rewriting history.

## Publishing

- Publish through a PR into `main` only with explicit approval. Push the working branch, open or update its PR and share the link. Never push directly to `main`.
- Let the pre-push hook run Gradle on the committed code. If it blocks a push, report the failure. Never bypass the hook.
- Summarise verification in the PR using shareable test references. Omit private planning details and local paths. Report CI results and leave the PR open for a human to merge after CI passes.
- Never merge a PR, enable auto-merge or add a PR to a merge queue, even with approval.
- Create tags and releases only with explicit approval and only from commits merged into `main`.
