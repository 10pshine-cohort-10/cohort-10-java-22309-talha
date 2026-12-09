# Database Design

## Tables

| Table | Purpose |
|---|---|
| users | Login identity and user profile |
| contacts | Contact owned by a user |
| contact_emails | Labeled email addresses per contact |
| contact_phones | Labeled phone numbers per contact |

## Relationships
- One user owns many contacts.
- One contact has many email addresses.
- One contact has many phone numbers.

## Design Decisions
Email addresses and phone numbers are separate child tables because each contact may have multiple values with labels such as Work, Personal, or Home.

The users table allows either email or phone as the registration identifier and requires at least one. Supplied email and phone values are unique. The password column stores a one-way hash, never a raw password.

The application must scope all contact operations to the authenticated user's ID.

See `database/schema.sql` for the SQL Server DDL.
