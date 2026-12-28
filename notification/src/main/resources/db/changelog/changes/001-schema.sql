CREATE TABLE notifications (
    id           UUID         PRIMARY KEY,
    recipient_id UUID         NOT NULL,
    type         VARCHAR(50)  NOT NULL,
    message      VARCHAR(1000) NOT NULL,
    status       VARCHAR(50)  NOT NULL DEFAULT 'UNREAD',
    created_at   TIMESTAMP    NOT NULL
);