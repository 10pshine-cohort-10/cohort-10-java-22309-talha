# Development Plan

## Phase 1 — Foundation
- [x] Create backend and frontend structure
- [x] Configure Maven and Spring Boot dependencies
- [x] Add React/Vite entry point
- [x] Add SQL Server relational schema
- [x] Document architecture and local setup

## Phase 2 — Backend Persistence
- [ ] Add JPA entities and relationship mappings
- [ ] Add repositories
- [ ] Add DTOs and validation
- [ ] Verify SQL Server connectivity and schema validation

## Phase 3 — Authentication
- [ ] Registration and login services
- [ ] BCrypt password hashing
- [ ] JWT generation and validation
- [ ] Protect user and contact endpoints
- [ ] Change-password API and client logout flow

## Phase 4 — Contact API
- [ ] Contact create, read, update, and delete
- [ ] Multiple labeled email addresses and phone numbers
- [ ] First-name and last-name search
- [ ] Server-side pagination
- [ ] Enforce ownership for every operation

## Phase 5 — React Application
- [ ] Login and registration screens
- [ ] Protected routes and authentication context
- [ ] Contact list, search, and pagination
- [ ] Create, update, delete, and details dialogs
- [ ] User profile and change-password dialog

## Phase 6 — Quality
- [ ] JUnit and Mockito tests
- [ ] Repository integration tests
- [ ] SonarQube analysis
- [ ] Review logging and exception responses
- [ ] Complete README and usage guide

## Phase 7 — Optional
- [ ] CSV import/export with validation and error reporting

Deliver each phase in a separate commit and review it before proceeding.
