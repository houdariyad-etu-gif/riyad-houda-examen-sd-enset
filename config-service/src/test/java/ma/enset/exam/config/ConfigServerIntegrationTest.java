package ma.enset.exam.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConfigServerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void servesBeneficiaryServiceConfiguration() {
        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity("/beneficiary-service/default", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().at("/propertySources/0/source/spring.application.name").asText())
                .isEqualTo("beneficiary-service");
        assertThat(response.getBody().at("/propertySources/0/source/server.port").asInt())
                .isEqualTo(8081);
    }
}
