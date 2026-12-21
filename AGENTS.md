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

## Skill selection

- For a direct coding request, implement and verify the change. Skip the planning brief, scenario review and approval prompt.
- Use each skill only when the user explicitly requests it for the task. Neither skill starts the other. A feature request, bug report or existing plan file does not activate either skill.
- `$plan` creates or updates a Git-ignored `<feature>-plan.md` at the worktree root. Stop after planning unless the user requests further work.
- `$kotlin-tdd` reviews scenarios and writes tests first. When both skills are requested, use the same plan and ask once for approval of the plan and scenarios before coding. Keep approvals specific to the task.

## Implementation loop

- Implement the requested behaviour, run the relevant tests and refactor while green. Run `./gradlew --offline check` on the final changes. Diagnose failures, fix and recheck until green or blocked.
- If working from an agreed plan, verify the diff against its criteria, design and exclusions. Flag deviations before changing the agreement. For TDD, follow the skill’s approval and evidence rules.
- Report verified results and any blockers. Never commit with unresolved gaps.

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
