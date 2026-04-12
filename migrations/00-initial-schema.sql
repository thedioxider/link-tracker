--changeset dio:init-scrapper
CREATE TABLE chats (
    chat_id BIGINT PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE links (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    url TEXT NOT NULL UNIQUE,
    last_checked_at TIMESTAMPTZ DEFAULT NULL
);

CREATE TABLE subscriptions (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    chat_id BIGINT NOT NULL REFERENCES chats(chat_id) ON DELETE CASCADE,
    link_id BIGINT NOT NULL REFERENCES links(id) ON DELETE CASCADE,
    UNIQUE (chat_id, link_id)
);
CREATE INDEX idx_subscriptions_link_id ON subscriptions(link_id) INCLUDE (chat_id);

CREATE TABLE subscription_tags (
    subscription_id BIGINT NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    PRIMARY KEY (subscription_id, name)
);

CREATE TABLE subscription_filters (
    subscription_id BIGINT NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    PRIMARY KEY (subscription_id, name)
);


--changeset dio:init-bot
CREATE TABLE chat_states (
    chat_id BIGINT PRIMARY KEY REFERENCES chats(chat_id) ON DELETE CASCADE,
    data JSONB NOT NULL
);
