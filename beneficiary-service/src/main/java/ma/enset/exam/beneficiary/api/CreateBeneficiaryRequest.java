package ma.enset.exam.beneficiary.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.enset.exam.beneficiary.domain.PersonType;

public record CreateBeneficiaryRequest(
        @NotBlank String nom,
        String prenom,
        @NotBlank String rib,
        @NotNull PersonType typePersonne) {
}
