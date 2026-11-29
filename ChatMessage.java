package org.fridayhospital.model;

import java.time.LocalDateTime;

public record ChatMessage(String speaker, String text, LocalDateTime time) {
    public ChatMessage(String speaker, String text) { this(speaker, text, LocalDateTime.now()); }
}
