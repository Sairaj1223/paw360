-- Users must turn emails on themselves.
ALTER TABLE users
    ADD COLUMN email_reminders BOOLEAN NOT NULL DEFAULT FALSE;

-- Remembers which emails were sent, so nobody gets the same reminder twice.
-- If the due date changes, due_on no longer matches and a new reminder is sent.
CREATE TABLE vaccination_reminders (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vaccination_id  BIGINT      NOT NULL REFERENCES vaccinations (id) ON DELETE CASCADE,
    due_on          DATE        NOT NULL,
    overdue         BOOLEAN     NOT NULL,
    sent_at         TIMESTAMPTZ NOT NULL,
    UNIQUE (vaccination_id, due_on, overdue)
);
