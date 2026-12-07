package ma.enset.exam.beneficiary.api;

public class BeneficiaryNotFoundException extends RuntimeException {

    public BeneficiaryNotFoundException(String id) {
        super("Bénéficiaire introuvable : " + id);
    }
}
