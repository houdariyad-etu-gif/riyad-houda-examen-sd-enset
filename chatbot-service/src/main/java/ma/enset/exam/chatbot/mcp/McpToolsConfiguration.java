package ma.enset.exam.chatbot.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolsConfiguration {

    @Bean
    ToolCallbackProvider bankingTools(BankingMcpTools bankingMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(bankingMcpTools)
                .build();
    }
}
