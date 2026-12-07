package ma.enset.exam.transfer.api;

public class TransferNotFoundException extends RuntimeException {

    public TransferNotFoundException(String id) {
        super("Virement introuvable : " + id);
    }
}
