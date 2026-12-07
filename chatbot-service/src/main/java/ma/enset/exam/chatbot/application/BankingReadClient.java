package ma.enset.exam.chatbot.application;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BankingReadClient {

    private final RestClient beneficiariesClient;
    private final RestClient transfersClient;

    public BankingReadClient(
            RestClient.Builder builder,
            @Value("${banking.services.beneficiaries-url}") String beneficiariesUrl,
            @Value("${banking.services.transfers-url}") String transfersUrl) {
        this.beneficiariesClient = builder.clone().baseUrl(beneficiariesUrl).build();
        this.transfersClient = builder.clone().baseUrl(transfersUrl).build();
    }

    public List<Map<String, Object>> listBeneficiaries() {
        return beneficiariesClient.get()
                .uri("/api/beneficiaries")
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> listTransfers() {
        return transfersClient.get()
                .uri("/api/transfers")
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<>() {});
    }

    public Map<String, Object> getTransfer(String id) {
        return transfersClient.get()
                .uri("/api/transfers/{id}", id)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<>() {});
    }
}
