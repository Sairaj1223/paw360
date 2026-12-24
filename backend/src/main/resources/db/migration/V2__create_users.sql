CREATE TABLE users (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           VARCHAR(80)  NOT NULL CHECK (btrim(name) <> ''),
    email          VARCHAR(254) NOT NULL UNIQUE CHECK (email = lower(email)),
    password_hash  VARCHAR(100) NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL
);

-- Pets saved before login existed were only test data and have no owner.
DELETE FROM pets;

-- Every pet now belongs to one user. Deleting a user also deletes their pets.
ALTER TABLE pets
    ADD COLUMN owner_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE;

CREATE INDEX pets_owner_id_idx ON pets (owner_id);
