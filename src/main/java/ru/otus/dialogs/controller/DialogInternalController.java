package ru.otus.dialogs.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.otus.dialogs.model.DialogMessage;
import ru.otus.dialogs.service.DialogService;
import ru.otus.dialogs.web.RequestIdContext;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/internal/dialog")
public class DialogInternalController {

    public static final String USER_ID_HEADER = "X-User-Id";

    private final DialogService dialogService;

    public DialogInternalController(DialogService dialogService) {
        this.dialogService = dialogService;
    }

    @PostMapping("/{user_id}/send")
    public ResponseEntity<?> sendMessage(
            @RequestHeader(USER_ID_HEADER) UUID currentUserId,
            @PathVariable("user_id") UUID toUserId,
            @RequestBody SendMessageRequest request) {

        log.info("requestId={} from_user={} to_user={}",
                RequestIdContext.get(), currentUserId, toUserId);
        try {
            DialogMessage message = dialogService.sendMessage(currentUserId, toUserId, request.getText());
            return ResponseEntity.ok(new SendMessageResponse(message.getMessageId()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("requestId={} failed to send message", RequestIdContext.get(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to send message"));
        }
    }

    @GetMapping("/{user_id}/list")
    public ResponseEntity<?> getDialogMessages(
            @RequestHeader(USER_ID_HEADER) UUID currentUserId,
            @PathVariable("user_id") UUID otherUserId,
            @RequestParam(value = "limit", defaultValue = "50") int limit,
            @RequestParam(value = "offset", defaultValue = "0") int offset) {

        log.info("requestId={} user={} other_user={} limit={} offset={}",
                RequestIdContext.get(), currentUserId, otherUserId, limit, offset);
        try {
            if (offset < 0 || limit < 1) {
                return ResponseEntity.badRequest().build();
            }
            List<DialogMessage> messages = dialogService.getDialogMessages(
                    currentUserId, otherUserId, limit, offset);
            dialogService.markDialogAsRead(currentUserId, otherUserId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            log.error("requestId={} failed to retrieve messages", RequestIdContext.get(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to retrieve messages"));
        }
    }

    static class SendMessageRequest {
        private String text;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }

    static class SendMessageResponse {
        private final String messageId;
        private final String status = "sent";

        public SendMessageResponse(UUID messageId) {
            this.messageId = messageId.toString();
        }

        public String getMessageId() {
            return messageId;
        }

        public String getStatus() {
            return status;
        }
    }

    static class ErrorResponse {
        private final String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() {
            return error;
        }
    }
}
