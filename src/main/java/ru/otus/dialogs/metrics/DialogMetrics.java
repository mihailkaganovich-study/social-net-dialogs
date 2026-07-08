package ru.otus.dialogs.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class DialogMetrics {

    private final Counter messagesSent;
    private final Counter messagesRead;
    private final Counter operationErrors;
    private final Timer sendMessageTimer;
    private final Timer getMessagesTimer;

    public DialogMetrics(MeterRegistry registry) {
        messagesSent = Counter.builder("dialogs.messages.sent.total")
                .description("Total number of messages sent")
                .tag("service", "dialogs")
                .register(registry);

        messagesRead = Counter.builder("dialogs.messages.read.total")
                .description("Total number of messages marked as read")
                .tag("service", "dialogs")
                .register(registry);

        operationErrors = Counter.builder("dialogs.operation.errors.total")
                .description("Total number of failed dialog operations")
                .tag("service", "dialogs")
                .register(registry);

        sendMessageTimer = Timer.builder("dialogs.send.duration")
                .description("Duration of send message operation")
                .tag("operation", "send")
                .tag("service", "dialogs")
                .publishPercentileHistogram()
                .register(registry);

        getMessagesTimer = Timer.builder("dialogs.list.duration")
                .description("Duration of list messages operation")
                .tag("operation", "list")
                .tag("service", "dialogs")
                .publishPercentileHistogram()
                .register(registry);
    }

    public Timer.Sample startSendTimer() {
        return Timer.start();
    }

    public Timer.Sample startListTimer() {
        return Timer.start();
    }

    public void recordSend(Timer.Sample sample) {
        sample.stop(sendMessageTimer);
        messagesSent.increment();
    }

    public void recordSendError(Timer.Sample sample) {
        sample.stop(sendMessageTimer);
        operationErrors.increment();
    }

    public void recordListFetch(Timer.Sample sample) {
        sample.stop(getMessagesTimer);
    }

    public void recordMessagesRead(int readCount) {
        if (readCount > 0) {
            messagesRead.increment(readCount);
        }
    }

    public void recordListError(Timer.Sample sample) {
        sample.stop(getMessagesTimer);
        operationErrors.increment();
    }
}
