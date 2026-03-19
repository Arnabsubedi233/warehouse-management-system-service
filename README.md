# Warehouse Management System Service

This Spring Boot repository contains the backend domain model and REST API for the warehouse management system.

## Current Design Choices

- layered architecture to separate web, application, domain, and infrastructure concerns
- repository interfaces to support dependency inversion
- in-memory repository implementations for the first iteration
- domain objects with behaviour methods instead of an anemic model

## Current API

- `GET /api/dashboard/summary` - returns a seeded summary of suppliers, stock alerts, orders, and finance totals

## Next Backend Steps

1. Implement supplier CRUD endpoints and DTOs.
2. Implement inventory workflows and stock adjustment endpoints.
3. Implement order processing with inventory allocation.
4. Add financial summary endpoints and reporting use cases.
5. Replace in-memory repositories with persistent storage if needed.
