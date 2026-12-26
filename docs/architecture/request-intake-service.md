# Request Intake Service – Architecture & Lifecycle

`request-intake-service` is the centralized Request Intake, Validation, and Tracking Layer positioned between `api-gateway` and the three business microservices (`core-banking-service`, `credit-card-service`, and `insurance-service`).

## Responsibilities

- Receive eligible incoming business mutation requests forwarded by `api-gateway`.
- Validate mandatory request fields, request structure, data formats, and required headers.
- Check idempotency keys to prevent duplicate request intake.
- Generate and maintain unique request IDs.
- Persist accepted request metadata and payload to its dedicated PostgreSQL database.
- Track request processing status and support failure auditing.
- Prepare verified requests for downstream processing.

## Scope Boundary

`request-intake-service` **must not** perform business-domain validation (such as checking account balance, card status, insurance coverage, or premium calculations). Those remain the responsibility of the respective business microservices.

## Request Lifecycle Statuses

| Status | Meaning |
| :--- | :--- |
| `RECEIVED` | Request received by the intake layer and awaiting initial validation. |
| `VERIFICATION_FAILED` | Initial structural, header, format, or idempotency validation failed. |
| `VERIFIED` | Initial request validation succeeded and the request is persisted for dispatch. |
| `DISPATCHED` | Verified request has been handed off for downstream processing. |
| `PROCESSING` | Downstream business microservice has picked up the request for execution. |
| `COMPLETED` | Downstream business operation succeeded. |
| `FAILED` | Downstream processing failed permanently or exhausted retries. |
| `RETRY_PENDING` | Processing failed transiently and is queued for retry. |
