package ma.enset.exam.chatbot.api;

import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import ma.enset.exam.chatbot.application.BankingReadClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "OPENAI_API_KEY=",
        "spring.ai.openai.api-key=test-key"
})
@AutoConfigureMockMvc
class ChatAssistantIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ToolCallbackProvider bankingTools;

    @MockBean
    private BankingReadClient readClient;

    @Test
    void registersThreeReadOnlyMcpTools() {
        org.assertj.core.api.Assertions.assertThat(bankingTools.getToolCallbacks()).hasSize(3);
    }

    @Test
    void answersQuestionsAboutBeneficiaries() throws Exception {
        when(readClient.listBeneficiaries())
                .thenReturn(List.of(Map.of("nom", "Alami", "prenom", "Sara")));

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Montre mes bénéficiaires"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer", containsString("Alami")))
                .andExpect(jsonPath("$.answer", containsString("Sara")));
    }

    @Test
    void answersQuestionsAboutTransfers() throws Exception {
        when(readClient.listTransfers())
                .thenReturn(List.of(Map.of("status", "PENDING")));

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Quel est le statut de mes virements ?"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Voici vos virements : [{status=PENDING}]"));
    }
}
