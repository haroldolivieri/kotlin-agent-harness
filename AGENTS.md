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

- As soon as you and the user agree on a plan in conversation, create or update `PLAN.md` at the worktree root. This applies to every task, even when implementation is deferred.
- Record agreed revisions as they happen. Keep each worktree’s plan independent. Reuse the current feature worktree for TDD. Only import another worktree’s plan when the user explicitly requests it. Resolve conflicting decisions with the user.

## Development

- Follow [kotlin-tdd](.agents/skills/kotlin-tdd/SKILL.md) for Kotlin features, behaviour changes and fixes.
- Obtain explicit approval of the examples and properties before writing tests or production code. Then write tests, implement, refactor and verify without another prompt. Seek fresh approval for changes to agreed behaviour, contracts or design.
- Before committing, link each criterion to passing tests and each planned dependency or integration to a passing integration test through the application. Record design review separately in `PLAN.md`. Resolve gaps or stop and identify the missing evidence.

## Git

- Commit each completed, verified change locally without further approval. Require passing quality gates and both suites to run without failures or skips. Empty suites do not qualify.
- Stage only relevant changes, review the staged diff and use Conventional Commits. Keep the root `PLAN.md` local.
- Correct in-scope commit failures and recheck after each fix. Stop after two unsuccessful attempts. Report the commit hash and summary.
- Require explicit approval before amending, rebasing or otherwise rewriting history.

## Publishing

- Publish through a PR into `main` only with explicit approval. Push the working branch, open or update its PR and share the link. Never push directly to `main`.
- Summarise verification in the PR using shareable test references. Omit private planning details and local paths. Report CI results and leave the PR open for a human to merge after CI passes.
- Never merge a PR, enable auto-merge or add a PR to a merge queue, even with approval.
- Create tags and releases only with explicit approval and only from commits merged into `main`.
