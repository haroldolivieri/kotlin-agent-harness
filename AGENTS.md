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
| Integrity | Never bypass hooks, weaken tests or relax quality gates. |

## Workspace isolation

- Start each feature or bug fix in a dedicated worktree on a `feature/` or `fix/` branch from the latest `main`. Reuse it for follow-ups. Never implement directly on `main`.
- Run `git hook run pre-commit` before development. Keep the worktree until the change is merged or explicitly discarded.

## Planning

- Save each agreed plan and its revisions in one Git-ignored `<feature>-plan.md` at the worktree root, even if implementation is deferred. Use a descriptive name such as `order-validation-plan.md`. With `$plan`, use this file as the Markdown brief.
- Keep plans and approvals local to their worktree. Import another worktree’s plan only on explicit request. Resolve conflicting decisions with the user.
- When a Kotlin feature or fix is ready for review, follow [kotlin-tdd](.agents/skills/kotlin-tdd/SKILL.md) automatically with that file, whether planning happened in chat or via `$plan`. Present the plan and scenarios together. Wait for one explicit approval to start. Honour requests to pause.

## Implementation loop

- After approval, use `$kotlin-tdd` to write the tests, verify the expected failures and link the tests to the plan. Continue directly into implementation without another prompt.
- Implement the approved behaviour and design. Rerun affected tests until green, then refactor. Run `./gradlew --offline check` after refactoring. Diagnose failures, fix and recheck until green or blocked. Never weaken the checks.
- If behaviour, contracts or design must change, pause for approval of the affected scenarios. If blocked, report the affected criteria and missing evidence.
- Before committing, compare the diff with the plan, including exclusions. Record passing tests per criterion, integration tests per dependency and code references for design decisions. Distinguish manual review from automated checks. Report verified criteria, integrations, suite results and measured line coverage. Never commit with unresolved gaps.

## Git

- Commit each completed, verified change locally without further approval. Require passing quality gates and both suites to run without failures or skips. Empty suites do not qualify.
- Stage only relevant changes, review the staged diff and use Conventional Commits. Keep plans local.
- Correct in-scope commit failures and recheck after each fix. Stop after two unsuccessful attempts. Report the commit hash and summary.
- Require explicit approval before amending, rebasing or otherwise rewriting history.

## Publishing

- Publish through a PR into `main` only with explicit approval. Push the working branch, open or update its PR and share the link. Never push directly to `main`.
- Summarise verification in the PR using shareable test references. Omit private planning details and local paths. Report CI results and leave the PR open for a human to merge after CI passes.
- Never merge a PR, enable auto-merge or add a PR to a merge queue, even with approval.
- Create tags and releases only with explicit approval and only from commits merged into `main`.
