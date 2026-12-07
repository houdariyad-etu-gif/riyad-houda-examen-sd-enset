package ma.enset.exam.beneficiary.application;

import java.util.UUID;
import ma.enset.exam.beneficiary.api.BeneficiaryResponse;
import ma.enset.exam.beneficiary.api.CreateBeneficiaryRequest;
import ma.enset.exam.beneficiary.domain.CreateBeneficiaryCommand;
import ma.enset.exam.beneficiary.validation.RibValidationService;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

@Service
public class BeneficiaryCommandService {

    private final CommandGateway commandGateway;
    private final RibValidationService ribValidationService;

    public BeneficiaryCommandService(
            CommandGateway commandGateway,
            RibValidationService ribValidationService) {
        this.commandGateway = commandGateway;
        this.ribValidationService = ribValidationService;
    }

    public BeneficiaryResponse create(CreateBeneficiaryRequest request) {
        ribValidationService.validate(request.rib());
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateBeneficiaryCommand(
                id,
                request.nom(),
                request.prenom(),
                request.rib(),
                request.typePersonne()));
        return new BeneficiaryResponse(
                id,
                request.nom(),
                request.prenom(),
                request.rib(),
                request.typePersonne());
    }
}
