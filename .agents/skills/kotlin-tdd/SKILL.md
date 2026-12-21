---
name: kotlin-tdd
description: Use for Kotlin features, behaviour changes and bug fixes. Turn acceptance criteria into reviewable pseudotests, then write failing tests before implementation. Skip for discussion, code review and documentation alone.
---

## Review before editing

1. Number the acceptance criteria. Propose testable wording for gaps and mark assumptions. Ask for decisions where the expected result is unclear.
2. Present one row per scenario in chat. Use concrete inputs and observable outcomes.

| Criterion | Suite | Scenario | Given | When | Then |
| --- | --- | --- | --- | --- | --- |
| AC1 | Unit or integration | Happy path, error or edge case | Initial conditions | Action | Expected result |

For each criterion cover every distinct happy path. Check failure modes, boundaries and permutations. Briefly explain any inapplicable category. For fixes, include a regression case that reproduces the defect.

**Stop here and request explicit approval.** Wait before editing tests or production code. Revise the table on feedback. If behaviour changes later, get approval again for the affected cases.

## After approval

1. **Red.** Write all approved executable tests first. Run the relevant suites with `./gradlew test integrationTest --continue`. Confirm failures reflect missing behaviour. Treat passing cases as existing coverage. Resolve setup errors separately. If a missing API prevents compilation, add only the signature and a failing stub after writing the tests, then rerun.
2. **Green.** Implement the smallest change for each failing behaviour. Rerun the affected tests until all approved cases pass.
3. **Refactor.** Simplify while green. Run `./gradlew --offline check` and report results by criterion, including gaps and skipped checks.

## Test conventions

- Use JUnit Jupiter and prefer `kotlin.test` assertions. Name tests and parameterized cases `Given … When … Then …`. Separate setup, action and assertions with `// Given`, `// When` and `// Then`.
- Assert observable behaviour through public contracts. Derive expectations independently.
- Isolate decisions in unit tests. Exercise real collaborators in integration tests. Use fakes, stubs or Mockito at boundaries. Never mock the subject. Verify interactions only when part of the contract.
- In both suites test at least two orders of the same inputs, calls or events. Name each permutation and assert the expected result for that order. Enumerate small sets and sample larger ones deterministically.
- Reset fixtures, control time and randomness, and avoid live services and sleeps. For coroutines use `runTest` with a shared `testScheduler` and `backgroundScope` for long-lived work.
