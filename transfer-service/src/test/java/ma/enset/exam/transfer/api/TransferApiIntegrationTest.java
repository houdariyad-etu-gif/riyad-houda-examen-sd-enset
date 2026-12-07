package ma.enset.exam.transfer.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import com.jayway.jsonpath.JsonPath;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class TransferApiIntegrationTest {

    private static final String VALID_SOURCE_RIB = "123456789012345678901234";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsTransferAndExecutesOnlyOnce() throws Exception {
        String id = createTransfer("250.00");

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                mockMvc.perform(get("/api/transfers/{id}", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.status").value("PENDING"))
                        .andExpect(jsonPath("$.amount").value(250.00)));

        mockMvc.perform(put("/api/transfers/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"EXECUTED"}
                                """))
                .andExpect(status().isAccepted());

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                mockMvc.perform(get("/api/transfers/{id}", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.status").value("EXECUTED")));

        mockMvc.perform(put("/api/transfers/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"CANCELED"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Transition de statut interdite : EXECUTED vers CANCELED"));
    }

    @Test
    void allowsCancelingPendingTransfer() throws Exception {
        String id = createTransfer("500.00");

        mockMvc.perform(put("/api/transfers/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"CANCELED"}
                                """))
                .andExpect(status().isAccepted());

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                mockMvc.perform(get("/api/transfers/{id}", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.status").value("CANCELED")));
    }

    @Test
    void allowsRejectingPendingTransfer() throws Exception {
        String id = createTransfer("750.00");

        mockMvc.perform(put("/api/transfers/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"REJECTED"}
                                """))
                .andExpect(status().isAccepted());

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                mockMvc.perform(get("/api/transfers/{id}", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.status").value("REJECTED")));
    }

    @Test
    void rejectsAmountOf100DhOrLess() throws Exception {
        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody("100.00", VALID_SOURCE_RIB)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsTransferWhenSimulatedBalanceIsInsufficient() throws Exception {
        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody("10000.01", VALID_SOURCE_RIB)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le solde du compte source est insuffisant."));
    }

    @Test
    void rejectsInvalidSourceRib() throws Exception {
        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody("250.00", "1234")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le solde du compte source est insuffisant."));
    }

    private String createTransfer(String amount) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody(amount, VALID_SOURCE_RIB)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        String id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        assertThat(id).isNotBlank();
        return id;
    }

    private String requestBody(String amount, String sourceRib) {
        return """
                {
                  "beneficiaryId": "beneficiary-123",
                  "sourceRib": "%s",
                  "amount": %s,
                  "description": "Loyer",
                  "type": "NORMAL"
                }
                """.formatted(sourceRib, amount);
    }
}
