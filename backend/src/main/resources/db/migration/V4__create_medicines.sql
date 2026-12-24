CREATE TABLE medicines (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pet_id         BIGINT       NOT NULL REFERENCES pets (id) ON DELETE CASCADE,
    medicine_name  VARCHAR(100) NOT NULL,
    dose           VARCHAR(50)  NOT NULL,
    times_per_day  INTEGER      NOT NULL CHECK (times_per_day > 0),
    start_date     DATE         NOT NULL,
    end_date       DATE,
    instructions   VARCHAR(200),
    created_at     TIMESTAMPTZ  NOT NULL,
    updated_at     TIMESTAMPTZ  NOT NULL,
    CHECK (end_date >= start_date)
);