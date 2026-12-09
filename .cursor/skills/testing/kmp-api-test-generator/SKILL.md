---
name: kmp-api-test-generator
description: Generate unit tests for Kotlin Multiplatform api/network modules in shared code. Use when the user asks to create or update tests for REST (Ktor), WebSocket (Ktor), or MQTT integrations under common tests (or jvm tests when doubles are JVM-only), covering request shape, response/frame/message parsing, mapping, error handling, and Result/Resource or connection-state propagation.
disable-model-invocation: true
---

# KMP API/Network Test Generator

## Purpose

Generate reusable, behavior-focused unit tests for Kotlin Multiplatform api/network code: REST clients, WebSocket clients, and MQTT clients exposed from shared code. The skill is transport-agnostic and library-agnostic; it detects what the repo actually uses and respects multiplatform test constraints.

## Required input

- Always read `.cursor/rules/project-config.mdc` (project values) and follow the "KMP test-generator conventions" section of `.cursor/rules/testing-coverage.mdc`.
- Use only variables defined in that file before any analysis or generation.

Expected config keys:

- `project_root`
- `kmp_module_dir`
- `network_dir`
- `common_main_dir`
- `common_tests_dir`
- `transport_type`
- `client_library`
- `serialization_lib`
- `http_mock_strategy`
- `test_framework`
- `test_doubles_strategy`
- `coroutines_test_lib`
- `flow_test_lib`

Optional config keys:

- `gradle_module_path`
- `jvm_tests_dir`

Any key set to `auto` MUST be resolved by inspecting the repository (see step 2).

## Hard constraints

- Generate tests only inside `common_tests_dir`, or inside `jvm_tests_dir` when the source-set placement in `testing-coverage.mdc` requires it.
- Target api/network code in `common_main_dir` and `network_dir`.
- Do not create UI or instrumented tests.
- Do not alter production code unless the user gives explicit confirmation.
- Do not add or modify build/dependency files silently. If a required test dependency is missing, stop and ask.
- Use only APIs compatible with the target source set (no Android/JVM-only APIs in `commonTest`).
- Write all output in English (US).

## Workflow

### 0) Shared setup

Before anything else, read [the shared setup](../references/kmp-test-generator-setup.md) and run its
dependency audit (section 1) and missing-library protocol (section 2).

### 1) Load and validate configuration

Run section 3 of the shared setup. The target directory for this skill is `network_dir`.

### 2) Detect the current implementation in the repo (mandatory)

This skill is generic, so always confirm what the target module actually uses before generating tests. For every key set to `auto`, resolve it here; for explicitly set keys, verify they match the repo and flag any mismatch.

1. **Transport** (`transport_type`): inspect `network_dir` and module dependencies.
   - REST: Ktor `.get()/.post()`, `.body<T>()`.
   - WebSocket: `io.ktor.client.plugins.websocket.*`, `httpClient.webSocket { }`, `Frame.Text/Binary`.
   - MQTT: an MQTT client wrapped behind a `commonMain` interface.
   - A module may be `mixed`; detect all transports present.
2. **Client library** (`client_library`): typically `ktor-client` in shared code (engine supplied per platform). Note platform-specific clients (Retrofit/MQTT) usually live in `androidMain`/`jvmMain`, so their tests belong in `jvmTest`, not `commonTest`.
3. **Serialization** (`serialization_lib`): `kotlinx-serialization` (`@Serializable`, `Json`) is the multiplatform default; also detect `protobuf`.
   - *Note on mixed serialization:* If multiple serialization libraries are detected, map them per-client/per-transport rather than assuming a single global serialization library.
4. **HTTP/transport mock strategy** (`http_mock_strategy`):
   - Ktor REST/WebSocket -> `ktor-mock-engine` (`io.ktor:ktor-client-mock`, `MockEngine`) - multiplatform, works in `commonTest`.
   - Callback/MQTT clients -> `fake-client` (hand-written fake implementing the interface, with `emit(...)` to simulate inbound messages).
