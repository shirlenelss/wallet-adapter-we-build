# wallet-adapter-we-build

Minimal Java Spring Boot wallet adapter for local WE BUILD / WP4 interoperability tests.

This adapter exposes the WP4 harmonized REST endpoints from `WP4AdapterController`:
- `GET /vci/offer`
- `GET /vp/request`
- `POST /handle-request`
- `GET /poll?sessionId=<id>`
- `GET /logs/{sessionId}`

## What this project does in WP4

The adapter is a REST target for WP4 test execution.

Runtime flow:

`WP4 test engine -> Messaging Service -> this adapter -> real wallet (optional)`

Important:

- The WP4 **Messaging Service** is part of the ITB test harness.
- This project does **not** implement SOAP/GITB messaging.
- This project only exposes HTTP REST endpoints expected by scriptlets.

## WP4AdapterController contract (harmonized endpoints)

`WP4AdapterController` currently provides the WP4 integration paths:

- `GET /vci/offer`
  - query: `session_id`, `flow`, `tx_code_required`, `credential_type`, `credential_format`, `signature_type`
- `GET /vp/request`
  - query: `session_id`, `client_id_scheme`, `profile`, `credential_profile`, `request_uri_method`, `response_mode`, `tx_data`
- `POST /handle-request`
  - body: `deepLink`, `sessionId`, optional `pin`
- `GET /poll?sessionId=<id>`
- `GET /logs/{sessionId}`

## Replacing mock behavior with real wallet calls

`WP4AdapterController` methods are mock-backed by default so you can run ITB flow tests end-to-end before wiring your real wallet.

To switch each endpoint to your real wallet:

1. Inject `RestTemplate` or `WebClient`.
2. In each method, find `// TODO: call real wallet`.
3. Replace the mock response block with an HTTP call to `wallet.real.base-url` + your real-wallet path.
4. Map your wallet response into the WP4 response model expected by that endpoint.

## Prerequisites

- Java 17+
- Maven 3.9+

## Run locally

```bash
cd /home/dev1/project/we-build/wallet-adapter-we-build
mvn spring-boot:run
```

By default, the app runs at `http://localhost:8080`.

## Quick verification

```bash
curl -sG 'http://localhost:8080/vci/offer' \
  --data-urlencode 'session_id=test-session-01' \
  --data-urlencode 'flow=authorization_code' \
  --data-urlencode 'tx_code_required=false' \
  --data-urlencode 'credential_type=urn:eu.europa.ec.eudi:pid:1' \
  --data-urlencode 'credential_format=sd-jwt' \
  --data-urlencode 'signature_type=x509'

curl -sG 'http://localhost:8080/vp/request' \
  --data-urlencode 'session_id=test-session-02' \
  --data-urlencode 'client_id_scheme=x509' \
  --data-urlencode 'profile=dcql' \
  --data-urlencode 'credential_profile=pid' \
  --data-urlencode 'request_uri_method=post' \
  --data-urlencode 'response_mode=direct_post' \
  --data-urlencode 'tx_data=false'

curl -s -X POST http://localhost:8080/handle-request \
  -H 'Content-Type: application/json' \
  -d '{"deepLink":"openid4vci://?credential_offer_uri=https://mock.issuer/offer/123","sessionId":"test-session-03"}'

curl -sG 'http://localhost:8080/poll' \
  --data-urlencode 'sessionId=test-session-03'

curl -s http://localhost:8080/logs/test-session-03
```

## Run tests

```bash
cd /home/dev1/project/we-build/wallet-adapter-we-build
mvn test
```

## ITB domain mapping

Set these domain values in your ITB setup:

- `webuild = http://localhost:8080`
- `messagingServiceAddress = <your messaging service URL>`
- `validationResponseTimeout = 60000`

## Notes

- `messagingServiceAddress` is consumed by ITB/WP4 configuration, not by this Spring Boot app.
- Endpoint paths and payloads must match WP4 scriptlet expectations for assertions to pass.
