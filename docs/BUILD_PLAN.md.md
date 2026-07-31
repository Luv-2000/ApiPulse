# ApiPulse — Locked Build Scope and Implementation Plan

## 1. Purpose of this document

This document is the single source of truth for building ApiPulse.

We will follow it sequentially and will not redesign or expand the project during implementation unless a change is explicitly discussed and approved first.

The goal is to build the project quickly, but not blindly. Every phase must be understood, implemented, run, verified, and committed to GitHub before moving forward.

---

## 2. Project goal

ApiPulse is a small API observability application that simulates sale-time traffic across two services.

The system will:

1. Generate fake API traffic.
2. Publish the traffic through Kafka.
3. Consume and store the events in PostgreSQL.
4. Calculate service-level analytics.
5. Let a user ask operational questions through a Gemini-powered copilot.
6. Ground Gemini's answers in real analytics from the database.
7. Use deterministic Java rules to propose an incident.
8. Let the user approve or reject the recommendation.
9. Display that decision in the chat only.

The project is intentionally small, readable, and interview-friendly.

---

## 3. Locked technology stack

### Backend
- Java 21
- Spring Boot 3.x
- Maven

### Database
- PostgreSQL

### Messaging
- Apache Kafka
- One Kafka topic
- One producer
- One consumer

### Frontend
- Angular
- Bootstrap 5

### AI
- Google Gemini
- Official Google Gen AI Java SDK
- Gemini function/tool calling

### Infrastructure
- Docker Compose
- Windows development environment

### Development tools
- Cursor, VS Code, or Codex may be used for coding assistance
- DBeaver Community Edition will be used to inspect PostgreSQL
- Git and GitHub will be used from the beginning

---

## 4. Final application story

ApiPulse represents an e-commerce system during a sale.

### Phase A — Normal traffic
- `order-service` is healthy.
- `payment-service` is healthy.

### Phase B — Sale traffic surge
- `order-service` receives a large increase in request volume.
- It remains mostly healthy.

### Phase C — Payment degradation
- Shortly after the order surge, `payment-service` begins showing:
  - high latency
  - increased HTTP 500 errors

The copilot can answer questions such as:

- Why is payment-service slow?
- Is anything wrong?
- Is the payment slowdown related to order traffic?
- Which service is unhealthy?

The system may infer correlation, but must not claim that the order spike scientifically proves the cause of payment degradation.

Recommended wording:

> The payment degradation appears correlated with the preceding increase in order traffic.

---

## 5. Final architecture

```text
Angular frontend
        |
        v
Spring Boot REST API
        |
        v
Traffic generator
        |
        v
Kafka producer
        |
        v
Kafka topic: api-events
        |
        v
Kafka consumer
        |
        v
PostgreSQL
        |
        v
AnalyticsService
        |
        +--------------------+
        |                    |
        v                    v
REST analytics APIs      Gemini tools
                             |
                             v
                       Copilot response
                             |
                             v
                  Java incident-rule check
                             |
                             v
                 Approve / Reject in frontend
```

---

## 6. Services

Only two simulated services exist:

```text
order-service
payment-service
```

There is no service database table.

Service names and team mappings are hardcoded in Java.

### Team mapping

```text
order-service   -> Orders Team
payment-service -> Payments Team
```

---

## 7. Data model

There is only one persisted application entity.

### ApiEvent

```text
id
serviceName
latencyMs
statusCode
createdAt
```

### ApiEventMessage

This is the Kafka message DTO.

```text
serviceName
latencyMs
statusCode
createdAt
```

`ApiEventMessage` does not contain a database ID.

### Important distinction

- `ApiEventMessage` represents data travelling through Kafka.
- `ApiEvent` represents a row stored in PostgreSQL.

There is no `endpoint` field.

There is no `Incident` entity.

There is no incident table.

---

## 8. Analytics scope

All analytics are strictly at service level.

For each service, calculate:

```text
totalRequests
errorCount
errorRate
averageLatency
```

No endpoint-level aggregation will be added.

No filtering, search, drill-down, pagination, or time-series dashboard will be added in v1.

Analytics will initially use plain Java loops for readability.

---

## 9. Traffic generation rules

The generator must create an understandable sale-time sequence.

### Normal phase
Both services receive healthy traffic.

Typical values:

```text
latency: 50-300 ms
status: mostly 200
```

