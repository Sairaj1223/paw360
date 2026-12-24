CREATE TABLE medical_records (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pet_id        BIGINT       NOT NULL REFERENCES pets (id) ON DELETE CASCADE,
    title         VARCHAR(100) NOT NULL CHECK (btrim(title) <> ''),
    type          VARCHAR(20)  NOT NULL
                  CHECK (type IN ('PRESCRIPTION', 'TEST_REPORT', 'VACCINE_CARD', 'INVOICE', 'OTHER')),
    record_date   DATE         NOT NULL,
    file_name     VARCHAR(200) NOT NULL,
    content_type  VARCHAR(50)  NOT NULL,
    size_bytes    BIGINT       NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL
);

CREATE INDEX medical_records_pet_id_idx ON medical_records (pet_id);

-- The file itself is in its own table, so showing the list does not load every file.
-- Deleting a record, a pet or a user also deletes the file.
CREATE TABLE medical_record_files (
    record_id  BIGINT PRIMARY KEY REFERENCES medical_records (id) ON DELETE CASCADE,
    content    BYTEA NOT NULL
);
