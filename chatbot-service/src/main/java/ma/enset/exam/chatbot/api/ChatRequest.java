package ma.enset.exam.chatbot.api;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(@NotBlank String message) {
}