5. **Test framework** (`test_framework`): `kotlin.test` or Kotest.
6. **Test doubles** (`test_doubles_strategy`): Mokkery (multiplatform) or fakes. Prefer Mokkery for interface mocks in `commonTest`; use fakes when simpler/more stable. If the repo only has a JVM-only double (mockk), route those tests to `jvm_tests_dir`.
7. **Coroutines/Flow** (`coroutines_test_lib`, `flow_test_lib`): `runTest` (using `UnconfinedTestDispatcher` or standard dispatcher); standard coroutines flow operators (no external flow testing libraries).
8. **Existing base test classes**: Check if there are existing base test classes (e.g., `BaseApiTest`, `BaseNetworkTest`) in `common_tests_dir` or `jvm_tests_dir` that provide helper methods like `createClient` or common JSON configurations. If found, the generated test class should inherit from it to follow local conventions and avoid code duplication.
9. **Dependency Injection Constraint (mandatory)**: Do NOT use Dependency Injection containers (Hilt, Koin, etc.) in unit tests. Always instantiate the class under test directly, passing mocked or faked dependencies via the constructor. This keeps unit tests fast, isolated, and free from DI container overhead or configuration issues.

If a required dependency for the chosen `http_mock_strategy` is absent from the module, stop and ask before adding it.

### 3) Analyze the api/network surface

For each public api/network class/interface in `network_dir`:

1. Identify public functions and expected behaviors.
2. Identify dependencies (HttpClient / MQTT client interface, mappers, token/config providers).
3. Identify the request shape per call: path/endpoint, method or topic/QoS or frame type, query params, headers, body/payload.
4. Identify contract outputs: domain models, `Result`/`Resource` wrapper, nullable/empty responses, or status emitted on a `Flow`/`StateFlow`.
5. Identify error/exception translation rules:
   - REST: HTTP status -> error type, timeout, IO/connectivity, deserialization failure.
   - WebSocket: connect failure, close frame, send-on-closed, listen-loop exception -> connection-state transitions.
   - MQTT: connect ack, subscribe `onError`, publish failure result, disconnect.
6. Map every decision branch so each gets a test: `filter`/`when`/`if` branches, optional/nullable params, `?:` fallbacks, message-type routing, secondary/nested calls (success AND error paths).

#### Edge-case and crash discovery (mandatory)

While analyzing, actively look for constructs that crash at runtime and design tests that exercise them:

- `.first()` / `.last()` / `.single()` on a collection/flow that can be empty -> `NoSuchElementException`.
- `indexOf(...)` / `find { ... }` used as an index without a `-1` guard, or `list[index]` with an unvalidated index -> `IndexOutOfBoundsException`.
- `!!`, unchecked casts, and `Map[key]!!` lookups (common in type/correlation routing).
- Deserialization of malformed/empty payloads assumed non-null.
- Send/publish on a closed/inactive session or client.

For each such construct, create a test that drives the transport into the dangerous state.

### 4) Generate test files

Create tests under the source set chosen by the placement rule, mirroring package structure.

Cover, per transport:

**REST (Ktor):**
- happy path: 2xx -> success result + DTO->Domain mapping
- request shape: assert path, method, query, headers, serialized body
- mapped error statuses (401/404/500/other)
- timeout and IO/connectivity failure
- empty/null/malformed body handling
- every conditional branch and optional parameter (null + non-null)
- `Result`/`Resource` propagation

**WebSocket (Ktor):**
- connect/open transitions state
- inbound frame parsed and routed by message type
- outbound `send` serializes the expected frame
- disconnect/close transitions state
- send on inactive session -> expected error state
- listen-loop exception -> error state
- `Flow`/`StateFlow` emissions asserted (drive blocking `connect()` in a background coroutine)

