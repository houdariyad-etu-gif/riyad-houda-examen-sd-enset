package ma.enset.exam.chatbot.application;

import java.util.Locale;
import java.util.Optional;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class BankingAssistant {

    private final BankingReadClient readClient;
    private final Optional<ChatClient> chatClient;
    private final ToolCallbackProvider bankingTools;

    public BankingAssistant(
            BankingReadClient readClient,
            Optional<ChatClient> chatClient,
            ToolCallbackProvider bankingTools) {
        this.readClient = readClient;
        this.chatClient = chatClient;
        this.bankingTools = bankingTools;
    }

    public String answer(String message) {
        if (chatClient.isPresent()) {
            return chatClient.get().prompt()
                    .system("""
                            Tu es l'assistant d'une banque. Réponds en français, clairement et brièvement.
                            Pour les questions sur les bénéficiaires ou virements, utilise les outils disponibles
                            afin de consulter les données à jour. Tu ne peux effectuer aucune opération d'écriture.
                            Ne demande jamais et ne révèle jamais de mot de passe, clé API ou donnée de carte.
                            """)
                    .user(message)
                    .toolCallbacks(bankingTools)
                    .call()
                    .content();
        }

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
