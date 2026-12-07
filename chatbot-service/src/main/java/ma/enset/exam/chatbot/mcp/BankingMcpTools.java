package ma.enset.exam.chatbot.mcp;

import java.util.List;
import java.util.Map;
import ma.enset.exam.chatbot.application.BankingReadClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class BankingMcpTools {

    private final BankingReadClient readClient;

    public BankingMcpTools(BankingReadClient readClient) {
        this.readClient = readClient;
    }

    @Tool(description = "Liste les bénéficiaires bancaires enregistrés.")
    public List<Map<String, Object>> listBeneficiaries() {
        return readClient.listBeneficiaries();
    }

    @Tool(description = "Liste les virements et leurs statuts.")
    public List<Map<String, Object>> listTransfers() {
        return readClient.listTransfers();
    }

    @Tool(description = "Consulte un virement par son identifiant.")
    public Map<String, Object> getTransfer(
            @ToolParam(description = "Identifiant du virement") String id) {
        return readClient.getTransfer(id);
    }
}
