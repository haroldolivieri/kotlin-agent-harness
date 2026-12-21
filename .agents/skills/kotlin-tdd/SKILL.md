---
name: kotlin-tdd
description: Use for Kotlin features, behaviour changes and bug fixes. Turn acceptance criteria into reviewable examples and properties, then write failing tests before implementation. Skip for discussion, code review and documentation alone.
---

## Review before editing

1. Number the acceptance criteria. Propose testable wording for gaps and mark assumptions. Ask for decisions where the expected result is unclear.
2. Present one row per scenario in chat. Use concrete inputs and observable outcomes.

| Criterion | Suite | Scenario | Given | When | Then |
| --- | --- | --- | --- | --- | --- |
| AC1 | Unit or integration | Happy path, error or edge case | Initial conditions | Action | Expected result |

For each criterion cover every distinct happy path. Check failure modes, boundaries and permutations. Briefly explain any inapplicable category. For fixes, include a regression case that reproduces the defect.

3. Propose properties alongside the examples. State what must hold for every generated input and how to check it independently. Mark inferred rules as assumptions. If examples exhaust the domain or no meaningful property applies, explain why.

| Criterion | Suite | Property | Input domain | Expected behaviour |
| --- | --- | --- | --- | --- |
| AC1 | Unit or integration | Invariant | Values to generate, bounds and exclusions | Observable result for every case |

**Stop here and request explicit approval of the examples and proposed properties together.** Wait before editing tests or production code. Revise the tables on feedback. If behaviour changes later, get approval again for the affected cases.

## After approval

1. **Red.** Write the approved examples and properties first. Run the relevant suites with `./gradlew test integrationTest --continue`. Confirm failures reflect missing behaviour. Treat passing cases as existing coverage. Resolve setup errors separately. If a missing API prevents compilation, add only the signature and a failing stub after writing the tests, then rerun.
2. **Green.** Implement the smallest change for each failing behaviour. Rerun the affected tests until all approved cases pass.
3. **Refactor.** Simplify while green. Run `./gradlew --offline check` and report results by criterion, including gaps and skipped checks.

## Property-based testing and fuzz testing

- Enumerate small finite domains. For larger domains, use Kotest Property inside the existing JUnit suites. Run suspending `checkAll` calls in `runTest`.
- Keep explicit boundaries and permutation examples. Generate valid and invalid cases separately so rare paths get exercised.
- Fuzz input boundaries with bounded malformed data. Check both the expected response and that unexpected exceptions fail the test. One property can cover both.
- Use the Gradle defaults for seed and iterations. Keep shrinking enabled. Replay failures with the reported seed and check the smallest counterexample against the approved contract.
- Turn confirmed defects into named regression examples and retain the property. Ask about ambiguous expectations before changing the contract.

## Test conventions

- Use JUnit Jupiter and prefer `kotlin.test` assertions. Name tests and parameterized cases `Given … When … Then …`. Separate setup, action and assertions with `// Given`, `// When` and `// Then`.
- Assert observable behaviour through public contracts. Derive expectations independently.
- Isolate decisions in unit tests. Exercise real collaborators in integration tests. Use fakes, stubs or Mockito at boundaries. Never mock the subject. Verify interactions only when part of the contract.
- In both suites test at least two orders of the same inputs, calls or events. Name each permutation and assert the expected result for that order. Enumerate small sets and sample larger ones deterministically.
- Reset fixtures, control time and randomness, and avoid live services and sleeps. For coroutines use `runTest` with a shared `testScheduler` and `backgroundScope` for long-lived work.
