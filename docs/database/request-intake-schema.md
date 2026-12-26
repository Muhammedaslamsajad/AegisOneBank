# Request Intake Service – Planned Database Schema

The `request-intake-service` owns a dedicated PostgreSQL database isolated from all business-domain databases.

> **Note:** This document defines the planned data model only. SQL scripts, JPA entities, and repositories are not yet implemented.

## Planned Tables

### 1. `request_records`

Stores accepted request metadata, payload, idempotency key, and current processing status.

| Column | Description |
| :--- | :--- |
| `id` | Primary key |
| `request_id` | Unique generated request identifier |
| `idempotency_key` | Client-supplied idempotency key for deduplication |
| `event_type` | Business mutation event type |
| `source_service` | Originating/forwarding service identifier |
| `target_service` | Target downstream business microservice |
| `request_payload` | Raw or serialized incoming request payload |
| `status` | Current request lifecycle status |
| `retry_count` | Number of dispatch/processing retries |
| `created_at` | Record creation timestamp |
| `updated_at` | Last update timestamp |

### 2. `request_validation_errors`

Stores validation failures recorded during request intake verification.

| Column | Description |
| :--- | :--- |
| `id` | Primary key |
| `request_id` | Reference to the intake request identifier |
| `validation_code` | Standardized validation error code |
| `validation_message` | Human-readable validation error details |
| `created_at` | Error record timestamp |

### 3. `request_status_history`

Maintains an immutable audit trail of request status transitions.

| Column | Description |
| :--- | :--- |
| `id` | Primary key |
| `request_id` | Reference to the intake request identifier |
| `previous_status` | Prior lifecycle status |
| `current_status` | New lifecycle status |
| `remarks` | Transition context or failure remarks |
| `created_at` | Transition timestamp |
