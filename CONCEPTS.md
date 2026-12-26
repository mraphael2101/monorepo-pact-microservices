# Concepts behind the example

For prerequisites and commands, see the [README](README.md).

## Microservices and HTTP APIs

A microservice exposes functionality over a network and can be developed and deployed separately from its callers. That independence creates a dependency on the service's **API contract**: callers need to know which requests to send and how to interpret the responses.

In this example, the library service (`consumer_library`, called `BooksCatalogue` in Pact) is the **consumer** of the courses service (`provider_courses`, `CoursesCatalogue`), the **provider**. Each service has its own MySQL database. The library stores books and requests course information over HTTP:

```mermaid
sequenceDiagram
    actor Client
    participant Library as Library consumer
    participant Courses as Courses provider
    participant DB as Courses database
    Client->>Library: GET /getProductPrices
    Library->>Courses: GET /allCourseDetails
    Courses->>DB: Read courses
    DB-->>Courses: Course records
    Courses-->>Library: Course data
    Library-->>Client: Book and course prices
```

The library uses a fixed book price and sums the returned course prices. For `/getProductDetails/{name}`, it combines a local book with a course lookup. If the provider returns a 4xx response, the library returns a message saying course details are unavailable. The provider itself returns 404 for a missing course.

## Consumer-driven contracts

An integration test can run both services together, but it requires them and their dependencies to be available at the same time. A consumer-driven contract test instead records the interactions a consumer relies on and checks the provider against them separately. It does not replace end-to-end testing: it cannot prove deployment, networking, every business rule, or interactions that are not in the contract.

Pact represents each interaction with a provider state, a request, and the expected response (such as status, headers, body and matching rules). The consumer defines only the behavior it needs, not the provider's entire API. A breaking change to that behavior should fail provider verification before the services are combined.

## The Pact workflow in this project

```mermaid
flowchart LR
    Test[Consumer Pact test] -->|calls| Mock[Mock courses provider]
    Mock -->|interactions generate| Generated[Generated Pact JSON]
    Generated -->|manual copy| Local[Provider's local Pact folder]
    Local --> Verify[Provider Pact test]
    Verify -->|sets up state and replays requests| Provider[Real courses provider]
    Provider -->|actual responses| Verify
    Verify --> Result[Compare responses with contract]
```

1. `consumer_library/src/test/java/com/rahulshettyacademy/PactConsumerTest.java` defines a `GET /allCourseDetails` interaction for the `courses exist` state. Pact starts a mock provider and the test points the library at it, exercising the library's real request and price calculation. Three example prices of `10` result in a course total of `30`.
2. A successful consumer test writes a JSON contract in `consumer_library/target/pacts`. The example contract already checked in at `provider_courses/src/main/java/pacts/BooksCatalogue-CoursesCatalogue.json` also contains Appium present and absent interactions; the current consumer test defines only the all-courses interaction. Regenerating and copying a contract can therefore change which interactions are verified.
3. `provider_courses/src/test/java/com/rahulshettyacademy/Courses/PactProviderTest.java` loads the local contract, starts the real provider on a random port, and replays its interactions. Pact compares actual responses with the contract's expectations.

A Pact Broker can share contracts between teams or build pipelines; this example's provider test loads a local file instead. Copying a generated contract to the provider is a manual handoff, not automatic publication or verification.

## Matching rules and provider states

Example values make mock responses concrete, while matchers express what the consumer actually requires. For the all-courses interaction, the checked-in contract requires an array of at least three items with integer `price` fields; the provider does not have to return the example value `10` for every price. Conversely, an incorrect status, missing required field, wrong type, or too few items can break verification.

A **provider state** describes the precondition for one interaction, independent of other interactions. State handlers on the provider are responsible for making that precondition true. Here, the `courses exist` and `Course Appium exist` handlers are empty, so those records must already be present. The absent-Appium handler deletes the record and its teardown recreates it with a fixed price; use a disposable development database. See the [README](README.md#run-the-pact-tests) for the local test workflow.