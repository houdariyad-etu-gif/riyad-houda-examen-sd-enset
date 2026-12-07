package ma.enset.exam.transfer.domain;

import java.math.BigDecimal;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class TransferAggregate {

    private static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("100");

    @AggregateIdentifier
    private String id;
    private TransferStatus status;

    protected TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.id() == null || command.id().isBlank()
                || command.beneficiaryId() == null || command.beneficiaryId().isBlank()
                || command.sourceRib() == null || command.sourceRib().isBlank()
                || command.amount() == null || command.amount().compareTo(MINIMUM_AMOUNT) <= 0
                || command.date() == null || command.type() == null) {
            throw new IllegalArgumentException("Les données du virement sont invalides; le montant doit dépasser 100 DH.");
        }

        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.id(),
                command.beneficiaryId(),
                command.sourceRib(),
                command.amount().toPlainString(),
                command.description(),
                command.date().toString(),
                command.type(),
                TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        if (!isTransitionAllowed(status, command.status())) {
            throw new IllegalStateException(
                    "Transition de statut interdite : " + status + " vers " + command.status());
        }
        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(id, command.status()));
    }

    private boolean isTransitionAllowed(TransferStatus current, TransferStatus next) {
        return current == TransferStatus.PENDING
                && (next == TransferStatus.EXECUTED
                || next == TransferStatus.REJECTED
                || next == TransferStatus.CANCELED);
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        id = event.getId();
        status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        status = event.getStatus();
    }
}