### Order surge phase
`order-service` receives a high number of requests.

It remains mostly healthy.

### Payment degradation phase
`payment-service` receives slower and more error-prone traffic.

Typical values:

```text
latency: 800-1500 ms
status: meaningful number of 500 responses
```

Generated timestamps must increase so the order surge appears before the payment degradation.

---

## 10. Kafka flow

```text
TrafficSimulationService
        |
        v
ApiEventMessage
        |
        v
ApiEventProducer
        |
        v
api-events topic
        |
        v
ApiEventConsumer
        |
        v
ApiEvent
        |
        v
ApiEventRepository
        |
        v
PostgreSQL
```

Kafka is asynchronous.

Therefore the simulation endpoint reports how many events were published, not how many rows have already been saved.

Example response:

```json
{
  "message": "100 events published",
  "publishedCount": 100
}
```

---

## 11. REST API scope

### Traffic simulation

```http
POST /api/traffic/simulate?count=100
```

Responsibilities:

1. Validate count.
2. Delete previous API events.
3. Generate sale-time traffic.
4. Publish events to Kafka.
5. Return the number published.

Suggested validation:

```text
count must be between 1 and 5000
```

### Analytics summary

```http
GET /api/analytics/summary
```

Returns analytics for both services.

### Service analytics

```http
GET /api/analytics/service/{serviceName}
```

Returns analytics for one service.

### Copilot question

```http
POST /api/copilot/ask
```

Example request:

```json
{
  "message": "Why is payment-service slow?"
}
```

The response contains:

- Gemini's grounded reply
- an optional `pendingAction`

Example:

```json
{
  "reply": "Payment-service currently has...",
  "pendingAction": {
    "serviceName": "payment-service",
    "description": "Elevated latency and error rate detected on payment-service",
    "assignedTeam": "Payments Team"
  }
}
```

### Copilot confirmation

```http
POST /api/copilot/confirm
```

Example request:

```json
{
  "serviceName": "payment-service",
  "description": "Elevated latency and error rate detected",
  "approved": true
}
```

Approved response:

```json
{
  "approved": true,
  "message": "Incident approved for payment-service. Payments Team would be notified."
}
```

Rejected response:

```json
{
  "approved": false,
  "message": "Incident proposal rejected. No action was taken."
}
```

This endpoint does not save anything and does not notify a real system.

It only records the user's decision in the current frontend chat state.

---

## 12. Gemini scope

Gemini receives exactly two read-only tools:

```text
get_summary()
get_service_detail(serviceName)
```

These tools call the existing `AnalyticsService`.

Gemini may read analytics.

Gemini may not:

- write to PostgreSQL
- create incidents
- approve actions
- reject actions
- notify teams

The intended flow is:

```text
User question
    |
    v
Gemini requests a tool
    |
    v
Java identifies the requested tool
    |
    v
Java calls AnalyticsService
    |
    v
Java returns tool data to Gemini
    |
    v
Gemini generates a grounded reply
```

---

## 13. Deterministic incident recommendation rule

Gemini does not decide whether an incident should be proposed.

Java evaluates:

```text
errorRate >= 10%
OR
averageLatency >= 700 ms
```

### Specific-service question
Evaluate only the referenced service.

### General question
Evaluate both services.

### If both services are unhealthy
Choose:

1. the service with the higher error rate
2. if tied, the service with the higher average latency

The expected simulation should normally result in `payment-service` being selected.

---

## 14. Frontend scope

The Angular application contains one page with three sections.

### Traffic control
- Simulate Traffic button
- loading state
- published-event message

### Dashboard
Two service cards:

```text
order-service
payment-service
```

Each card shows:

```text
total requests
error count
error rate
average latency
```

A manual Refresh button will be used.

No auto-polling.

### Chat
- user messages
- copilot messages
- input field
- Ask button
- pending recommendation card
- Approve button
- Reject button

Approval and rejection are shown only in the current browser session.

Refreshing the frontend may reset the chat.

No chat persistence is required.

---

## 15. Validation and error handling

Use basic validation only.

Examples:

- invalid traffic count
- unknown service name
- empty copilot question
- Gemini request failure
- malformed request

Use one simple:

```text
GlobalExceptionHandler
```

No custom exception hierarchy unless an actual need appears.

---

## 16. Database reset behaviour

`api_event` data will be cleared:

