CREATE TABLE pets (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name           VARCHAR(80)  NOT NULL CHECK (btrim(name) <> ''),
    species        VARCHAR(20)  NOT NULL CHECK (species IN ('DOG', 'CAT', 'BIRD', 'RABBIT', 'FISH', 'OTHER')),
    breed          VARCHAR(80),
    gender         VARCHAR(10)  NOT NULL CHECK (gender IN ('MALE', 'FEMALE', 'UNKNOWN')),
    date_of_birth  DATE,
    weight_kg      NUMERIC(5, 2) CHECK (weight_kg > 0),
    notes          VARCHAR(1000),
    created_at     TIMESTAMPTZ  NOT NULL,
    updated_at     TIMESTAMPTZ  NOT NULL
);
