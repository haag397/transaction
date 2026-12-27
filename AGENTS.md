# Working on the transaction service

This repository contains a Java 21 Spring MVC application. Read the current working tree and `git status --short` before editing. Keep unrelated changes intact. Use the root [README](README.md) for local setup and mock payloads.

## Find the relevant code

Paths below are relative to `src/main/java/org/example/transaction/`.

| Task | Start here |
| --- | --- |
| HTTP paths, validation and response fields | `api/write/controller/TransactionController.java` and `api/write/dto/` |
| Command construction, subscription and timeout | `application/service/TransactionService.java` |
| Aggregate lifecycle and completion guard | `domain/aggregate/BatchDepositTransferAggregate.java` and `domain/event/` |
| Outbound transfer, inquiry and outcome commands | `integration/event/handler/BatchDepositTransferEventHandler.java` |
| Core URL, DTOs and exception translation | `integration/client/core/CoreClient.java` and `integration/client/core/service/CoreServiceImpl.java` |
| Stored status and Jalali date conversion | `query/projection/TransactionProjection.java` and `query/model/Transaction.java` |
| Transaction ID format | `utills/TransactionIdGenerator.java` |

## Change and verify

- Follow each changed request field through the command, event, outbound DTO and projection. Verify the actual JSON captured by the simulator.
- Keep the subscription open before dispatch and close it on completion, timeout or cancellation. Check both the emitted response and the stored row.
- Keep external calls out of event sourcing handlers. Review event serialization and replay compatibility before renaming persisted event types or changing fields.
- For timeout changes, trace Feign exception translation before the handler's catch blocks. Verify inquiry calls and count transfer submissions. Never retry a transfer just because the response was lost.
- Use only a local simulator and disposable PostgreSQL database. Never send real account data, credentials or internal network addresses to the repository or logs.
- Run `mvn clean test` with the local database available. The existing context test covers startup only. For transfer changes, exercise POST and GET with the simulator, including success, a rejected amount, missing description, duplicate submission and HTTP 408. Record the HTTP status, body code, persisted status and number of outbound calls.
- Check `git diff --check` and review new files. Update the README when setup, supported fields, observable behavior or test instructions change.