**MQTT:**
- connect ack -> connected state; failure -> disconnected/error
- subscribe success registers topic/QoS; inbound message delivered (fake `emit(...)`)
- subscribe `onError` propagates throwable
- publish success/failure result
- topic routing and payload (de)serialization
- unsubscribe/disconnect behavior

Apply these rules:

- Arrange-Act-Assert structure, marked with `// arrange` / `// act` / `// assert`.
- Test names: follow the project's convention; if none, backtick descriptive English sentences.
- Assert concrete generic types, never wildcards: use `assertIs<{{SuccessResultType}}<List<{{Domain}}>>>` and assert the concrete list, not `List<*>`. Wildcards weaken type-safety and hide mapping/type regressions.
- When capturing a request object to verify its fields, first unwrap it with `requireNotNull` (e.g. `val request = requireNotNull(capturedRequest)`), then assert each field on the non-nullable reference. Never write `assertEquals(null, captured?.field)` - it passes when `captured` is null and yields a false positive that hides a missing/un-built request.
- Avoid internal implementation coupling; assert observable behavior.
- Avoid shallow tests: a pure no-arg delegation check (`verify { collaborator() }` with no arguments, branch, return value, or state change) adds little value. Prefer asserting argument forwarding (the right value reaches the right collaborator), routing/branch selection, returned values, or emitted state.
- Use deterministic test data and reusable private helpers/fixtures.
- For coroutines: wrap in `runTest` with the default dispatcher in `commonTest`.
- For Flows: use standard Kotlin Coroutines flow testing patterns. For single-emission/cold flows, collect with `.first()`. For multi-emission/hot flows, collect with `.toList()` or collect in a background coroutine using standard Coroutines APIs (to avoid hanging). Do not use external flow testing libraries.
- Assert state by value, not identity, when the class under test rebuilds the wrapper. Helpers like `updateWith { Result.Success(it.data) }` emit a NEW `Result` instance, so use `assertEquals`, never `assertSame`/referential checks, on the resulting state.
- Hot flows with no buffer/replay (`MutableSharedFlow(replay = 0, extraBufferCapacity = 0)`) DROP a value emitted while no collector is active - it is not buffered or replayed. Subscribe the collector BEFORE triggering the emit (e.g. launch it on `backgroundScope` and `runCurrent()` so it subscribes), then act, then assert. Collecting after the emit will hang.

### 5) Validate generated tests

1. Confirm all generated test files are under `common_tests_dir` (or `jvm_tests_dir` per the placement rule).
2. Confirm no production files were edited.
3. Confirm imports and setup match existing project style and the detected transport/library.
4. Confirm only source-set-compatible APIs were used (no JVM-only API in `commonTest`).
5. Run the tests and confirm they pass before reporting done:
   - common: `./gradlew <gradle_module_path>:allTests` or `:<module>:jvmTest --tests "<package>.*"`
   - jvm-placed: `./gradlew <gradle_module_path>:jvmTest`
6. If tests fail: fix only the generated test code. Re-run once. If still failing after a second attempt, stop, report the exact failure, and ask for guidance.

### 6) Handle crashes discovered in production code

Run section 4 of the shared setup. After the fix, assert that the project's Result/Resource `Error` is
emitted.

## Test templates

Replace every `{{placeholder}}` with values detected from the project. Pick the template matching the detected `transport_type` + `http_mock_strategy`.

