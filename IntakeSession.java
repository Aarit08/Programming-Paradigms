package org.fridayhospital.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class IntakeSession {
    private final LocalDateTime startedAt = LocalDateTime.now();
    private final List<ChatMessage> messages = new ArrayList<>();
    public void add(String speaker, String text) { messages.add(new ChatMessage(speaker, text)); }
    public List<ChatMessage> getMessages() { return List.copyOf(messages); }
    public String getStartedAt() { return startedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")); }
    public String transcript() {
        StringBuilder out = new StringBuilder();
        for (ChatMessage message : messages) out.append(message.speaker()).append(": ").append(message.text()).append("\n\n");
        return out.toString();
    }
}
