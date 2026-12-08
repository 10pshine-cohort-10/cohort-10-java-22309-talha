-- Contact Management System schema.
-- Create the contact_management database before applying this file.

CREATE TABLE dbo.users (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    first_name NVARCHAR(80) NOT NULL,
    last_name NVARCHAR(80) NOT NULL,
    email NVARCHAR(255) NULL,
    phone NVARCHAR(30) NULL,
    password_hash NVARCHAR(255) NOT NULL,
    created_at DATETIME2 NOT NULL CONSTRAINT df_users_created_at DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 NOT NULL CONSTRAINT df_users_updated_at DEFAULT SYSUTCDATETIME(),
    CONSTRAINT ck_users_email_or_phone CHECK (email IS NOT NULL OR phone IS NOT NULL)
);

-- Filtered unique indexes allow multiple users to register with only a phone or only an email.
CREATE UNIQUE INDEX ux_users_email_not_null ON dbo.users(email) WHERE email IS NOT NULL;
CREATE UNIQUE INDEX ux_users_phone_not_null ON dbo.users(phone) WHERE phone IS NOT NULL;

CREATE TABLE dbo.contacts (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    first_name NVARCHAR(80) NOT NULL,
    last_name NVARCHAR(80) NOT NULL,
    title NVARCHAR(120) NULL,
    created_at DATETIME2 NOT NULL CONSTRAINT df_contacts_created_at DEFAULT SYSUTCDATETIME(),
    updated_at DATETIME2 NOT NULL CONSTRAINT df_contacts_updated_at DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_contacts_users FOREIGN KEY (user_id)
        REFERENCES dbo.users(id) ON DELETE CASCADE
);
CREATE INDEX ix_contacts_user_name ON dbo.contacts(user_id, first_name, last_name);

CREATE TABLE dbo.contact_emails (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    contact_id BIGINT NOT NULL,
    email NVARCHAR(255) NOT NULL,
    label NVARCHAR(30) NOT NULL,
    CONSTRAINT fk_contact_emails_contacts FOREIGN KEY (contact_id)
        REFERENCES dbo.contacts(id) ON DELETE CASCADE
);
CREATE INDEX ix_contact_emails_contact_id ON dbo.contact_emails(contact_id);

CREATE TABLE dbo.contact_phones (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    contact_id BIGINT NOT NULL,
    phone NVARCHAR(30) NOT NULL,
    label NVARCHAR(30) NOT NULL,
    CONSTRAINT fk_contact_phones_contacts FOREIGN KEY (contact_id)
        REFERENCES dbo.contacts(id) ON DELETE CASCADE
);
CREATE INDEX ix_contact_phones_contact_id ON dbo.contact_phones(contact_id);
