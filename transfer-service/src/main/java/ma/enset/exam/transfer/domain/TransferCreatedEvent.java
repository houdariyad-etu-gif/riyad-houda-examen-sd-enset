package ma.enset.exam.transfer.domain;

public class TransferCreatedEvent {

    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private String amount;
    private String description;
    private String date;
    private TransferType type;
    private TransferStatus status;

    public TransferCreatedEvent() {
    }

    public TransferCreatedEvent(
            String id,
            String beneficiaryId,
            String sourceRib,
            String amount,
            String description,
            String date,
            TransferType type,
            TransferStatus status) {
        this.id = id;
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBeneficiaryId() { return beneficiaryId; }
    public void setBeneficiaryId(String beneficiaryId) { this.beneficiaryId = beneficiaryId; }
    public String getSourceRib() { return sourceRib; }
    public void setSourceRib(String sourceRib) { this.sourceRib = sourceRib; }
    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public TransferType getType() { return type; }
    public void setType(TransferType type) { this.type = type; }
    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus status) { this.status = status; }
}