### REST - Ktor `MockEngine` template (commonTest)

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class {{ApiName}}Test {

    private val json = Json { ignoreUnknownKeys = true }

    private fun createClient(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): HttpClient = HttpClient(MockEngine) {
        engine { addHandler(handler) }
        expectSuccess = false // Set to false so non-2xx responses do not throw, allowing the SUT to map them
        install(ContentNegotiation) { json(json) }
    }

    @Test
    fun `{{method}} should return success when api responds 200`() = runTest {
        // arrange
        val body = json.encodeToString({{successDto}})
        val client = createClient { request ->
            // assert: request shape
            assertEquals(HttpMethod.{{Method}}, request.method)
            assertTrue(request.url.fullPath.endsWith("{{expectedPath}}"))
            respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }

        // act
        val result = {{ApiName}}Impl(client).{{method}}({{input}})

        // assert: mapping + propagation
        val success = assertIs<{{SuccessResultType}}>(result)
        assertEquals({{expectedDomain}}, success.{{valueAccessor}})
    }

    @Test
    fun `{{method}} should return error when api responds 500`() = runTest {
        // arrange
        val client = createClient { respond("{}", HttpStatusCode.InternalServerError) }

        // act
        val result = {{ApiName}}Impl(client).{{method}}({{input}})

        // assert
        val error = assertIs<{{ErrorResultType}}>(result)
        assertIs<{{ExpectedHttpError}}>(error.{{errorAccessor}})
    }
}
```

### REST - interface mock with Mokkery (upstream/repository layer)

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class {{ConsumerName}}Test {

    @Test
    fun `{{method}} maps api success to domain`() = runTest {
        // arrange
        val api = mock<{{ApiName}}> {
            everySuspend { {{apiMethod}}(any()) } returns {{successResult}}
        }

        // act
        val result = {{ConsumerName}}(api).{{method}}({{input}})

        // assert
        verifySuspend { api.{{apiMethod}}({{expectedArg}}) }
        assertEquals({{expectedDomain}}, (result as {{SuccessResultType}}).{{valueAccessor}})
    }
}
```

### WebSocket - fake session/client template

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class {{WsClientName}}Test {

    @Test
    fun `observeMessages emits domain message for inbound text frame`() = runTest {
        // arrange
        val client = {{WsClientName}}({{fakeHttpClientOrSession}}, baseUrl = "{{wsUrl}}")
        val job = launch { client.connect() }

        // act + assert
        client.observeMessages().test {
            {{fakeSession}}.pushTextFrame({{inboundJson}})
            assertEquals({{expectedDomainMessage}}, awaitItem())
        }

        client.disconnect(); job.cancel()
    }

    @Test
    fun `send writes serialized frame`() = runTest {
        // arrange
        val client = {{WsClientName}}({{fakeHttpClientOrSession}}, baseUrl = "{{wsUrl}}")
        val job = launch { client.connect() }

        // act
        client.send({{outboundMessage}})

        // assert
        assertEquals({{expectedFrameText}}, {{fakeSession}}.sentFrames.last())
        client.disconnect(); job.cancel()
    }
}
```

### MQTT - fake client template

```kotlin
class Fake{{MqttClientName}} : {{MqttClientInterface}} {
    val subscriptions = mutableListOf<{{TopicType}}>()
    private val callbacks = mutableMapOf<String, ({{MessageType}}) -> Unit>()
    var publishResult: {{PublishResultType}} = {{publishSuccess}}

    override fun subscribe(topic: {{TopicType}}, onError: (Throwable) -> Unit, onMessageReceived: ({{MessageType}}) -> Unit) {
        subscriptions += topic
        callbacks[topic.route] = onMessageReceived
    }
    override fun publish(topic: {{TopicType}}, payload: {{PayloadType}}): {{PublishResultType}} = publishResult
    fun emit(topic: {{TopicType}}, message: {{MessageType}}) {
        callbacks[topic.route]?.invoke(message) ?: error("No callback for ${topic.route}")
    }
}

class {{ConsumerName}}Test {

    private val client = Fake{{MqttClientName}}()
    private val sut = {{ConsumerName}}(client)

