# Transaction service

A Spring Boot prototype for transferring funds from one deposit account to another and looking up the recorded outcome. The batch endpoint currently accepts one destination. Use synthetic data and a local Core simulator only. The API has no caller authentication or duplicate-request protection.

## Run locally

Use JDK 21, Maven 3.9 and Docker Compose v2. From the repository root, start the development database and Redis, then wait for the database to report healthy.

```sh
docker compose up -d --wait
export CAMUNDA_CLIENT_ZEEBE_ENABLED=false
export SERVER_ADDRESS=localhost
mvn clean test
mvn org.springframework.boot:spring-boot-maven-plugin:3.4.5:run
```

The test loads the application context and needs PostgreSQL. It does not submit a transfer. Hibernate updates the schema on startup, so use a disposable database. Compose publishes PostgreSQL on port 5436 and Redis on 6383. Use a private development machine with no external access to those ports.

Open [Swagger UI](http://localhost:8087/swagger-ui.html) or [OpenAPI JSON](http://localhost:8087/v3/api-docs). The transfer flow uses Axon in process with Axon Server disabled. It runs without a Zeebe broker. The Camunda starter may log a missing client ID warning during startup.

## Configure a local Core simulator

[CoreClient](src/main/java/org/example/transaction/integration/client/core/CoreClient.java) uses a fixed base URL of `http://localhost:8290/api/corebanking`. Setting `ESB_ADDRESS` alone does not change it. Check what is listening on port 8290 before submitting any request.

For a successful transfer, configure these two routes under that base URL. Return HTTP 200 and `Content-Type: application/json` for both.

**GET** `/deposits/v1.0/holders/{depositNumber}` for both test accounts

```json
{"result":{"data":{"depositOwnerInfos":[{"firstName":"Test","lastName":"Owner"}]}}}
```

**POST** `/payment/v1.0/accounts/transfer`

```json
{
  "status": {"code": "200"},
  "result": {"data": {"transactionCode": "TEST1", "transactionDate": "1404/02/27 - 10:43:29"}},
  "meta": {"transactionId": "<echo the incoming transactionId>"}
}
```

Configure the simulator to copy the incoming JSON field `transactionId` into `meta.transactionId`. A literal placeholder will not work for the lookup. The projection expects a Jalali date in the format shown.

## Exercise the API

```sh
curl -i http://localhost:8087/api/v1/transactions/deposit/batch \
  -H 'Content-Type: application/json' \
  -d '{"source":"TEST-A","destination":"TEST-B","amount":1000,"description":"demo"}'
```

Use distinct synthetic account identifiers. The minimum amount is 1,000 rials. Include a description of at most 255 characters. Check the response body's `status.code` as well as the HTTP status. Copy `meta.transactionId` from the response into the next command.

```sh
curl -i 'http://localhost:8087/api/v1/transactions/REPLACE_WITH_TRANSACTION_ID'
```

The lookup reads the local projection. Expect `status` to be `SUCCESS` and `transactionCode` to be `TEST1`. Stop the application with Ctrl+C and run `docker compose down` to stop the dependencies while keeping the database volume.

## How a transfer works

1. The controller validates the request. TransactionService generates an ID, looks up both account holders and opens an Axon subscription before sending the command.
2. The aggregate emits a requested event. TransactionProjection records an INPROGRESS row. A separate event handler looks up the holders again and submits the transfer to Core.
3. The handler emits a response to the subscription and sends a follow-up command. The projection applies the outcome event. The HTTP response and the database update are separate operations.

## Known limitations

| Scenario | Current behavior |
| --- | --- |
| Amount below 1,000 | HTTP 400 before dispatch |
| Missing description | HTTP 500 because the service passes null to Map.of |
| Identical requests | Each gets a new ID and can trigger another transfer |
| Core returns HTTP 408 | The handler records UNSUCCESS without inquiry. The caller can receive HTTP 200 with body code 500 |
| Optional fields | The service forces subType to charge and drops transferBillNumber before dispatch |

An ambiguous response does not establish whether funds moved. Avoid automatic retries. Before handling real transfers, add authorization, ownership and withdrawal checks, durable deduplication and reconciliation of uncertain outcomes.
