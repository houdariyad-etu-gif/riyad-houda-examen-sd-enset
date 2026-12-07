package ma.enset.exam.transfer.api;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import ma.enset.exam.transfer.application.CreateTransferRequest;
import ma.enset.exam.transfer.application.TransferCommandService;
import ma.enset.exam.transfer.application.UpdateTransferStatusRequest;
import ma.enset.exam.transfer.query.TransferProjection;
import ma.enset.exam.transfer.query.TransferProjectionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferCommandService commandService;
    private final TransferProjectionRepository projectionRepository;

    public TransferController(
            TransferCommandService commandService,
            TransferProjectionRepository projectionRepository) {
        this.commandService = commandService;
        this.projectionRepository = projectionRepository;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> create(@Valid @RequestBody CreateTransferRequest request) {
        TransferResponse transfer = commandService.create(request);
        return ResponseEntity.created(URI.create("/api/transfers/" + transfer.id())).body(transfer);
    }

    @GetMapping
    public List<TransferProjection> findAll() {
        return projectionRepository.findAll();
    }

    @GetMapping("/{id}")
    public TransferProjection findById(@PathVariable String id) {
        return projectionRepository.findById(id)
                .orElseThrow(() -> new TransferNotFoundException(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TransferProjection> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateTransferStatusRequest request) {
        commandService.updateStatus(id, request.status());
        return ResponseEntity.accepted().build();
    }
}
