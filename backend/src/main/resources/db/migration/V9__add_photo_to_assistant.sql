-- Remembers that a question had a photo. The photo itself is never stored.
ALTER TABLE assistant_messages
    ADD COLUMN has_photo BOOLEAN NOT NULL DEFAULT FALSE;
