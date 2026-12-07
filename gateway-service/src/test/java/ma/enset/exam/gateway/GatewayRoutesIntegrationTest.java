package ma.enset.exam.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import reactor.core.publisher.Flux;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutesIntegrationTest {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void registersBeneficiaryTransferAndChatRoutes() {
        List<String> routeIds = Flux.from(routeLocator.getRoutes())
                .map(Route::getId)
                .collectList()
                .block();

        assertThat(routeIds).contains(
                "beneficiary-service",
                "transfer-service",
                "chatbot-service");
    }
}
