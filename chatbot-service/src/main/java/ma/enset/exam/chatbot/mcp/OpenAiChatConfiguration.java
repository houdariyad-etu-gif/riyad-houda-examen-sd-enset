package ma.enset.exam.chatbot.mcp;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAiChatConfiguration {

    @Bean
    @ConditionalOnExpression("'${OPENAI_API_KEY:}'.length() > 0")
    ChatClient bankingChatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
