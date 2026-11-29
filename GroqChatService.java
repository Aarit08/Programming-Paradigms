package org.fridayhospital.service;

import org.fridayhospital.model.ChatMessage;
import java.net.URI;
import java.net.http.*;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.time.Duration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class GroqChatService {
    private static final String SYSTEM = "You are a hospital intake assistant, not a clinician. Collect a concise history by asking ONE clear follow-up question at a time: main concern, onset, location, severity, associated symptoms, relevant conditions/medicines/allergies, and contact/context as appropriate. Do not diagnose, recommend treatment or medication, or claim certainty. Be calm, neutral, and brief. If emergency warning signs are mentioned (including severe trouble breathing, chest pain, stroke signs, uncontrolled bleeding, fainting/unconsciousness, severe allergic reaction, or immediate danger), tell the user to contact local emergency services or alert hospital staff now; do not continue routine questioning. Protect privacy: do not request full national IDs or unnecessary identifying details. When enough history is collected, provide a clearly labeled 'Intake summary (not a diagnosis)' and say a clinician should review it. This software does not replace professional care.";
    private final String apiKey = setting("GROQ_API_KEY");
    private final String model = Optional.ofNullable(setting("GROQ_MODEL")).filter(s -> !s.isBlank()).orElse("openai/gpt-oss-120b");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    public boolean isConfigured() { return apiKey != null && !apiKey.isBlank(); }
    public String explainFailure(Throwable failure) {
        Throwable cause=failure;
        while(cause.getCause()!=null && cause.getCause()!=cause) cause=cause.getCause();
        String message=Objects.toString(cause.getMessage(), "").trim();
        if(message.contains("HTTP 401")) return "HTTP 401: Groq rejected the API key. Check the key in .env, then restart the app.";
        if(message.contains("HTTP 403")) return "HTTP 403: this key or account does not have access to the requested service/model.";
        if(message.contains("HTTP 404")) return "HTTP 404: the configured Groq model was not found. Check GROQ_MODEL in .env.";
        if(message.contains("HTTP 429")) return "HTTP 429: Groq rate limit or quota reached. Check your Groq account and try again later.";
        if(message.contains("HTTP 400")) return "HTTP 400: Groq rejected the request. The model may be unavailable for your account; set GROQ_MODEL=openai/gpt-oss-120b in .env and restart.";
        if(message.contains("HTTP 5")) return message + ": Groq reported a server error. Try again shortly.";
        if(cause instanceof UnknownHostException) return "DNS could not resolve api.groq.com. Check internet access or DNS settings.";
        if(cause instanceof ConnectException) return "Could not connect to api.groq.com. Check your internet connection or firewall.";
        if(cause instanceof HttpTimeoutException) return "The Groq request timed out. Check your connection and try again.";
        if(message.isBlank()) return cause.getClass().getSimpleName()+" occurred while calling Groq.";
        if(apiKey!=null&&!apiKey.isBlank()) message=message.replace(apiKey,"[redacted]");
        return cause.getClass().getSimpleName()+": "+message;
    }
    private static String setting(String name) {
        String value=System.getenv(name);
        if(value!=null&&!value.isBlank())return value;
        Path envFile=Path.of(".env");
        try {
            if(Files.isRegularFile(envFile)) for(String line:Files.readAllLines(envFile)) {
                String trimmed=line.trim(); if(trimmed.startsWith(name+"=")) return trimmed.substring(name.length()+1).trim().replaceAll("^['\"]|['\"]$","");
            }
        } catch(Exception ignored) { }
        return value;
    }
    public String reply(List<ChatMessage> history) throws Exception {
        List<String> messages = new ArrayList<>();
        messages.add("{\"role\":\"system\",\"content\":" + MiniJson.quote(SYSTEM) + "}");
        for (ChatMessage m : history) messages.add("{\"role\":\"" + (m.speaker().equals("You") ? "user" : "assistant") + "\",\"content\":" + MiniJson.quote(m.text()) + "}");
        String body = "{\"model\":" + MiniJson.quote(model) + ",\"messages\":[" + String.join(",", messages) + "],\"temperature\":0.3}";
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                .timeout(Duration.ofSeconds(45)).header("Authorization", "Bearer " + apiKey).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) throw new IllegalStateException("Groq API returned HTTP " + response.statusCode() + ". Check your API key and network connection.");
        Map<?,?> root = (Map<?,?>) MiniJson.parse(response.body());
        List<?> choices = (List<?>) root.get("choices"); Map<?,?> choice = (Map<?,?>) choices.get(0); Map<?,?> message = (Map<?,?>) choice.get("message");
        return String.valueOf(message.get("content")).trim();
    }
}
