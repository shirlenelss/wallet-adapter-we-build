# wallet-we-build

Minimal Java issuer service for local WE BUILD interoperability tests.

It exposes compatibility endpoints used by current base-protocol scriptlets:
- `/offer-code-sd-jwt` (AC-01 style auth-code offer path)
- `/offer-no-code` (PA-01 style pre-authorized offer path)
- `/issueStatus`
- `/logs`

## Prerequisites

- Java 17+
- Maven 3.9+

## Run locally

```bash
cd /home/dev1/project/we-build/wallet-we-build
mvn spring-boot:run
```

By default, the app runs at `http://localhost:8080`.

## Verify quickly

```bash
curl -s -X POST http://localhost:8080/offer-code-sd-jwt \
  -H 'Content-Type: application/json' \
  -d '{"credentialType":"urn:eu.europa.ec.eudi:pid:1","sessionId":"ac-01","signatureType":"x509"}'

curl -s -X POST http://localhost:8080/offer-no-code \
  -H 'Content-Type: application/json' \
  -d '{"credentialType":"my-credential","sessionId":"pa-01"}'

curl -s -X POST http://localhost:8080/issueStatus \
  -H 'Content-Type: application/json' \
  -d '{"sessionId":"ac-01"}'

curl -s -X POST http://localhost:8080/logs \
  -H 'Content-Type: application/json' \
  -d '{"sessionId":"ac-01"}'
```

## Run tests

```bash
cd /home/dev1/project/we-build/wallet-we-build
mvn test
```

## ITB domain mapping

Set these domain values in your ITB setup:

- `webuild = http://localhost:8080`
- `messagingServiceAddress = <your messaging service URL>`
- `validationResponseTimeout = 60000`
