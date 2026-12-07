package ma.enset.exam.beneficiary.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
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
class BeneficiaryApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsBeneficiaryAndReadsItsProjection() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "Alami",
                                  "prenom": "Sara",
                                  "rib": "123456789012345678901234",
                                  "typePersonne": "PHYSICAL"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andReturn();

        String id = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                mockMvc.perform(get("/api/beneficiaries/{id}", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.nom").value("Alami"))
                        .andExpect(jsonPath("$.rib").value("123456789012345678901234"))
                        .andExpect(jsonPath("$.typePersonne").value("PHYSICAL")));
    }

    @Test
    void rejectsInvalidRib() throws Exception {
        mockMvc.perform(post("/api/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "Alami",
                                  "prenom": "Sara",
                                  "rib": "1234",
                                  "typePersonne": "PHYSICAL"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le RIB doit contenir exactement 24 chiffres."));
    }
}
