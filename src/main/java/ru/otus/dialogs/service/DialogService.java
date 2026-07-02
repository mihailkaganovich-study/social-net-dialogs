package ru.otus.dialogs.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import ru.otus.dialogs.event.DialogReadEvent;
import ru.otus.dialogs.event.MessageCreatedEvent;
import ru.otus.dialogs.messaging.DialogEventPublisher;
import ru.otus.dialogs.model.DialogMessage;
import ru.otus.dialogs.repository.DialogRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DialogService {

    private final DialogRepository dialogRepository;
    private final DialogEventPublisher dialogEventPublisher;

    public DialogService(DialogRepository dialogRepository,
                         DialogEventPublisher dialogEventPublisher) {
        this.dialogRepository = dialogRepository;
        this.dialogEventPublisher = dialogEventPublisher;
    }

    @Transactional
    public DialogMessage sendMessage(UUID fromUserId, UUID toUserId, String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Message text cannot be empty");
        }
        if (text.length() > 10000) {
            throw new IllegalArgumentException("Message text too long");
        }

        DialogMessage message = new DialogMessage(fromUserId, toUserId, text);
        DialogMessage savedMessage = dialogRepository.saveMessage(message);

        publishAfterCommit(() -> dialogEventPublisher.publishMessageCreated(new MessageCreatedEvent(
                savedMessage.getDialogId(),
                savedMessage.getMessageId(),
                savedMessage.getFromUserId(),
                savedMessage.getToUserId(),
                savedMessage.getCreatedAt()
        )));

        return savedMessage;
    }

    public List<DialogMessage> getDialogMessages(UUID currentUserId, UUID otherUserId, int limit, int offset) {
        return dialogRepository.getDialogMessages(currentUserId, otherUserId, limit, offset);
    }

    @Transactional
    public int markDialogAsRead(UUID currentUserId, UUID otherUserId) {
        UUID dialogId = DialogMessage.generateDialogId(currentUserId, otherUserId);
        int readCount = dialogRepository.markMessagesAsRead(dialogId, currentUserId);

        if (readCount > 0) {
            publishAfterCommit(() -> dialogEventPublisher.publishDialogRead(new DialogReadEvent(
                    dialogId,
                    currentUserId,
                    otherUserId,
                    readCount,
                    Instant.now()
            )));
        }

        return readCount;
    }

    private void publishAfterCommit(Runnable publisher) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publisher.run();
                }
            });
        } else {
            publisher.run();
        }
    }
}
