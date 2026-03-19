# Warehouse Management System Service

This repository contains the Spring Boot backend service for the Warehouse Management System. It exposes REST endpoints for warehouse operations and contains the core business logic for supplier management, inventory management, order processing, and financial reporting.

## Service Overview

The service is designed around object-oriented principles and a layered structure:

- `web` for REST controllers
- `application` for use-case and orchestration services
- `domain` for business entities, rules, and repository contracts
- `infrastructure` for in-memory repository implementations

The current implementation includes seeded in-memory data so the service can be started and exercised without an external database.

## Technology

- Java 21
- Spring Boot 3
- Maven
- JUnit 5

## Running The Service

From the repository root:

```bash
mvn spring-boot:run
```

Default address:

```text
http://localhost:8080
```

## Testing

```bash
mvn test
```

## Configuration

Application settings are defined in [`src/main/resources/application.yml`](/Users/arnabsubedi/Documents/Warehouse%20Management%20System%20for%20BNU%20Industry%20Solutions%20Ltd/backend/src/main/resources/application.yml).

Current default configuration:

- application name: `warehouse-management-backend`
- server port: `8080`

## API

Current endpoint:

- `GET /api/dashboard/summary`

Example request:

```bash
curl http://localhost:8080/api/dashboard/summary
```

This endpoint returns a seeded summary of active suppliers, tracked stock items, low-stock alerts, open orders, open order value, and current net cash position.

## Project Structure

```text
src/main/java/uk/ac/bnu/wms
|- dashboard
|- finance
|- inventory
|- orders
|- supplier
```

## Notes

- The current repository uses in-memory storage rather than a persistent database.
- Business rules are placed in domain objects where appropriate to keep the service logic decoupled from the UI.
