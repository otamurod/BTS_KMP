# Unit tests

Use Kotlin backtick names in the form `should [expected behavior] when [condition]`. Include the expected behavior in every name. Add a condition when it distinguishes the case, as in `should return null when an order does not exist`.

## Setup and fixtures

Each test class provides `@BeforeTest fun setup()` and `@AfterTest fun cleanup()`. Initialize fresh mocks and mutable flows in setup. Release ViewModel scopes, dispatchers, and DI containers in cleanup. A helper test with no resources can use `fun cleanup() = Unit`.

Create the subject through a private helper such as `initViewModel()`, `initRepository()`, or `initInteractor()`. Keep immutable sample objects and expected fixture data in a private companion object. Mutable mocks, coroutine dispatchers, and flows belong to each test instance so tests start with independent state.

Use Mokkery mocks for collaborators. Stub results with `every` or `everySuspend` and callbacks with `calls`.

For result checks, assign the value and expectation to local variables before matching them.

```kotlin
val actual = viewModel.state
val expected = expectedState

actual shouldBe expected
```

Use descriptive suffixes for multiple observations in one scenario, such as `actualRoute` and `expectedRoute`.

## Structure

1. Arrange the subject, inputs, and stub collaborator responses with Mokkery.
2. Act through the subject's normal entry point.
3. Assert the result or observable state. Check a collaborator call when forwarding arguments or avoiding a side effect is part of the contract.

Give each behavior its own test. Cover the success path and the failure, empty, boundary, cancellation, or retry cases that change the result. Use several assertions when they describe the same outcome. Prefer fixed inputs and small fixtures that make the expected behavior clear.

## Shared Kotlin tests

| Subject | What to verify |
| --- | --- |
| ViewModel | State and side effects after an action. Stub interactors and return a controlled flow for location or permission changes. |
| Repository | Domain results from the data source or DAO, including missing records, mapping, and observable updates where relevant. |
| Interactor | Business rules and argument forwarding. For rejected input, check that the repository received no write. |
| Helper | Deterministic outputs and boundaries such as distance rounding or ordering ties. |

Place platform-independent tests in the owning module's `src/commonTest/kotlin` source set and mirror the production package. Use Kotest `actual shouldBe expected` checks with local values and `shouldThrow<T> { … }` for exception cases. Use Mokkery for shared mocks and keep `kotlin.test.Test` for test discovery. Place unit tests for platform-specific code in its platform test source set.

Use `mock<T>()` with `every` and `everySuspend` to arrange collaborator responses. Verify calls only when they are part of the expected behavior. For instance, use `verifySuspend(VerifyMode.exactly(1)) { repository.create(pickup, delivery, distance) }` to check a write, and `VerifyMode.exactly(0)` to check that invalid input skips it. Mokkery verifies unverified calls, so each verification in a multi-step scenario checks the calls since the previous verification.

Use `runTest` for suspending code and flows. For a ViewModel that uses `Dispatchers.Main`, create a `StandardTestDispatcher()` in setup, install it as Main, and pass it to `runTest(dispatcher)` so the test and ViewModel share the scheduler. Drive work with `runCurrent()` or `advanceTimeBy()`, cancel the ViewModel scope after use, and restore Main in `@AfterTest` cleanup. For hot flows, collect a finite set of emissions or cancel the collector. Use virtual time for debounce and retry tests so the expected timing is deterministic.

## Run the unit tests

The iOS ARM64 simulator runs the shared unit tests and the iOS driving-route adapter tests.

```sh
./gradlew :feature:orders:domain:iosSimulatorArm64Test \
  :feature:orders:data:iosSimulatorArm64Test \
  :feature:orders:ui:iosSimulatorArm64Test \
  :core:data:iosSimulatorArm64Test
```

Run the project build gates when changing test code or Gradle configuration.

## Coverage

Use the case list and test results to check that important branches have an assertion. The project has no configured coverage report task.
