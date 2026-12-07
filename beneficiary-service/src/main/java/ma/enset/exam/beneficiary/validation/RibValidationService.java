package ma.enset.exam.beneficiary.validation;

import org.springframework.stereotype.Service;

@Service
public class RibValidationService {

    public void validate(String rib) {
        if (rib == null || !simulateRemoteRibValidation(rib)) {
            throw new IllegalArgumentException("Le RIB doit contenir exactement 24 chiffres.");
        }
    }

    private boolean simulateRemoteRibValidation(String rib) {
        return rib.matches("\\d{24}");
    }
}
