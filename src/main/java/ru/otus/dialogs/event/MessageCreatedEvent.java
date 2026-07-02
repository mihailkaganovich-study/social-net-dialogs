package ru.otus.dialogs.event;

import java.time.Instant;
import java.util.UUID;

public class MessageCreatedEvent {
    private UUID dialogId;
    private UUID messageId;
    private UUID fromUserId;
    private UUID toUserId;
    private Instant createdAt;

    public MessageCreatedEvent() {
    }

    public MessageCreatedEvent(UUID dialogId, UUID messageId, UUID fromUserId, UUID toUserId, Instant createdAt) {
        this.dialogId = dialogId;
        this.messageId = messageId;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.createdAt = createdAt;
    }

    public UUID getDialogId() {
        return dialogId;
    }

    public void setDialogId(UUID dialogId) {
        this.dialogId = dialogId;
    }

    public UUID getMessageId() {
        return messageId;
    }

    public void setMessageId(UUID messageId) {
        this.messageId = messageId;
    }

    public UUID getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(UUID fromUserId) {
        this.fromUserId = fromUserId;
    }

    public UUID getToUserId() {
        return toUserId;
    }

    public void setToUserId(UUID toUserId) {
        this.toUserId = toUserId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
