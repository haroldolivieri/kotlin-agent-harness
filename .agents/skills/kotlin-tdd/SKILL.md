---
name: kotlin-tdd
description: Use for Kotlin features, behaviour changes and bug fixes. Trace the agreed plan through scenario approval, failing tests, implementation and verification. Skip for discussion, code review and documentation alone.
---

## Plan and review

Use `git rev-parse --show-toplevel` to locate the active worktree. Read and update only its root `PLAN.md` for scenarios, approvals and evidence. If the plan is missing, create it from this task’s agreed requirements. Ask for them if unclear. Never infer scope or approval from a different worktree.

Reconcile this plan with the latest user decisions for this task. Keep the goal, numbered acceptance criteria (AC1, AC2…), agreed contracts, dependencies, integrations, design decisions and exclusions. Omit irrelevant sections and secrets. Flag conflicts and assumptions that change outcomes. Never silently rewrite the plan to fit the code.

Show one compact table, typically 3–5 rows. Group equivalent cases while covering each distinct success, failure, boundary and permutation. Include a reproducing case for fixes. For a property, put the generated domain under Given and the invariant under Then.

| AC | Given | When | Then |
| --- | --- | --- | --- |
| AC1 · Unit | Concrete input | Action | Observable outcome |
| AC2 · Integration | Named dependency and response | Public operation | Observable result or side effect |

Map every criterion to a row and every planned integration or dependency to an integration row. Include relevant success and failure paths. If a dependency has no clear role, clarify it before approval. For larger plans, review one coherent slice at a time and keep pending criteria visible.

**Ask once for explicit approval before writing tests or production code.** If a requirement, contract or design decision changes, show only the affected rows and wait for renewed approval. Record the agreed changes in the plan.

## After approval

1. **Red.** Write the approved examples and properties first. Derive assertions from the plan independently of implementation. Run `./gradlew test integrationTest --continue`. Confirm failures reflect missing behaviour. Check already passing cases for real coverage. Resolve setup errors separately. If a missing API blocks compilation, add only its signature and a failing stub, then rerun.
2. **Green.** Implement the smallest change that satisfies the approved behaviour, contracts and design. Rerun the affected tests.
3. **Refactor.** Simplify while green. Run `./gradlew --offline check` on the final changes.

## Integration evidence

Exercise each planned dependency through the public operation that uses it. Keep the actual wiring, client or adapter, mapping and business decisions in the test. Use real local collaborators where practical. Substitute only the external boundary with a controlled fake, stub or mock.

Assert the agreed exchange and its observable effect, including relevant failure handling. Check that bypassing the dependency or breaking its contract would fail the test. A mock of the integration itself or a dependency declaration alone cannot demonstrate coverage.

## Before committing

- Reread `PLAN.md`. Compare the final diff with the agreed decisions and exclusions. Match each criterion to passing assertions and each dependency to passing integration tests. Check test reports for failures, skips and empty suites.
- Fix gaps and rerun verification. If blocked, report the affected IDs and missing evidence. Do not commit or claim completion with unverified criteria, missing integrations or unapproved deviations.
- Record evidence in `PLAN.md` by criterion ID. Link each dependency to its integration test and each design decision to the relevant code. Label manual review separately from automated checks.
- Summarise verified/total criteria and integrations, actual suite results and measured line coverage in one line. Link the evidence and list only gaps, deviations or pending work. Never infer plan compliance from a green build alone.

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
