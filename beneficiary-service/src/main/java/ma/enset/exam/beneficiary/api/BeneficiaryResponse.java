package ma.enset.exam.beneficiary.api;

import ma.enset.exam.beneficiary.domain.PersonType;

public record BeneficiaryResponse(
        String id,
        String nom,
        String prenom,
        String rib,
        PersonType typePersonne) {
}
