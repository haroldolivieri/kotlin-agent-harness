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
| Secrets | Load credentials from the environment or a secret manager. Never expose them in code, commits, logs, prompts or fixtures. |
| Testing | Derive examples and properties from agreed behaviour. Keep generated tests bounded and reproducible. |
| Integrity | Never bypass hooks, weaken tests or relax quality gates. |

## Workspace isolation

- Start each feature or bug fix in a dedicated Git worktree based on the latest `main`. Never implement it directly on `main`.
- Use a descriptive `feature/` or `fix/` branch. Reuse its worktree when continuing the same change.
- Verify the pre-commit hook with `git hook run pre-commit` before development.
- Keep the worktree until the change is merged or explicitly discarded.

## Development

Follow [kotlin-tdd](.agents/skills/kotlin-tdd/SKILL.md) for every feature, behaviour change and bug fix.
Use the worktree’s `PLAN.md` to carry agreed decisions from planning into TDD. Obtain explicit user approval of the examples and properties before writing tests or production code.

## Git

- Commit each completed, verified change locally without further approval.
- Require passing quality gates and both test suites to run without failures or skips. Empty suites do not qualify.
- Verify every approved criterion and require passing integration tests for each planned integration and dependency before committing.
- Stage only relevant changes, review the staged diff and use Conventional Commits.
- Correct in-scope commit failures automatically. Recheck after each fix. Stop after two unsuccessful attempts.
- Report the commit hash and summary.
- Require explicit approval before amending, rebasing or otherwise rewriting history.

## Publishing

- Publish every change through a pull request into `main`. Never push directly to `main`.
- With explicit approval to publish, push the working branch and open or update its pull request. Share the PR link.
- Report CI results and leave the PR open for a human to merge after CI passes.
- Never merge a PR, enable auto-merge or add a PR to a merge queue, even with approval.
- Create tags and releases only with explicit approval and only from commits merged into `main`.
