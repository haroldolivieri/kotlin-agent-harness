---
name: kotlin-tdd
description: Use only when the user explicitly requests Kotlin TDD or $kotlin-tdd. Review scenarios, confirm failing tests and continue with native Codex.
---

## Plan and review

Work directly from the request or selected plan. Do not invoke `$plan` unless the user also requests it.

Use the plan selected for this task. When resuming without a filename, look for `*-plan.md` and legacy `PLAN.md` at the repository root. Ignored files persist across branch switches. Reuse a plan only if it matches this task. Ask if the choice is ambiguous. Never reuse another feature’s approval.

If no plan matches, create a descriptive `<feature>-plan.md` from this task’s agreed requirements. Ask for missing requirements. Keep scenarios, approval and evidence in that same file.

Reconcile this plan with the latest user decisions for this task. Keep the goal, numbered acceptance criteria (AC1, AC2…), agreed contracts, dependencies, integrations, design decisions and exclusions. Omit irrelevant sections and secrets. Flag conflicts and assumptions that change outcomes. Never silently rewrite the plan to fit the code.

Show a short plan summary and one compact table, typically 3–5 rows. Group equivalent cases while covering each distinct success, failure, boundary and permutation. Include a reproducing case for fixes. For a property, put the generated domain under Given and the invariant under Then.

| AC | Given | When | Then |
| --- | --- | --- | --- |
| AC1 · Unit | Concrete input | Action | Observable outcome |
| AC2 · Integration | Named dependency and response | Public operation | Observable result or side effect |

Map every criterion to a row and every planned integration or dependency to an integration row. Include relevant success and failure paths. If a dependency has no clear role, clarify it before approval. For larger plans, review one coherent slice at a time and keep pending criteria visible.

**Ask once to approve the plan and displayed scenarios and start implementation.** Record approval in the plan. Wait before writing tests or production code. Approval of a plan alone does not cover unseen scenarios. For changes to behaviour, contracts or design, review only the affected rows and record renewed approval.

## Write the tests and confirm Red

1. Write approved examples and properties first. Derive assertions independently of the implementation. Link each test to its existing criterion in the plan. Preserve the original criteria.
2. Run `./gradlew test integrationTest --continue`. Confirm new failures demonstrate missing behaviour. Inspect already passing cases for meaningful coverage. Resolve setup errors separately. If a missing API blocks compilation, add only its signature and a failing stub, then rerun.
3. Record the observed results. Continue immediately with the [implementation loop](../../../AGENTS.md#implementation-loop) on the same branch. Native Codex handles Green, refactoring and verification. Stop for a genuine blocker or a change to the approved plan.

## Integration evidence

Exercise each planned dependency through the public operation that uses it. Keep the actual wiring, client or adapter, mapping and business decisions in the test. Use real local collaborators where practical. Substitute only the external boundary with a controlled fake, stub or mock.

Assert the agreed exchange and its observable effect, including relevant failure handling. Check that bypassing the dependency or breaking its contract would fail the test. A mock of the integration itself or a dependency declaration alone cannot demonstrate coverage.

After verification, link each criterion to passing tests and each planned dependency to a passing integration test. Record design decisions with code references separately from automated evidence. Report verified criteria, integrations, suite results and measured coverage. Identify any missing evidence.

## Property-based testing and fuzz testing

- Enumerate small finite domains. For larger domains, use Kotest Property inside the existing JUnit suites. Run suspending `checkAll` calls in `runTest`.
- Keep explicit boundaries and permutation examples. Generate valid and invalid cases separately so rare paths get exercised.
- Fuzz input boundaries with bounded malformed data. Check both the expected response and that unexpected exceptions fail the test. One property can cover both.
- Use the Gradle defaults for seed and iterations. Keep shrinking enabled. Replay failures with the reported seed and check the smallest counterexample against the approved contract.
- Turn confirmed defects into named regression examples and retain the property. Ask about ambiguous expectations before changing the contract.

## Test conventions

- Use JUnit Jupiter and prefer `kotlin.test` assertions. Name tests and parameterized cases `Given … When … Then …`. Separate setup, action and assertions with `// Given`, `// When` and `// Then`.
- Assert observable behaviour through public contracts. Derive expectations independently.
- Give each business logic class a same-package `ClassNameTest.kt` with a matching test class. Exercise its decisions directly, including relevant boundaries and failures.
- Group integration tests by behaviour across real collaborators. Use fakes, stubs or Mockito at boundaries. Never mock the subject. Verify interactions only when part of the contract.
- In both suites test at least two orders of the same inputs, calls or events. Name each permutation and assert the expected result for that order. Enumerate small sets and sample larger ones deterministically.
- Reset fixtures, control time and randomness, and avoid live services and sleeps. For coroutines use `runTest` with a shared `testScheduler` and `backgroundScope` for long-lived work.