- when the Spring Boot application starts
- before a new traffic simulation begins

This guarantees a clean, repeatable demo.

Since incidents are not stored, there is no incident data to clear.

---

## 17. Explicit exclusions

The following are outside v1 scope:

- endpoint field
- endpoint-level analytics
- Incident entity
- incident table
- incident history
- incident CRUD
- Jira integration
- ServiceNow integration
- PagerDuty integration
- real team notifications
- Redis
- Elasticsearch
- Spring Security
- authentication
- user accounts
- JUnit
- Mockito
- NgRx
- caching
- pagination
- filtering
- search
- microservices
- Dockerized Spring Boot
- Dockerized Angular
- production deployment
- advanced Java streams
- unnecessary design patterns
- generic base classes
- complex exception hierarchies
- extra abstractions not required by this document

---

## 18. Locked implementation sequence

We will complete these phases in order.

### Phase 1 — Repository and Git setup
- Create the `ApiPulse` root folder.
- Initialize Git.
- Create `.gitignore`.
- Create this scope document.
- Create the initial GitHub repository.
- Push the first commit.

Checkpoint:
- Repository exists locally and on GitHub.
- Scope document is committed.

Suggested commit:

```text
docs: lock ApiPulse v1 scope and implementation plan
```

### Phase 2 — Docker infrastructure
- Create `docker/docker-compose.yml`.
- Add PostgreSQL.
- Add Kafka in KRaft mode if the selected image supports a simple Windows-host setup.
- Start containers.
- Verify ports and container status.
- Understand each important Docker Compose property.

Checkpoint:
- PostgreSQL is running.
- Kafka is running.
- Spring Boot is not created yet.

Suggested commit:

```text
chore: add local PostgreSQL and Kafka infrastructure
```

### Phase 3 — Spring Boot skeleton
- Create Maven Spring Boot project.
- Add Spring Web.
- Add Spring Data JPA.
- Add PostgreSQL driver.
- Add Spring for Apache Kafka.
- Add Validation.
- Configure Java 21.
- Add PostgreSQL properties.
- Add Kafka properties.
- Add CORS for `http://localhost:4200`.
- Start application successfully.

Checkpoint:
- Spring Boot starts.
- PostgreSQL connection works.
- Kafka connection configuration is valid.
- Important files are understood.

Suggested commit:

```text
feat: initialize Spring Boot backend
```

### Phase 4 — ApiEvent persistence
- Create `ApiEvent`.
- Create `ApiEventRepository`.
- Let JPA create the table.
- Install or configure DBeaver.
- Inspect the table.
- Add startup reset.

Checkpoint:
- `api_event` table exists.
- Restart clears rows.

Suggested commit:

```text
feat: add API event persistence
```

### Phase 5 — Plain Java traffic generator
- Create service constants.
- Build the three traffic phases.
- Generate `ApiEventMessage` objects without Kafka.
- Inspect output.
- Verify sequence, latency, statuses, and timestamps.

Checkpoint:
- Generator produces the intended sale story.
- Kafka is not yet involved.

Suggested commit:

```text
feat: add sale traffic generator
```

### Phase 6 — Kafka round trip
- Create topic configuration.
- Create `ApiEventProducer`.
- Create `ApiEventConsumer`.
- Configure JSON serialization.
- Convert `ApiEventMessage` into `ApiEvent`.
- Save consumed events.
- Test with one event first.

Checkpoint:
- One published event appears in PostgreSQL.
- Full Kafka flow is understood.

Suggested commit:

```text
feat: persist API events through Kafka
```

### Phase 7 — Traffic simulation API
- Create simulation request handling.
- Validate count.
- Clear previous events.
- Generate traffic.
- Publish through Kafka.
- Return published count.

Checkpoint:
- API publishes requested traffic.
- Rows arrive asynchronously in PostgreSQL.

Suggested commit:

```text
feat: expose traffic simulation API
```

### Phase 8 — Analytics
- Create analytics response DTOs.
- Create `AnalyticsService`.
- Calculate metrics using plain loops.
- Create summary endpoint.
- Create service-detail endpoint.
- Manually verify results.

Checkpoint:
- Order volume is visibly higher.
- Payment latency and error rate are visibly unhealthy.

Suggested commit:

```text
feat: add service-level traffic analytics
```

### Phase 9 — Validation and exception handling
- Add request validation.
- Add unknown-service handling.
- Add `GlobalExceptionHandler`.
- Return simple, readable error responses.

