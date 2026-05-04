--changeset dio:init
CREATE TABLE chat_states (
    chat_id BIGINT PRIMARY KEY,
    data JSONB NOT NULL
);