    @Test
    fun `subscribe delivers mapped domain message`() = runTest {
        // arrange
        val flow = sut.{{subscribeMethod}}()

        // act
        client.emit({{topic}}, {{inboundMessage}})

        // assert
        assertEquals({{topic}}, client.subscriptions.first())
        assertEquals({{expectedDomain}}, (flow.first() as {{SuccessResultType}}).{{valueAccessor}})
    }
}
```

### Discovered crash (any transport)

The **recommended** path (after hardening production with user confirmation) is to assert the project's `Error` result is emitted, not a thrown exception:

```kotlin
// assert: failure is propagated through the Result/Resource error channel
val result = {{sut}}.{{method}}({{dangerousInput}})
assertIs<{{ErrorResultType}}>(result)
```

Only when the user declines the production fix, pin the current crash as a temporary, clearly-commented regression guard:

```kotlin
// LAST RESORT: pins a known production crash. Update to assert the emitted Error result once production is fixed.
assertFailsWith<{{ExpectedException}}> {
    {{sut}}.{{method}}({{dangerousInput}})
}
```

## Imports guide

### Ktor `MockEngine` (commonTest-compatible)

```kotlin
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
```

### Mokkery (commonTest)

```kotlin
import dev.mokkery.mock
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import dev.mokkery.answering.returns
import dev.mokkery.answering.calls
import dev.mokkery.matcher.any
```

### Coroutines / Flow

```kotlin
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
```

### Crash/edge-case assertions

```kotlin
import kotlin.test.assertFailsWith
```

## Quality checklist

A final pass over the generated files. The rules themselves are in the workflow above.

- [ ] Files are only in the chosen test source set; no production or build file changed without confirmation.
- [ ] Every public function has a happy-path test and the step 4 cases for its transport.
- [ ] No false-positive assertions: no wildcard generics, no `assertEquals(null, captured?.field)`, no identity checks on rebuilt wrappers, replay-0 collectors subscribed before the emit.
- [ ] Discovered crashes are flagged, not pinned with `assertFailsWith` by default.
- [ ] The generated tests were run and pass.
- [ ] Missing dependencies and ambiguities were escalated, not assumed.

## Ambiguity protocol

Stop and ask for confirmation when:

- `transport_type` / `client_library` cannot be resolved or the module mixes transports ambiguously.
- The chosen `http_mock_strategy`'s dependency is missing from the module.
- The required test double is JVM-only but `jvm_tests_dir` is not configured.
- `test_framework` differs from the current repository pattern.
- `test_doubles_strategy` is incompatible with the chosen source set (e.g. mockk in `commonTest`).
- `common_tests_dir` or `network_dir` cannot be resolved.
- Mokkery is not configured in the module and the user still requests Mokkery-based mocks.

## Input api/network -> output tests examples

### Example 1 - Ktor REST api impl (commonMain)

Input:
- `*Api` interface + `*ApiImpl(httpClient)`, suspend funs returning a `Result`/`Resource` wrapper, body via `.body<Dto>()`, central error translation.

Output tests (Ktor `MockEngine` in `commonTest`, or `jvmTest` if JVM-only doubles are used):
- success: 200 -> success result + mapping; request path/method asserted
- error: 500/401/404 -> mapped error types
- timeout / IO failure -> network-error mapping
- unknown-field / empty body handled by the configured `Json`

### Example 2 - repository consuming the api (Mokkery)

Input:
- A repository depending on a `*Api` interface, mapping DTO results to domain.

Output tests:
- success mapping with `everySuspend { ... } returns success`
- error propagation with `everySuspend { ... } returns error`
- request arguments verified with `verifySuspend`

### Example 3 - Ktor WebSocket client (shared)

Input:
- WebSocket client with blocking `connect()`, `Flow`/`StateFlow` observation, `send`, inbound routing by message type.

Output tests:
- inbound frame -> domain message emitted
- routing per message type
- `send` writes the expected serialized frame
- close / send-on-inactive -> correct connection-state transition

### Example 4 - MQTT client behind a shared interface

Input:
- `MqttClient` interface (`subscribe`/`publish`/`unsubscribe`), callback-based, `PublishResult` wrapper; consumers expose `Flow<Result<T>>`.

Output tests (fake client with `emit`):
- subscribe registers topic; inbound message -> mapped domain result
- subscribe `onError` -> error result
- publish success/failure result
- topic routing and payload (de)serialization correctness
