-- The chat about one pet. Deleting the pet also deletes its chat.
CREATE TABLE assistant_messages (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pet_id      BIGINT        NOT NULL REFERENCES pets (id) ON DELETE CASCADE,
    from_user   BOOLEAN       NOT NULL,
    text        VARCHAR(8000) NOT NULL,
    urgent      BOOLEAN       NOT NULL,
    created_at  TIMESTAMPTZ   NOT NULL
);

CREATE INDEX assistant_messages_pet_id_idx ON assistant_messages (pet_id);

-- How many questions each user asked per day, so costs stay under control.
CREATE TABLE assistant_usage (
    user_id    BIGINT  NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    day        DATE    NOT NULL,
    questions  INTEGER NOT NULL,
    PRIMARY KEY (user_id, day)
);
