package ma.enset.exam.chatbot.application;

import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class BankingAssistant {

    private final BankingReadClient readClient;

    public BankingAssistant(BankingReadClient readClient) {
        this.readClient = readClient;
    }

    public String answer(String message) {
        String normalized = message.toLowerCase(Locale.ROOT);
        if (normalized.contains("beneficiaire") || normalized.contains("bénéficiaire")) {
            return "Voici vos bénéficiaires : " + readClient.listBeneficiaries();
        }
        if (normalized.contains("virement")) {
            return "Voici vos virements : " + readClient.listTransfers();
        }
        return "Je peux consulter vos bénéficiaires ou vos virements. Que souhaitez-vous savoir ?";
    }
}
