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

Persistence foundation now includes User, Contact, ContactEmail, and ContactPhone entities, repository queries for account lookup and user-scoped paginated contact search, and H2 repository tests for search and ownership isolation. SQL Server uses filtered unique indexes so multiple email-only or phone-only accounts are supported.\n\nThe API DTO layer now defines validated registration, login, and password-change requests; user profile and authentication responses; contact requests with nested validation for up to 20 labeled email addresses and phone numbers; contact response models; and a reusable paginated response model.

The backend now has a global REST exception handler with consistent error responses, field-validation details, safe unexpected-error messages, and database-conflict handling. ContactService and ContactController implement create, detail, paginated/search listing, update, and delete REST operations. All contact lookups are scoped by the authenticated account's user ID; page sizes are capped at 100.\n\n## Phase 3 — Authentication
- [x] Registration and login services
- [x] BCrypt password hashing
- [x] JWT generation and validation
- [x] Protect user and contact endpoints
- [x] Change-password API (client logout remains pending)

Authentication now includes registration and login using email or phone, BCrypt password hashing, signed JWT access tokens, stateless security, protected profile/password endpoints, and password-change validation. Configure `JWT_SECRET` as a Base64-encoded random secret containing at least 32 bytes. Automated AuthService tests cover password changes; tests have been authored but not executed.\n\n## Phase 4 — Contact API
- [x] Contact create, read, update, and delete
- [x] Multiple labeled email addresses and phone numbers
- [x] First-name and last-name search
- [x] Server-side pagination
- [x] Enforce ownership for every operation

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
