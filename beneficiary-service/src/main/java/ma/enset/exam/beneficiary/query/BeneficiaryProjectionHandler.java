package ma.enset.exam.beneficiary.query;

import ma.enset.exam.beneficiary.domain.BeneficiaryCreatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryProjectionHandler {

    private final BeneficiaryProjectionRepository repository;

    public BeneficiaryProjectionHandler(BeneficiaryProjectionRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new BeneficiaryProjection(
                event.getId(),
                event.getNom(),
                event.getPrenom(),
                event.getRib(),
                event.getTypePersonne()));
    }
}