Checkpoint:
- Invalid inputs return appropriate HTTP errors.

Suggested commit:

```text
feat: add request validation and error handling
```

### Phase 10 — Gemini integration
- Create Gemini API key.
- Store it as an environment variable.
- Add official Google Gen AI Java SDK.
- Define two tools.
- Execute tool calls through `AnalyticsService`.
- Return grounded natural-language answers.

Checkpoint:
- Gemini answers using actual database metrics.

Suggested commit:

```text
feat: add Gemini analytics copilot
```

### Phase 11 — Incident recommendation
- Detect service references in specific questions.
- Detect general health questions.
- Apply deterministic thresholds.
- Select one unhealthy service when needed.
- Return optional `pendingAction`.

Checkpoint:
- Payment degradation produces a predictable recommendation.

Suggested commit:

```text
feat: add deterministic incident recommendations
```

### Phase 12 — Approval and rejection
- Add `/api/copilot/confirm`.
- Return approved or rejected response.
- Do not persist anything.

Checkpoint:
- Backend returns the correct decision message.

Suggested commit:

```text
feat: add human approval response flow
```

### Phase 13 — Angular skeleton
- Create Angular application.
- Add Bootstrap.
- Configure backend base URL.
- Verify CORS.

Checkpoint:
- Angular loads and can call Spring Boot.

Suggested commit:

```text
feat: initialize Angular frontend
```

### Phase 14 — Traffic and dashboard UI
- Add simulation control.
- Add dashboard cards.
- Add refresh.
- Render both services.

Checkpoint:
- User can simulate traffic and inspect metrics from the browser.

Suggested commit:

```text
feat: add traffic controls and service dashboard
```

### Phase 15 — Copilot UI
- Add chat messages.
- Add ask input.
- Display Gemini replies.
- Display pending recommendation.
- Add Approve and Reject.
- Replace pending action with decision result.

Checkpoint:
- Full demo works from one page.

Suggested commit:

```text
feat: add copilot chat and approval controls
```

### Phase 16 — Final cleanup
- Remove temporary endpoints and debug code.
- Review package structure.
- Review naming.
- Ensure secrets are excluded.
- Add README setup instructions.
- Add demo steps.
- Verify clean clone setup.

Checkpoint:
- Project can be demonstrated from a fresh startup.

Suggested commit:

```text
docs: add project setup and demo guide
```

### Phase 17 — Interview preparation
- Trace every request.
- Review every important class.
- Explain entity versus Kafka DTO.
- Explain asynchronous Kafka behaviour.
- Explain Gemini tool calling.
- Explain human-in-the-loop design.
- Explain why incidents are not persisted.
- Prepare resume bullets.
- Prepare common interview questions.
- Prepare a short live demo script.

This phase may update documentation but should not expand the application scope.

---

## 19. Working rules

1. We follow the locked sequence.
2. We do not skip checkpoints.
3. We do not add a library because an AI coding tool suggested it.
4. We do not add a pattern before a real requirement exists.
5. We do not start the frontend before the backend flow is working.
6. We do not start Gemini before analytics are correct.
7. We do not use Kafka before the plain generator is understood.
8. We push to GitHub after every stable phase.
9. Every commit should leave the project in a working state.
10. Errors are understood before being patched.
11. Important code is explained before moving on.
12. Scope changes require explicit approval and an update to this document.
13. Speed comes from avoiding rework, not from skipping understanding.

---

## 20. Definition of done

ApiPulse v1 is complete when:

- Docker starts PostgreSQL and Kafka.
- Spring Boot starts locally.
- Angular starts locally.
- Traffic simulation publishes events.
- Kafka consumer persists them.
- Dashboard displays service-level metrics.
- Gemini answers using real analytics.
- Java proposes an incident deterministically.
- User can approve or reject it.
- Decision is displayed in chat.
- No incident is stored or processed further.
- README explains setup and demo.
- The project is pushed to GitHub phase by phase.
- The developer can explain the full application without relying on generated descriptions.

---

## 21. Final one-line explanation

> ApiPulse is an AI-assisted API observability demo that simulates sale traffic, streams events through Kafka, stores them in PostgreSQL, calculates service-level health metrics, lets Gemini answer questions through read-only tool calling, and keeps incident approval under explicit human control.
