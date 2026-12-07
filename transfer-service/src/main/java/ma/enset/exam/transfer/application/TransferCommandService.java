package ma.enset.exam.transfer.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import ma.enset.exam.transfer.api.TransferResponse;
import ma.enset.exam.transfer.domain.CreateTransferCommand;
import ma.enset.exam.transfer.domain.TransferStatus;
import ma.enset.exam.transfer.domain.TransferType;
import ma.enset.exam.transfer.domain.UpdateTransferStatusCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class TransferCommandService {

    private static final BigDecimal SIMULATED_ACCOUNT_BALANCE = new BigDecimal("10000.00");

    private final CommandGateway commandGateway;

    public TransferCommandService(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public TransferResponse create(CreateTransferRequest request) {
        if (!hasSufficientBalance(request.sourceRib(), request.amount())) {
            throw new IllegalArgumentException("Le solde du compte source est insuffisant.");
        }

        String id = UUID.randomUUID().toString();
        Instant date = Instant.now();
        commandGateway.sendAndWait(new CreateTransferCommand(
                id,
                request.beneficiaryId(),
                request.sourceRib(),
                request.amount(),
                request.description(),
                date,
                request.type()));
        return new TransferResponse(
                id,
                request.beneficiaryId(),
                request.sourceRib(),
                request.amount(),
                request.description(),
                date,
                request.type(),
                TransferStatus.PENDING);
    }

    public void updateStatus(String id, TransferStatus status) {
        commandGateway.sendAndWait(new UpdateTransferStatusCommand(id, status));
    }

    private boolean hasSufficientBalance(String sourceRib, BigDecimal amount) {
        return sourceRib != null
                && sourceRib.matches("\\d{24}")
                && amount != null
                && amount.compareTo(SIMULATED_ACCOUNT_BALANCE) <= 0;
    }
}
