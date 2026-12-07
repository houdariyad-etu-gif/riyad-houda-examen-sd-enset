package ma.enset.exam.chatbot.api;

import java.time.Instant;

public record ApiError(Instant timestamp, String message) {
}
