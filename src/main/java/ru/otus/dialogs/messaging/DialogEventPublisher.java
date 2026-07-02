package ru.otus.dialogs.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.otus.dialogs.event.DialogReadEvent;
import ru.otus.dialogs.event.MessageCreatedEvent;

@Slf4j
@Component
public class DialogEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String messageCreatedRoutingKey;
    private final String dialogReadRoutingKey;

    public DialogEventPublisher(RabbitTemplate rabbitTemplate,
                                @Value("${dialogs.rabbitmq.exchange}") String exchange,
                                @Value("${dialogs.rabbitmq.message-created-routing-key}") String messageCreatedRoutingKey,
                                @Value("${dialogs.rabbitmq.dialog-read-routing-key}") String dialogReadRoutingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.messageCreatedRoutingKey = messageCreatedRoutingKey;
        this.dialogReadRoutingKey = dialogReadRoutingKey;
    }

    public void publishMessageCreated(MessageCreatedEvent event) {
        rabbitTemplate.convertAndSend(exchange, messageCreatedRoutingKey, event);
        log.info("Published message.created event messageId={} toUser={}",
                event.getMessageId(), event.getToUserId());
    }

    public void publishDialogRead(DialogReadEvent event) {
        rabbitTemplate.convertAndSend(exchange, dialogReadRoutingKey, event);
        log.info("Published dialog.read event dialogId={} user={} readCount={}",
                event.getDialogId(), event.getUserId(), event.getReadCount());
    }
}
