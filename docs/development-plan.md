# Development Plan

## Phase 1 — Foundation
- [x] Create backend and frontend structure
- [x] Configure Maven and Spring Boot dependencies
- [x] Add React/Vite entry point
- [x] Add SQL Server relational schema
- [x] Document architecture and local setup

## Phase 2 — Backend Persistence
- [x] Add JPA entities and relationship mappings
- [x] Add repositories
- [x] Add DTOs and validation
- [ ] Verify SQL Server connectivity and schema validation

The persistence layer includes User, Contact, ContactEmail, and ContactPhone entities, repositories, user-scoped paginated contact search, and H2 repository tests for search and ownership isolation. SQL Server uses filtered unique indexes for nullable account email/phone fields.

The DTO layer includes validated authentication requests, profile and authentication responses, contact requests with nested validation for up to 20 labeled email addresses and phone numbers, contact response models, and a reusable paginated response.

## Phase 3 — Authentication
- [x] Registration and login services
- [x] BCrypt password hashing
- [x] JWT generation and validation
- [x] Protect user and contact endpoints
- [x] Change-password API
- [ ] Verify authentication end-to-end

Authentication supports registration and login using email or phone, BCrypt password hashing, signed JWT access tokens, stateless security, protected profile/password endpoints, and password-change validation. Configure `JWT_SECRET` as a Base64-encoded random secret containing at least 32 bytes. AuthService tests have been authored but not executed.

## Phase 4 — Contact API
- [x] Contact create, read, update, and delete
- [x] Multiple labeled email addresses and phone numbers
- [x] First-name and last-name search
- [x] Server-side pagination
- [x] Enforce ownership for every operation
- [ ] Verify API through integration tests

The REST API provides contact create, detail, paginated/search listing, update, and delete operations. All contact lookups are scoped by the authenticated account's user ID; page sizes are capped at 100.

## Phase 5 — React Application
- [x] Login and registration screens
- [x] Authentication context and JWT-aware API client
- [x] Contacts dashboard, search, and pagination
- [x] Create, update, delete, and contact details
- [x] User account menu and change-password form
- [ ] Verify frontend production build and browser workflows

The frontend is implemented with React and Vite. The token is stored in browser local storage and attached to protected API requests. The frontend API base URL can be configured using `VITE_API_BASE_URL`.

## Phase 6 — Quality
- [x] Add GitHub Actions backend-test workflow
- [x] Add GitHub Actions frontend-build workflow
- [ ] Run and fix backend tests
- [ ] Run and fix frontend production build
- [ ] SonarQube analysis
- [ ] Review logging and exception responses
- [ ] Complete end-to-end testing and usage guide

## Phase 7 — Optional
- [ ] CSV import/export with validation and error reporting

Deliver each phase in a separate commit and review it before proceeding. All current work is on `feature/contact-management-foundation`; do not merge into `main` without explicit approval.
