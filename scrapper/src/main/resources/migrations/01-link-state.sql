--changeset dio:link-state
ALTER TABLE links ADD COLUMN state JSONB DEFAULT NULL;
