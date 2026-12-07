package ma.enset.exam.transfer.domain;

public class TransferStatusUpdatedEvent {

    private String id;
    private TransferStatus status;

    public TransferStatusUpdatedEvent() {
    }

    public TransferStatusUpdatedEvent(String id, TransferStatus status) {
        this.id = id;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus status) { this.status = status; }
}
