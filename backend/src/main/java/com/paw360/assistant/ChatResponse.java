package com.paw360.assistant;

import java.util.List;

/** The chat, oldest message first, and how many questions the user has left today. */
public record ChatResponse(List<Message> messages, int questionsLeft) {

    public record Message(Long id, boolean fromUser, String text, boolean urgent, boolean hasPhoto) {

        static Message from(AssistantMessage m) {
            return new Message(m.getId(), m.isFromUser(), m.getText(), m.isUrgent(), m.isHasPhoto());
        }
    }
}
