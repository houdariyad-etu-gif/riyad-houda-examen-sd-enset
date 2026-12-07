package ma.enset.exam.chatbot.api;

import jakarta.validation.Valid;
import ma.enset.exam.chatbot.application.BankingAssistant;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final BankingAssistant assistant;

    public ChatController(BankingAssistant assistant) {
        this.assistant = assistant;
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return new ChatResponse(assistant.answer(request.message()));
    }
}
