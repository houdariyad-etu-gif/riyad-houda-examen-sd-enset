package ma.enset.exam.beneficiary.domain;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;

    protected BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        if (command.id() == null || command.id().isBlank()
                || command.nom() == null || command.nom().isBlank()
                || command.rib() == null || command.rib().isBlank()
                || command.typePersonne() == null) {
            throw new IllegalArgumentException("Les champs obligatoires du bénéficiaire sont manquants.");
        }
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.id(),
                command.nom(),
                command.prenom(),
                command.rib(),
                command.typePersonne()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        id = event.getId();
    }
}
