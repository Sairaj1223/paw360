CREATE TABLE vaccinations (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pet_id        BIGINT       NOT NULL REFERENCES pets (id) ON DELETE CASCADE,
    vaccine_name  VARCHAR(100) NOT NULL CHECK (btrim(vaccine_name) <> ''),
    given_on      DATE,
    next_due_on   DATE,
    notes         VARCHAR(500),
    created_at    TIMESTAMPTZ  NOT NULL,
    updated_at    TIMESTAMPTZ  NOT NULL,
    -- A record needs at least one date, and the next dose comes after the last one.
    CHECK (given_on IS NOT NULL OR next_due_on IS NOT NULL),
    CHECK (next_due_on > given_on)
);

CREATE INDEX vaccinations_pet_id_idx ON vaccinations (pet_id);
