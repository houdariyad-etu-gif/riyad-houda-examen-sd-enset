package ma.enset.exam.transfer.query;

import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.exam.transfer.domain.TransferCreatedEvent;
import ma.enset.exam.transfer.domain.TransferStatusUpdatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class TransferProjectionHandler {

    private final TransferProjectionRepository repository;

    public TransferProjectionHandler(TransferProjectionRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        repository.save(new TransferProjection(
                event.getId(),
                event.getBeneficiaryId(),
                event.getSourceRib(),
                new BigDecimal(event.getAmount()),
                event.getDescription(),
                Instant.parse(event.getDate()),
                event.getType(),
                event.getStatus()));
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {
        repository.findById(event.getId()).ifPresent(projection -> {
            projection.setStatus(event.getStatus());
            repository.save(projection);
        });
    }
}
