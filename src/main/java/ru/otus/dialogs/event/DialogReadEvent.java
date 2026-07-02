package ru.otus.dialogs.event;

import java.time.Instant;
import java.util.UUID;

public class DialogReadEvent {
    private UUID dialogId;
    private UUID userId;
    private UUID otherUserId;
    private int readCount;
    private Instant readAt;

    public DialogReadEvent() {
    }

    public DialogReadEvent(UUID dialogId, UUID userId, UUID otherUserId, int readCount, Instant readAt) {
        this.dialogId = dialogId;
        this.userId = userId;
        this.otherUserId = otherUserId;
        this.readCount = readCount;
        this.readAt = readAt;
    }

    public UUID getDialogId() {
        return dialogId;
    }

    public void setDialogId(UUID dialogId) {
        this.dialogId = dialogId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(UUID otherUserId) {
        this.otherUserId = otherUserId;
    }

    public int getReadCount() {
        return readCount;
    }

    public void setReadCount(int readCount) {
        this.readCount = readCount;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }
}
