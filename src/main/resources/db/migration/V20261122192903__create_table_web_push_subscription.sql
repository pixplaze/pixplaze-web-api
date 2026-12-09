CREATE TABLE web_push_subscription (
    id UUID PRIMARY KEY,
    profile_id BIGINT NOT NULL REFERENCES profile(id) ON DELETE CASCADE,
    device_id UUID NOT NULL,

    endpoint VARCHAR(2048) NOT NULL,
    p256dh VARCHAR(128) NOT NULL,
    auth VARCHAR(64) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_web_push_subscription_device
        UNIQUE (profile_id, device_id),

    CONSTRAINT uq_web_push_subscription_endpoint
        UNIQUE (endpoint)
);

CREATE INDEX idx_web_push_subscription_profile ON web_push_subscription(profile_id);