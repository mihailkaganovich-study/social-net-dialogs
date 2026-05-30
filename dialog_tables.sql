CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS dialog_messages (
    dialog_id UUID NOT NULL,
    message_id UUID NOT NULL DEFAULT gen_random_uuid(),
    from_user_id UUID NOT NULL,
    to_user_id UUID NOT NULL,
    text TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP WITH TIME ZONE,
    PRIMARY KEY (dialog_id, message_id)
);

CREATE TABLE IF NOT EXISTS dialogs (
    dialog_id UUID NOT NULL,
    user1_id UUID NOT NULL,
    user2_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_message_at TIMESTAMP WITH TIME ZONE,
    PRIMARY KEY (dialog_id),
    CONSTRAINT unique_user_pair UNIQUE (dialog_id, user1_id, user2_id)
);

CREATE INDEX IF NOT EXISTS idx_dialogs_user1 ON dialogs(user1_id);
CREATE INDEX IF NOT EXISTS idx_dialogs_user2 ON dialogs(user2_id);
CREATE INDEX IF NOT EXISTS idx_dialogs_user_pair ON dialogs(user1_id, user2_id);

CREATE TABLE IF NOT EXISTS unread_messages_count (
    dialog_id UUID NOT NULL,
    user_id UUID NOT NULL,
    count INTEGER DEFAULT 0,
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (dialog_id, user_id)
);
