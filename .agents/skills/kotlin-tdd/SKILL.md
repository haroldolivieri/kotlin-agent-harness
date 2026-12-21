---
name: kotlin-tdd
description: Use for Kotlin features, behaviour changes and bug fixes. Turn acceptance criteria into reviewable examples and properties, then write failing tests before implementation. Skip for discussion, code review and documentation alone.
---

## Review before editing

Map the acceptance criteria to happy paths, failures, boundaries and permutations. Include the reproducing case for a bug fix. Group inputs that share an outcome and preserve every distinct behaviour.

Default to one short Given / When / Then table, typically 3–5 rows. Use concrete examples. Include a property as a row when it adds coverage, with the generated domain under Given and the invariant under Then. Skip separate lists of criteria, suite details and inapplicable cases.

Flag only assumptions that change the outcome. For larger requests, review one coherent slice at a time. Expand on request.

**Ask once for explicit approval of the proposed behaviour and wait before writing tests or production code.** On feedback, show only the affected rows. Obtain fresh approval for changed behaviour.

## After approval

1. **Red.** Write the approved examples and properties first. Run the relevant suites with `./gradlew test integrationTest --continue`. Confirm failures reflect missing behaviour. Treat passing cases as existing coverage. Resolve setup errors separately. If a missing API prevents compilation, add only the signature and a failing stub after writing the tests, then rerun.
2. **Green.** Implement the smallest change for each failing behaviour. Rerun the affected tests until all approved cases pass.
3. **Refactor.** Simplify while green. Run `./gradlew --offline check` and summarise passing checks in one line. Detail failures, gaps and skipped checks.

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
