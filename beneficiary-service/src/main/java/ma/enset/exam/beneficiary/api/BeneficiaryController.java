package ma.enset.exam.beneficiary.api;

import java.util.List;
import ma.enset.exam.beneficiary.application.BeneficiaryCommandService;
import ma.enset.exam.beneficiary.query.BeneficiaryProjection;
import ma.enset.exam.beneficiary.query.BeneficiaryProjectionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryCommandService commandService;
    private final BeneficiaryProjectionRepository projectionRepository;

    public BeneficiaryController(
            BeneficiaryCommandService commandService,
            BeneficiaryProjectionRepository projectionRepository) {
        this.commandService = commandService;
        this.projectionRepository = projectionRepository;
    }

    @PostMapping
    public ResponseEntity<BeneficiaryResponse> create(@Valid @RequestBody CreateBeneficiaryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commandService.create(request));
    }

    @GetMapping
    public List<BeneficiaryProjection> findAll() {
        return projectionRepository.findAll();
    }

    @GetMapping("/{id}")
    public BeneficiaryProjection findById(@PathVariable String id) {
        return projectionRepository.findById(id)
                .orElseThrow(() -> new BeneficiaryNotFoundException(id));
    }
}
